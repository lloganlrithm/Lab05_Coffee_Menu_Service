package com.example.coffee.service;

import com.example.coffee.model.Coffee;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Service layer.
 * เก็บ logic ทั้งหมดของแอป + List<Coffee> ใน memory
 * Controller ห้ามเก็บข้อมูลเอง ต้องเรียกผ่านคลาสนี้เท่านั้น
 */
@Service
public class CoffeeService {

    private final List<Coffee> coffees = new ArrayList<>();
    private final AtomicLong idCounter = new AtomicLong(0);

    /**
     * ใส่ข้อมูลตัวอย่างไว้ล่วงหน้า เพื่อให้ทดสอบ GET ได้ทันทีตอนแอปเริ่มรัน
     */
    @PostConstruct
    public void seedData() {
        add(new Coffee(null, "Espresso", 45.0));
        add(new Coffee(null, "Latte", 55.0));
    }

    /** ดูเมนูทั้งหมด */
    public List<Coffee> findAll() {
        return coffees;
    }

    /** ดูเมนู 1 รายการตาม id (ไม่เจอ -> Optional ว่าง) */
    public Optional<Coffee> findById(Long id) {
        return coffees.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst();
    }

    /** ค้นหาเมนูตามชื่อ (บางส่วนของชื่อ, ไม่สนตัวพิมพ์เล็ก/ใหญ่) — endpoint โบนัส */
    public List<Coffee> findByName(String name) {
        String keyword = name.toLowerCase();
        return coffees.stream()
                .filter(c -> c.getName().toLowerCase().contains(keyword))
                .toList();
    }

    /** เพิ่มเมนูใหม่ พร้อม gen id ให้อัตโนมัติ */
    public Coffee add(Coffee coffee) {
        Long newId = idCounter.incrementAndGet();
        coffee.setId(newId);
        coffees.add(coffee);
        return coffee;
    }

    /** แก้ไขเมนูเดิมตาม id (ไม่เจอ -> Optional ว่าง) */
    public Optional<Coffee> update(Long id, Coffee updated) {
        return findById(id).map(existing -> {
            existing.setName(updated.getName());
            existing.setPrice(updated.getPrice());
            return existing;
        });
    }

    /** ลบเมนูตาม id คืนค่า true ถ้าลบสำเร็จ, false ถ้าไม่เจอ */
    public boolean deleteById(Long id) {
        return coffees.removeIf(c -> c.getId().equals(id));
    }
}
