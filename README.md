# Totem Auto Equip (Fabric Mod)

ม็อดนี้จะทำงานเมื่อคุณ**เปิดกระเป๋า (กด E)**:
- ถ้ามือซ้าย (offhand) **ไม่มี** Totem of Undying → ระบบจะหา Totem ในกระเป๋า/hotbar แล้วเอาไปใส่ offhand ให้อัตโนมัติ
- ถ้ามือซ้ายมีของอย่างอื่นอยู่ → ของชิ้นนั้นจะถูกสลับออก และ Totem จะเข้าไปแทนที่
- ถ้ามือซ้ายมี Totem อยู่แล้ว → ไม่ทำอะไร

**เปิด/ปิดการทำงาน**: กดปุ่ม `Right Shift` (แก้ปุ่มได้ที่ Options → Controls → หมวด "Totem Auto Equip")

---

## ⚠️ สำคัญ: ทำไมผมส่งไฟล์ source แทน .jar ที่คอมไพล์แล้ว

ผมเขียนโค้ดให้ในสภาพแวดล้อมแบบ sandbox ที่ต่อเน็ตได้แค่บาง domain (npm, pypi, github ฯลฯ)
แต่การคอมไพล์ Fabric mod ต้องใช้ Gradle ดาวน์โหลดไฟล์จาก **maven.fabricmc.net** และ Mojang libraries
ซึ่งไม่อยู่ในรายการที่ผมเข้าถึงได้ ผมจึง**คอมไพล์ .jar ให้ในนี้ไม่ได้**

แต่โปรเจกต์นี้**สมบูรณ์พร้อม build** แล้ว คุณแค่ทำตามขั้นตอนด้านล่าง (เครื่องคุณต้องต่อเน็ตปกติ)

## วิธี Build เป็น .jar

### ตัวเลือก 0: ใช้ GitHub Actions (ไม่ต้องติดตั้งอะไรในเครื่องเลย) ⭐ แนะนำ
โปรเจกต์นี้มีไฟล์ `.github/workflows/build.yml` ที่สั่งให้ GitHub คอมไพล์ jar ให้อัตโนมัติ

1. สมัคร GitHub ฟรีที่ https://github.com (ถ้ายังไม่มี)
2. สร้าง repository ใหม่ (New repository) ตั้งชื่ออะไรก็ได้ เช่น `totemautoequip`
3. อัปโหลดไฟล์ทั้งหมดในโฟลเดอร์นี้ขึ้น repo:
   - วิธีง่ายสุด: ในหน้า repo ที่สร้างใหม่ กด "uploading an existing file" แล้วลากทั้งโฟลเดอร์ (หรือ zip แล้วลาก) ขึ้นไป แล้วกด Commit
   - หรือถ้าถนัด git: 
     ```bash
     cd totemautoequip
     git init
     git add .
     git commit -m "first commit"
     git branch -M main
     git remote add origin https://github.com/<ชื่อคุณ>/totemautoequip.git
     git push -u origin main
     ```
4. เข้าไปที่แท็บ **Actions** ของ repo บนเว็บ GitHub จะเห็น workflow "Build Mod Jar" กำลังรัน (วงกลมสีเหลืองหมุนๆ) รอประมาณ 2-3 นาที
5. พอเสร็จ (เครื่องหมายถูกสีเขียว) กดเข้าไปในรันนั้น เลื่อนลงล่างสุดจะเจอหัวข้อ **Artifacts** → กดโหลด `totemautoequip-jar` (เป็น zip ข้างในมี .jar อีกที)
6. แตก zip ออกมาได้ไฟล์ `.jar` พร้อมใช้เลย

ข้อดี: ไม่ต้องลง Java, ไม่ต้องลง IntelliJ, ไม่ต้องมี Gradle ในเครื่องเลย ให้ GitHub ทำให้ทั้งหมด

### ตัวเลือก A: ใช้ IntelliJ IDEA (ถ้าอยากแก้โค้ดเองด้วย)
1. ติดตั้ง IntelliJ IDEA (Community ก็ได้) + JDK 21
2. เปิดโฟลเดอร์นี้ทั้งโฟลเดอร์ด้วย IntelliJ (`File > Open`)
3. รอให้ Gradle sync เสร็จ (มันจะโหลด dependency ให้เอง)
4. เปิดแท็บ Gradle ด้านขวา → `Tasks > build > build`
5. ได้ไฟล์ jar อยู่ที่ `build/libs/totemautoequip-1.0.0.jar`

### ตัวเลือก B: ใช้ command line (ต้องมี Gradle ติดตั้งไว้)
```bash
cd totemautoequip
gradle build
```
ได้ jar ที่ `build/libs/totemautoequip-1.0.0.jar`

> ถ้าไม่มี Gradle ติดตั้งไว้ ให้สร้าง wrapper ก่อนด้วย `gradle wrapper` แล้วใช้ `./gradlew build` แทน

### หลัง build เสร็จ
เอาไฟล์ `totemautoequip-1.0.0.jar` ไปวางในโฟลเดอร์ `mods` ของ Fabric (ต้องติดตั้ง **Fabric Loader** + **Fabric API** ไว้ก่อนด้วย)

---

## ถ้า Minecraft version ของคุณไม่ใช่ 1.21.4

แก้ไฟล์ `gradle.properties`:
```properties
minecraft_version=1.21.4      # เปลี่ยนเป็นเวอร์ชันที่คุณใช้
yarn_mappings=1.21.4+build.1  # เช็คเวอร์ชัน mapping ที่ตรงกันได้ที่ https://fabricmc.net/develop/
loader_version=0.16.9
fabric_version=0.114.0+1.21.4 # เช็คเวอร์ชัน Fabric API ที่ตรงกันได้ที่ https://fabricmc.net/develop/
```
ดูเวอร์ชันที่ตรงกันทั้งหมดได้ที่เว็บ **fabricmc.net/develop** (มีตัวเลือกให้กรอก Minecraft version แล้วมันเจนให้เลย)

## โครงสร้างไฟล์
```
totemautoequip/
├── build.gradle
├── settings.gradle
├── gradle.properties
├── LICENSE
└── src/main/
    ├── java/com/totemswap/totemautoequip/TotemAutoEquipClient.java   <- โค้ดหลัก
    └── resources/
        ├── fabric.mod.json
        └── assets/totemautoequip/lang/ (en_us.json, th_th.json)
```
