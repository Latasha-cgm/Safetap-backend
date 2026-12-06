package com.safetap.backend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String phone;
    private double balance;
    private double homeLat;
    private double homeLng;

    /** Bound to the first device the user logs in from. */
    private String trustedDeviceId;

    public User() {
    }

    public User(String name, String phone, double balance, double homeLat, double homeLng) {
        this.name = name;
        this.phone = phone;
        this.balance = balance;
        this.homeLat = homeLat;
        this.homeLng = homeLng;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
    public double getHomeLat() { return homeLat; }
    public void setHomeLat(double homeLat) { this.homeLat = homeLat; }
    public double getHomeLng() { return homeLng; }
    public void setHomeLng(double homeLng) { this.homeLng = homeLng; }
    public String getTrustedDeviceId() { return trustedDeviceId; }
    public void setTrustedDeviceId(String trustedDeviceId) { this.trustedDeviceId = trustedDeviceId; }
}
