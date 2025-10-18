import React, { useState } from 'react';
import axios from 'axios';

const AddBanner = () => {
  const [newBanner, setNewBanner] = useState({
    title: '',
    position: '',
    file: null,
    status: true,
  });

  const [error, setError] = useState('');

  // Xử lý thay đổi thông tin banner
  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setNewBanner((prev) => ({
      ...prev,
      [name]: value,
    }));
  };

  // Xử lý thay đổi file ảnh
  const handleFileChange = (e) => {
    const file = e.target.files[0];
    setNewBanner((prev) => ({
      ...prev,
      file,
    }));
  };

  // Gửi yêu cầu tạo banner mới
const handleSubmit = async (e) => {
  e.preventDefault();

  if (!newBanner.title || !newBanner.position || !newBanner.file) {
    setError('Vui lòng điền đầy đủ thông tin');
    return;
  }

  const formData = new FormData();
  formData.append('title', newBanner.title);
  formData.append('position', newBanner.position);
  formData.append('file', newBanner.file);
  formData.append('status', newBanner.status);
  try {
    const response = await axios.post('http://localhost:8080/api/banners', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    alert('Tạo banner mới thành công!');
    setNewBanner({ title: '', position: '', file: null });
    setError('');
  } catch (err) {
    console.error('Lỗi khi tạo banner:', err);
    if (err.response) {
      console.error('Chi tiết lỗi từ backend:', err.response.data);
      setError(`Lỗi: ${err.response.data.message || err.response.data}`);
    } else {
      setError('Lỗi không xác định');
    }
  }
};


  return (
    <div style={styles.container}>
      <h2 style={styles.heading}>Thêm Banner Mới</h2>

      {error && <div style={styles.error}>{error}</div>}

      <form onSubmit={handleSubmit} style={styles.formContainer}>
        <div style={styles.formGroup}>
          <label htmlFor="title" style={styles.label}>
            Tiêu đề
          </label>
          <input
            type="text"
            id="title"
            name="title"
            value={newBanner.title}
            onChange={handleInputChange}
            style={styles.input}
          />
        </div>

        <div style={styles.formGroup}>
          <label htmlFor="position" style={styles.label}>
            Vị trí
          </label>
          <input
            type="number"
            id="position"
            name="position"
            value={newBanner.position}
            onChange={handleInputChange}
            style={styles.input}
          />
        </div>

        <div style={styles.formGroup}>
          <label htmlFor="file" style={styles.label}>
            Chọn ảnh
          </label>
          <input
            type="file"
            accept="image/*"
            id="file"
            onChange={handleFileChange}
            style={styles.fileInput}
          />
        </div>

        <button type="submit" style={styles.submitButton}>
          Tạo Banner
        </button>
      </form>
    </div>
  );
};

const styles = {
  container: {
    padding: '20px',
    fontFamily: 'Arial, sans-serif',
    backgroundColor: '#f4f4f4',
  },
  heading: {
    color: '#333',
    marginBottom: '20px',
    textAlign: 'center',
  },
  formContainer: {
    marginTop: '20px',
    padding: '20px',
    backgroundColor: '#ffffff',
    boxShadow: '0 2px 5px rgba(0, 0, 0, 0.1)',
    borderRadius: '8px',
  },
  formGroup: {
    marginBottom: '15px',
  },
  label: {
    display: 'block',
    marginBottom: '5px',
    color: '#555',
  },
  input: {
    width: '100%',
    padding: '10px',
    border: '1px solid #ccc',
    borderRadius: '4px',
    boxSizing: 'border-box',
  },
  fileInput: {
    padding: '8px 0',
    border: '1px solid #ccc',
    borderRadius: '4px',
    boxSizing: 'border-box',
    width: '100%',
  },
  submitButton: {
    backgroundColor: '#007bff',
    color: 'white',
    border: 'none',
    padding: '10px 20px',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'background-color 0.3s ease',
  },
  error: {
    color: 'red',
    marginBottom: '10px',
    textAlign: 'center',
  },
};

export default AddBanner;
