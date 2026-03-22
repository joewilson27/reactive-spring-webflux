# reactive-spring-webflux
Spring Webflux

# README — Local Development (Gradle Multi-Module + Spring Boot WebFlux)

Dokumentasi ini merangkum semua masalah & solusi yang muncul saat menjalankan proyek dari file “existing” yang dipindahkan dari laptop/OS lain (Windows → macOS), serta checklist agar saat pindah mesin lagi kamu tinggal ubah setting tertentu dan proyek langsung jalan.

Repo ini adalah **multi-module Gradle** (contoh: `movies-info-service`, `movies-review-service`, `movies-service`, dll). Panduan di bawah fokus ke module `movies-info-service`, tapi pola fix-nya sama untuk module lain.

---

## 0) Summary Masalah yang Pernah Terjadi (Root Cause)

1) **MongoDB tidak jalan di mesin baru**
- Gejala: aplikasi gagal start / `exit value 1`
- Cek: `nc -vz localhost 27017` → `Connection refused`
- Solusi: jalankan MongoDB (disarankan via Docker) dan pastikan port `27017` open.

2) **Gradle memakai Java yang salah (JRE/Java Plugin), bukan JDK**
- Gejala: build gagal di `compileJava` dengan error:
    - `Could not find tools.jar`
    - Gradle compile pakai: `/Library/Internet Plug-Ins/JavaAppletPlugin.plugin/...`
- Solusi: paksa Gradle menggunakan **JDK valid** (Java 8) via `gradle.properties` atau set **Gradle JVM** di IntelliJ.

3) **Port 8080 bentrok dengan service lain (mis. proyek Maven kerja)**
- Gejala: `PortInUseException: Port 8080 is already in use`
- Solusi: override port saat run (`--server.port=8088`) lewat terminal atau Run Configuration.

---

## 1) Prerequisites

### A. Java (JDK)
Proyek ini menggunakan **Java 8** (contoh: `jdk1.8.0_181`).

Cek Java:
```bash
java -version


### check gradle
./gradlew -version


### Pastikan Docker Desktop sudah terinstall & running:
docker -v
docker ps

### Start MongoDB via Docker
docker run -d --name mongo -p 27017:27017 mongo:4.4

### Jika container sudah ada:
docker start mongo

### Verifikasi port Mongo:
nc -vz localhost 27017

### Run movies-info-service
cd movies-info-service
./gradlew bootRun --args='--server.port=8088'


