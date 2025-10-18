import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { useParams, useNavigate } from 'react-router-dom';

const styles = {
  container: {
    maxWidth: '500px',
    margin: '30px auto',
    padding: '20px',
    backgroundColor: '#fff',
    borderRadius: '10px',
    boxShadow: '0 0 10px rgba(0,0,0,0.1)',
    fontFamily: 'Arial, sans-serif',
  },
  heading: {
    textAlign: 'center',
    marginBottom: '20px',
    color: '#333',
  },
  label: {
    display: 'block',
    marginBottom: '6px',
    color: '#333',
    fontWeight: 'bold',
  },
  input: {
    width: '100%',
    padding: '10px',
    marginBottom: '15px',
    border: '1px solid #ccc',
    borderRadius: '5px',
    fontSize: '14px',
  },
  checkboxWrapper: {
    marginBottom: '15px',
    display: 'flex',
    alignItems: 'center',
  },
  checkbox: {
    transform: 'scale(1.2)',
    marginRight: '10px',
  },
  fileInput: {
    marginBottom: '20px',
  },
  button: {
    width: '100%',
    padding: '12px',
    backgroundColor: '#007bff',
    color: 'white',
    border: 'none',
    borderRadius: '5px',
    fontSize: '16px',
    cursor: 'pointer',
    transition: 'background-color 0.3s ease',
  },
};

const EditBanner = () => {
  const { position } = useParams();
  const navigate = useNavigate();

  const [title, setTitle] = useState('');
  const [status, setStatus] = useState(false);
  const [file, setFile] = useState(null);
  const [newPosition, setNewPosition] = useState('');

  useEffect(() => {
    if (!position) return;

    axios.get(`http://localhost:8080/api/banners/${position}`)
      .then(res => {
        const banner = res.data;
        setTitle(banner.title);
        setStatus(banner.status);
        setNewPosition(banner.position);
      })
      .catch(err => {
        console.error('Lỗi khi load banner:', err);
      });
  }, [position]);

  const handleSave = async () => {
    if (!position) {
      alert('Không tìm thấy position');
      return;
    }

    const formData = new FormData();
    formData.append('title', title);
    formData.append('status', status);
    formData.append('newPosition', newPosition);

    if (file) {
      formData.append('file', file);
    }

    try {
      await axios.put(`http://localhost:8080/api/banners/${position}`, formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      });

      alert('Cập nhật banner thành công');
      navigate('/admin/banner');
    } catch (err) {
      console.error('Lỗi khi cập nhật banner:', err);
      alert('Cập nhật banner thất bại');
    }
  };

  return (
    <div style={styles.container}>
      <h2 style={styles.heading}>Chỉnh sửa Banner</h2>

      <label style={styles.label}>Tiêu đề:</label>
      <input
        type="text"
        value={title}
        onChange={e => setTitle(e.target.value)}
        style={styles.input}
      />

      {/* <div style={styles.checkboxWrapper}>
        <input
          type="checkbox"
          checked={status}
          onChange={e => setStatus(e.target.checked)}
          style={styles.checkbox}
        />
        <span>{status ? 'Hiển thị' : 'Ẩn'}</span>
      </div> */}

      <label style={styles.label}>Vị trí mới:</label>
      <input
        type="number"
        value={newPosition}
        onChange={e => setNewPosition(e.target.value)}
        style={styles.input}
      />

      <label style={styles.label}>Ảnh mới:</label>
      <input
        type="file"
        onChange={e => setFile(e.target.files[0])}
        style={styles.fileInput}
      />

      <button onClick={handleSave} style={styles.button}>
        Lưu
      </button>
    </div>
  );
};

export default EditBanner;
