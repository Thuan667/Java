import React, { useEffect, useState } from 'react';
import axios from 'axios';
import Swal from 'sweetalert2';
import { useNavigate, useParams } from 'react-router-dom';
import { Api } from '../../api/Api';
import { Form, Button } from 'react-bootstrap';

const EditProduct = () => {
  const navigate = useNavigate();
//   const { productId } = useParams();
  const { id } = useParams();

  const [categories, setCategories] = useState([]);
  const [name, setName] = useState('');
  const [category_id, setCategoryId] = useState(0);
  const [brand, setBrand] = useState('');
  const [price, setPrice] = useState('');
  const [description, setDescription] = useState('');
  const [details, setDetails] = useState('');
  const [quantity, setQuantity] = useState('');
  const [colors, setColors] = useState([]);
  const [sizes, setSizes] = useState([]);
  const [photos, setPhotos] = useState([]);
  const [errorMessage, setErrorMessage] = useState('');

  const userId = localStorage.getItem("user_id") || "3";

  const colorOptions = ['Đỏ', 'Xanh', 'Vàng', 'Đen', 'Trắng'];
  const sizeOptions = ['S', 'M', 'L', 'XL', 'XXL'];

  useEffect(() => {
    // Lấy danh sách danh mục sản phẩm
    axios.get(`${Api}/product/categories`)
      .then(res => setCategories(res.data))
      .catch(err => console.error("Lỗi tải danh sách loại:", err));

    // Lấy thông tin sản phẩm cần chỉnh sửa
    axios.get(`${Api}/products/${id}`)
      .then(res => {
        const product = res.data;
        setName(product.name);
        setCategoryId(product.categoryId);
        setBrand(product.brand);
        setPrice(product.price);
        setDescription(product.description);
        setDetails(product.details || '');
        setQuantity(product.quantity);
        setColors(product.color ? product.color.split(',') : []);
        setSizes(product.size ? product.size.split(',') : []);
      })
      .catch(err => {
        console.error("Lỗi khi tải sản phẩm:", err);
        setErrorMessage("Không thể tải sản phẩm.");
      });
  }, [id]);

  const handlePhotoChange = (e) => {
    const files = Array.from(e.target.files);
    setPhotos(files);
  };

  const handleColorChange = (e) => {
    const value = e.target.value;
    setColors(prev => prev.includes(value) ? prev.filter(c => c !== value) : [...prev, value]);
  };

  const handleSizeChange = (e) => {
    const value = e.target.value;
    setSizes(prev => prev.includes(value) ? prev.filter(s => s !== value) : [...prev, value]);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (category_id === 0) {
      setErrorMessage("Vui lòng chọn loại sản phẩm.");
      return;
    }

    const productPrice = parseFloat(price);
    const productQuantity = parseInt(quantity, 10);

    if (isNaN(productPrice) || isNaN(productQuantity)) {
      setErrorMessage("Giá hoặc số lượng không hợp lệ.");
      return;
    }

    // Tạo FormData và thêm thông tin sản phẩm
    const formData = new FormData();
    formData.append('product', JSON.stringify({
      name,
      categoryId: category_id,
      brand,
      price: productPrice,
      quantity: productQuantity,
      description,
      details,
      color: colors.join(','),
      size: sizes.join(','),
      userId: Number(userId)
    }));

    // Thêm ảnh vào FormData
    photos.forEach(photo => {
      formData.append('photos', photo);
    });

    try {
      // Gửi PUT request đến API để cập nhật sản phẩm
      await axios.put(`${Api}/products/${id}`, formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      });

      Swal.fire({
        icon: 'success',
        title: 'Cập nhật sản phẩm thành công!',
        confirmButtonText: 'OK'
      }).then(() => {
        navigate("/admin/product"); // Điều hướng về trang sản phẩm sau khi cập nhật
      });

    } catch (err) {
      console.error("Lỗi khi cập nhật sản phẩm:", err);
      if (err.response) {
        setErrorMessage(err.response.data.message || "Lỗi không thể cập nhật sản phẩm");
      } else {
        setErrorMessage("Có lỗi xảy ra, vui lòng thử lại.");
      }
    }
  };

  return (
    <div className="container mt-5">
      <h2>Chỉnh sửa sản phẩm</h2>
      {errorMessage && <div className="alert alert-danger">{errorMessage}</div>}
      <Form onSubmit={handleSubmit}>
        <Form.Group className="mb-3">
          <Form.Label>Tên sản phẩm</Form.Label>
          <Form.Control type="text" value={name} onChange={(e) => setName(e.target.value)} required />
        </Form.Group>

        <Form.Group className="mb-3">
          <Form.Label>Loại sản phẩm</Form.Label>
          <Form.Select value={category_id} onChange={(e) => setCategoryId(Number(e.target.value))}>
            <option value={0}>-- Chọn loại --</option>
            {categories.map(cat => (
              <option key={cat.id} value={cat.id}>{cat.name}</option>
            ))}
          </Form.Select>
        </Form.Group>

        <Form.Group className="mb-3">
          <Form.Label>Thương hiệu</Form.Label>
          <Form.Control type="text" value={brand} onChange={(e) => setBrand(e.target.value)} />
        </Form.Group>

        <Form.Group className="mb-3">
          <Form.Label>Giá</Form.Label>
          <Form.Control type="number" value={price} onChange={(e) => setPrice(e.target.value)} required />
        </Form.Group>

        <Form.Group className="mb-3">
          <Form.Label>Số lượng</Form.Label>
          <Form.Control type="number" value={quantity} onChange={(e) => setQuantity(e.target.value)} required />
        </Form.Group>

        <Form.Group className="mb-3">
          <Form.Label>Màu sắc</Form.Label>
          <div>
            {colorOptions.map(color => (
              <Form.Check
                key={color}
                inline
                type="checkbox"
                label={color}
                value={color}
                checked={colors.includes(color)}
                onChange={handleColorChange}
              />
            ))}
          </div>
        </Form.Group>

        <Form.Group className="mb-3">
          <Form.Label>Kích thước</Form.Label>
          <div>
            {sizeOptions.map(size => (
              <Form.Check
                key={size}
                inline
                type="checkbox"
                label={size}
                value={size}
                checked={sizes.includes(size)}
                onChange={handleSizeChange}
              />
            ))}
          </div>
        </Form.Group>

        <Form.Group className="mb-3">
          <Form.Label>Mô tả ngắn</Form.Label>
          <Form.Control as="textarea" rows={2} value={description} onChange={(e) => setDescription(e.target.value)} />
        </Form.Group>

        <Form.Group className="mb-3">
          <Form.Label>Chi tiết</Form.Label>
          <Form.Control as="textarea" rows={3} value={details} onChange={(e) => setDetails(e.target.value)} />
        </Form.Group>

        <Form.Group className="mb-3">
          <Form.Label>Ảnh (nếu muốn cập nhật)</Form.Label>
          <Form.Control type="file" multiple onChange={handlePhotoChange} />
        </Form.Group>

        <Button variant="primary" type="submit">Cập nhật sản phẩm</Button>
      </Form>
    </div>
  );
};

export default EditProduct;
