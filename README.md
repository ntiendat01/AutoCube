# AutoCube

Ứng dụng Android giúp người dùng giải Rubik 3×3 đang cầm trên tay: quét 6 mặt, kiểm tra màu, tính lời giải offline và làm theo hướng dẫn 3D từng bước.

**Trạng thái:** đã có bộ đặc tả; chưa triển khai app. Scope MVP được người dùng chọn ngày 10/12/2026: người dùng xác nhận mỗi bước xoay. Tự nhận biết lần xoay qua camera thuộc giai đoạn sau.

| Tài liệu | Nội dung |
| --- | --- |
| [Scope](docs/SCOPE.md) | Người dùng, phạm vi MVP, tiêu chí phát hành |
| [Product specs](docs/SPEC.md) | Luồng, quy tắc Rubik, trạng thái và acceptance criteria |
| [Thiết kế](docs/DESIGN.md) | Màn hình, wireframe, màu sắc, tương tác, accessibility |
| [UI/UX implementation guide](docs/UI_UX_DESIGN.md) | Chuẩn mint, token light/dark, typography, component, layout và nội dung từng màn |
| [Kiến trúc](docs/ARCHITECTURE.md) | Stack, module, data contracts, camera, solver và lưu phiên |
| [Kế hoạch triển khai](docs/ROADMAP.md) | Mốc triển khai, thử nghiệm kỹ thuật, checklist kiểm thử |
| [AGENTS.md](AGENTS.md) | Quy tắc dành cho coding agent làm việc trong repo |

Quyết định nền tảng: native Kotlin + Jetpack Compose, CameraX, xử lý trên thiết bị, solver 3×3 qua adapter. Chưa chọn thư viện solver cụ thể hoặc khóa phiên bản dependency; các việc đó nằm ở mốc thử nghiệm kỹ thuật.
