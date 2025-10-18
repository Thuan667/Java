import React from 'react';
import Button from 'react-bootstrap/Button';

const ProductItem = ({ product, onWishlist, onQuickView }) => {
	const isSale = product.sale && new Date(product.sale_expires).getTime() > Date.now();
	const isNew = new Date(product.created_at).toDateString() === new Date().toDateString();


	

	return (
		<div className="col-md-3 col-sm-6 col-xs-6 mb-4">
			<div className="product">
				<div className="product-img">
					<img
						src={`/img/${product.photo}`}
						alt={product.name}
						style={{ height: 300, objectFit: 'cover', width: '100%' }}
					/>
					<div className="product-label">
						{isSale && <span className="sale">-{product.sale * 100}%</span>}
						{isNew && <span className="new">NEW</span>}
					</div>
				</div>
				<div className="product-body">
					<h3 className="product-name">
						<a href="#">{product.name}</a>
					</h3>
					<h4 className="product-price">
						{isSale ? (
							<>
								{(product.price - product.price * product.sale).toFixed(3)} VND
								<del className="product-old-price">{product.price.toFixed(3)} VND</del>
							</>
						) : (
							`${product.price.toFixed(3)} VND`
						)}
					</h4>
					<div className="product-rating">
						{[...Array(5)].map((_, i) => (
							<i
								key={i}
								className={
									product.review >= i + 1
										? 'fa fa-star'
										: product.review > i
										? 'fa fa-star-half-o'
										: 'fa fa-star-o'
								}
							></i>
						))}
					</div>
					<div className="product-btns">
						<Button bsPrefix="q" className="add-to-wishlist" onClick={() => onWishlist(product.id)}>
							<i className="fa fa-heart-o"></i>
							<span className="tooltipp">Thêm vào yêu thích</span>
						</Button>
						<Button bsPrefix="q" className="quick-view" onClick={() => onQuickView(product.id)}>
							<i className="fa fa-eye"></i>
							<span className="tooltipp">Xem nhanh</span>
						</Button>
					</div>
				</div>
				{/* <div className="add-to-cart">
					<button className="add-to-cart-btn" onClick={handleAddToCart}>
						<i className="fa fa-shopping-cart"></i> Thêm vào giỏ hàng
					</button>
				</div> */}
			</div>
		</div>
	);
};

export default ProductItem;
