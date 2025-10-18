package com.phamdinhthuan.example205.service.impl;

import com.phamdinhthuan.example205.Entity.Address;
import com.phamdinhthuan.example205.dto.AddressDTO;
import com.phamdinhthuan.example205.model.User;
import com.phamdinhthuan.example205.repository.AddressRepository;
import com.phamdinhthuan.example205.repository.UserRepository;
import com.phamdinhthuan.example205.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddressServiceImpl implements AddressService {

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public Address createAddress(AddressDTO addressDTO, Integer userId) {
        // Tìm người dùng theo userId
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
    
        // Tạo đối tượng Address mới
        Address address = new Address();
        address.setFirstname(addressDTO.getFirstName());
        address.setLastname(addressDTO.getLastName());
        address.setAddress(addressDTO.getAddress());
        address.setCity(addressDTO.getCity());
        address.setCountry(addressDTO.getCountry());
        address.setZip(addressDTO.getZip());
        address.setTelephone(addressDTO.getTelephone());
    
        // Gắn người dùng vào địa chỉ (quan hệ ManyToOne)
        address.setUser(user);
    
        // Lưu địa chỉ vào cơ sở dữ liệu
        address = addressRepository.save(address);
    
        // Cập nhật địa chỉ của người dùng (không cần thiết phải cập nhật addressId thủ công)
    
        // Lưu người dùng sau khi cập nhật địa chỉ
        userRepository.save(user);
    
        return address; // Trả về địa chỉ đã lưu
    }
    
    @Override
    public List<Address> getUserAddresses(Integer userId) {
        return addressRepository.findByUserId(userId);
    }
    
    @Override
    public Address getDefaultAddress(Integer userId) {
        // Nếu có cột isDefault, dùng hàm findByUserIdAndIsDefaultTrue
        return addressRepository.findByUserId(userId).stream().findFirst().orElse(null);
    }
    
    
    
    @Override
    public Address updateAddress(Integer addressId, AddressDTO addressDTO) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Address not found"));

        address.setFirstname(addressDTO.getFirstName());
        address.setLastname(addressDTO.getLastName());
        address.setAddress(addressDTO.getAddress());
        address.setCity(addressDTO.getCity());
        address.setCountry(addressDTO.getCountry());
        address.setZip(addressDTO.getZip());
        address.setTelephone(addressDTO.getTelephone());

        return addressRepository.save(address);
    }

    @Override
    public void deleteAddress(Integer addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Address not found"));
        addressRepository.delete(address);
    }
}
