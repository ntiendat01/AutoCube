# Smart Recovery

Thiết kế ngày 12/12/2026, triển khai FR-06 và FR-07.

## Luồng người dùng

- “Khối không giống hình” mở các lựa chọn cầm sai hướng, xác nhận nhầm, so sánh trạng thái hoặc quét lại khối hiện tại.
- Xác nhận nhầm hỏi người dùng đã xoay khối thật ở bước vừa xác nhận chưa. “Chưa xoay” lùi đúng một bước và lưu. “Đã xoay” giữ tiến độ. Không chắc thì quét lại. Không hướng dẫn xoay ngược khối thật khi thiếu bằng chứng.
- So sánh có hình theo checkpoint và hình sau nước tiếp theo nếu còn nước. Hai hình dùng cùng hướng cầm và engine. Thao tác đổi hình không sửa phiên.
- Tiếp tục phiên, trở về từ nền và khôi phục phiên cũ đều qua Align. Hỏi có xoay thêm không, người dùng chọn chưa xoay thêm trước khi xác nhận hướng cầm. Đã xoay thêm hoặc không chắc thì quét lại. Mất tiến trình luôn hỏi lại.
- Xem bước trước từ Guide hoặc Check mở chế độ tham khảo. Có số bước đang xem và số bước đã xác nhận, chọn trước/sau, bước trước/sau và về bước hiện tại. Không có nút xác nhận xoay trên màn này. System Back cũng về màn xuất phát. Ra nền thì trở lại Align.

## Quét lại và lưu phiên

Một snapshot v3 chứa draft đang quét và previous có draft, samples, scheme, lời giải và checkpoint của phiên cũ. Hai phần ghi chung một AtomicFile. Đọc tương thích v1/v2 với previous rỗng. Chỉ lưu mẫu màu, không lưu ảnh.

Bắt đầu quét lại tạo draft trống, giữ hướng màu cũ và đặt phiên cũ trong previous. Nhập tay, quét thêm, lỗi validate, timeout, hủy solve và đóng app đều giữ previous. Khi solve thành công đã replay solved, commit lời giải mới với confirmed=0, revision lớn hơn phiên cũ, xóa previous trong cùng transaction.

Banner trong draft cho “Kiểm tra phiên trước”. Có xác nhận bỏ draft mới, sau đó phải kiểm tra khối thật và căn hướng mới được tiếp tục. Khôi phục giữ confirmed cũ, tăng revision để loại event cũ. Đây chỉ là phiên dự phòng trong recovery, không phải lịch sử nhiều phiên.

Lưu lỗi giữ state đã commit gần nhất và báo thử lại thao tác. Busy khóa sự kiện ghi lặp. Khi đã chuyển sang ghi lời giải thì thao tác hủy tìm kiếm kết thúc, tránh hủy giữa commit. Repository có thể thay bằng bản giả để test lỗi IO và request muộn.

## Giao diện

Giữ token mint và component sẵn có. Recovery dùng dialog cuộn, mỗi hành động tối thiểu 48dp. So sánh và tham khảo dùng cube compact, nhãn trạng thái và hai màu tâm. Resume đặt câu hỏi trước cube để người dùng nhìn thấy ngay. Không báo camera đã xác minh.

## Kiểm thử

Unit test ViewModel bằng repository và solver giả, gồm reload, restore, undo lặp, confirm lặp, xem lịch sử, pause, lỗi ghi, retry, timeout, lời giải sai và hủy solve. Smoke emulator cho snapshot cũ, snapshot v3, quét lại giữa chừng rồi force-stop, xác nhận nhầm và xem tham khảo. Test điện thoại thật và accessibility toàn bộ nằm trong gate M4.
