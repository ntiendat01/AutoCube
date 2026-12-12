# AutoCube — hướng dẫn coding agent

## Bối cảnh và tài liệu

AutoCube là app Android native giải Rubik vật lý 3×3. Đọc `docs/SCOPE.md`, `docs/SPEC.md`, `docs/DESIGN.md`, `docs/UI_UX_DESIGN.md`, `docs/ARCHITECTURE.md` và mốc liên quan trong `docs/ROADMAP.md` trước khi triển khai.

Repo đã có Android scaffold, cube engine, solver, CameraX scan và luồng nhập màu alpha. Đọc `docs/IMPLEMENTATION_STATUS.md` để biết giới hạn hiện tại. Không mô tả camera, test thiết bị hoặc tính năng chưa tồn tại là đã hoàn thành. Lệnh build/test và môi trường nằm trong README.

MVP đã chốt: quét 6 mặt → người dùng sửa/xác nhận → validate → solve offline → hướng dẫn 3D → xác nhận từng bước. Không tự mở rộng sang theo dõi động tác camera, tài khoản, backend, quảng cáo hay loại cube khác nếu task không yêu cầu.

## Nguyên tắc triển khai

- Kotlin, Compose, Material 3; state bất biến, ViewModel + StateFlow, sự kiện một chiều. Giữ domain Rubik là Kotlin/JVM thuần.
- Dùng cấu trúc module trong kiến trúc làm baseline; tạo abstraction ở ranh giới camera/solver/storage, tránh framework hoặc module chưa có nhu cầu.
- Face order chuẩn `URFDLB`; chiều xoay nhìn thẳng vào mặt đang xoay. Màu vật lý và định danh mặt là hai kiểu khác nhau.
- Một engine duy nhất áp dụng permutation cho cả validator, replay và animation target. Renderer không là nguồn chân lý về cube state.
- Mọi lời giải phải được replay từ trạng thái đầu và chứng minh solved trước khi hiển thị. Không hứa lời giải tối ưu.
- `confirmedMoveCount` chỉ đổi khi có xác nhận rõ ràng. Animation, quay lại màn hình và replay demo không được tự tăng tiến độ.
- Tách `predictedState` khỏi dữ liệu quan sát. Bấm xác nhận là lời khai của người dùng, không phải camera đã xác minh.
- Sai hướng/thiếu dữ liệu phải yêu cầu sửa hoặc quét lại. Không đoán các mặt khuất, tự sửa màu để ép trạng thái hợp lệ, hay chọn ngẫu nhiên một nghiệm orientation.
- Camera lifecycle theo màn hình; đóng mọi ImageProxy trong finally; không chạy solver hoặc vision nặng trên main thread.
- Ảnh/video chỉ ở RAM trong MVP. Không log frame, không thêm upload/analytics hoặc quyền không phục vụ scope. Lưu session ở app-private storage.
- Chuỗi UI vào resources; tiếng Việt là ngôn ngữ đầu tiên. Nút tối thiểu 48dp; màu cube cố định, theme ứng dụng không đổi màu sticker.
- Chuẩn UI là `docs/UI_UX_DESIGN.md`: mint thiên xanh dương `#80DED9`, CTA chữ tối, Be Vietnam Pro, semantic tokens light/dark. Giữ theme mint mặc định; không tự bật dynamic color. Text action trên nền sáng dùng secondary đậm, không dùng primary mint nhạt.
- Đọc và ghi rõ license của code solver, tables, thư viện hoặc asset trước khi đưa vào repo; chọn implementation phù hợp kế hoạch phân phối. Không xem mô tả thuật toán là giấy phép cho mã nguồn.
- Phiên bản Android/Gradle/Kotlin/Compose phải tương thích, khóa trong version catalog khi scaffold; xác minh từ tài liệu chính thức tại thời điểm đó.
- Viết code gọn gàng, dễ đọc. Mỗi file không được vượt quá 350 dòng.

## Workflow và kiểm thử

1. Đọc trạng thái repo, chỉ sửa phạm vi task và giữ thay đổi của người dùng.
2. Nếu đổi hành vi sản phẩm hoặc contract, cập nhật tài liệu liên quan trong cùng thay đổi; ghi tradeoff của quyết định kiến trúc mới.
3. Thay đổi cube engine cần test permutation, inverse, validity và fixture độc lập. Thay đổi session cần test resume/duplicate event. Camera cần kiểm tra thiết bị thật.
4. Khi Gradle đã tồn tại: chạy unit test của module bị ảnh hưởng; với app chạy lint và assemble debug. UI/camera thay đổi cần chạy smoke test trên emulator hoặc máy thật tương ứng. Ghi rõ phần không chạy được và lý do.
5. Không dùng snapshot tự sinh từ cùng implementation làm bằng chứng duy nhất cho tính đúng của phép xoay.
6. Mỗi task có một báo cáo riêng trong `docs/report/YYYY-MM-DD-ten-task.md`. Ghi mục tiêu, thay đổi, kiểm thử thực tế, giới hạn và phần còn lại. Cập nhật mục lục `docs/report/README.md`, giữ báo cáo các task trước, không ghi đè bằng báo cáo task mới. Tổng kết thay đổi, bằng chứng kiểm thử và hạn chế thực tế. Không commit/push/release trừ khi task yêu cầu.

## Definition of done

Hành vi đáp ứng acceptance criteria tương ứng; lỗi và recovery có đường đi; tests phù hợp đã pass; docs nhất quán; không có solver/camera blocking UI; không báo đã giải vật lý chỉ vì animation đã chạy xong.
