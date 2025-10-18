package com.phamdinhthuan.example205.service;

import com.phamdinhthuan.example205.Entity.Address;
import com.phamdinhthuan.example205.dto.AddressDTO;

import java.util.List;

public interface AddressService {
    Address createAddress(AddressDTO addressDTO, Integer userId);
    List<Address> getUserAddresses(Integer userId);
    Address getDefaultAddress(Integer userId);
    Address updateAddress(Integer addressId, AddressDTO addressDTO);
    void deleteAddress(Integer addressId);
}
