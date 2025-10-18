import React, { useEffect, useState } from 'react';
import axios from 'axios';
import Swal from 'sweetalert2';
import { useNavigate } from 'react-router-dom';
import { Api } from '../../api/Api';
import { Form, Button } from 'react-bootstrap';

const CreateProduct = () => {
  const navigate = useNavigate();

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
  const [photos, setPhotos] = useState([]); // Giữ file ảnh
  const [errorMessage, setErrorMessage] = useState('');
  const [selectedFile, setSelectedFile] = useState(null);

  const userId = localStorage.getItem("user_id");

  const colorOptions = ['Đỏ', 'Xanh', 'Vàng', 'Đen', 'Trắng'];
  const sizeOptions = ['S', 'M', 'L', 'XL', 'XXL'];

  useEffect(() => {
    axios.get(`${Api}/product/categories`)
      .then((res) => setCategories(res.data))
      .catch((err) => console.error("Lỗi khi tải danh sách loại:", err));
  }, []);

  const handlePhotoChange = (e) => {
    const files = Array.from(e.target.files);
    setPhotos(files); // Lưu file ảnh vào state
  };

  const handleColorChange = (e) => {
    const value = e.target.value;
    setColors(prev =>
      prev.includes(value) ? prev.filter(c => c !== value) : [...prev, value]
    );
  };

  const handleSizeChange = (e) => {
    const value = e.target.value;
    setSizes(prev =>
      prev.includes(value) ? prev.filter(s => s !== value) : [...prev, value]
    );
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    let userId = localStorage.getItem("user_id");
    if (!userId) {
      userId = "3"; // Gán mặc định là 3
      console.log("userId mặc định là 3 vì không có trong localStorage");
    }
    // Kiểm tra các trường bắt buộc
    if (category_id === 0) {
      setErrorMessage("Vui lòng chọn loại sản phẩm.");
      return;
    }
  
    if (photos.length === 0) {
      setErrorMessage("Vui lòng chọn ít nhất một hình ảnh.");
      return;
    }
  
    

  
    // Chuyển đổi price và quantity thành số
    const productPrice = parseFloat(price);
    const productQuantity = parseInt(quantity, 10);
  
    if (isNaN(productPrice) || isNaN(productQuantity)) {
      setErrorMessage("Giá hoặc số lượng không hợp lệ.");
      return;
    }
  
    // Tạo FormData và thêm dữ liệu vào
    const formData = new FormData();
    formData.append('product', JSON.stringify({
      name,
      categoryId: category_id,
      brand,
      price: productPrice,  // Đảm bảo là số
      quantity: productQuantity,  // Đảm bảo là số
      description,
      details,
      color: colors.join(','),
      size: sizes.join(','),
      userId:Number(userId)
    }));
  
    // Thêm ảnh vào FormData
    photos.forEach(photo => {
      formData.append('photos', photo);
    });
  
    // Log FormData
    for (let pair of formData.entries()) {
      console.log(pair[0] + ', ' + pair[1]);
    }
  
    try {
      // Gửi FormData đến API
      await axios.post(`${Api}/products`, formData, {
        headers: {
          'Content-Type': 'multipart/form-data'  // Quan trọng: Đảm bảo Content-Type là multipart/form-data
        }
      });
  
      Swal.fire({
        icon: 'success',
        title: 'Thêm sản phẩm thành công!',
        confirmButtonText: 'OK'
      }).then(() => {
        navigate("/admin/product");
      });
    } catch (err) {
      if (err.response) {
        setErrorMessage(err.response.data.message || "Lỗi không thể thêm sản phẩm");
      } else {
        setErrorMessage("Có lỗi xảy ra, vui lòng thử lại.");
      }
    }
  };
  
  const handleExport = async () => {
    try {
      const response = await axios.get('http://localhost:8080/api/products/export');
      alert(response.data); // hoặc hiển thị thông báo đẹp hơn bằng Toast
    } catch (error) {
      console.error('Lỗi khi export:', error);
      alert('Xuất file thất bại!');
    }
  };


        const handleFileChange = (e) => {
          setSelectedFile(e.target.files[0]);
        };

        const handleUpload = async () => {
          if (!selectedFile) {
            alert('Vui lòng chọn file Excel trước!');
            return;
          }

          const formData = new FormData();
          formData.append('file', selectedFile);

          try {
            const response = await axios.post('http://localhost:8080/api/products/upload', formData, {
              headers: {
                'Content-Type': 'multipart/form-data'
              }
            });
            alert(response.data);
          } catch (error) {
            console.error('Lỗi khi upload:', error);
            alert('Upload thất bại!');
          }
        };
      

  return (
    <div className="container mt-5">
      <h2>Thêm sản phẩm mới</h2>
      {errorMessage && <div className="alert alert-danger">{errorMessage}</div>}
      <Form onSubmit={handleSubmit}>
        <Form.Group className="mb-3">
          <Form.Label>Tên sản phẩm</Form.Label>
          <Form.Control
            type="text"
            value={name}
            onChange={(e) => setName(e.target.value)}
            placeholder="Nhập tên sản phẩm"
            required
          />
        </Form.Group>

        <Form.Group className="mb-3">
          <Form.Label>Loại sản phẩm</Form.Label>
          <Form.Select value={category_id} onChange={(e) => setCategoryId(Number(e.target.value))}>
            <option value={0}>-- Chọn loại --</option>
            {categories.map((cat) => (
              <option key={cat.id} value={cat.id}>{cat.name}</option>
            ))}
          </Form.Select>
        </Form.Group>

        <Form.Group className="mb-3">
          <Form.Label>Thương hiệu</Form.Label>
          <Form.Control
            type="text"
            value={brand}
            onChange={(e) => setBrand(e.target.value)}
            placeholder="Nhập thương hiệu"
          />
        </Form.Group>

        <Form.Group className="mb-3">
          <Form.Label>Giá</Form.Label>
          <Form.Control
            type="number"
            value={price}
            onChange={(e) => setPrice(e.target.value)}
            placeholder="Nhập giá"
            required
          />
        </Form.Group>

        <Form.Group className="mb-3">
          <Form.Label>Số lượng</Form.Label>
          <Form.Control
            type="number"
            value={quantity}
            onChange={(e) => setQuantity(e.target.value)}
            placeholder="Nhập số lượng"
            required
          />
        </Form.Group>

        <Form.Group className="mb-3">
          <Form.Label>Màu sắc</Form.Label>
          <div>
            {colorOptions.map((color) => (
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
            {sizeOptions.map((size) => (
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
          <Form.Control
            as="textarea"
            rows={2}
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            placeholder="Mô tả ngắn"
          />
        </Form.Group>

        <Form.Group className="mb-3">
          <Form.Label>Chi tiết sản phẩm</Form.Label>
          <Form.Control
            as="textarea"
            rows={4}
            value={details}
            onChange={(e) => setDetails(e.target.value)}
            placeholder="Chi tiết sản phẩm"
          />
        </Form.Group>

        <Form.Group className="mb-3">
          <Form.Label>Hình ảnh</Form.Label>
          <Form.Control type="file" multiple onChange={handlePhotoChange} />
          {photos.length > 0 && (
            <div className="mt-2">
              {photos.map((photo, index) => (
                <div key={index}>{photo.name}</div>  // Hiển thị tên file ảnh
              ))}
            </div>
          )}
        </Form.Group>

        <div style={{ display: 'flex', justifyContent: 'center' }}>
          <Button variant="danger" type="submit">
            Thêm sản phẩm
          </Button>
        </div>


      </Form>
              <div style={{ display: 'flex', flexDirection: 'column', gap: '16px', padding: '20px', border: '1px solid #ccc', borderRadius: '8px', backgroundColor: '#f9f9f9', marginTop: '15px', marginBottom: '20px' }}>
          <div style={{ marginBottom: '10px', fontWeight: 'bold', color: '#333' }}>
            Nhập/Xuất Dữ Liệu Excel
          </div>
          <Form.Group className="mb-3">
          <Form.Control type="file" multiple onChange={handleFileChange} />
          <div className="mt-2">
          </div>
          </Form.Group>
          <div style={{ display: 'flex', gap: '10px', justifyContent: 'center' }}>
            <button
              onClick={handleUpload}
              style={{ backgroundColor: '#28a745', color: 'white', padding: '10px 15px', borderRadius: '5px', border: 'none', cursor: 'pointer' }}
            >
              <i className="fas fa-upload" style={{ marginRight: '5px' }}></i> Tải Lên
            </button>
            <button
              onClick={handleExport}
              style={{ backgroundColor: '#17a2b8', color: 'white', padding: '10px 15px', borderRadius: '5px', border: 'none', cursor: 'pointer' }}
            >
              <i className="fas fa-download" style={{ marginRight: '5px' }}></i> Xuất
            </button>
          </div>
        </div>

    </div>
  );
};

export default CreateProduct;
