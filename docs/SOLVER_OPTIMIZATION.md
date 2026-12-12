# Tối ưu solver offline

Thiết kế 12/12/2026. Bổ sung FR-05, giữ kiểm chứng lời giải bằng replay.

## Mục tiêu và phạm vi

Giảm thời gian chuẩn bị và lời giải thừa cho khối gần hoàn thành. Không cam kết lời giải tối ưu toàn cục. Không đổi permutation engine hoặc tiến độ vật lý. Mỗi lời giải vẫn được replay ra solved trước khi tạo session.

## Tìm nhanh trạng thái gần solved

Giữ một bảng ngược nhỏ của các trạng thái cách solved tối đa hai nước. Từ đầu vào, duyệt tối đa hai nước để tìm điểm gặp. Bao phủ trạng thái có lời giải trong tối đa bốn nước, tính nước 180° là một bước. So sánh cả permutation và orientation của mọi cubie. Bảng này sinh trong RAM và dùng lại. Có kiểm tra hủy và deadline trong khi dò. Khối solved trả chuỗi rỗng.

Nếu không có kết quả trong phạm vi này, chuyển sang bộ giải two-phase hiện tại. Hai nhánh đều kiểm chứng bằng cube engine. Giới hạn tìm nhanh hữu hạn giúp tránh mở rộng tìm kiếm toàn cục làm chậm khối xáo trộn dài.

## Bảng tìm kiếm đóng gói

Asset solver-tables-v1.acb được sinh từ code AutoCube. Chứa sáu bảng chuyển và bốn bảng pruning. Bộ đệm nằm ngoài luồng checksum để digest xử lý theo block, tránh gọi provider một lần cho từng byte khi đọc số nguyên. Parser kiểm tra magic, version, kích thước cố định, phạm vi tọa độ, EOF và SHA-256 payload giải nén. Dữ liệu sai hoặc không đọc được thì tạo lại offline. Hủy không bị coi là lỗi asset và không khởi tạo lại sau hủy.

Lệnh tái tạo là ./gradlew :core:solver:generateTables. Unit test so sánh từng phần tử và byte của asset với bảng sinh mới. Nguồn gốc được ghi ở licenses/SolverTables.md. Tradeoff là tăng kích thước APK khoảng kích thước asset 2,44 MB để tránh tạo bảng trên CPU điện thoại. Bộ nhớ bảng runtime vẫn cần khoảng 7,6 MB cho payload arrays, chưa kể overhead JVM/Android.

## Phản hồi UI

Solver xuất trạng thái Preparing, Searching và Idle. App hiển thị màn chờ có thể hủy, phân biệt chuẩn bị với tìm lời giải. Không hiển thị phần trăm không đo được. Bộ giải chạy trên dispatcher nền. Hard timeout tìm kiếm mặc định 10 giây sau chuẩn bị, đo chuẩn bị riêng. Nhánh tìm nhanh dùng cùng ngân sách tìm kiếm trước chuẩn bị.

## Đo và kiểm thử

Đo trước/sau trên cùng seed 2026 với 1.000 scramble dài 25 nước. Ghi thời gian cold fixture, chuẩn bị bằng sinh mới và đọc asset, latency warm p50/p95/max, độ dài và số failure. JVM không đại diện Android. Smoke emulator ở airplane mode, kiểm tra fixture R, khối dài, hủy, không trả lời giải muộn và không tăng confirmed.

Báo cáo kết quả tại [báo cáo task](report/2026-12-12-solver-optimization.md).
