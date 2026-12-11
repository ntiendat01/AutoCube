# Trạng thái triển khai

Ngày 10/12/2026. Bản code đầu tiên triển khai luồng nhập màu trước camera, theo thứ tự M1/M2 trong ROADMAP.

## Có trong mã nguồn

- Android native Kotlin + Compose, minSdk 26, compile/target SDK 36.
- Module app, core:cube, core:solver, core:data. Chưa tạo module vision khi chưa có camera implementation.
- Lõi 54 facelet, 18 nước xoay, chuyển cubie, kiểm tra count/tâm/cubie/orientation/parity.
- Bộ giải two-phase viết trong dự án, có pruning tables tạo offline, search deadline và cooperative cancellation; replay lời giải trước khi trả thành công.
- Home, review net, editor 3×3, xoay dữ liệu mặt có xác nhận, căn hướng, guide, recovery và xác nhận hoàn thành.
- Cube vẽ từ geometry domain bằng Compose Canvas; demo xoay layer, xem lại không tăng tiến độ.
- Session checkpoint dùng AtomicFile, validate lại khi phục hồi; chặn stale confirmation bằng revision + index.
- Theme mint light/dark và font Be Vietnam Pro đóng gói offline, license ở `licenses/`.

## Giới hạn hiện tại so với specs đích

- Chưa có camera, xin quyền, wizard quét hoặc phân loại màu. Home chỉ đưa ra nhập màu thủ công.
- Chỉ hỗ trợ scheme mặc định U=trắng, R=đỏ, F=xanh lá, D=vàng, L=cam, B=xanh dương. Cần mapping tâm tùy chọn ở mốc tiếp theo.
- Guide có replay và khôi phục hướng, chưa có xem bước trước, orbit/reset view, mũi tên theo lớp hoặc settings giảm motion/tốc độ/rung. Highlight lớp không thay thế cho kiểm chứng chiều xoay bằng cube thật.
- Chưa tối ưu hai pane landscape/tablet hoặc accessibility alternative net trong Guide; cần review trực quan trên emulator và thiết bị.
- Lỗi validate được chặn nhưng hiện dùng thông điệp tổng quát, chưa đánh dấu ô liên quan hoặc mô tả riêng từng mã lỗi.
- Cold initialization tạo pruning tables trong RAM; chưa lưu cache/tables vào assets, chưa đo cold latency trên Android thật. Giao diện chưa tách rõ initializing và solving.
- Save lỗi giữ trạng thái cũ và cho thử lại thao tác; chưa có hàng đợi retry riêng. Phiên mới thay thế phiên cũ sau xác nhận, chưa có recovery draft giữ hai snapshot song song.
- Chưa đạt gate M0–M5: cần corpus camera, benchmark Android và thử người mới.

Quyết định: dùng bộ giải tự viết thay cho vendor solver bên ngoài, để tránh chưa xác minh license implementation/tables. Đây là quyết định kỹ thuật cho prototype; cần dựa benchmark correctness/performance trước khi nhận là engine phát hành. Thuật toán tham khảo: [Kociemba two-phase](https://kociemba.org/math/twophase.htm); không sao chép source hoặc tables từ nguồn này.

## Xác minh trên máy phát triển

- JDK 17, Gradle 8.13, Android SDK 36 đã được cài vào `.tools/` (không commit).
- `:core:cube:test`: 5 test pass, gồm fixture R độc lập, invalid states, cubie composition và stale confirmation.
- `:core:solver:test -Pcorpus=1000`: 3 test pass, gồm coordinate roundtrip, cancellation và 1.000 scramble seed 2026 dài 25 nước. Mọi lời giải thành công replay ra solved; đây không phải corpus ngẫu nhiên đều trên mọi trạng thái Rubik.
- `:app:assembleDebug` và `:app:lintDebug` đã chạy thành công; lint còn các cảnh báo dependency có phiên bản mới. Giữ bộ phiên bản hiện tại để toolchain nhất quán, chưa nâng lên AGP major mới.
- APK debug ở `app/build/outputs/apk/debug/app-debug.apk`.
- `adb devices` chưa có máy kết nối; chưa chạy emulator hoặc test UI, TalkBack, camera và performance trên Android thật. Không đánh dấu visual QA hay gate sản phẩm là hoàn thành.



## Thu gọn mặt sau quét — 11/12/2026

Lưới xác nhận sau khi chụp được căn giữa, giới hạn 208dp, gồm 3 ô ×64dp và hai khoảng cách 8dp mỗi chiều. Chọn ô, sửa màu và lưu mặt giữ nguyên hành vi. `:app:assembleDebug` và `:app:lintDebug` pass. Lượt smoke test trên emulator bị chặn bởi cảnh báo “System UI isn't responding”, chưa xác minh được màn sau chụp ở runtime trong lượt này; không coi đó là kết quả kiểm tra camera.


## Xem toàn bộ chuỗi — 11/12/2026

Align và Guide có ô “Toàn bộ bước xoay”, preview gọn một dòng và mở ra toàn bộ lời giải đã kiểm chứng, có số thứ tự và phân biệt bước hiện tại/đã xác nhận. Không có hành động nhảy bước; mở/đóng không sửa session. Đã smoke test trên emulator bằng fixture hợp lệ dài 23 nước: mở/đóng trên hai màn, checkpoint giữ `confirmed = 0`. Ảnh tại `docs/screenshots/solution-overview.png` và `solution-overview-guide.png`. Build debug và lint pass; chưa kiểm tra TalkBack/font 200% trong lượt này.
