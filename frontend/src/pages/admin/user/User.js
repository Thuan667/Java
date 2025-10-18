import React, { useEffect, useState } from "react";
import { Button, Modal, Form } from "react-bootstrap";
import axios from "axios";
import { Api } from "../../api/Api";
import Swal from "sweetalert2";

const User = () => {
    const [users, setUsers] = useState([]);
    const [showModal, setShowModal] = useState(false);
    const [showAddModal, setShowAddModal] = useState(false);
    const [selectedUser, setSelectedUser] = useState(null);
    const [newPassword, setNewPassword] = useState("");
    const [roles, setRoles] = useState([]);
    const [newUser, setNewUser] = useState({
        username: "",
        email: "",
        password: "",
        role: "ROLE_USER",
    });

    const getUsers = async () => {
        try {
            const response = await axios.get(`${Api}/users/`);
            setUsers(response.data);
        } catch (error) {
            console.error("Lỗi khi lấy danh sách người dùng: ", error);
        }
    };

    const getRoles = async () => {
        try {
            const response = await axios.get(`${Api}/roles`);
            setRoles(response.data);
        } catch (error) {
            console.error("Lỗi khi lấy danh sách vai trò: ", error);
        }
    };

    useEffect(() => {
        getUsers();
        getRoles();
    }, []);

    const deleteUser = async (id) => {
        const isConfirm = await Swal.fire({
            title: "Bạn có chắc không?",
            text: "Bạn sẽ không thể hoàn nguyên điều này!",
            icon: "warning",
            showCancelButton: true,
            confirmButtonColor: "#3085d6",
            cancelButtonColor: "#d33",
            confirmButtonText: "Có, xóa nó!",
        });

        if (!isConfirm.isConfirmed) return;

        try {
            await axios.delete(`${Api}/users/${id}`);
            Swal.fire("Đã xóa!", "Người dùng đã bị xóa.", "success").then(() => {
                getUsers();
            });
        } catch (error) {
            console.error("Lỗi khi xóa người dùng: ", error);
            Swal.fire("Lỗi!", "Không thể xóa người dùng.", "error");
        }
    };

    const editUser = (user) => {
        setSelectedUser(user);
        setShowModal(true);
    };

    const updateUser = async (e) => {
        e.preventDefault();
        if (!newPassword) {
            Swal.fire("Lỗi!", "Vui lòng nhập mật khẩu mới.", "error");
            return;
        }

        try {
            await axios.put(`${Api}/users/${selectedUser.id}`, {
                ...selectedUser,
                password: newPassword,
            });
            Swal.fire("Thành công!", "Thông tin người dùng đã được cập nhật.", "success").then(() => {
                setShowModal(false);
                getUsers();
            });
        } catch (error) {
            console.error("Lỗi cập nhật: ", error);
            Swal.fire("Lỗi!", "Không thể cập nhật người dùng.", "error");
        }
    };

    const addUser = async (e) => {
        e.preventDefault();

        if (!newUser.username || !newUser.email || !newUser.password) {
            Swal.fire("Lỗi!", "Vui lòng điền đầy đủ thông tin!", "error");
            return;
        }

        const userWithRole = {
            username: newUser.username,
            email: newUser.email,
            password: newUser.password,
            roles: [newUser.role],
        };

        try {
            await axios.post(`${Api}/users/signup`, userWithRole, {
                headers: { "Content-Type": "application/json" },
            });
            Swal.fire("Thành công!", "Người dùng đã được thêm.", "success").then(() => {
                setShowAddModal(false);
                setNewUser({ email: "", username: "", password: "", role: "ROLE_USER" });
                getUsers();
            });
        } catch (error) {
            console.error("Lỗi thêm người dùng: ", error);
            Swal.fire("Lỗi!", "Không thể thêm người dùng.", "error");
        }
    };

    const getRoleDisplayName = (roleId) => {
        const role = roles.find(r => r.id === roleId);
        return role ? role.name : roleId;
    };

    return (
        <div className="container-fluid">
            <div className="card shadow mb-4">
                <div className="card-header d-flex justify-content-between align-items-center">
                    <h6 className="m-0 font-weight-bold text-danger">Tất cả người dùng</h6>
                    <Button variant="danger" onClick={() => setShowAddModal(true)}>Thêm người dùng mới</Button>
                </div>
                <div className="card-body">
                    <div className="table-responsive">
                        <table className="table table-bordered" cellSpacing="0" width="100%">
                            <thead>
                                <tr>
                                    <th className="text-danger">ID</th>
                                    <th className="text-danger">Tên</th>
                                    <th className="text-danger">Email</th>
                                    <th className="text-danger">Password</th>
                                    <th className="text-danger">Vai trò</th>
                                    <th className="text-danger">Hành động</th>
                                </tr>
                            </thead>
                            <tbody style={{ textAlign: "center" }}>
                                {users.length > 0 ? users.map((user) => (
                                    <tr key={user.id}>
                                        <td>{user.id}</td>
                                        <td>{user.username}</td>
                                        <td>{user.email}</td>
                                        <td>******</td>
                                        <td>{getRoleDisplayName(user.role)}</td>
                                        <td>
                                            <Button variant="info" onClick={() => editUser(user)}>Sửa</Button>{' '}
                                            <Button variant="danger" onClick={() => deleteUser(user.id)}>Xóa</Button>
                                        </td>
                                    </tr>
                                )) : (
                                    <tr><td colSpan="6">Không có người dùng nào.</td></tr>
                                )}
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

            {/* Modal sửa người dùng */}
            <Modal show={showModal} onHide={() => setShowModal(false)}>
                <Modal.Header closeButton>
                    <Modal.Title>Sửa thông tin người dùng</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <Form onSubmit={updateUser}>
                        <Form.Group className="mb-3">
                            <Form.Label>Tên người dùng</Form.Label>
                            <Form.Control type="text" value={selectedUser?.username || ''} disabled />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>Email</Form.Label>
                            <Form.Control type="email" value={selectedUser?.email || ''} disabled />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>Mật khẩu mới</Form.Label>
                            <Form.Control type="password" value={newPassword} onChange={(e) => setNewPassword(e.target.value)} />
                        </Form.Group>
                        <Button variant="primary" type="submit">Cập nhật</Button>
                    </Form>
                </Modal.Body>
            </Modal>

            {/* Modal thêm người dùng */}
            <Modal show={showAddModal} onHide={() => setShowAddModal(false)}>
                <Modal.Header closeButton>
                    <Modal.Title>Thêm người dùng mới</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <Form onSubmit={addUser}>
                        <Form.Group className="mb-3">
                            <Form.Label>Tên người dùng</Form.Label>
                            <Form.Control type="text" value={newUser.username} onChange={(e) => setNewUser({ ...newUser, username: e.target.value })} />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>Email</Form.Label>
                            <Form.Control type="email" value={newUser.email} onChange={(e) => setNewUser({ ...newUser, email: e.target.value })} />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>Mật khẩu</Form.Label>
                            <Form.Control type="password" value={newUser.password} onChange={(e) => setNewUser({ ...newUser, password: e.target.value })} />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>Vai trò</Form.Label>
                            <Form.Select value={newUser.role} onChange={(e) => setNewUser({ ...newUser, role: e.target.value })}>
                                {roles.map((role) => (
                                    <option key={role.id} value={role.name}>{role.name}</option>
                                ))}
                            </Form.Select>
                        </Form.Group>
                        <Button variant="primary" type="submit">Thêm người dùng</Button>
                    </Form>
                </Modal.Body>
            </Modal>
        </div>
    );
};

export default User;
