# 📜 Changelog

## [Build 41 - OriginOS 7 & Modular Architecture Safe Edition] - 2026-11-28

### Architecture & Refactoring
- **Modular Codebase Separation:** Tách toàn bộ kiến trúc nguyên khối `Neo10UniversalUnlock.java` thành 9 module chuyên biệt độc lập:
  - `Neo10UniversalUnlockState`: Quản lý trạng thái, hằng số, cờ config.
  - `Neo10UniversalUnlockHelpers`: Tiện ích hook, reflection an toàn, logging.
  - `Neo10UniversalUnlockFeatures`: Mở khóa tính năng game, bypass device whitelist, camera, Iris filter.
  - `Neo10UniversalUnlockHud`: Floating HUD đo FPS thực tế thời gian thực, dọn dẹp chuỗi giả lập 144.
  - `Neo10UniversalUnlockMemc`: Điều khiển bộ nội suy khung hình MEMC phần cứng Q2 (NT72325).
  - `Neo10UniversalUnlockPerf`: Cấu hình hiệu năng, CPU/GPU burst, power policy.
  - `Neo10UniversalUnlockVsr`: Siêu phân giải Super Resolution / VSR.
  - `Neo10UniversalUnlockThermalTouch`: Bypass bóp xung nhiệt độ và nâng cao độ nhạy cảm ứng (Touch Rate 180-360Hz).
  - `Neo10UniversalUnlockGameWatch`: Tương thích tiến trình theo dõi GameWatch OS 7.

### Fixed & Optimized
- **OriginOS 7 Support:** Tương thích hoàn chỉnh với `com.vivo.gamecube` v14/v15 và `com.vivo.gamewatch` v25 trên Snapdragon 8 Gen 3.
- **GameWatch FramePacing Fix:** Loại bỏ hook gây khóa 48 FPS của các bản build thử nghiệm (42-45), đưa thiết bị về cấu hình chuẩn ổn định Safe 41.
- **Q2 Display Chip MEMC Investigation:** Phân tích sâu chip hiển thị Novatek NT72325 (Q2.0) - xác định nguyên nhân MEMC không hoạt động khi game có menu overlay / SurfaceView thứ 2 đè lên (phần cứng Q2 chỉ nội suy trên 1 SurfaceView chính z:0).
- **Clean Real-Time HUD:** Hiển thị FPS thực tế của màn hình và game, không chèn chuỗi giả.

---

## [Build 27 - Safe Neo 10 Edition] - 2026-10-30

### Fixed
- **Scope Restriction Refactor:** Gỡ bỏ hoàn toàn kiểm tra bắt buộc đối với `system` (Khung Android) trong `ModuleEntry.smali` và `Module_healthKt.smali`. Module hoạt động độc lập không phụ thuộc quyền hệ thống.
- **Benchmark Mode Retention:** Sửa lỗi benchmark mode bị mất khi mở khóa màn hình.
- **Image Enhancement Activation:** Hiển thị thông báo rõ ràng khi bộ lọc màn hình gặp xung đột (Iris Mode + 144Hz) thay vì âm thầm lỗi.
- **Custom SR Profile:** Chuyển phần cấu hình độ phân giải tùy biến sang Chế độ Nâng cao (Advanced Mode).

### Added
- **Global 144Hz In-game Override:** Tự động đồng bộ và ghi đè tốc độ làm tươi màn hình vào các tựa game có khóa FPS.
- **Iris Mode & Hawkeye (Ưng Nhãn):** Bổ sung 2 bộ lọc chuyên sâu "Light Reshaping" và "Night Vision" qua chip hiển thị độc lập.
- **Thermal Bypass Protection:** Bypass cơ chế bóp FPS nhiệt của Game Space nhưng bảo vệ phần cứng CPU/GPU.
- **Standalone Game Mode Overlay:** Cho phép ứng dụng mở khóa gọi overlay mà không cần add vào Ultra Game Mode.
- **Zero-Drain Toolkit:** Bổ sung kịch bản ngắt log `stop_ksulog.sh` kết hợp ReZygisk.

---

## [Build 26 - Initial Neo 10 Port] - 2026-10-30
- Khởi tạo bản chuyển đổi sơ bộ cho vivo iQOO Neo 10 trên nền Android 15.
