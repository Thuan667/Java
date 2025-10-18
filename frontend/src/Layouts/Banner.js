import React, { useEffect, useState } from 'react';
import { Carousel } from 'react-bootstrap';
import axios from 'axios';
import '../Layouts/css/Banner.css';

const Banner = () => {
  const [banners, setBanners] = useState([]);

  useEffect(() => {
    axios.get('http://localhost:8080/api/banners')
      .then(response => {
        // Sắp xếp theo position trước khi hiển thị
        const sorted = response.data.sort((a, b) => a.position - b.position);
        setBanners(sorted);
      })
      .catch(error => {
        console.error('Lỗi khi tải banner:', error);
      });
  }, []);

  return (
    <Carousel>
      {banners.map((banner, index) => (
        <Carousel.Item key={banner.id} interval={2000}>
          <img
            className="d-block w-100"
            src={`/img/${banner.image}`}
            alt={`Slide ${index + 1}`}
          />
        </Carousel.Item>
      ))}
    </Carousel>
  );
};

export default Banner;
