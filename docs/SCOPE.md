# AutoCube — Scope MVP

Ngày: 10/12/2026. Trạng thái: baseline để triển khai, chưa phải kết quả benchmark.

## Mục tiêu

Giúp người mới giải một khối Rubik 3×3 đã xáo trộn mà không cần học công thức trước. Người dùng đưa từng mặt vào camera, sửa nhận diện nếu cần, rồi làm theo từng động tác có minh họa.

“Live” trong MVP nghĩa là preview camera và phản hồi nhận diện trong lúc quét, sau đó hướng dẫn tương tác theo khối vừa quét. Trong quá trình giải, người dùng tự xác nhận đã xoay. Nhận biết tự động từng động tác là hướng phát triển tiếp theo, không phải cam kết MVP.

## Người dùng và điều kiện hỗ trợ

- Người mới, có Rubik 3×3 vật lý, biết xoay từng lớp nhưng chưa biết giải.
- Khối tiêu chuẩn, 6 màu phân biệt, tâm cố định, sticker hoặc stickerless; không hỗ trợ picture cube, mirror cube, màu trong suốt/kim loại hoặc tâm có hướng.
- Camera sau, ánh sáng trong nhà đủ rõ, người dùng có thể đặt điện thoại trên giá hoặc bàn để rảnh hai tay.
- Khi quét chỉ xoay **toàn khối** theo hướng dẫn, không xoay từng lớp giữa các lần chụp.
- MVP hỗ trợ tiếng Việt, hoạt động offline sau cài đặt, không yêu cầu tài khoản.

## Phạm vi

| Ưu tiên | Tính năng | Ranh giới |
| --- | --- | --- |
| P0 | Quét 6 mặt bằng camera | [Smart Scan](SMART_SCAN.md), hoạt ảnh đổi mặt, chụp tay hoặc tự chụp tùy chọn và xác nhận từng mặt |
| P0 | Nhập/sửa màu | Sửa từng ô, nhập toàn khối khi camera không khả dụng |
| P0 | Kiểm tra trạng thái | Màu, tâm, cubie, orientation và parity |
| P0 | Giải offline | Solver two-phase qua adapter; kiểm chứng lời giải bằng replay |
| P0 | Hướng dẫn | Mô hình 3D, mũi tên, lời giải thích tiếng Việt, ký hiệu tùy chọn |
| P0 | Điều khiển tiến độ | Xem lại, xác nhận bước, tạm dừng, tiếp tục phiên gần nhất. Khi làm theo toàn bộ chuỗi, cho xác nhận khối thật đã giải để kết thúc trực tiếp |
| P0 | Phục hồi lỗi | Chụp lại mặt, căn lại hướng cầm, quét lại khối và tính lại |
| P0 | Hoàn tất | Người dùng xác nhận khối thật đã giải; phân biệt với hết danh sách bước |
| P1 | Tiện ích | Âm thanh đọc bước, lịch sử nhiều phiên, xuất lời giải |
| Sau MVP | Camera theo dõi lần xoay | Thử nghiệm riêng về orientation, che khuất, sai bước, độ tin cậy |
| Ngoài bản đầu | Khác | 2×2/4×4, timer thi đấu, CFOP course, smart cube Bluetooth, AR bám khối, iOS, cloud |

## Tiêu chí thành công và phát hành

Các số dưới là mục tiêu kỹ thuật/sản phẩm cần đo, không phải số đã đạt. Bộ thiết bị tham chiếu và corpus được khóa ở M0.

- 100% lời giải **được trả về thành công** phải replay ra solved. Timeout là kết quả lỗi có thể thử lại, không được hiển thị lời giải chưa kiểm chứng.
- Trên 1.000 scramble hợp lệ có seed: ≥99% solve trong hard timeout 10 giây; p95 warm solve ≤3 giây trên máy tham chiếu. Đo cold initialization riêng, mục tiêu ≤10 giây.
- Trong corpus quét có ground truth: ≥90% lượt quét đủ 6 mặt đúng toàn bộ trước sửa tay ở điều kiện hỗ trợ; báo cáo thêm số ô sai và số lần quét lại, không chỉ accuracy theo ô.
- Thử với 10 người mới: ít nhất 8 người hoàn tất một lượt giải trong 15 phút sau hướng dẫn ban đầu, không cần người hỗ trợ; ghi nhận thất bại về quét, orientation, thao tác riêng.
- Offline từ lần mở đầu tiên; khởi động/solve không phụ thuộc tải model hoặc tables qua mạng.
- Từ chối camera vẫn nhập màu và giải được. Background/process recreation không làm mất bước đã xác nhận.
- Không có lỗi blocker trong checklist M5; hỗ trợ talkback cho điều khiển và sửa màu.

## Giả định và quyết định còn mở

Đã chốt với người dùng: MVP có xác nhận bước thủ công. Các quyết định còn lại là đề xuất kỹ thuật: tên AutoCube theo repo, minSdk 26, Kotlin/Compose, camera sau, offline, một phiên đang làm. M0 xác nhận thiết bị tối thiểu, implementation/license solver và cách render 3D. Chưa có ước lượng lịch cố định vì phần nhận diện và hướng quét cần thực nghiệm.
