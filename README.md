# Coffee Menu Service — REST API (Lab 05)

REST API สำหรับจัดการเมนูร้านกาแฟ (เพิ่ม / ดู / แก้ไข / ลบ) เขียนด้วย **Java 17 + Spring Boot 3.x**
เก็บข้อมูลใน memory (`List<Coffee>`) ยังไม่ใช้ฐานข้อมูล

## โครงสร้างโปรเจกต์ (Layered Design)

```
src/main/java/com/example/coffee/
 ├─ CoffeeApplication.java        // main class
 ├─ model/Coffee.java             // Model: id, name, price
 ├─ service/CoffeeService.java    // Service: logic + List ใน memory
 └─ controller/CoffeeController.java // Controller: รับ HTTP request เรียก Service
```

## วิธีรัน

ต้องมี Java 17+ และ Maven ติดตั้งไว้ก่อน

```bash
mvn spring-boot:run
```

แอปจะรันที่ `http://localhost:8080` และมีข้อมูลตัวอย่าง 2 รายการ (Espresso, Latte) ให้ทดสอบทันที

## Endpoints

| # | Method | Path | คำอธิบาย |
|---|--------|------|----------|
| 1 | GET | `/coffees` | ดูเมนูทั้งหมด |
| 2 | GET | `/coffees/{id}` | ดูเมนู 1 รายการตาม id |
| 3 | GET | `/coffees/search?name=...` | ค้นหาเมนูตามชื่อ (โบนัส) |
| 4 | POST | `/coffees` | เพิ่มเมนูใหม่ |
| 5 | PUT | `/coffees/{id}` | แก้ไขเมนูเดิมตาม id |
| 6 | DELETE | `/coffees/{id}` | ลบเมนูตาม id |

หา id ไม่เจอ → คืน `404 Not Found` พร้อมข้อความอธิบาย (โบนัส)

## ตัวอย่างการเรียกด้วย curl

**1. ดูเมนูทั้งหมด**
```bash
curl http://localhost:8080/coffees
```

**2. ดูเมนูตาม id**
```bash
curl http://localhost:8080/coffees/1
```

**3. ค้นหาตามชื่อ**
```bash
curl "http://localhost:8080/coffees/search?name=latte"
```

**4. เพิ่มเมนูใหม่**
```bash
curl -X POST http://localhost:8080/coffees \
     -H "Content-Type: application/json" \
     -d '{"name":"Cappuccino","price":60.0}'
```

**5. แก้ไขเมนู**
```bash
curl -X PUT http://localhost:8080/coffees/2 \
     -H "Content-Type: application/json" \
     -d '{"name":"Latte","price":50.0}'
```

**6. ลบเมนู**
```bash
curl -X DELETE http://localhost:8080/coffees/3
```

**7. ทดสอบ id ที่ไม่มีอยู่จริง (404)**
```bash
curl -i http://localhost:8080/coffees/999
```
