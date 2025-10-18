import React, { useState } from 'react';
import axios from 'axios';
import { Api } from '../api/Api';
import { useSearchParams, useNavigate } from 'react-router-dom';  // Thêm useNavigate
import { Alert, Form, Button } from 'react-bootstrap';

function ResetPassword() {
  const [searchParams] = useSearchParams();
  const token = searchParams.get('token');  // Lấy token từ URL (ví dụ: token=a9721a3f-717d-4a7c-ac8d-85b435abc8d8)

  const [newPassword, setNewPassword] = useState('');
  const [success, setSuccess] = useState(null);  // true | false
  const [error, setError] = useState('');
  const navigate = useNavigate();  // Thêm useNavigate để điều hướng

  // Hàm gửi yêu cầu đặt lại mật khẩu
  const handleReset = async e => {
    e.preventDefault();
    try {
      // Gửi yêu cầu đặt lại mật khẩu với token và mật khẩu mới
      const res = await axios.post(`${Api}/users/reset-password`, 
        new URLSearchParams({
          token, 
          newPassword
        }), 
        {
          headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
          }
        }
      );

      if (res.data.message) {
        setSuccess(true);
        setTimeout(() => {
          navigate('/');  // Điều hướng đến trang đăng nhập sau khi đặt lại mật khẩu thành công
        }, 2000);
      } else {
        setSuccess(false);
      }
    } catch (err) {
      console.error(err);
      setSuccess(false);
      setError('Token không hợp lệ hoặc đã hết hạn.');
    }
  };

  return (
    <div className="container mt-5">
      <h3>Đặt lại mật khẩu</h3>
      
      {/* Hiển thị thông báo thành công hoặc thất bại */}
      {success === true && (
        <Alert variant="success">Mật khẩu đã được đặt lại thành công! Bạn sẽ được chuyển hướng đến trang đăng nhập.</Alert>
      )}
      {success === false && (
        <Alert variant="danger">{error}</Alert>
      )}
      
      {/* Form nhập mật khẩu mới */}
      {success === null && (
        <Form onSubmit={handleReset}>
          <Form.Group>
            <Form.Label>Mật khẩu mới:</Form.Label>
            <Form.Control
              type="password"
              value={newPassword}
              onChange={e => setNewPassword(e.target.value)}
              required
            />
          </Form.Group>
          <Button className="mt-3" type="submit">
            Đổi mật khẩu
          </Button>
        </Form>
      )}
    </div>
  );
}

export default ResetPassword;
