# Hoàn thiện trải nghiệm · Đợt 2

Thiết kế 15/12/2026, triển khai sau [Guide đợt 1](report/2026-12-14-guide-dot-1.md).

## Home và tiếp tục

Ở màn dọc, thông tin phiên đặt trước mô hình trang trí. Tiếp tục và Quét khối mới nằm trong thanh cố định dưới màn. Ở màn ngang đủ rộng, Home chia thông tin và hành động thành hai cột gọn, không vẽ khối trang trí để dành chỗ cho tiến độ. Tiến độ giải dùng số nước đã xác nhận, đi kèm nước cần làm tiếp. Đã hết chuỗi thì nhắc kiểm tra khối thật. Không lấy hoạt ảnh làm tiến độ.

Với camera, dùng số mặt có mẫu tâm đã lưu trên sáu mặt. Bản nháp nhập tay dùng số ô ngoài tâm trên 48. Mọi bản nháp cho biết số ô còn thiếu khi cần. Vì vậy một mặt quét đủ sẽ hiển thị 1/6 mặt và còn 40 ô, không thành 14/54. Phiên kết hợp vẫn đếm riêng số mặt có mẫu quét và ô còn thiếu.

Tiếp tục phiên giải đi qua Align và câu hỏi đã xoay thêm hay chưa. Bản quét dở đi qua Setup nhắc hướng cầm, rồi chọn mặt còn thiếu đầu tiên theo F/R/B/L/U/D. Nhập tay mở Review. Phiên dự phòng của recovery vẫn giữ và có đường khôi phục sau xác nhận.

## Phục hồi

Chọn So sánh trạng thái mở toàn màn hình với hai màu tâm, sáu nút chọn mặt, kéo/zoom và về hướng chuẩn. Theo bước đã lưu là predicted hiện tại. Sau nước tiếp theo là kết quả engine khi áp dụng nước đang chờ. Hai hình giữ chung camera. Những ô đổi màu có chấm và viền mint trên hình sau.

Các lựa chọn Căn lại hướng và Quét lại luôn có trong phần nội dung cuộn. Đóng và Back không thay tiến độ. Xác nhận nhầm vẫn hỏi đã xoay khối thật hay chưa trước khi lùi một bước. Không chắc thì quét lại, giữ phiên cũ làm dự phòng.

App không tự xác định người dùng xoay sai mặt hoặc tự hướng dẫn xoay ngược khi thiếu quan sát.

## Kiểm tra màu

Giữ lưới từng mặt vuông, đặt tên mặt và số ô thiếu bên dưới. Không dành chiều cao cố định cho cả lưới lẫn nhãn lỗi. Các thẻ có vùng chạm tối thiểu 48dp và mô tả tên mặt, số ô thiếu.

Editor giới hạn lưới rộng 320dp, mỗi ô ít nhất 64dp. Có nhãn hàng/cột và màu ô đang chọn, nút Ô thiếu tiếp theo quay vòng trong mặt. Điền một ô vẫn tự chọn ô thiếu tiếp theo. Không tự sửa các ô đã có màu. Giữ preview xoay dữ liệu và quét lại đúng mặt.

## Rung và chuyển động

Nút Tùy chỉnh trải nghiệm có ở thanh trên các màn, gồm cả Guide.

| Tùy chọn | Mặc định và hành vi |
| --- | --- |
| Rung phản hồi | Bật. Phát phản hồi hệ thống sau khi lưu mặt hoặc xác nhận nước thành công. Lỗi ghi, callback cũ, xem trước và khôi phục phiên không phát rung. Hệ điều hành có thể tắt rung. |
| Giảm chuyển động | Tắt. Khi bật, phát lại đổi giữa hình trước/sau, đổi góc bằng nút không có hoạt ảnh. Chuyển mặt quét hiển thị hình đích và chờ Đã đổi mặt. Luôn tôn trọng tắt hoạt ảnh hệ thống. |
| Minh họa chậm | Tắt. Bật dùng 1500ms, tắt 900ms. Chọn tốc độ trong Guide cũng lưu vào cùng cài đặt. |

Cài đặt lưu riêng trong app-private SharedPreferences, không thay định dạng checkpoint. ViewModel giữ bản bất biến qua StateFlow. Chọn cách lưu này để dùng hạ tầng sẵn có cho ba giá trị boolean. Nếu mở rộng cấu hình hoặc cần xử lý lỗi ghi riêng, có thể chuyển sang kho cấu hình khác qua ranh giới này.

## Xác minh

- Unit test tiến độ camera, nhập tay và kết hợp, tiếp tục phiên, phản hồi sau commit thành công, lỗi ghi và sự kiện lặp.
- Máy ảo kiểm tra tiếp tục, lưu cài đặt qua Activity/ViewModel mới, phát lại tĩnh không tăng tiến độ, so sánh giữ camera, xác nhận nhầm, sửa hai ô thiếu và tiếp tục bản quét dở.
- Chữ 200%, màn thấp, màn ngang và light/dark theo điều kiện môi trường. Kiểm tra rung thật, camera và khả năng hiểu hướng trên Rubik vật lý cần thiết bị thật.
