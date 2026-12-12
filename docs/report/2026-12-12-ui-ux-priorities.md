# Ưu tiên UI/UX sau đợt nâng cấp hướng dẫn 3D

Ngày 12/12/2026 · Rà soát sản phẩm · Chưa triển khai các đề xuất

## Nên làm trước

Ưu tiên **giúp người dùng tự sửa bản quét ngay trên màn Kiểm tra 6 mặt**. Cả người dùng camera và người nhập tay đều đi qua màn này. Nếu dữ liệu chưa hợp lệ, người dùng phải tìm ra cách sửa mới có thể bắt đầu giải. Đây là lý do xếp ưu tiên, chưa có số liệu về tần suất gặp lỗi.

## Những điểm dễ làm người dùng mất phương hướng

| Tình huống | Hành vi hiện tại | Hệ quả có thể gặp |
| --- | --- | --- |
| Đã lưu cả 6 mặt nhưng còn ô trống | [ScanPlan.merge](../../core/vision/src/main/kotlin/vn/autocube/vision/ScanPlan.kt) phân loại lại mẫu theo đủ 6 tâm. Ô chưa chắc có thể trở thành `?`. [ReviewScreen](../../app/src/main/kotlin/vn/autocube/ui/ReviewScreen.kt) đếm ô thiếu, khi mở mặt luôn chọn ô đầu tiên. | Người dùng phải dò từng mặt dù app biết vị trí còn thiếu. |
| Đủ 54 ô nhưng màu sai | Nút tìm lời giải bật khi đã điền đủ và app rảnh. [AppViewModel.solve](../../app/src/main/kotlin/vn/autocube/AppViewModel.kt) vẫn chặn dữ liệu sai trước solver, nhưng hiển thị cùng một thông báo cho cả 7 loại lỗi của [CubeValidator](../../core/cube/src/main/kotlin/vn/autocube/cube/Validation.kt). | Người dùng phải tự suy ra cần đếm lại màu hay kiểm tra hướng cầm. |
| Cần quét lại mặt Sau | Nút quét lại đi qua Setup. Khi đủ tâm, `beginScan()` chọn mặt Trước. Người dùng có thể đổi mặt bằng thanh chọn. | Phải chọn lại mặt dù vừa xác định được nơi muốn sửa. |
| Xem trước bước xa | [Ảnh bước 22/25](../screenshots/guide-small-back-face.png) vẫn hiện các bước 1–4. [UpcomingMoves](../../app/src/main/kotlin/vn/autocube/ui/UpcomingMoves.kt) lấy mốc từ số bước đã xác nhận. | Khó xem tiếp bước 23. Mũi tên quay lại trên thanh tiêu đề còn đưa về Home trong khi Back hệ thống trở về bước hiện tại. |
| Tiếp tục quét sau một mặt | [HomeScreen](../../app/src/main/kotlin/vn/autocube/ui/HomeScreen.kt) đếm cả 6 tâm có sẵn trong bản nháp. Một mặt đủ 9 ô có thể hiện 14/54 ô đã lưu. | Khó đối chiếu với bộ đếm 1/6 ở màn quét. |

## Đợt 1 · Sửa màu ngay tại màn kiểm tra

Giữ sơ đồ 6 mặt làm nội dung chính. Dùng một dòng hướng dẫn cạnh sơ đồ và một nút chính cố định phía dưới. Chỉ mở chi tiết khi cần. Tên màu lấy theo hướng cầm hiện tại.

| Trạng thái | Nội dung gợi ý | Thao tác chính |
| --- | --- | --- |
| Biết ô còn thiếu | “Mặt Sau còn 2 ô cần kiểm tra” | **Kiểm tra 2 ô** mở đúng mặt và chọn ô đầu tiên còn thiếu. Sau khi chọn màu, chuyển đến ô cần kiểm tra tiếp theo. |
| Đã đủ ô, sai số lượng | “Đỏ thừa 1 ô · Cam thiếu 1 ô” | **Xem các ô đỏ** lọc các mặt có ô đỏ ngoài tâm để đối chiếu với khối. Không mặc định ô đỏ nào sai. |
| Cạnh hoặc góc không hợp lệ | “Kiểm tra lại màu ở các mặt của viên này” | Chỉ khoanh nhóm ô khi bộ kiểm tra trả được vị trí liên quan. Bản hiện tại chỉ trả mã lỗi. |
| Chưa xác định được vị trí | “Kiểm tra hướng cạnh trên của từng mặt” | **Kiểm tra hướng** cho xem trước khi xoay dữ liệu 90° và có thể hủy. Không tự xoay hoặc gán lỗi cho một ô. |
| Đủ ô và hợp lệ | “Đã kiểm tra 6 mặt” | **Tìm lời giải**. Giữ bước kiểm tra cuối cùng trước khi gọi solver. |

Từ màn sửa mặt, cho phép **Quét lại mặt Sau** với đúng tâm và màu cạnh trên. Hủy hoặc từ chối quyền phải quay lại bản nháp đang sửa. Khi lưu, giữ các chỉnh sửa tay ở mặt khác. Nếu việc phân loại lại theo tâm mới làm đổi màu ở mặt khác, hiển thị phần thay đổi để đối chiếu trước khi giải.

Nên chia thành hai phần để sớm có bản dùng thử. Phần đầu dùng dữ liệu đã có để dẫn đến ô thiếu, báo lệch màu, giải thích lỗi toàn khối và chỉ bật nút giải khi hợp lệ. Phần tiếp theo bổ sung quét lại đúng mặt, xem trước xoay 90° và vị trí nhóm cạnh/góc nếu có bằng chứng. Các yêu cầu gốc ở [FR-03 và FR-04](../SPEC.md) và [thiết kế Review](../UI_UX_DESIGN.md).

## Hai thay đổi nhỏ tiếp theo

1. **Xem trước liên tục trong Guide.** Khi xem 22/25, thanh bước hiển thị 22–25 và đánh dấu 22. Thanh tiến độ vẫn theo số bước đã xác nhận. Mở bảng toàn bộ sẽ cuộn tới bước đang xem. Cả hai nút quay lại đều trở về bước đang làm. Giữ ẩn nút “Đã xoay” trong chế độ xem trước.
2. **Tiếp tục đúng chỗ từ Home.** Dùng “Đã quét 1/6 mặt” cho phiên camera, số ô ngoài tâm đã nhập cho phiên thủ công và số bước đã xác nhận khi đang giải. Khi có phiên lưu, ưu tiên hiển thị nút tiếp tục phía trên mô hình trang trí. Với phiên nhập kết hợp, phân biệt mặt đã quét với ô được điền tay.

## Cách xác minh khi triển khai

- Dùng các bản quét mẫu thiếu ô, thừa đỏ thiếu cam, đủ số màu nhưng sai cấu trúc, và hợp lệ. Thử thêm hướng cầm khác mặc định. Kiểm tra chỉ dữ liệu hợp lệ mới gọi solver và không có màu nào tự được sửa để ép đủ số lượng.
- Quét lại mặt Sau, hủy giữa chừng, từ chối quyền và thử lưu thành công. So sánh bản nháp cùng các ô sửa tay trước và sau. Thử trên điện thoại với Rubik thật.
- Trên màn 360×640dp, chữ 200% và TalkBack, kiểm tra có thể tìm ô thiếu bằng tên mặt, hàng, cột và trạng thái. Dùng dấu hỏi hoặc viền kèm chữ để tránh phụ thuộc riêng vào màu.
- Cho người mới thử sửa một bản quét có lỗi. Ghi thời gian từ lúc mở Review đến lúc hợp lệ, số lần mở nhầm mặt và số người cần trợ giúp. Đối chiếu với bản cũ bằng các tình huống tương đương. Mục tiêu toàn luồng trong [SCOPE](../SCOPE.md) là ít nhất 8/10 người mới hoàn thành trong 15 phút.

## Phạm vi rà soát

Đã đối chiếu tài liệu, mã nguồn và ảnh emulator có sẵn của [Home](../screenshots/home-light.png), [xác nhận mặt](../screenshots/scan-confirmation.png) và [Guide](../screenshots/guide-normal.png). Chưa có ảnh Review lỗi trong bộ ảnh hiện tại, nên nhận định về màn đó dựa trên mã nguồn. Đợt này chỉ thêm báo cáo và cập nhật mục lục. Không thay đổi ứng dụng, không chạy lại build hay kiểm thử thiết bị. Chưa có dữ liệu người dùng để định lượng mức cải thiện.
