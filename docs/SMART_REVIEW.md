# Smart Review và quét lại đúng mặt

Thiết kế và triển khai ngày 12/12/2026. Giữ sơ đồ U / L-F-R-B / D, theme mint và nút Tìm lời giải cố định. Nội dung cuộn cho màn thấp và font lớn.

## Kiểm tra bản nháp

ReviewAnalysis nhận chuỗi 54 ô và trả vị trí thiếu, số lượng từng Face logic và CubeIssue từ validator hiện có. Màu hiển thị lấy theo ColorScheme. Kết quả được tính lại khi draft đổi, không lưu một bản validation riêng vào disk.

Ô thiếu hiện dấu hỏi. Nút Kiểm tra ô còn thiếu mở đúng mặt và chọn ô thiếu đầu tiên. Sau mỗi lần lưu màu, editor chọn ô thiếu tiếp theo trong cùng mặt. Hoàn tất mặt và quay về Review để kiểm tra mặt tiếp theo.

Màu thừa/thiếu hiển thị tên màu và độ lệch so với 9. Chọn màu thừa tô viền các ô mang màu đó trong net, rồi chạm mặt để đối chiếu. Đây là tập ô cần kiểm tra, chưa kết luận ô nào sai. Editor ưu tiên ô thiếu, sau đó đến ô thuộc màu đang đối chiếu. Tâm khóa.

Mỗi CubeIssue có thông báo riêng. Validator chỉ trả loại lỗi nên lỗi cạnh/góc, twist, flip và parity dùng hướng dẫn toàn khối, chưa khoanh một viên cụ thể. Chỉ bật Tìm lời giải khi đủ ô và hợp lệ. ViewModel vẫn validate ngay trước khi gọi solver.

## Xoay dữ liệu

Editor mở dialog hiển thị kết quả xoay 90° với thông báo phân biệt thao tác dữ liệu. Hủy giữ nguyên draft. Lưu hướng mặt áp dụng cùng permutation 2D cho nhãn và mẫu màu đã có. Chưa thêm undo lịch sử cho editor.

## Quét lại một mặt

Từ editor, Quét lại mặt Sau mở trực tiếp Scan với face B và scheme hiện tại. Khóa thanh đổi mặt trong lượt này. Tâm và cạnh trên dùng cùng ScanPlan với quét ban đầu. Camera vẫn yêu cầu tâm đúng và người dùng xác nhận màu trước khi lưu.

rescanFace chỉ là route trong RAM. Trước khi lưu thành công, checkpoint không đổi. Back, Hủy quét lại, chuyển nhập tay hoặc từ chối quyền đều có đường về Review. Process death phục hồi bản nháp đã lưu theo luồng resume hiện có.

Khi lưu, thay đúng 9 nhãn và mẫu của mặt được chọn. Không gọi merge để phân loại lại các mặt khác trong lượt quét lại đơn lẻ. Quyết định này giữ các mặt và chỉnh sửa đã được kiểm tra ổn định. Nếu các mặt khác sai, người dùng sửa hoặc quét lại chúng một cách rõ ràng. Quét đủ 6 mặt lần đầu vẫn dùng phân loại lại theo đủ tâm như trước.

Lưu lỗi giữ route và checkpoint cũ, cho bấm lưu lại. Bỏ callback sai mặt hoặc callback đến sau khi đã trở về Review. Không cho quét lẻ thay một phần trạng thái của lời giải đang hoạt động, luồng Smart Recovery vẫn giữ vai trò quét lại trạng thái vật lý trong lúc giải.

## Xác minh

Unit test phân biệt thiếu, lệch count, EdgeFlip và hợp lệ. Test ViewModel chặn solver với input sai, chọn đúng mặt, Back, reload, bảo toàn scheme, bảo toàn 45 ô/mẫu còn lại, thử lại sau save lỗi và callback lặp. Smoke emulator kiểm tra sửa liên tiếp hai ô, preview rotation, hủy và trở về Review với nút giải hợp lệ. Camera với Rubik thật và TalkBack cần QA riêng.
