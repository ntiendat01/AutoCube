# Trạng thái triển khai

Cập nhật 15/12/2026. Bản alpha hỗ trợ quét bằng camera và nhập tay.

## Có trong mã nguồn

- Android native Kotlin + Compose, minSdk 26, compile/target SDK 36.
- Module app, core:cube, core:solver, core:data và core:vision. CameraX phân tích 9 vùng màu trên luồng nền.
- Lõi 54 facelet, 18 nước xoay, chuyển cubie, kiểm tra count/tâm/cubie/orientation/parity.
- Bộ giải two-phase viết trong dự án, có pruning tables tạo offline, search deadline và cooperative cancellation; replay lời giải trước khi trả thành công.
- Home, review net, editor 3×3, xoay dữ liệu mặt có xác nhận, căn hướng, guide, recovery và xác nhận hoàn thành.
- Cube vẽ từ geometry domain bằng Compose Canvas; mũi tên theo mặt, orbit/pinch/focus/reset, demo xoay layer, xem trước toàn bộ lời giải và replay không tăng tiến độ.
- Session checkpoint dùng AtomicFile, validate lại khi phục hồi; chặn stale confirmation bằng revision + index.
- Theme mint light/dark và font Be Vietnam Pro đóng gói offline, license ở `licenses/`.

## Giới hạn hiện tại so với specs đích

- Chưa đo độ chính xác màu, tỷ lệ quét thành công toàn khối và hiệu năng trên điện thoại thật.
- Có 24 hướng cầm từ bố trí tâm chuẩn. Chưa hỗ trợ bố trí tâm tùy ý.
- Guide có tốc độ Bình thường/Chậm và hai hình tĩnh nếu hệ thống tắt hoạt ảnh. Đã có cài đặt lưu riêng cho chuyển động, tốc độ và rung. Highlight và mũi tên cần kiểm chứng chiều xoay bằng cube thật.
- Guide đã có hai cột trên màn ngang từ 600dp và kiểm tra emulator light/dark/font 200%; chưa có alternative net cho accessibility, chưa kiểm tra đầy đủ TalkBack hoặc tablet thật.
- Smart Review báo thiếu ô, lệch số lượng màu và thông báo theo CubeIssue. Có đối chiếu màu thừa, preview xoay mặt và quét lại đúng mặt. Lỗi cấu trúc toàn khối chưa có vị trí cạnh/góc cụ thể.
- Đã có bảng tìm kiếm đóng gói offline và tìm nhanh lời giải trong bốn nước. Preparing/Searching được hiển thị riêng. Chưa đo cold latency trên điện thoại thật.
- Save lỗi giữ trạng thái cũ và cho thử lại thao tác; chưa có hàng đợi retry riêng. Phiên mới thông thường thay thế phiên cũ sau xác nhận. Recovery draft giữ phiên trước trong cùng snapshot v3 đến khi có lời giải mới đã kiểm chứng.
- Chưa đạt gate M0–M5: cần corpus camera, benchmark Android và thử người mới.

Quyết định: dùng bộ giải tự viết thay cho vendor solver bên ngoài, để tránh chưa xác minh license implementation/tables. Đây là quyết định kỹ thuật cho prototype; cần dựa benchmark correctness/performance trước khi nhận là engine phát hành. Thuật toán tham khảo: [Kociemba two-phase](https://kociemba.org/math/twophase.htm); không sao chép source hoặc tables từ nguồn này.

## Xác minh trên máy phát triển

- JDK 17, Gradle 8.13, Android SDK 36 đã được cài vào `.tools/` (không commit).
- `:core:cube:test`: 6 test pass, gồm fixture R độc lập, invalid states, cubie composition, 24 hướng cầm và stale confirmation.
- `:core:solver:test -Pcorpus=1000`: 3 test pass, gồm coordinate roundtrip, cancellation và 1.000 scramble seed 2026 dài 25 nước. Mọi lời giải thành công replay ra solved; đây không phải corpus ngẫu nhiên đều trên mọi trạng thái Rubik.
- `:app:assembleDebug` và `:app:lintDebug` đã chạy thành công; lint còn các cảnh báo dependency có phiên bản mới. Giữ bộ phiên bản hiện tại để toolchain nhất quán, chưa nâng lên AGP major mới.
- APK debug ở `app/build/outputs/apk/debug/app-debug.apk`.
- Đã có các lượt thử UI trên emulator. Chưa đo camera, TalkBack và hiệu năng trên máy thật.

## Thu gọn mặt sau quét — 11/12/2026

Lưới xác nhận sau khi chụp được căn giữa, giới hạn 208dp, gồm 3 ô ×64dp và hai khoảng cách 8dp mỗi chiều. Chọn ô, sửa màu và lưu mặt giữ nguyên hành vi. `:app:assembleDebug` và `:app:lintDebug` pass. Lượt smoke test trên emulator bị chặn bởi cảnh báo “System UI isn't responding”, chưa xác minh được màn sau chụp ở runtime trong lượt này; không coi đó là kết quả kiểm tra camera.


## Xem toàn bộ chuỗi — 11/12/2026

Align và Guide có ô “Toàn bộ bước xoay”, preview gọn một dòng và mở ra toàn bộ lời giải đã kiểm chứng, có số thứ tự và phân biệt bước hiện tại/đã xác nhận. Không có hành động nhảy bước; mở/đóng không sửa session. Đã smoke test trên emulator bằng fixture hợp lệ dài 23 nước: mở/đóng trên hai màn, checkpoint giữ `confirmed = 0`. Ảnh tại `docs/screenshots/solution-overview.png` và `solution-overview-guide.png`. Build debug và lint pass; chưa kiểm tra TalkBack/font 200% trong lượt này.

## Smart Scan và chuyển mặt 3D — 12/12/2026

Đã triển khai [thiết kế M3](SMART_SCAN.md) với 24 hướng cầm chuẩn, gợi ý theo chất lượng, chấm màu, cảnh báo trùng tâm, tự chụp tùy chọn, sửa từng ô và hoạt ảnh chuyển mặt có thể xem lại.

- 24 unit test qua, gồm 6 ở cube, 15 ở vision, 3 ở solver với 1.000 scramble. Kiểm tra cặp màu dễ nhầm trên mẫu tổng hợp, độ tối, chói, lệch, mờ, ngắt luồng, ngưỡng chụp và hướng đích cho cả 36 cặp mặt kể cả cùng mặt. Build debug và lint thành công, 0 lỗi và 16 cảnh báo lint.
- Emulator Android 15, camera sau giả lập bằng ảnh bất đối xứng. Mở phiên v1 cũ, chọn hướng mới vàng trên và xanh lá trước, chặn sai tâm, tự chụp đúng 9 màu, giữ 0/6 trước khi xác nhận. Sau khi lưu, hiển thị hoạt ảnh, chặn mặt trùng và phục hồi đúng hướng cùng tiến độ 1/6 khi buộc dừng rồi mở lại.
- Đưa sáu mẫu 3×3 tổng hợp vào camera ảo theo F → R → B → L → U → D. Các mặt mô tả trạng thái của fixture R độc lập với tâm vàng trên và xanh lá trước. Tự chụp và xác nhận bằng tay từng mặt, không sửa ô. Sau hiệu chỉnh, cả 54 ô khớp fixture. Màn căn hướng giữ đúng hai tâm và confirmed = 0.
- Trên emulator, lần gọi đầu chưa xong sau 10 giây tính cả khởi tạo. Sau đó solver trả về chuỗi đã kiểm chứng `R U2 D2 R2 L2 U2 D2 L2` dài 8 bước dù fixture này chỉ cần `R′`. Chưa tách thời gian tạo bảng và tìm kiếm, chưa có số đo máy thật. Tối ưu lời giải nằm ngoài đợt Smart Scan.
- Ảnh chụp emulator gồm [preview](screenshots/smart-scan.png), [xác nhận](screenshots/scan-confirmation.png) và [chuyển mặt](screenshots/scan-transition.png). Chỉ dùng mẫu màu tổng hợp cho bài thử này.
- Chưa có kết quả quét trên điện thoại và Rubik thật. Cần đo dưới nhiều điều kiện sáng, kiểm tra crop khi xoay màn hình, hiệu năng, quyền camera bị thu hồi, TalkBack và font 200% trước khi kết luận đạt M3/M4.

## Smart Recovery — 12/12/2026

Thực hiện theo [thiết kế](SMART_RECOVERY.md), kết quả và giới hạn tại [báo cáo Smart Recovery](report/2026-12-12-smart-recovery.md). Có câu hỏi xác nhận nhầm, so sánh trạng thái, xem các bước đã xác nhận, kiểm tra khi resume và giữ phiên cũ khi quét lại. Đọc snapshot v1/v2, ghi v3. Sáu unit test ViewModel chạy thành công cùng core:cube, assembleDebug và lintDebug. Kết quả smoke và phạm vi chưa xác minh được ghi trong report.

## Tối ưu solver — 12/12/2026

Thiết kế tại [SOLVER_OPTIMIZATION.md](SOLVER_OPTIMIZATION.md), số đo và giới hạn tại [báo cáo riêng](report/2026-12-12-solver-optimization.md). Bảng asset được sinh từ code hiện tại, kiểm tra SHA-256 và đối chiếu từng phần tử trong test. Khối gần solved có thể giải mà không nạp bảng two-phase. Kết quả JVM không thay cho benchmark thiết bị thật.

Đợt solver có 22 unit test pass, corpus JVM 1.000 scramble không lỗi, build/lint pass. Android runner trên emulator đã kiểm tra asset thật, 20 warm scramble và hủy/thử lại thành công. Màn chờ có smoke UI ở lượt trước sửa bộ đệm checksum. Lượt UI cuối bị ANR của System UI trên emulator chặn, chưa xác minh lại trọn luồng chạm sau bản sửa đó. Chi tiết và số đo nằm trong báo cáo task.

## UI/UX hướng dẫn 3D — 12/12/2026

Thiết kế tại [GUIDE_UI.md](GUIDE_UI.md), bằng chứng và giới hạn tại [báo cáo task](report/2026-12-12-guide-ui-ux.md). Có mũi tên, điều khiển góc nhìn, mini hướng chuẩn, thanh bước kế tiếp, bảng toàn bộ lời giải và chế độ xem tham khảo tách khỏi tiến độ. Replay cạnh xác nhận, tốc độ 900/1500ms và bố cục ngang hai cột.

Đợt này có 16 unit test pass (app 10, core:cube 6), assembleDebug/androidTest và lintDebug thành công (0 lỗi, 22 cảnh báo). Kiểm tra thao tác đầy đủ trên emulator 360×640dp xác minh kéo/pinch, replay, preview và Back không tăng confirmed; chỉ xác nhận rõ ràng mới tăng từ 0 lên 1. Các cấu hình trực quan và ảnh chụp được ghi trong báo cáo. Chưa kiểm tra điện thoại, cube thật, FPS hoặc TalkBack đầy đủ.

## Smart Review — 12/12/2026

Triển khai theo [SMART_REVIEW.md](SMART_REVIEW.md). Review phân tích draft tức thời và chỉ bật tìm lời giải khi hợp lệ. Quét lại mặt đi thẳng tới mặt đích, giữ nguyên năm mặt còn lại, hủy giữ bản nháp cũ. Có 35 unit test pass, build debug/androidTest và lint thành công (0 lỗi, 24 cảnh báo). Kết quả emulator và giới hạn thiết bị tại [báo cáo task](report/2026-12-12-smart-review.md). Chưa kiểm chứng nhận diện quét lại trên điện thoại và cube thật.

## Mô hình Rubik 3D — 14/12/2026

Cập nhật phối cảnh, ánh sáng, viền lớp và cung chỉ chiều xoay của mô hình dùng chung. Guide đặt điều khiển dưới khối, hỗ trợ xem và phát lại toàn màn hình. Đổi góc và phát lại giữ nguyên tiến độ. Xem [thiết kế](GUIDE_UI.md) và [báo cáo kèm ảnh](report/2026-12-14-cube-3d.md).

Đã chạy 38 unit test thành công, build APK debug và APK kiểm thử, lint có 0 lỗi và 24 cảnh báo. Đã kiểm tra Guide trên máy ảo Android 15 với năm cấu hình, gồm chữ 200%, màn ngang và nền tối. Chưa đo FPS hay kiểm tra TalkBack đầy đủ, điện thoại và Rubik thật.

## Hướng dẫn 3D · Đợt 1 · 14/12/2026

Đã đồng bộ bước đang xem với thanh bước, bảng Toàn bộ và mô hình mở rộng. Nút quay lại và Back cùng thoát tham khảo về bước cần làm. Khi tham khảo không có hành động xác nhận hoặc phục hồi. Guide phân biệt màu tâm cố định với mặt đang nhìn và cho so sánh hai trạng thái dự đoán theo từng ô. Chi tiết tại [GUIDE_UI](GUIDE_UI.md) và [báo cáo kèm ảnh](report/2026-12-14-guide-dot-1.md).

Đã chạy thành công 43 unit test, build hai APK debug, lint có 0 lỗi và 22 cảnh báo. Kiểm tra Guide trên máy ảo Android 15 đạt ở năm cấu hình. Kịch bản đầy đủ xác minh bản lưu chỉ tăng một bước sau khi bấm Đã xoay. Chưa kiểm chứng với điện thoại và Rubik thật, người mới hoặc TalkBack đầy đủ.

## Hoàn thành từ bảng toàn bộ · 15/12/2026

Bảng lời giải ở Align và Guide có **Hoàn thành**. Người dùng đã tự xoay theo chuỗi có thể xác nhận khối thật đã giải và kết thúc phiên ngay, không cần xác nhận từng nước. Hủy giữ phiên, lỗi lưu cho thử lại. Đây là xác nhận của người dùng, chưa có camera kiểm chứng. Kiểm thử và giới hạn tại [báo cáo task](report/2026-12-15-hoan-thanh-tu-toan-bo.md).

## Hoàn thiện trải nghiệm · Đợt 2 · 15/12/2026

Home đưa Tiếp tục trước mô hình và phân biệt số mặt quét với số ô ngoài tâm. Phục hồi có đối chiếu sáu mặt, giữ góc khi đổi hình, cùng cơ chế xác nhận nhầm và quét lại có bản dự phòng. Lưới kiểm tra màu giữ từng mặt vuông và editor có hàng/cột đang chọn, Ô thiếu tiếp theo. Cài đặt rung, giảm chuyển động và tốc độ chậm lưu app-private qua ViewModel riêng. Rung chỉ được yêu cầu sau lưu mặt hoặc xác nhận bước thành công. Giảm chuyển động áp dụng cả Guide và chuyển mặt quét.

Đã chạy 51 unit test đạt, build debug và lint thành công với 0 lỗi, 26 cảnh báo. Các luồng được kiểm tra trên máy ảo với màn dọc, chữ 200%, ngang và nền tối. Bản cuối của nhánh Home ngang đã được kiểm tra lại toàn bộ kịch bản.

Thiết kế tại [EXPERIENCE_POLISH](EXPERIENCE_POLISH.md), kết quả kiểm thử và giới hạn tại [báo cáo task](report/2026-12-15-trai-nghiem-dot-2.md). Chưa xác minh rung thật, camera và TalkBack đầy đủ trên điện thoại.
