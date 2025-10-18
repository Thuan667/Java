import React, { useState, useEffect, useRef } from 'react';
import axios from 'axios';
import { connect } from 'react-redux';
import { useParams, Link } from 'react-router-dom';
import { Api } from './../api/Api';
import { toast } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import Spinner from 'react-bootstrap/Spinner';
import '../../Layouts/css/ProductDetail.css'; // Import the CSS file

function ProductDetail(props) {
    const { productId } = useParams();
    const [product, setProduct] = useState(null);
    const [loading, setLoading] = useState(true);
    const [selectedSize, setSelectedSize] = useState('');
    const [selectedColor, setSelectedColor] = useState('');
    const [quantity, setQuantity] = useState(1);
    const [availableQuantity, setAvailableQuantity] = useState(0);
    const [cartLoading, setCartLoading] = useState(false);
    const hasAddToCartSuccessShown = useRef(false);

    useEffect(() => {
        if (productId) {
            setLoading(true);
            axios.get(`${Api}/products/${productId}`)
                .then(response => {
                    setProduct(response.data);
                    setLoading(false);
                })
                .catch(error => {
                    console.error('Lỗi khi tải sản phẩm:', error);
                    setLoading(false);
                });
        } else {
            console.warn('Không có ID sản phẩm hợp lệ.');
            setLoading(false);
        }
    }, [productId]);

    useEffect(() => {
        if (product && product.stocks) {
            const selectedStock = product.stocks.find(
                (stock) => stock.size === selectedSize && stock.color === selectedColor
            );
            setAvailableQuantity(selectedStock ? selectedStock.quantity : 0);
        } else if (product) {
            setAvailableQuantity(product.quantity || 0);
        }
        setQuantity(1); // Reset quantity when size or color changes
    }, [selectedSize, selectedColor, product]);

    const handleSizeChange = (event) => {
        setSelectedSize(event.target.value);
    };

    const handleColorChange = (event) => {
        setSelectedColor(event.target.value);
    };

    const handleQuantityChange = (event) => {
        const newQuantity = parseInt(event.target.value, 10);
        setQuantity(Math.max(1, Math.min(newQuantity, availableQuantity)));
    };

    const incrementQuantity = () => {
        setQuantity((prevQuantity) => Math.min(prevQuantity + 1, availableQuantity));
    };

    const decrementQuantity = () => {
        setQuantity((prevQuantity) => Math.max(1, prevQuantity - 1));
    };

    const handleAddToCart = () => {
        setCartLoading(true);

        const { stocks } = product;
        const stock = stocks ? stocks.find(item => item.size === selectedSize && item.color === selectedColor) : null;

        if (stocks && stocks.length > 0 && (!selectedSize || !selectedColor)) {
            toast.error('Vui lòng chọn màu và kích cỡ.');
            setCartLoading(false);
            return;
        }

        if (!stock && stocks && stocks.length > 0) {
            toast.error('Không tìm thấy stock phù hợp với lựa chọn.');
            setCartLoading(false);
            return;
        }

        const stockIdToAdd = stock ? stock.id : product.id;

        const token = localStorage.getItem('token');

        if (token) {
            axios.post(`${Api}/product/cart-list`, {
                stockId: stockIdToAdd,
                quantity: quantity
            }, {
                headers: { Authorization: `Bearer ${token}` }
            })
                .then(response => {
                    props.updateCartCount(response.data);
                    setCartLoading(false);
                    if (!hasAddToCartSuccessShown.current) {
                        toast.success('Đã thêm vào giỏ hàng!');
                        hasAddToCartSuccessShown.current = true;
                        setTimeout(() => {
                            hasAddToCartSuccessShown.current = false;
                        }, 2000);
                    }
                })
                .catch(error => {
                    setCartLoading(false);
                    toast.error('Có lỗi xảy ra khi thêm vào giỏ.');
                });
        } else {
            const cartItem = {
                stock_id: stockIdToAdd,
                quantity,
                name: product.name,
                price: product.price,
                photo: product.photo,
                size: selectedSize,
                color: selectedColor,
                product_id: product.id,
            };

            let items = JSON.parse(localStorage.getItem('cartList')) || [];
            const existingIndex = items.findIndex(item => item.stock_id === cartItem.stock_id);

            if (existingIndex !== -1) {
                const availableForStock = stocks?.find(s => s.id === cartItem.stock_id)?.quantity || availableQuantity;
                const existingItem = items[existingIndex];
                existingItem.quantity = Math.min(existingItem.quantity + quantity, availableForStock);
                items[existingIndex] = existingItem;
            } else {
                items.push(cartItem);
            }

            localStorage.setItem('cartList', JSON.stringify(items));
            props.updateCartCount(items.length);
            setCartLoading(false);
            if (!hasAddToCartSuccessShown.current) {
                toast.success('Đã thêm vào giỏ hàng!');
                hasAddToCartSuccessShown.current = true;
                setTimeout(() => {
                    hasAddToCartSuccessShown.current = false;
                }, 2000);
            }
        }
    };

    const handleWishlist = () => {
        if (!localStorage.getItem('token')) {
            toast.error('Cần đăng nhập!');
        } else {
            axios
                .post(
                    `${Api}/product/wishlist`,
                    {
                        productId: productId,
                    },
                    {
                        headers: {
                            Authorization: `Bearer ${localStorage.getItem('token')}`,
                        },
                    }
                )
                .then(response => {
                    if (response.status === 200) {
                        props.updateWishlistCount(response.data);
                        toast.success('Đã thêm sản phẩm vào danh sách yêu thích!');
                    }
                })
                .catch(error => {
                    toast.error('Sản phẩm đã có trong danh sách yêu thích!');
                });
        }
    };

    if (loading) {
        return <div className="spinner-container"><Spinner animation="border" /></div>;
    }

    if (!product) {
        return <div className="product-detail-empty">Không tìm thấy sản phẩm.</div>;
    }

    return (
        <div className="product-detail-container">
            <div className="product-image">
                <img src={`/img/${product.photo}`} alt={product.name} className="img-fluid" />
            </div>
            <div className="product-info">
                <h1 className="product-title">{product.name}</h1>
                <div className="product-rating">
                    {[...Array(5)].map((_, index) => (
                        <i
                            key={index}
                            className={`fa fa-star${index < product.review ? '' : '-o'}`}
                        ></i>
                    ))}
                    <Link to="#" className="review-link">({product.num_reviews} Đánh giá)</Link>
                </div>
                <div className="product-price-section">
                    {new Date(product.sale_expires).getTime() > new Date().getTime() ? (
                        <h3 className="product-price sale-price">
                            {product.price - (product.price * product.sale)} VND
                            <del className="product-old-price">{product.price.toFixed(3)} VND</del>
                        </h3>
                    ) : (
                        <h3 className="product-price">{product.price.toFixed(3)} VND</h3>
                    )}
                    <span className={`product-available ${availableQuantity > 0 ? 'in-stock' : 'out-of-stock'}`}>
                        {availableQuantity > 0 ? 'Còn hàng' : 'Hết hàng'}
                    </span>
                </div>
                <p className="product-description">{product.description}</p>

                <div className="product-options">
                    {(product.size && typeof product.size === 'string' && product.size.split(',').length > 0) && (
                        <div className="option-item">
                            <label className="option-label">Kích thước:</label>
                            <select
                                className="form-control form-control-sm"
                                value={selectedSize}
                                onChange={handleSizeChange}
                            >
                                <option value="">Chọn kích thước</option>
                                {product.size.split(',').map((size) => (
                                    <option key={size.trim()} value={size.trim()}>{size.trim()}</option>
                                ))}
                            </select>
                        </div>
                    )}

                    {(product.color && typeof product.color === 'string' && product.color.split(',').length > 0) && (
                        <div className="option-item">
                            <label className="option-label">Màu sắc:</label>
                            <select
                                className="form-control form-control-sm"
                                value={selectedColor}
                                onChange={handleColorChange}
                            >
                                <option value="">Chọn màu sắc</option>
                                {product.color.split(',').map((color) => (
                                    <option key={color.trim()} value={color.trim()}>{color.trim()}</option>
                                ))}
                            </select>
                        </div>
                    )}

                    <div className="option-item quantity-selector">
                    <label className="option-label">Số lượng:</label>
                    <div className="input-number">
                        <button className="qty-btn qty-down" onClick={decrementQuantity}>-</button>
                        <input
                        type="number"
                        value={quantity}
                        min="1"
                        max={availableQuantity}
                        onChange={handleQuantityChange}
                        disabled={availableQuantity === 0}
                        style={{
                            appearance: 'textfield',
                            '-moz-appearance': 'textfield',
                            '&::-webkit-outer-spin-button': {
                            '-webkit-appearance': 'none',
                            margin: 0,
                            },
                            '&::-webkit-inner-spin-button': {
                            '-webkit-appearance': 'none',
                            margin: 0,
                            },
                            border: 'none', /* Tùy chọn: loại bỏ viền mặc định */
                            textAlign: 'center', /* Tùy chọn: căn giữa số */
                            width: '50px', /* Đảm bảo chiều rộng đủ */
                            padding: '8px', /* Đảm bảo có khoảng trắng */
                        }}
                        />
                        <button className="qty-btn qty-up" onClick={incrementQuantity}>+</button>
                    </div>
                    {availableQuantity > 0 && (
                        <p className="available-stock">{`Còn lại: ${availableQuantity} sản phẩm`}</p>
                    )}
                    </div>

                    <button
                        className="add-to-cart-btn"
                        onClick={handleAddToCart}
                        disabled={availableQuantity === 0 || cartLoading || (product.stocks && product.stocks.length > 0 && (!selectedSize || !selectedColor))}
                    >
                        <i className="fa fa-shopping-cart"></i>
                        {cartLoading ? <Spinner animation="border" size="sm" /> : <span>Thêm vào giỏ</span>}
                    </button>
                </div>

                <ul className="product-actions">
                    <li>
                        <button className="wishlist-btn" onClick={handleWishlist}>
                            <i className="fa fa-heart-o"></i> Thêm Yêu thích
                        </button>
                    </li>
                    <li>
                        <Link to="#" className="compare-btn">
                            <i className="fa fa-exchange"></i> So sánh
                        </Link>
                    </li>
                </ul>

                <div className="product-meta">
                    <span className="meta-label">Danh mục:</span>
                    <Link to={`/category/${product.categoryId}`} className="meta-value">{product.categoryName}</Link>
                </div>

                <div className="product-share">
                    <span className="share-label">Chia sẻ:</span>
                    <ul className="share-icons">
                        <li><Link to="#" className="facebook"><i className="fa fa-facebook"></i></Link></li>
                        <li><Link to="#" className="twitter"><i className="fa fa-twitter"></i></Link></li>
                        <li><Link to="#" className="google-plus"><i className="fa fa-google-plus"></i></Link></li>
                        <li><Link to="#" className="envelope"><i className="fa fa-envelope"></i></Link></li>
                    </ul>
                </div>
            </div>
        </div>
    );
}

const mapDispatchToProps = dispatch => {
    return {
        updateCartCount: ((count) => dispatch({ type: 'CART_COUNT', value: count })),
        updateWishlistCount: ((count) => dispatch({ type: 'WISHLIST_COUNT', value: count })),
    };
};

export default connect(null, mapDispatchToProps)(ProductDetail);