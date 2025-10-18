package com.phamdinhthuan.example205.dto;

import java.util.List;
import java.util.Map;

public class AddressDTO {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String address;
    private String city;
    private String country;
    private String zip;
    private String telephone;
    private List<List<Map<String, Object>>> localCartList;

    // Getter
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    public String getCountry() { return country; }
    public String getZip() { return zip; }
    public String getTelephone() { return telephone; }
    public List<List<Map<String, Object>>> getLocalCartList() { return localCartList; }

    // Setter (nếu cần)
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setAddress(String address) { this.address = address; }
    public void setCity(String city) { this.city = city; }
    public void setCountry(String country) { this.country = country; }
    public void setZip(String zip) { this.zip = zip; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public void setLocalCartList(List<List<Map<String, Object>>> localCartList) {
        this.localCartList = localCartList;
    }
}
