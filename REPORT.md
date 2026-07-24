# รายงานผลทดสอบ — Coffee Menu Service

## 1. ผลทดสอบ 5 Endpoint หลัก

> รันแอปด้วย `mvn spring-boot:run` แล้วยิงคำสั่ง curl ด้านล่างตามลำดับ (แนบภาพแคปผลจริงจาก Postman/curl ของตัวเองแทนส่วนนี้ตอนส่งงาน)

### 1.1 GET /coffees (ทั้งหมด)
```
GET /coffees → 200 OK
[
  { "id": 1, "name": "Espresso", "price": 45.0 },
  { "id": 2, "name": "Latte",    "price": 55.0 }
]
```

### 1.2 GET /coffees/1 (ตาม id)
```
GET /coffees/1 → 200 OK
{ "id": 1, "name": "Espresso", "price": 45.0 }
```

### 1.3 POST /coffees (เพิ่มเมนูใหม่)
```
POST /coffees
Body: { "name": "Cappuccino", "price": 60.0 }
→ 201 Created
{ "id": 3, "name": "Cappuccino", "price": 60.0 }
```
จากนั้น GET /coffees มี 3 รายการ ✅

### 1.4 PUT /coffees/2 (แก้ไข)
```
PUT /coffees/2
Body: { "name": "Latte", "price": 50.0 }
→ 200 OK
{ "id": 2, "name": "Latte", "price": 50.0 }
```

### 1.5 DELETE /coffees/3 (ลบ)
```
DELETE /coffees/3 → 204 No Content
```
จากนั้น GET /coffees เหลือ 2 รายการ ✅

### 1.6 (โบนัส) GET /coffees/999 (id ไม่มีอยู่จริง)
```
GET /coffees/999 → 404 Not Found
{ "status": 404, "error": "Not Found", "message": "Coffee id 999 not found" }
```

---

## 2. คำตอบ Discussion

**2.1 HTTP method แต่ละตัวต่างกันอย่างไร**

- **GET** — ใช้ "ดู/อ่าน" ข้อมูล ไม่มีผลข้างเคียง (ไม่แก้ข้อมูล) เช่น `GET /coffees` ดูเมนูทั้งหมด
- **POST** — ใช้ "สร้าง" ข้อมูลใหม่ เช่น `POST /coffees` ส่ง JSON ของกาแฟแก้วใหม่เข้าไป ระบบจะ gen id ให้แล้วเพิ่มเข้า list
- **PUT** — ใช้ "แก้ไข" ข้อมูลที่มีอยู่แล้วทั้งก้อนตาม id เช่น `PUT /coffees/2` ส่งชื่อ/ราคาใหม่ไปแทนที่ของเดิม
- **DELETE** — ใช้ "ลบ" ข้อมูลตาม id เช่น `DELETE /coffees/3` เอากาแฟรายการนั้นออกจาก list

**2.2 ทำไมต้องแยก Controller กับ Service ออกจากกัน**

Controller มีหน้าที่รับ-ส่ง HTTP request/response เท่านั้น ส่วน Service เก็บ logic และข้อมูลจริง การแยกแบบนี้ทำให้แต่ละคลาสมีความรับผิดชอบเดียว (Single Responsibility) เวลาโปรแกรมโตขึ้น เช่น จะเปลี่ยนจากเก็บข้อมูลใน List เป็นฐานข้อมูล ก็แก้แค่ใน Service โดยไม่ต้องแตะ Controller เลย และยังทดสอบ logic ใน Service แยกจาก HTTP layer ได้ง่ายขึ้นด้วย (unit test โดยไม่ต้องยิง HTTP จริง)

**2.3 ข้อมูลใน List หายไปตอนไหน และถ้าไม่อยากให้หายควรทำอย่างไร**

ข้อมูลใน `List<Coffee>` อยู่ใน memory ของโปรแกรม (RAM) เท่านั้น ดังนั้นจะหายไปทุกครั้งที่แอปหยุดทำงานหรือรีสตาร์ท (เช่น กด stop, deploy ใหม่, เครื่อง restart) เพราะไม่มีการเขียนข้อมูลลงดิสก์ ถ้าอยากให้ข้อมูลไม่หาย แนวทางคือเปลี่ยนไปเก็บข้อมูลแบบถาวร (persistent storage) เช่น ต่อฐานข้อมูล (H2/MySQL/PostgreSQL ผ่าน Spring Data JPA) หรือเขียนข้อมูลลงไฟล์ เพื่อให้ข้อมูลยังอยู่แม้แอปจะรีสตาร์ท

**2.4 หน้าที่ของแต่ละ annotation**

- `@RestController` — บอกว่าคลาสนี้เป็น Controller ที่คืนค่าเป็น JSON/ข้อมูลโดยตรง (รวม `@Controller` + `@ResponseBody` เข้าด้วยกัน) ไม่ต้อง render เป็นหน้าเว็บ
- `@GetMapping` — ผูก method ในคลาสให้รับ HTTP GET request ที่ path ที่ระบุ
- `@PostMapping` — ผูก method ให้รับ HTTP POST request ใช้สำหรับสร้างข้อมูลใหม่
- `@PathVariable` — ดึงค่าจากส่วนหนึ่งของ URL path มาเป็นพารามิเตอร์ของ method เช่น `{id}` ใน `/coffees/{id}`
- `@RequestBody` — แปลง JSON ที่ส่งมาใน body ของ request ให้กลายเป็น Java object โดยอัตโนมัติ (เช่น แปลงเป็น `Coffee`)
