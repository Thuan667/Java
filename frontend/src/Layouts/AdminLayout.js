import React from 'react';
import Admin from '../pages/admin/Dashboard';
import ListProduct from '../pages/admin/product/ListProduct';
import { Route, Routes } from 'react-router-dom';
import Header from '../pages/admin/product/Header';
import ListCategory from '../pages/admin/category/ListCategory';
import CreateProduct from '../pages/admin/product/CreateProduct';
import EditProduct from '../pages/admin/product/EditProduct';
import User from '../pages/admin/user/User';
import Abate from '../pages/admin/order/Abate';
import AdminBanner from '../pages/admin/banner/Banner';
import AddBanner from '../pages/admin/banner/AddBanner';
import EditBanner from '../pages/admin/banner/EditBanner';


function AdminLayout() {
    return (
        <div>
            <Header/>
            <Routes>
                <Route index element={<Admin />} />
                <Route path="/product" element={<ListProduct />} />
                <Route path="/category" element={<ListCategory />} />
                <Route path="/order" element={<Abate />} />
                <Route path="/product/create" element={<CreateProduct />} />
                <Route path="/products/edit/:id" element={<EditProduct />} />
                <Route path="/users" element={<User/>}/>
                <Route path="/banner" element={<AdminBanner/>}/>
                <Route path="/banner/create" element={<AddBanner/>}/>
                <Route path="/banner/edit/:position" element={<EditBanner />} />
             </Routes>
        </div>
    );
}

export default AdminLayout;
