package com.example.coffee.controller;

import com.example.coffee.model.Coffee;
import com.example.coffee.service.CoffeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Controller layer.
 * รับ HTTP request แล้วเรียก Service เท่านั้น — ไม่เก็บข้อมูลเอง
 */
@RestController
@RequestMapping("/coffees")
public class CoffeeController {

    private final CoffeeService coffeeService;

    public CoffeeController(CoffeeService coffeeService) {
        this.coffeeService = coffeeService;
    }

    // GET /coffees  -> ดูเมนูทั้งหมด
    @GetMapping
    public List<Coffee> getAllCoffees() {
        return coffeeService.findAll();
    }

    // GET /coffees/search?name=...  -> ค้นหาเมนูตามชื่อ (โบนัส)
    // หมายเหตุ: ประกาศไว้ก่อน /{id} เพื่อไม่ให้ path ชนกัน
    @GetMapping("/search")
    public List<Coffee> searchCoffees(@RequestParam String name) {
        return coffeeService.findByName(name);
    }

    // GET /coffees/{id} -> ดูเมนู 1 รายการตาม id
    @GetMapping("/{id}")
    public Coffee getCoffeeById(@PathVariable Long id) {
        return coffeeService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Coffee id " + id + " not found"));
    }

    // POST /coffees -> เพิ่มเมนูใหม่
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Coffee createCoffee(@RequestBody Coffee coffee) {
        return coffeeService.add(coffee);
    }

    // PUT /coffees/{id} -> แก้ไขเมนูเดิมตาม id
    @PutMapping("/{id}")
    public Coffee updateCoffee(@PathVariable Long id, @RequestBody Coffee coffee) {
        return coffeeService.update(id, coffee)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Coffee id " + id + " not found"));
    }

    // DELETE /coffees/{id} -> ลบเมนูตาม id
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCoffee(@PathVariable Long id) {
        boolean deleted = coffeeService.deleteById(id);
        if (!deleted) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Coffee id " + id + " not found");
        }
        return ResponseEntity.noContent().build();
    }
}
