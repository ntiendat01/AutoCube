# Tối ưu solver offline

Ngày 12/12/2026. Theo [thiết kế](../SOLVER_OPTIMIZATION.md).

## Thay đổi

- Tìm nhanh trong tối đa bốn nước trước two-phase. Khối solved hoặc gần solved không cần nạp bộ bảng lớn. Kết quả vẫn replay ra solved trước khi tạo phiên.
- Đóng gói bảng do code AutoCube sinh ra. Asset solver-tables-v1.acb chứa gzip, nén 2.438.116 byte, payload 5.815.293 byte. Kiểm tra version, kích thước, tọa độ, EOF và SHA-256. Lỗi đọc hoặc nội dung sai thì tạo lại offline, hủy thì dừng.
- Giữ bộ bảng trong RAM cho các lần tính tiếp theo của ViewModel. Payload arrays khoảng 7,6 MB, chưa tính overhead. Không thêm download runtime hoặc quyền Android.
- Bộ đệm đọc nằm ngoài luồng checksum để xử lý SHA-256 theo block. Cách đặt bộ đệm ở bản thử đầu làm digest nhận từng byte khi đọc số nguyên, chậm trên emulator và đã được sửa.
- Màn chờ riêng phân biệt chuẩn bị và tìm lời giải, nút hủy hiển thị trong vùng nhìn thấy.
- Nguồn gốc tại [SolverTables.md](../../licenses/SolverTables.md). Có lệnh tái tạo và test so sánh từng phần tử.

## Số đo JVM trước và sau

Máy phát triển Darwin x86_64, JDK 17 cục bộ, Gradle 8.13. Mỗi bản chạy một lượt benchmark riêng trong JVM mới. Corpus có seed 2026 gồm 1.000 scramble dài 25 nước, không phải mẫu trạng thái phân phối đều. Khi đo benchmark không chạy emulator.

| Chỉ số | Trước | Sau |
| --- | --- | --- |
| Lần gọi đầu với fixture R | 1.064,63 ms, 8 bước | 47,35 ms, 1 bước R′ |
| Warm p50, 1.000 scramble | 4,11 ms | 4,32 ms |
| Warm p95 | 18,75 ms | 18,72 ms |
| Warm max | 46,33 ms | 68,33 ms |
| Độ dài trung bình / tối đa | 21,497 / 23 | 21,497 / 23 |
| Failure | 0/1.000 | 0/1.000 |

Đọc asset mất 89,08 ms so với sinh bảng 658,51 ms trong cùng JVM sau benchmark. Đây là phép đo riêng về chuẩn bị. Lần giải khối dài đầu tiên của bản mới, gồm đọc asset, mất 221,90 ms. Chưa có số trước tương ứng cho chỉ số này.

Thay đổi cải thiện rõ trường hợp gần solved và khởi tạo. Warm scramble dài có thêm chi phí kiểm tra nhánh bốn nước. Trong lượt đo này p50 và max cao hơn, p95 gần bằng trước. Không kết luận tăng tốc toàn bộ bộ giải từ các số này, không cam kết lời giải tối ưu. Cần nhiều lượt đo và thiết bị thật để kết luận hiệu năng phát hành.

Lệnh dùng để tái lập.

```sh
./gradlew :core:solver:benchmark -Pcorpus=1000 --offline --console=plain
./gradlew :core:solver:generateTables --offline --console=plain
```

Số đo gốc của hai lượt.

```text
Trước  coldFixtureMs=1064.627271 moves=R U2 D2 R2 L2 U2 D2 L2
Trước  corpus=1000 seed=2026 scrambleLength=25 failures=0
Trước  warmMs p50=4.113476 p95=18.747487 max=46.325509
Trước  moves avg=21.497 max=23 totalMs=6215.159343000006
Sau    coldFixtureMs=47.350003 moves=R'
Sau    firstComplexMs=221.895233 moves=21
Sau    corpus=1000 seed=2026 scrambleLength=25 failures=0
Sau    warmMs p50=4.320768 p95=18.721663 max=68.334229
Sau    moves avg=21.497 max=23 totalMs=6460.732679000004
Sau    preparationMs generated=658.514394 asset=89.075567
```

## Kiểm thử

Đã chạy.

```sh
./gradlew :core:solver:test -Pcorpus=1000 :app:testDebugUnitTest :core:cube:test :app:assembleDebug :app:lintDebug --offline --console=plain
```

- 10 test solver pass, gồm corpus 1.000 scramble, tọa độ, hủy, fixture R độc lập, toàn bộ một/hai nước và 100 mẫu bốn nước. Kiểm tra cả đường đọc asset và sinh lại khi lỗi.
- Test asset so sánh toàn bộ transition/pruning với bảng mới và tái tạo gzip đúng từng byte. Kiểm tra thiếu dữ liệu, sai phiên bản, sai kích thước, checksum và đóng stream khi hủy.
- Sáu test app và sáu test core:cube pass, tổng 22 test trong lượt này.
- Build debug và lint pass. 0 lỗi, 18 cảnh báo lint.
- Kiểm tra nội dung APK có đúng assets/solver-tables-v1.acb. Android đã giải nén và đổi tên file .gz trong lần đóng gói thử đầu, nên tên asset cuối dùng .acb.

## Smoke emulator

Emulator Android 15 AutoCubeQA, x86_64, 2 vCPU, RAM 2.560 MB, SwiftShader, APK debug, bật chế độ máy bay.

Lượt smoke UI trước lần sửa bộ đệm checksum đã giải fixture R đúng một bước, giữ confirmed=0, hiển thị Preparing và hủy/thử lại khối dài thành công. Ảnh gồm [một nước](../screenshots/solver-one-move.png), [đang chuẩn bị](../screenshots/solver-loading.png) và [khối dài](../screenshots/solver-complex.png).

Lượt UI trên bản cuối bị hộp thoại ANR của Digital Wellbeing rồi System UI chặn thao tác. Đã dừng Digital Wellbeing trên máy ảo, nhưng System UI vẫn gây gián đoạn. Không coi lượt UI này là pass. Không có crash AutoCube trong log crash lúc kiểm tra.

Đã bổ sung SolverSmokeInstrumentation dùng Instrumentation của Android, không thêm dependency, để chạy trực tiếp solver với asset của APK cuối trong tiến trình Android. Runner chỉ nằm trong APK androidTest. Kết quả PASS.

| Phép đo trực tiếp | Kết quả |
| --- | --- |
| Lần đầu fixture R | 107,55 ms, R′, không mở bảng lớn |
| Lần đầu khối dài | 1.430,81 ms, 21 bước, replay solved |
| Chuẩn bị bảng của lượt khối dài | 1.152,64 ms |
| Searching của lượt khối dài | 274,99 ms, gồm dò ngắn và replay |
| 20 warm scramble, seed 2026 | 20/20 replay solved |
| Warm p50 / p95 | 40,56 / 103,99 ms |
| Số lần mở bảng trong cold + warm | 1, tái sử dụng RAM |
| Hủy trong lúc mở asset rồi thử lại | PASS, trở về Idle và lời giải retry đúng |

Đây là thời gian trực tiếp trong solver, khác với thời gian từ thao tác adb đến checkpoint của smoke UI. Không so sánh trực tiếp với số 22,7 giây của lượt UI trung gian. Nhiễu tải máy ảo và việc chạy APK debug vẫn ảnh hưởng phép đo, 20 trường hợp không thay thế corpus thiết bị thật.

Lệnh tái lập runner sau khi build hai APK và cài lên thiết bị QA.

```sh
./gradlew :app:assembleDebug :app:assembleDebugAndroidTest --offline
adb -s emulator-5554 install -r app/build/outputs/apk/debug/app-debug.apk
adb -s emulator-5554 install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb -s emulator-5554 shell am instrument -w vn.autocube.test/vn.autocube.SolverSmokeInstrumentation
```

Build androidTest và lint cũng pass. Thời gian đo không phải lời hứa tốc độ trên điện thoại người dùng.

## Giới hạn và phần tiếp theo

Chưa benchmark trên điện thoại thật, chưa đo peak memory hoặc nhiệt. Không coi thời gian JVM/emulator là kết quả thiết bị tham chiếu. Không đổi pipeline camera trong task này. 3D tương tác và chế độ giải nhanh là task tiếp theo, chưa triển khai ở đây.

## Bàn giao

Mã solver trong core/solver, asset trong app/src/main/assets, giao diện chờ trong SolvingScreen.kt. APK tại app/build/outputs/apk/debug/app-debug.apk. Báo cáo mỗi task nằm trong [mục lục](README.md), báo cáo Smart Recovery được giữ riêng.
