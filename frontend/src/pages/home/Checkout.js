import React, { Component } from 'react';
import { Navigate } from 'react-router-dom';
import { connect } from 'react-redux';
import axios from 'axios';
import { Api } from './../api/Api';

class Checkout extends Component {
    constructor(props) {
        super(props);
        this.state = {
            userId: '',
            name: '',
            phone: '',
            email: '',
            address: '',
            total: 0,
            redirect: false,
            checkoutList: [],
            provinces: '',
            district: '',
            wards: '',
            loading: true, // Thêm trạng thái loading
        };
        this.handleChange = this.handleChange.bind(this);
        this.handlePayment = this.handlePayment.bind(this);
        this.handleVNPAYPayment = this.handleVNPAYPayment.bind(this);
        this.getCheckoutList = this.getCheckoutList.bind(this);
        this.getGuestCheckoutList = this.getGuestCheckoutList.bind(this);
        this.calcTotal = this.calcTotal.bind(this);
        this.getAuth = this.getAuth.bind(this);
        this.getUserDefaultAddress = this.getUserDefaultAddress.bind(this);
    }

    componentDidMount() {
        const selectedListJSON = localStorage.getItem('selectedList');
        const checkoutTotal = localStorage.getItem('checkoutTotal');

        console.log("selectedListJSON: ", selectedListJSON);
        console.log("checkoutTotal: ", checkoutTotal);

        if (selectedListJSON && checkoutTotal) {
            const selectedList = JSON.parse(selectedListJSON);
            this.setState({ total: parseFloat(checkoutTotal) });

            if (localStorage.getItem('token')) {
                this.getAuth(localStorage.getItem('token'), selectedList);
            } else {
                const cartListJSON = localStorage.getItem('cartList');
                if (cartListJSON) {
                    const cartList = JSON.parse(cartListJSON);
                    this.getGuestCheckoutList(cartList, selectedList);
                } else {
                    this.setState({ redirect: true, loading: false });
                }
            }
        } else {
            this.setState({ redirect: true, loading: false });
        }
    }


    componentDidUpdate(prevProps) {
        if (this.props.user && this.props.user.id && prevProps.user?.id !== this.props.user.id) {
            const selectedListJSON = localStorage.getItem('selectedList');
            if (selectedListJSON) {
                const selectedList = JSON.parse(selectedListJSON);
                this.getCheckoutList(selectedList);
                this.getUserDefaultAddress();
            }
        }
    }

    getAuth(token, selectedList) {
        axios.get(`${Api}/auth/auth`, {
            headers: { Authorization: `Bearer ${token}` }
        }).then(response => {
            this.props.addUser(response.data);
            this.getUserDefaultAddress();
            this.getCheckoutList(selectedList);
            this.setState({
                userId: this.props.user.id || '',  // Cập nhật userId
            });
        }).catch(error => {
            console.error("Lỗi lấy thông tin người dùng:", error);
            this.setState({ loading: false });
        });
    }

    getUserDefaultAddress() {
        if (this.props.user && this.props.user.id) {
            axios.get(`${Api}/users/${this.props.user.id}/default-address`, {
                headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
            }).then(response => {
                if (response.data) {
                    this.setState({
                        name: response.data.name || this.state.name,
                        phone: response.data.phone || this.state.phone,
                        email: this.props.user.email || this.state.email,
                        address: response.data.address || this.state.address,
                        provinces: response.data.province || this.state.provinces,
                        district: response.data.district || this.state.district,
                        wards: response.data.ward || this.state.wards,
                    });
                }
            }).catch(error => {
                console.error("Lỗi lấy địa chỉ mặc định:", error);
            });
        }
    }

    getCheckoutList(selectedList) {
        console.log("user.id: ", this.props.user?.id); // Kiểm tra giá trị user.id

        if (!this.props.user?.id) {
            console.error("User ID không hợp lệ.");
            this.setState({ loading: false });
            return; // Không thực hiện API nếu không có user.id hợp lệ
        }

        axios.get(`${Api}/product/cart-list/user/${this.props.user?.id}`, {
            headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
        }).then((response) => {
            console.log("Dữ liệu trả về từ API:", response.data); // In ra toàn bộ dữ liệu trả về
            const checkoutList = response.data.filter(item => selectedList.includes(item.id));

            // Kiểm tra xem có sản phẩm hợp lệ không
            const validCheckoutList = checkoutList.filter(item => item.productName); // Kiểm tra trực tiếp productName

            if (validCheckoutList.length === 0) {
                console.error("Không có sản phẩm hợp lệ trong giỏ hàng.");
            }

            this.setState({ checkoutList: validCheckoutList, loading: false });
        }).catch((error) => {
            console.error("Lỗi khi lấy giỏ hàng:", error);
            this.setState({ loading: false });
        });
    }


    getGuestCheckoutList(cartList, selectedList) {
        const filteredCartList = cartList.filter((item, index) => selectedList.includes(index + 1));
        axios.post(`${Api}/product/cart-list/guest`, {
            cartList: filteredCartList.map(item => ({ productId: item.productId, quantity: item.quantity }))
        }).then((response) => {
            this.setState({ checkoutList: response.data, loading: false });
        }).catch((error) => {
            console.error('Lỗi lấy thông tin giỏ hàng guest:', error);
            this.setState({ loading: false });
        });
    }

    calcTotal(list) {
        let total = 0;
        list.forEach(item => {
            total += item.stock.product.price * item.quantity;
        });
        this.setState({ total });
    }

    handleChange(event) {
        const { name, value } = event.target;
        this.setState({
            [name]: value,
        });
    }
    handlePayment = async () => {
        const { name, phone, email, total, checkoutList, provinces, district, wards, address, userId } = this.state;

        if (!name || !phone || !email || !address || !provinces || !district || !wards) {
            alert("Vui lòng điền tất cả các trường cần thiết.");
            return;
        }

        const abate = {
            userId: userId,
            name: name,
            phone: phone,
            email: email,
            products: checkoutList.map(item => ({
                name: item.productName,  // Tên sản phẩm
                photo: item.photo || 0,  // Giá sản phẩm
                quantity: item.quantity, // Số lượng
                price: item.price || 0   // Giá sản phẩm

            })),
            totalMoney: total, // Tổng tiền
            provinces: provinces,
            district: district,
            wards: wards,
            address: address,
            abateStatus: 0 // Trạng thái mặc định
        };

        try {
            // Gửi dữ liệu đến backend để lưu đơn hàng
            const response = await axios.post(`${Api}/abate`, abate);
            console.log('Payment successful:', response.data.message);

            // Xóa sản phẩm đã thanh toán khỏi giỏ hàng
            if (userId) {
                // Nếu người dùng đã đăng nhập
                const token = localStorage.getItem('token');

                // Duyệt qua tất cả các sản phẩm trong giỏ hàng và xóa từng sản phẩm
                for (const item of checkoutList) {
                    await axios.delete(`${Api}/product/cart-list/${item.id}`, {
                        headers: { Authorization: `Bearer ${token}` },
                    });
                }

                console.log('Sản phẩm đã được xóa khỏi giỏ hàng');
                this.getShoppingCartList(userId); // Cập nhật giỏ hàng mới
            } else {
                // Nếu người dùng chưa đăng nhập, xóa giỏ hàng trong localStorage
                let cartItems = JSON.parse(localStorage.getItem('cartList')) || [];

                // Duyệt qua tất cả các sản phẩm trong giỏ hàng và xóa từng sản phẩm
                cartItems = cartItems.filter(item => !checkoutList.some(p => p.id === item.id));

                localStorage.setItem('cartList', JSON.stringify(cartItems));
                this.getGuestShoppingCartList(cartItems); // Cập nhật giỏ hàng cho khách
                this.props.updateCartCount(cartItems.length); // Cập nhật số lượng giỏ hàng
            }

            this.setState({ redirect: true });
        } catch (error) {
            if (error.response) {
                console.error('Error response:', error.response.data);
                alert('Đã xảy ra lỗi khi thanh toán: ' + error.response.data.message);
            } else {
                console.error('Error message:', error.message);
                alert('Đã xảy ra lỗi khi thanh toán. Vui lòng thử lại!');
            }
        }
    };
    getShoppingCartList(userId) {
        this.setState({ loading: true });
        axios
            .get(`${Api}/product/cart-list/user/${userId}`, {
                headers: { Authorization: `Bearer ${localStorage.getItem('token')}` },
            })
            .then((response) => {
                this.setState({
                    cartList: response.data,
                    loading: false,
                });
                this.props.updateCartCount(response.data.length);
                this.calcTotal(this.state.selectedList);
            })
            .catch((error) => {
                console.error('Error fetching cart:', error);
                this.setState({ loading: false });
            });
    }

handleVNPAYPayment = async () => {
    const { name, phone, email, total, checkoutList, provinces, district, wards, address, userId } = this.state;

    if (!name || !phone || !email || !address || !provinces || !district || !wards) {
        alert("Vui lòng điền tất cả các trường cần thiết.");
        return;
    }

    const abateDTO = {
        userId: userId,
        name: name,
        phone: phone,
        email: email,
        products: checkoutList.map(item => ({
            name: item.productName,
            photo: item.photo || 0,
            quantity: item.quantity,
            price: item.price || 0
        })),
        totalMoney: total,
        provinces: provinces,
        district: district,
        wards: wards,
        address: address,
        abateStatus: 0
    };

    try {
        const response = await axios.post(`${Api}/payment/create`, abateDTO);
        const paymentUrl = response.data.paymentUrl;

        if (paymentUrl) {
            window.location.href = paymentUrl; // Redirect tới trang thanh toán VNPAY
        } else {
            alert("Không thể tạo URL thanh toán.");
        }

           if (userId) {
                // Nếu người dùng đã đăng nhập
                const token = localStorage.getItem('token');

                // Duyệt qua tất cả các sản phẩm trong giỏ hàng và xóa từng sản phẩm
                for (const item of checkoutList) {
                    await axios.delete(`${Api}/product/cart-list/${item.id}`, {
                        headers: { Authorization: `Bearer ${token}` },
                    });
                }

                console.log('Sản phẩm đã được xóa khỏi giỏ hàng');
                this.getShoppingCartList(userId); // Cập nhật giỏ hàng mới
            } else {
                // Nếu người dùng chưa đăng nhập, xóa giỏ hàng trong localStorage
                let cartItems = JSON.parse(localStorage.getItem('cartList')) || [];

                // Duyệt qua tất cả các sản phẩm trong giỏ hàng và xóa từng sản phẩm
                cartItems = cartItems.filter(item => !checkoutList.some(p => p.id === item.id));

                localStorage.setItem('cartList', JSON.stringify(cartItems));
                this.getGuestShoppingCartList(cartItems); // Cập nhật giỏ hàng cho khách
                this.props.updateCartCount(cartItems.length); // Cập nhật số lượng giỏ hàng
            }

            this.setState({ redirect: true });
    } catch (error) {
        console.error("Lỗi khi tạo thanh toán:", error);
        alert("Có lỗi xảy ra trong quá trình tạo thanh toán.");
    }
};


    render() {
        if (this.state.redirect) {
            return <Navigate to='/' />;
        }

        if (this.state.loading) {
            return <div className="text-center">Đang tải thông tin thanh toán...</div>; // Hiển thị thông báo loading
        }

        return (
            <div className="section">
                <div className="container">
                    <div className="row">
                        <div className="col-md-7">
                            <form onSubmit={(e) => e.preventDefault()}>
                                <div className="billing-details">
                                    <div className="section-title">
                                        <h3 className="title">Thông tin thanh toán</h3>
                                    </div>
                                    <div className="form-group">
                                        <input className="input" onChange={this.handleChange} value={this.state.name} type="text" name="name" placeholder="Họ và tên" required />
                                    </div>
                                    <div className="form-group">
                                        <input className="input" onChange={this.handleChange} value={this.state.phone} type="text" name="phone" placeholder="Số điện thoại" required />
                                    </div>
                                    <div className="form-group">
                                        <input className="input" onChange={this.handleChange} value={this.state.email} type="email" name="email" placeholder="Email" required />
                                    </div>
                                    <div className="form-group">
                                        <input className="input" onChange={this.handleChange} value={this.state.address} type="text" name="address" placeholder="Địa chỉ" required />
                                    </div>
                                    <div className="form-group">
                                        <input className="input" onChange={this.handleChange} value={this.state.provinces} type="text" name="provinces" placeholder="Tỉnh/Thành phố" required />
                                    </div>
                                    <div className="form-group">
                                        <input className="input" onChange={this.handleChange} value={this.state.district} type="text" name="district" placeholder="Quận/Huyện" required />
                                    </div>
                                    <div className="form-group">
                                        <input className="input" onChange={this.handleChange} value={this.state.wards} type="text" name="wards" placeholder="Phường/Xã" required />
                                    </div>
                                    <button className="btn" type="button" onClick={this.handlePayment}>Thanh toán bình thường</button>
                                    <button className="btn" type="button" onClick={this.handleVNPAYPayment}>Thanh toán VNPAY</button>
                                </div>
                            </form>
                        </div>
                        <div className="col-md-5">
                            <div className="order-details">
                                <h3 className="title">Chi tiết đơn hàng</h3>
                                <table className="shopping-cart-table table">
                                    <thead>
                                        <tr>
                                            <th>Sản phẩm</th>
                                            <th>Ảnh</th>
                                            <th>Số lượng</th>
                                            <th>Tổng</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {this.state.checkoutList.map((item, index) => (
                                            <tr key={index}>
                                                <td>{item.productName}</td> {/* Dùng productName từ item trực tiếp */}
                                                <td>
                                                    {item.photo ? (
                                                    <img
                                                    src={`/img/${item.photo}`}
                                                    alt={item.name}
                                                    width={60}
                                                    height={60}
                                                    style={{ objectFit: "cover", borderRadius: 8 }}
                                                />
                                                    ) : (
                                                        "Không có ảnh"
                                                    )}
                                                    </td>
                                                <td>{item.quantity}</td>
                                                <td>{(item.price * item.quantity).toLocaleString()}₫</td> {/* Dùng price từ item */}
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                                <div className="order-summary">
                                    <h4>Tổng cộng: {(this.state.total).toLocaleString()}₫</h4>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        );
    }
}

const mapStateToProps = (state) => {
    return {
        user: state.user_data, // đồng nhất với reducer
    };
};

const mapDispatchToProps = (dispatch) => {
    return {
        addUser: (user) => dispatch({ type: 'USER_DATA', value: user }), // hoặc 'LOGIN_SUCCESS'
    };
};


export default connect(mapStateToProps, mapDispatchToProps)(Checkout);