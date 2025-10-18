import React, { Component } from 'react';
import axios from 'axios';
import Slider from 'react-slick'; // Có thể không cần nếu dùng cách hiển thị của đoạn 2
import Spinner from 'react-bootstrap/Spinner';
import Button from 'react-bootstrap/Button';
import { Api } from './../api/Api';
import { connect } from 'react-redux';
import { ToastContainer, toast } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import ProductItem from './ProductItem'; // Import ProductItem từ đoạn 2

class ProductPage extends Component {
  constructor(props) {
    super(props);

    this.state = {
      loadingCategories: true, // Thêm loading cho categories
      loadingProducts: false, // Thêm loading cho products
      currentCategory: null, // Thay đổi từ 1 sang null để fetch khi có categories
      categories: [],
      products: [],
      page: 0,
      totalPages: 0,
    };

    this.handleClickCategory = this.handleClickCategory.bind(this);
    this.handleWishlist = this.handleWishlist.bind(this);
    this.handlePageChange = this.handlePageChange.bind(this);
  }

  componentDidMount() {
    this.getCategories();
  }

  getCategories() {
    axios
      .get(`${Api}/product/categories`)
      .then((response) => {
        this.setState({
          categories: [...response.data],
          loadingCategories: false,
          currentCategory: response.data.length > 0 ? response.data[0].id : null, // Chọn danh mục đầu tiên
        }, () => {
          if (this.state.currentCategory) {
            this.getProducts(this.state.currentCategory, 0); // Fetch sản phẩm cho danh mục đầu tiên, trang 0
          }
        });
      })
      .catch((error) => {
        console.error("Error fetching categories:", error);
        toast.error('Lỗi khi tải danh mục sản phẩm!');
        this.setState({ loadingCategories: false });
      });
  }

  getProducts(categoryId, pageNumber) {
    this.setState({ loadingProducts: true, products: [] }); // Reset sản phẩm và set loading
    let query = this.props.id === 1 ? 'new' : 'top-selling'; // Giữ logic query

    axios
      .get(`${Api}/products/categories/${categoryId}/products?page=${pageNumber}&size=8`) // Sử dụng endpoint và query của đoạn 2
      .then((response) => {
        this.setState({
          products: [...response.data.products],
          loadingProducts: false,
          page: pageNumber,
          totalPages: response.data.totalPages,
        });
      })
      .catch((error) => {
        console.error("Error fetching products:", error);
        toast.error('Lỗi khi tải sản phẩm!');
        this.setState({ loadingProducts: false });
      });
  }

  handleWishlist(productId) { // Nhận productId trực tiếp
    if (!localStorage.getItem('token')) {
      this.props.showLogin();
      toast.error('Cần đăng nhập!');
    } else {
      axios
        .post(
          `${Api}/product/wishlist`,
          {
            productId: productId, // Sử dụng productId nhận từ tham số
          },
          {
            headers: {
              Authorization: `Bearer ${localStorage.getItem('token')}`,
            },
          }
        )
        .then((response) => {
          if (response.status === 200) {
            this.props.updateWishlistCount(response.data);
            toast.success('Đã thêm sản phẩm vào danh sách yêu thích!');
          }
        })
        .catch((error) => {
          console.error("Error adding to wishlist:", error);
          toast.error('Sản phẩm đã có trong danh sách yêu thích!');
        });
    }
  }

  handleClickCategory(e, id) { // Đổi tên cho rõ ràng
    e.preventDefault();
    this.setState({ currentCategory: id, page: 0 }, () => {
      this.getProducts(this.state.currentCategory, this.state.page);
    });
  }

  handlePageChange(newPage) {
    this.setState({ page: newPage }, () => {
      this.getProducts(this.state.currentCategory, this.state.page);
    });
  }

  renderPagination() {
    const { page, totalPages } = this.state;
    if (totalPages <= 1) return null;

    const pages = [];

    if (page > 0) {
      pages.push(
        <button key="prev" className="btn btn-sm btn-light mx-1" onClick={() => this.handlePageChange(page - 1)}>
          &laquo;
        </button>
      );
    }

    for (let i = 0; i < totalPages; i++) {
      pages.push(
        <button
          key={i}
          className={`btn btn-sm ${i === page ? 'btn-danger' : 'btn-light'} mx-1`}
          onClick={() => this.handlePageChange(i)}
        >
          {i + 1}
        </button>
      );
    }

    if (page < totalPages - 1) {
      pages.push(
        <button key="next" className="btn btn-sm btn-light mx-1" onClick={() => this.handlePageChange(page + 1)}>
          &raquo;
        </button>
      );
    }

    return <div className="text-center mt-3">{pages}</div>;
  }

  render() {
    const { categories, loadingCategories, loadingProducts, products, currentCategory } = this.state;

    return (
      <div>
        <ToastContainer />
        <div className="section">
          <div className="container">
            <div className="col">
              <div className="col-md-12">
                <div className="section-title">
                  <h3 className="title">Sản phẩm</h3>
                  <div className="section-nav">
                    <ul className="section-tab-nav tab-nav">
                      {loadingCategories ? (
                        <li>Đang tải danh mục...</li>
                      ) : (
                        categories.map((category) => (
                          <li
                            key={category.id}
                            className={category.id === currentCategory ? 'active' : ''}
                          >
                            <a
                              href="#"
                              onClick={(e) => this.handleClickCategory(e, category.id)}
                              data-toggle="tab"
                            >
                              {category.name}
                            </a>
                          </li>
                        ))
                      )}
                    </ul>
                  </div>
                </div>
              </div>

              <div className="row">
                {loadingProducts ? (
                  <div className="col-12 text-center">
                    <Spinner animation="border" />
                  </div>
                ) : products.length > 0 ? (
                  <>
                    {products.map((product) => (
                      <ProductItem
                        key={product.id}
                        product={product}
                        onWishlist={this.handleWishlist}
                        onQuickView={this.props.showQuickView}
                      />
                    ))}
                    {this.renderPagination()}
                  </>
                ) : (
                  <div className="col-12 text-center">Không có sản phẩm nào.</div>
                )}
              </div>
            </div>
          </div>
        </div>
        <div style={{ paddingBottom: 50 }}></div>
      </div>
    );
  }
}

const mapStateToProps = (state) => {
  return {
    productId: state.product_id,
    showModal: state.show_modal,
  };
};

const mapDispatchToProps = (dispatch) => {
  return {
    showQuickView: (id) => dispatch({ type: 'QUICKVIEW_CONTROL', value: id }),
    showLogin: () => dispatch({ type: 'LOGIN_CONTROL', value: true }),
    updateWishlistCount: (count) => dispatch({ type: 'WISHLIST_COUNT', value: count }),
    showToast: (msg) => dispatch({ type: 'SHOW_TOAST', value: msg }),
  };
};

export default connect(mapStateToProps, mapDispatchToProps)(ProductPage);