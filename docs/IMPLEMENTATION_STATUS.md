# Trạng thái triển khai

Ngày 10/12/2026. Bản alpha đã bổ sung quét màu qua camera vào luồng giải, bên cạnh nhập màu thủ công.

## Có trong mã nguồn

- Android native Kotlin + Compose, minSdk 26, compile/target SDK 36.
- Module app, core:cube, core:solver, core:data và core:vision.
- Lõi 54 facelet, 18 nước xoay, chuyển cubie, kiểm tra count/tâm/cubie/orientation/parity.
- Bộ giải two-phase viết trong dự án, có pruning tables tạo offline, search deadline và cooperative cancellation; replay lời giải trước khi trả thành công.
- Home, review net, editor 3×3, xoay dữ liệu mặt có xác nhận, căn hướng, guide, recovery và xác nhận hoàn thành.
- Cube vẽ từ geometry domain bằng Compose Canvas; demo xoay layer, xem lại không tăng tiến độ.
- Session checkpoint dùng AtomicFile, validate lại khi phục hồi; chặn stale confirmation bằng revision + index.
- Quét từng mặt lưu checkpoint gồm nhãn và mẫu RGB số học; ảnh/video không lưu. Chụp lại và chỉnh màu không tự chạy solver hoặc đổi tiến độ giải.
- Theme mint light/dark và font Be Vietnam Pro đóng gói offline, license ở `licenses/`.

## Giới hạn hiện tại so với specs đích

- Có CameraX preview camera sau, xin quyền và mở cài đặt khi bị chặn, khung căn 3×3, chụp/xác nhận/sửa 9 ô, thứ tự F/R/B/L/U/D, chọn quét lại từng mặt. Đọc mẫu YUV theo sensor-to-view transform; ImageProxy luôn đóng trong finally. Màu tâm được dùng làm tham chiếu sau đủ 6 mặt; ô không chắc chuyển thành ô cần sửa trong review.
- Pipeline nhận diện hiện là heuristic với ROI cố định, chưa có detector khối/phối cảnh/blur/glare; tín hiệu ổn định chỉ đo thay đổi màu qua thời gian. Người dùng phải căn đúng khối, hướng cạnh trên và ánh sáng. Chưa được đo accuracy camera thực tế/corpus.
- Wizard hiện dùng chỉ dẫn mặt và màu cạnh trên bằng chữ; chưa có animation chuyển hướng toàn khối như specs đích.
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
- `:core:vision:testDebugUnitTest`: test phân loại màu, tham chiếu tâm, bảo toàn sửa tay, ổn định mẫu, hướng quét, row/pixel stride và chuyển YUV. Chưa phải test toàn pipeline camera trên điện thoại.
- `:core:cube:test`: 5 test pass, gồm fixture R độc lập, invalid states, cubie composition và stale confirmation.
- `:core:solver:test -Pcorpus=1000`: 3 test pass, gồm coordinate roundtrip, cancellation và 1.000 scramble seed 2026 dài 25 nước. Mọi lời giải thành công replay ra solved; đây không phải corpus ngẫu nhiên đều trên mọi trạng thái Rubik.
- `:app:assembleDebug` và `:app:lintDebug` đã chạy thành công; lint còn các cảnh báo dependency có phiên bản mới. Giữ bộ phiên bản hiện tại để toolchain nhất quán, chưa nâng lên AGP major mới.
- APK debug ở `app/build/outputs/apk/debug/app-debug.apk`.
- `adb devices` chưa có máy kết nối; chưa chạy emulator hoặc test UI, TalkBack, camera và performance trên Android thật. Không đánh dấu visual QA hay gate sản phẩm là hoàn thành.


## Kiểm tra camera cần làm trên thiết bị

1. Cài APK, từ chối rồi cấp lại quyền, kiểm tra fallback nhập tay; thu hồi quyền trong Settings rồi trở lại app.
2. Đưa khối tiêu chuẩn có tâm trắng trên/xanh lá trước vào camera sau; quét F,R,B,L,U,D theo màu cạnh trên. Không xoay lớp giữa các mặt.
3. So sánh đủ 54 ô với khối thật, đặc biệt U/D/B; kiểm tra portrait/landscape và crop trên từng thiết bị.
4. Kiểm tra chụp lại, sửa đỏ/cam, màu tối/chói, background/resume, process recreation sau lưu mặt và tiếp tục wizard.
5. Quét đủ 6 mặt → sửa các ô chưa chắc → validate → solve → hướng dẫn trên khối thật. Nhập sai trạng thái phải bị chặn.

Tài liệu API đã đối chiếu: [CameraX analysis](https://developer.android.com/media/camera/camerax/analyze) và [Analyzer coordinate transform](https://developer.android.com/reference/androidx/camera/core/ImageAnalysis.Analyzer). CameraX 1.5.1 được khóa để giữ tương thích bộ toolchain hiện tại. `core:vision` có test màu, độ ổn định và bảo toàn sửa tay; các test này không xác nhận chất lượng camera hoặc transform trên điện thoại.
