# AutoCube

Ứng dụng Android giúp người dùng giải Rubik 3×3 đang cầm trên tay: quét 6 mặt, kiểm tra màu, tính lời giải offline và làm theo hướng dẫn 3D từng bước.

**Trạng thái:** đang triển khai bản alpha quét camera và nhập màu thủ công; xem [tiến độ và giới hạn](docs/IMPLEMENTATION_STATUS.md). Scope MVP được người dùng chọn ngày 10/12/2026: người dùng xác nhận mỗi bước xoay. Tự nhận biết lần xoay qua camera thuộc giai đoạn sau.

| Tài liệu | Nội dung |
| --- | --- |
| [Trạng thái triển khai](docs/IMPLEMENTATION_STATUS.md) | Tính năng đã code, kết quả kiểm tra và giới hạn bản alpha |
| [Hoàn thiện trải nghiệm](docs/EXPERIENCE_POLISH.md) | Home, đối chiếu khi phục hồi, kiểm tra màu và cài đặt rung/chuyển động |
| [Hướng dẫn 3D](docs/GUIDE_UI.md) | Orbit, zoom, mũi tên và xem trước công thức |
| [Tối ưu solver](docs/SOLVER_OPTIMIZATION.md) | Tìm nhanh trạng thái gần solved và bảng offline |
| [Smart Recovery](docs/SMART_RECOVERY.md) | Giữ phiên khi quét lại, tiếp tục phiên và xem bước trước |
| [Báo cáo theo task](docs/report/README.md) | Kết quả, kiểm thử và giới hạn của từng task |
| [Smart Scan](docs/SMART_SCAN.md) | Kiểm tra chất lượng camera, tự chụp tùy chọn và chuyển mặt 3D |
| [Scope](docs/SCOPE.md) | Người dùng, phạm vi MVP, tiêu chí phát hành |
| [Product specs](docs/SPEC.md) | Luồng, quy tắc Rubik, trạng thái và acceptance criteria |
| [Thiết kế](docs/DESIGN.md) | Màn hình, wireframe, màu sắc, tương tác, accessibility |
| [UI/UX implementation guide](docs/UI_UX_DESIGN.md) | Chuẩn mint, token light/dark, typography, component, layout và nội dung từng màn |
| [Kiến trúc](docs/ARCHITECTURE.md) | Stack, module, data contracts, camera, solver và lưu phiên |
| [Kế hoạch triển khai](docs/ROADMAP.md) | Mốc triển khai, thử nghiệm kỹ thuật, checklist kiểm thử |
| [AGENTS.md](AGENTS.md) | Quy tắc dành cho coding agent làm việc trong repo |

Quyết định nền tảng: native Kotlin + Jetpack Compose, CameraX, xử lý trên thiết bị, solver 3×3 qua adapter. Bản alpha dùng solver two-phase viết trong dự án và dependency đã khóa trong version catalog; gate chất lượng trên thiết bị vẫn nằm trong roadmap.


## Chạy dự án

Yêu cầu JDK 17, Android SDK platform 36 và build-tools 35.0.0. Mở repo bằng Android Studio hoặc đặt `sdk.dir` trong `local.properties` (file này không commit). Gradle wrapper dùng 8.13; AGP 8.13.0, Kotlin 2.2.20 và Compose BOM 2025.10.00 được khóa trong version catalog.

```sh
./gradlew :app:testDebugUnitTest :core:cube:test :core:solver:test :core:vision:testDebugUnitTest
./gradlew :app:assembleDebug :app:lintDebug
```

APK debug: `app/build/outputs/apk/debug/app-debug.apk`. Hướng mặc định có tâm trắng trên và xanh lá trước. Khi chuẩn bị quét có thể chọn một trong 24 hướng cầm của khối có bố trí màu chuẩn. Chất lượng camera cần được kiểm chứng trên máy thật.

Môi trường đã tải toolchain cục bộ có thể dùng:

```sh
export JAVA_HOME="$PWD/.tools/jdk-x64/Contents/Home"
export GRADLE_USER_HOME="$PWD/.tools/gradle-home"
./gradlew :app:assembleDebug
```

`.tools/` và đường dẫn SDK riêng của máy được bỏ qua bởi Git. App không có quyền mạng và không cần tải model/tables khi dùng; bảng tìm kiếm được đóng gói sẵn, kiểm tra checksum khi nạp. Nếu lỗi asset, app có thể tạo lại trên CPU nền. Nguồn gốc tại [licenses/SolverTables.md](licenses/SolverTables.md).

Ảnh UI chạy trên emulator: [Home sáng](docs/screenshots/home-light.png), [Home tối](docs/screenshots/home-dark.png), [Guide](docs/screenshots/guide-light.png).

Benchmark JVM dùng `./gradlew :core:solver:benchmark -Pcorpus=1000`. Tái tạo asset bằng `./gradlew :core:solver:generateTables` rồi chạy unit test để kiểm tra digest và tính tương đương. Kết quả từng task được lưu trong [docs/report/](docs/report/README.md).

Bài đo trực tiếp trong Android có runner `vn.autocube.SolverSmokeInstrumentation` trong APK androidTest. Lệnh và kết quả nằm trong [báo cáo solver](docs/report/2026-12-12-solver-optimization.md). Runner không được đóng gói vào APK ứng dụng.
