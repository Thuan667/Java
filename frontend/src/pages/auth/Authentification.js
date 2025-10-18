import React, { useState, useEffect } from "react";
import { useDispatch, useSelector } from "react-redux";
import { Navigate } from "react-router-dom";
import Dropdown from "react-bootstrap/Dropdown";
import Login from "./Login";
import Register from "./Register";
import { Api } from '../api/Api';
import axios from "axios";
import { useNavigate } from 'react-router-dom';
const Authentification = () => {
  const [user, setUser] = useState(null);
  const [redirect, setRedirect] = useState("");
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const reduxUser = useSelector((state) => state.user_data); // Dùng useSelector để lấy user từ Redux

  // Kiểm tra token và lấy thông tin người dùng khi component được mount
  useEffect(() => {
    const token = localStorage.getItem("token");
    if (token) {
      getAuth(token);
    }
  }, []);

  // Lấy thông tin người dùng từ API khi có token hợp lệ
  const getAuth = async (token) => {
    try {
      const result = await axios.get(`${Api}/auth/auth`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      console.log("User data:", result.data);

      if (result.data) {
        const { username, roles, email, id } = result.data; // Đảm bảo lấy thông tin đúng
        dispatch({ type: "USER", value: { username, roles, email, id } });  // Lưu dữ liệu vào Redux
        setUser({ username, roles, email, id });  // Lưu thông tin vào state
      } else {
        logout();
      }
    } catch (error) {
      console.error("Error fetching user data:", error);
      logout();
    }
  };

  // Đăng xuất người dùng
  const logout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("cartList");
    console.log("Đã xóa cartList khỏi localStorage"); // Kiểm tra
    dispatch({ type: "REMOVE_USER" });
    dispatch({ type: "CART_COUNT", value: 0 });
    dispatch({ type: "WISHLIST_COUNT", value: 0 });
    setUser(null);
    navigate('/');
  };

  // Xử lý click trên các mục trong Dropdown
  const handleClick = (e) => {
    switch (e.target.id) {
      case "0":
        navigate("/admin");
        break;
      case "1":
        navigate("/my-account");
        window.location.reload(); // reload sau khi navigate
        break;
      case "2":
        navigate("/track-my-order");
        window.location.reload();
        break;
      case "3":
        logout();
        break;
      default:
        break;
    }
  };
  

  // Render giao diện người dùng hoặc form đăng nhập/đăng ký
  if (redirect) {
    return <Navigate to={`/${redirect}`} replace />;
  }

  return user ? (
    <li>
      <Dropdown>
        <Dropdown.Toggle variant="toggle" id="dropdown-basic">
          <i className="fa fa-user-o" style={{ color: "black" }}></i>
          <span style={{ color: "red" }}>
            <strong>{user.username}</strong> {/* Hiển thị tên người dùng */}
          </span>
        </Dropdown.Toggle>

        <Dropdown.Menu onClick={handleClick}>
          {user.roles && Array.isArray(user.roles) && user.roles.includes("ROLE_ADMIN") && (
            <Dropdown.Item id="0">Quản Trị</Dropdown.Item>
          )}
          <Dropdown.Item id="1">Tài Khoản của tôi</Dropdown.Item>
          <Dropdown.Item id="2">Quản lý đơn hàng</Dropdown.Item>
          <Dropdown.Divider />
          <Dropdown.Item id="3">
            <i className="fa fa-sign-out" aria-hidden="true"></i> Đăng Xuất
          </Dropdown.Item>
        </Dropdown.Menu>
      </Dropdown>
    </li>
  ) : (
    <React.Fragment>
      <li>
        <Login />
      </li>
      <li>
        <Register />
      </li>
    </React.Fragment>
  );
};

export default Authentification;
