# VLSC Live Text Scanner — Kiểm Tra Định Kỳ (Buổi 13)

Ứng dụng Android Native (Kotlin) phục vụ **VLSC Logistics** quét nhãn kiện hàng theo thời gian thực bằng **CameraX** + **Google ML Kit Text Recognition (bundled `16.0.1`)**.

- **Sinh viên:** Võ Bảo Lân
- **MSSV:** 2500116096
- **Lớp:** CNTT K25 – VLSC
- **Package:** `vn.edu.vlsc.kiemtra_dinhky`

## Tính năng chính
- **BR1:** Camera hiển thị liên tục (`PreviewView`), nhận diện văn bản thời gian thực từ `Text.textBlocks` và hiển thị bằng `RecyclerView + ListAdapter + DiffUtil`.
- **BR2:** Nút **Tạm dừng / Tiếp tục** đóng băng danh sách và bỏ qua khung hình ngay trong `TextAnalyzer` để tiết kiệm CPU/pin.
- **BR3:** Nút **Sao chép** sao chép toàn bộ nội dung danh sách vào Clipboard hệ thống.
- **BR4:** Xin quyền `CAMERA` bằng `ActivityResultContracts.RequestPermission`; hiển thị thông báo tiếng Việt và không crash khi từ chối.
- **Tính năng mở rộng (Tiêu chí 7):** Tự động lọc dòng nhiễu (`length < 2`), chuẩn hóa khoảng trắng, loại bỏ dòng trùng lặp (`distinct()`), hiển thị bộ đếm số dòng và nút **Xóa** nhanh danh sách.

## Giải thích Trade-off (`STRATEGY_KEEP_ONLY_LATEST` vs `STRATEGY_BLOCK_PRODUCER` / `KEEP_ALL`)
- Chọn `STRATEGY_KEEP_ONLY_LATEST` vì camera phát khung hình liên tục (30 fps) nhanh hơn tốc độ suy luận OCR. Khi `TextAnalyzer` đang bận, CameraX tự động bỏ các khung cũ và giữ lại khung mới nhất, giúp độ trễ hiển thị luôn thấp và tránh tràn bộ nhớ RAM (ngược lại `KEEP_ALL` / `BLOCK_PRODUCER` làm phình hàng đợi khung cũ, tăng độ trễ và có nguy cơ OOM).
- `imageProxy.close()` luôn được gọi trong `addOnCompleteListener` (và các nhánh thoát sớm) để trả buffer về pool, tránh đứng hình Preview.

## Hướng dẫn chạy
1. Clone repository và mở bằng **Android Studio**.
2. Chạy **Sync Project with Gradle Files** → **Build → Rebuild Project**.
3. Chạy trên thiết bị thật hoặc Emulator có camera (`Shift + F10`), cấp quyền Camera và đưa nhãn kiện hàng / văn bản vào khung hình.

## Ảnh chụp màn hình
![Màn hình quét trực tiếp](screenshots/scan_live.png)

![Màn hình tạm dừng và sao chép](screenshots/scan_paused.png)
