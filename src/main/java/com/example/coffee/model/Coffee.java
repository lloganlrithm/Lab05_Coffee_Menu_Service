package com.example.coffee.model;

/**
 * Model layer.
 * เก็บโครงสร้างข้อมูลของเมนูกาแฟ 1 รายการ (id, name, price)
 * ไม่มี logic ทางธุรกิจอยู่ในคลาสนี้ — หน้าที่ของ Model คือเก็บข้อมูลเท่านั้น
 */
public class Coffee {

    private Long id;
    private String name;
    private double price;

    public Coffee() {
    }

    public Coffee(Long id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
