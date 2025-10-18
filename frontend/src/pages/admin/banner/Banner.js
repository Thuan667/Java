import React, { useEffect, useState } from 'react';
import axios from 'axios';
import { Link } from 'react-router-dom';
import { Button } from 'react-bootstrap';

const AdminBanner = () => {
  const [banners, setBanners] = useState([]);

  const fetchBanners = async () => {
    try {
      const res = await axios.get('http://localhost:8080/api/banners');
      setBanners(res.data);
    } catch (err) {
      console.error('Lỗi khi load banner:', err);
    }
  };

  const handleDelete = async (position) => {
    if (window.confirm("Bạn có chắc chắn muốn xóa banner này?")) {
      try {
        await axios.delete(`http://localhost:8080/api/banners/${position}`);
        alert('Xóa banner thành công!');
        fetchBanners(); // Load lại danh sách banners
      } catch (err) {
        console.error('Lỗi khi xóa banner:', err);
        alert('Lỗi khi xóa banner');
      }
    }
  };

  useEffect(() => {
    fetchBanners();
  }, []);

  return (
    <div style={styles.container}>
      <h2 style={styles.heading}>Quản lý Banner</h2>
      <table style={styles.table}>
        <thead style={styles.thead}>
          <tr>
            <th style={styles.th}>Vị trí</th>
            <th style={styles.th}>Tiêu đề</th>
            <th style={styles.th}>Ảnh hiện tại</th>
            <th style={styles.th}>Thao tác</th>
          </tr>
        </thead>
        <tbody>
          {banners.map((banner) => (
            <tr key={banner.id} style={styles.tr}>
              <td style={styles.td}>{banner.position}</td>
              <td style={styles.td}>{banner.title}</td>
              <td style={styles.td}>
                <img
                  src={`/img/${banner.image}`}
                  alt={`Banner ${banner.position}`}
                  style={styles.image}
                />
              </td>
              <td style={styles.td}>
                <div style={styles.buttonContainer}>
                  <button
                    onClick={() => handleDelete(banner.position)}
                    style={styles.deleteButton}
                    className="me-2" // Added margin for spacing
                  >
                    Xóa
                  </button>
                  <Link to={`/admin/banner/edit/${banner.position}`} style={styles.editButton}>
                    Sửa
                  </Link>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      <Link to={`/admin/banner/create`}>
        <Button variant="primary" size="sm" className="mt-4">
          Thêm Banner
        </Button>
      </Link>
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
  table: {
    width: '100%',
    borderCollapse: 'collapse',
    boxShadow: '0 2px 5px rgba(0, 0, 0, 0.1)',
    backgroundColor: 'white',
    borderRadius: '8px', // Added border radius for the table
    overflow: 'hidden',    // Hides the overflowed border of thead and tbody
  },
  thead: {
    backgroundColor: '#007bff',
    color: 'white',
  },
  th: {
    padding: '12px',
    textAlign: 'left',
    borderBottom: '2px solid #ddd',
  },
  tr: {
    '&:nth-child(even)': {
      backgroundColor: '#f9f9f9',
    },
  },
  td: {
    padding: '10px',
    borderBottom: '1px solid #eee',
  },
  image: {
    width: '100px',
    height: 'auto',
    display: 'block',
    margin: '0 auto',
    borderRadius: '8px', // Added border radius for images
    boxShadow: '0 1px 3px rgba(0, 0, 0, 0.05)',
  },
  deleteButton: {
    backgroundColor: '#dc3545',
    color: 'white',
    border: 'none',
    padding: '8px 15px', // Adjusted padding
    borderRadius: '8px', // Added border radius for buttons
    cursor: 'pointer',
    transition: 'background-color 0.3s ease',
  },
  editButton: {
    backgroundColor: '#28a745',
    color: 'white',
    border: 'none',
    padding: '8px 15px', // Adjusted padding
    borderRadius: '8px', // Added border radius for buttons
    cursor: 'pointer',
    transition: 'background-color 0.3s ease',
  },
  buttonContainer: {
    display: 'flex', // Use flexbox to arrange buttons horizontally
    alignItems: 'center', // Vertically center the buttons
    justifyContent: 'center', // Space them evenly
  },
};

export default AdminBanner;
