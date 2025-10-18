import React, { Component } from 'react';
import axios from 'axios';
import { connect } from 'react-redux';
import Spinner from 'react-bootstrap/Spinner';
import { Card, Col, Container, Row, Form, Button } from 'react-bootstrap';
import { Api } from '../api/Api';
import { jwtDecode } from 'jwt-decode';
import { useNavigate } from 'react-router-dom'; // Import useNavigate

class ShoppingCart extends Component {
    constructor(props) {
        super(props);
        this.state = {
            userId: '',
            loading: false,
            subtotal: 0,
            total: 0,
            cartList: [],
            selectedList: [],
        };
        this.handleDelete = this.handleDelete.bind(this);
        this.handleChange = this.handleChange.bind(this);
        this.calcTotal = this.calcTotal.bind(this);
        this.getGuestShoppingCartList = this.getGuestShoppingCartList.bind(this);
        this.saveToShoppingCart = this.saveToShoppingCart.bind(this);
        this.handleCheckout = this.handleCheckout.bind(this); // Bind handleCheckout
    }

    componentDidMount() {
        const token = localStorage.getItem('token');

        if (token) {
            try {
                const decoded = jwtDecode(token);
                const userId = decoded.user_Id || decoded.user_id || decoded.userId || decoded.sub || null;

                if (userId) {
                    this.setState({ userId });
                    this.getShoppingCartList(userId);
                    const localCart = localStorage.getItem('cartList');
                    if (localCart) {
                        this.saveToShoppingCart(JSON.parse(localCart));
                        localStorage.removeItem('cartList');
                    }
                } else {
                    console.log("Không tìm thấy userId trong token.");
                }
            } catch (error) {
                console.error("Lỗi giải mã token:", error);
            }
        } else {
            const cartItems = localStorage.getItem('cartList');
            if (cartItems) {
                try {
                    const parsedCartItems = JSON.parse(cartItems);
                    this.getGuestShoppingCartList(parsedCartItems);
                } catch (error) {
                    console.error("Lỗi parse giỏ hàng từ localStorage:", error);
                    this.calcTotal([]);
                }
            } else {
                this.calcTotal([]);
            }
        }
    }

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

    getGuestShoppingCartList(localCartList) {
        this.setState({ userId: '', loading: true });
        axios
            .post(`${Api}/product/cart-list/guest`, {
                cartList: localCartList,
            })
            .then((response) => {
                console.log('Local Cart List:', localCartList);
                this.setState({
                    loading: false,
                    cartList: response.data,
                });
                this.props.updateCartCount(response.data.length);
                this.calcTotal(this.state.selectedList);
            })
            .catch((error) => {
                console.error('Error fetching guest cart:', error);
                this.setState({ loading: false });
            });
    }

    saveToShoppingCart(localCartList) {
        axios
            .post(
                `${Api}/product/cart-list`,
                { cartList: localCartList },
                {
                    headers: { Authorization: `Bearer ${localStorage.getItem('token')}` },
                }
            )
            .then((response) => {
                this.getShoppingCartList(this.state.userId);
            })
            .catch((error) => {
                console.error('Error saving cart:', error);
            });
    }

    handleDelete(e, idToDelete) {
        const token = localStorage.getItem('token');

        if (token && this.state.userId) {
            axios
                .delete(`${Api}/product/cart-list/${idToDelete}`, {
                    headers: { Authorization: `Bearer ${token}` },
                })
                .then(() => {
                    this.getShoppingCartList(this.state.userId);
                })
                .catch((error) => {
                    console.error('Error deleting item from cart:', error);
                });
        } else {
            const cartItems = JSON.parse(localStorage.getItem('cartList')) || [];
            const updatedCartItems = cartItems.filter((item, index) => index !== idToDelete - 1);
            localStorage.setItem('cartList', JSON.stringify(updatedCartItems));
            this.getGuestShoppingCartList(updatedCartItems);
            this.props.updateCartCount(updatedCartItems.length);
        }
    }

    handleChange(e) {
        const { id, type, className, value } = e.target;
        const itemId = parseInt(id);

        if (type === 'checkbox') {
            let updatedSelectedList = [...this.state.selectedList];

            if (id === '0') {
                if (this.state.selectedList.length === this.state.cartList.length) {
                    updatedSelectedList = [];
                } else {
                    updatedSelectedList = this.state.cartList.map((item) => item.id);
                }
            } else {
                if (updatedSelectedList.includes(itemId)) {
                    updatedSelectedList = updatedSelectedList.filter((item) => item !== itemId);
                } else {
                    updatedSelectedList.push(itemId);
                }
            }

            this.setState({
                selectedList: updatedSelectedList,
            }, () => {
                this.calcTotal(this.state.selectedList);
            });
        } else {
            let newQuantity = this.state.cartList.find(item => item.id === itemId)?.quantity || 1;

            if (className === 'qty-up') {
                newQuantity += 1;
            } else if (className === 'qty-down') {
                newQuantity = Math.max(newQuantity - 1, 1);
            } else if (type === 'number') {
                newQuantity = parseInt(value);
                if (isNaN(newQuantity) || newQuantity < 1) {
                    newQuantity = 1;
                }
            }

            const updatedCartList = this.state.cartList.map(item =>
                item.id === itemId ? { ...item, quantity: newQuantity } : item
            );

            this.setState({ cartList: updatedCartList }, () => {
                if (localStorage.getItem('token') && this.state.userId) {
                    const updatedItem = this.state.cartList.find(item => item.id === itemId);
                    if (updatedItem) {
                        console.log('Updating quantity for ID:', itemId, 'to:', updatedItem.quantity);
                        axios
                            .put(`${Api}/product/cart-list/${itemId}`, { quantity: updatedItem.quantity }, {
                                headers: { Authorization: `Bearer ${localStorage.getItem('token')}` },
                            })
                            .then(() => {
                                this.calcTotal(this.state.selectedList);
                            })
                            .catch((error) => {
                                console.error('Error updating quantity:', error);
                            });
                    }
                } else {
                    localStorage.setItem('cartList', JSON.stringify(updatedCartList));
                    this.getGuestShoppingCartList(updatedCartList);
                    this.calcTotal(this.state.selectedList);
                }
            });
        }
    }

    calcTotal(selectedList) {
        let subtotal = 0;

        this.state.cartList.forEach((item) => {
            if (selectedList.includes(item.id)) {
                subtotal += item.price   * item.quantity;
            }
        });

        const formattedSubtotal = parseFloat(subtotal.toFixed(3));

        this.setState({
            subtotal: formattedSubtotal,
            total: formattedSubtotal,
        });

        localStorage.setItem('subtotal', formattedSubtotal);
        localStorage.setItem('total', formattedSubtotal);
    }

    handleCheckout(e) {
        const id = parseInt(e.target.id);
        let selectedCheckout = [];

        if (id !== 0) {
            selectedCheckout = [id];
        } else {
            selectedCheckout = this.state.selectedList;
        }

        localStorage.setItem('selectedList', JSON.stringify(selectedCheckout));
        localStorage.setItem('checkoutTotal', this.state.total.toFixed(3));
        // Chuyển hướng người dùng đến trang thanh toán
        this.props.navigate('/checkout'); // Sử dụng navigate để chuyển trang
    }

    render() {
        const { loading, cartList, subtotal, total } = this.state;

        if (loading) {
            return (
                <div className="text-center">
                    <Spinner animation="border" />
                </div>
            );
        }

        return (
            <Container className="mt-5 mb-5">
                <Row>
                    <Col md={8}>
                        <Card className="mb-3">
                            <Card.Body>
                                <h5 className="mb-3">Giỏ hàng của bạn</h5>
                                {cartList.length === 0 ? (
                                    <p>Giỏ hàng trống</p>
                                ) : (
                                    <>
                                        <Form.Check
                                            type="checkbox"
                                            id="0"
                                            label="Chọn tất cả"
                                            onChange={this.handleChange}
                                            checked={this.state.selectedList.length === cartList.length && cartList.length > 0}
                                            className="mb-3"
                                        />
                                        {cartList.map((item, index) => (
                                            <Row key={index} className="mb-3 border-bottom pb-3 align-items-center">
                                                <Col xs={1}>
                                                    <Form.Check
                                                        type="checkbox"
                                                        id={item.id}
                                                        onChange={this.handleChange}
                                                        checked={this.state.selectedList.includes(item.id)}
                                                    />
                                                </Col>
                                                <Col xs={3}>
                                                    <img
                                                        src={`/img/${item.photo}`}
                                                        alt={item.photo}
                                                        style={{ width: '100%', height: 'auto' }}
                                                    />
                                                </Col>
                                                <Col xs={5}>
                                                    <h6>{item.productName}</h6>
                                                    <p>Giá: {item.price.toFixed(3)} VNĐ</p>
                                                    <div className="d-flex align-items-center">
                                                        {/* <Button
                                                            variant="outline-secondary"
                                                            size="sm"
                                                            className="qty-down me-2"
                                                            id={item.id}
                                                            onClick={this.handleChange}
                                                        >-</Button> */}
                                                        <Form.Control
                                                            type="number"
                                                            min="1"
                                                            style={{ width: '60px' }}
                                                            value={item.quantity}
                                                            id={item.id}
                                                            onChange={this.handleChange}
                                                        />
                                                        {/* <Button
                                                            variant="outline-secondary"
                                                            size="sm"
                                                            className="qty-up ms-2"
                                                            id={item.id}
                                                            onClick={this.handleChange}
                                                        >+</Button> */}
                                                    </div>
                                                </Col>
                                                <Col xs={2} className="text-end">
                                                    <Button variant="danger" size="sm" id={item.id} onClick={(e) => this.handleDelete(e, item.id)}>
                                                        Xóa
                                                    </Button>
                                                </Col>
                                            </Row>
                                        ))}
                                    </>
                                )}
                            </Card.Body>
                        </Card>
                    </Col>
                    <Col md={4}>
                        <Card>
                            <Card.Body>
                                <h5 className="mb-3">Tổng cộng</h5>
                                <p>Tổng tiền tạm tính: {subtotal.toLocaleString('vi-VN', { style: 'currency', currency: 'VND' })}</p>
                                <h6 className="mb-3">Thành tiền: {total.toLocaleString('vi-VN', { style: 'currency', currency: 'VND' })}</h6>
                                <Button
                                    variant="primary"
                                    disabled={cartList.length === 0 || this.state.selectedList.length === 0}
                                    id="0" // Sử dụng id="0" cho nút thanh toán tất cả
                                    onClick={this.handleCheckout}
                                >
                                    Tiến hành thanh toán
                                </Button>
                                {/* {this.state.cartList.map((item) => (
                                    <Button
                                        key={item.id}
                                        variant="outline-primary"
                                        size="sm"
                                        className="mt-2 w-100"
                                        id={item.id}
                                        onClick={this.handleCheckout}
                                        disabled={!this.state.selectedList.includes(item.id)}
                                    >
                                        Thanh toán sản phẩm này
                                    </Button>
                                ))} */}
                            </Card.Body>
                        </Card>
                    </Col>
                </Row>
            </Container>
        );
    }
}

const mapStateToProps = (state) => ({
    user: state.user_data,
});

const mapDispatchToProps = (dispatch) => ({
    updateCartCount: (count) => dispatch({ type: "CART_COUNT", value: count }),
});

function withRouter(Component) {
    function ComponentWithRouterProp(props) {
        let navigate = useNavigate();
        return (
            <Component
                {...props}
                navigate={navigate}
            />
        );
    }

    return ComponentWithRouterProp;
}

export default connect(mapStateToProps, mapDispatchToProps)(withRouter(ShoppingCart));