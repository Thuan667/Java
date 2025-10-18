import React, { useState } from 'react';
import axios from 'axios';
import { Api } from '../api/Api';
import { Alert, Form, Button, Spinner } from 'react-bootstrap';
import { useNavigate } from 'react-router-dom'; // Thêm import useNavigate

function ForgotPassword() {
  const [email, setEmail] = useState('');
  const [status, setStatus] = useState(null); // null, 'success', 'error'
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate(); // Khởi tạo navigate để điều hướng

  const handleSubmit = async e => {
    e.preventDefault();
    setLoading(true);

    try {
      // Sử dụng URLSearchParams để gửi dữ liệu theo kiểu x-www-form-urlencoded
      const params = new URLSearchParams();
      params.append('email', email);

      // Gửi request với kiểu x-www-form-urlencoded
      const res = await axios.post(`${Api}/users/forgot-password`, params, {
        headers: {
          'Content-Type': 'application/x-www-form-urlencoded',
        }
      });

      // Nếu thành công, chuyển hướng đến trang reset-password và gửi token qua query string
      setStatus('success');
    } catch (error) {
      console.error(error);
      setStatus('error');
    }

    setLoading(false);
  };

  return (
    <div className="container mt-5">
      <h3>Quên mật khẩu</h3>
      <Form onSubmit={handleSubmit}>
        <Form.Group>
          <Form.Label>Nhập email của bạn:</Form.Label>
          <Form.Control
            type="email"
            placeholder="Email..."
            value={email}
            onChange={e => setEmail(e.target.value)}
            required
          />
        </Form.Group>
        <Button type="submit" className="mt-3" disabled={loading}>
          {loading ? <Spinner size="sm" animation="border" /> : 'Gửi liên kết khôi phục'}
        </Button>
      </Form>

      {status === 'success' && (
        <Alert variant="success" className="mt-3">
          Link khôi phục mật khẩu đã được gửi về email của bạn !.
        </Alert>
      )}
      {status === 'error' && (
        <Alert variant="danger" className="mt-3">
          Có lỗi xảy ra, vui lòng kiểm tra lại email.
        </Alert>
      )}
    </div>
  );
}

export default ForgotPassword;
