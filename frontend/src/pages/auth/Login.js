import React, { useState } from 'react';
import axios from 'axios';
import Modal from 'react-bootstrap/Modal';
import Button from 'react-bootstrap/Button';
import Alert from 'react-bootstrap/Alert';
import Spinner from 'react-bootstrap/Spinner';
import { connect } from 'react-redux';
import { Api } from '../api/Api';
import { useNavigate } from 'react-router-dom'; // Sử dụng useNavigate thay vì useHistory
import { useDispatch } from "react-redux";
function Login(props) {
    const [show, setShow] = useState(false);
    const [loading, setLoading] = useState(false);
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState(false);
    const navigate = useNavigate(); // Khởi tạo navigate hook
  const dispatch = useDispatch();

    const handleClose = () => {
        props.hideLogin();
        setShow(false);
    };

    const handleShow = () => setShow(true);

    const handleSubmit = (e) => {
        e.preventDefault();
        setLoading(true);
    
        axios.post(`${Api}/auth/signin`, { username, password })
            .then(result => {
                console.log("Login success", result.data);
    
                if (result.data && result.data.accessToken) {
                    // Lưu token vào localStorage
                    localStorage.setItem('token', result.data.accessToken);
                    localStorage.setItem('userId', result.data.id);  // Lưu thêm userId nếu cần
                    console.log("Token saved:", localStorage.getItem('token'));
    
                    // Giả sử số lượng wishlist và giỏ hàng được trả về từ API hoặc `localStorage`
                    const wishlistCount = localStorage.getItem("wishlistCount") || 0;
                    const cartCount = localStorage.getItem("cartCount") || 0;
    
                    // Cập nhật số lượng vào Redux
                    dispatch({ type: "CART_COUNT", value: cartCount });
                    dispatch({ type: "WISHLIST_COUNT", value: wishlistCount });
                    
                    // Lưu thông tin người dùng vào Redux
                    props.addUser({
                        username: result.data.username,
                        email: result.data.email,
                        id: result.data.id,
                        roles: result.data.roles,
                    });
                    localStorage.setItem("user", JSON.stringify({
                        username: result.data.username,
                        email: result.data.email,
                        id: result.data.id,
                        roles: result.data.roles
                    }));
    
                    // Sau khi đăng nhập thành công, tải lại trang để cập nhật giao diện
                    window.location.reload();  // Tải lại trang
    
                    setShow(false);
                    setLoading(false);
                    navigate('/');  // Điều hướng đến trang dashboard sau khi đăng nhập thành công
                } else {
                    setError(true); // Nếu không có accessToken, báo lỗi
                    setLoading(false);
                }
            })
            .catch(error => {
                console.error("Login error", error);
                setError(true);
                setLoading(false);
            });
    };
    

    const handleChange = (e) => {
        const { name, value } = e.target;
        if (name === 'username') setUsername(value);
        if (name === 'password') setPassword(value);
    };

    return (
        <>
            <Button onClick={handleShow} bsPrefix="auth" style={{ color: 'black' }}>
                <i className="fa fa-sign-in" style={{ color: 'black' }}></i> Đăng Nhập
            </Button>

            <Modal show={show || props.showLogin} onHide={handleClose}>
                <Modal.Header closeButton>
                    <Modal.Title className="auth-title">Đăng Nhập</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <form className="auth" onSubmit={handleSubmit}>
                        {error && (
                            <div className="form-alert">
                                <Alert variant="danger">
                                    Lỗi thông tin đăng nhập!
                                    <i className="fa fa-exclamation-triangle"></i>
                                </Alert>
                            </div>
                        )}
                        <div className="form-group">
                            <input
                                type="text"
                                required
                                className="form-control auth-input"
                                name="username"
                                placeholder="Nhập Tên Người Dùng"
                                onChange={handleChange}
                            />
                            <i className="fa fa-user"></i>
                        </div>
                        <div className="form-group">
                            <input
                                type="password"
                                required
                                className="form-control auth-input"
                                name="password"
                                placeholder="Nhập Mật Khẩu"
                                onChange={handleChange}
                            />
                            <i className="fa fa-lock"></i>
                        </div>
                        <button type="submit" className="submit btn btn-danger">
                            {loading ? (
                                <div className="align-middle">
                                    <Spinner as="span" animation="grow" size="sm" role="status" aria-hidden="true" />
                                    <span>Đang đăng nhập...</span>
                                </div>
                            ) : (
                                <span>Đăng Nhập</span>
                            )}
                        </button>
                    </form>
                    <div className="mt-3" style={styles.forgotPassword}>
                        <a href="/forgot-password" style={styles.link}>Quên mật khẩu?</a>
                    </div>
                </Modal.Body>
            </Modal>
        </>
    );
}

const styles = {
    forgotPassword: {
        textAlign: 'right',
    },
    link: {
        textDecoration: 'none',
        color: '#007bff',
    }
};

const mapStateToProps = state => ({
    showLogin: state.show_login
});

const mapDispatchToProps = dispatch => ({
    addUser: user => dispatch({ type: 'USER', value: user }),
    hideLogin: () => dispatch({ type: 'LOGIN_CONTROL', value: false })
});

export default connect(mapStateToProps, mapDispatchToProps)(Login);
