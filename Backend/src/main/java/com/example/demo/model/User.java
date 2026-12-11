package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;
    private String dob;
    private String email;
    private String city;
    private String state;
    private String country;
    private String pincode;
    private String bloodGroup;
    private String language;
    private String password;

    public User() {}

    // GETTERS
    public Long getId() { return id; }

    public String getFullName() { return fullName; }

    public String getDob() { return dob; }

    public String getEmail() { return email; }

    public String getCity() { return city; }

    public String getState() { return state; }

    public String getCountry() { return country; }

    public String getPincode() { return pincode; }

    public String getBloodGroup() { return bloodGroup; }

    public String getLanguage() { return language; }

    public String getPassword() { return password; }


    // SETTERS
    public void setId(Long id) { this.id = id; }

    public void setFullName(String fullName) { this.fullName = fullName; }

    public void setDob(String dob) { this.dob = dob; }

    public void setEmail(String email) { this.email = email; }

    public void setCity(String city) { this.city = city; }

    public void setState(String state) { this.state = state; }

    public void setCountry(String country) { this.country = country; }

    public void setPincode(String pincode) { this.pincode = pincode; }

    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }

    public void setLanguage(String language) { this.language = language; }

    public void setPassword(String password) { this.password = password; }
}
