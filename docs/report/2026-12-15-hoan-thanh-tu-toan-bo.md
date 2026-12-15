# Hoàn thành từ bảng toàn bộ · 15/12/2026

## Mục tiêu và hành vi

Cho người dùng đã xoay theo toàn bộ chuỗi kết thúc phiên ngay, không phải xác nhận lần lượt từng nước.

- Bảng Toàn bộ ở Align và Guide có nút mint **Hoàn thành** cố định dưới lưới cuộn. Nút vẫn có khi mở bảng từ bước đang xem tham khảo.
- Chạm nút mở câu hỏi **Khối Rubik đã giải xong?**. Người dùng kiểm tra cả sáu mặt rồi chọn **Khối đã giải**.
- **Tiếp tục xem** hoặc Back đóng câu hỏi và giữ bảng, vị trí xem và tiến độ. Chỉ mở bảng không làm thay đổi dữ liệu.
- Sau xác nhận, ghi checkpoint trống rồi tới màn **Bạn đã giải xong!**. Không giả lập các lần xác nhận bước còn thiếu.
- Lưu thất bại giữ phiên cũ và cho thử lại. Chặn sự kiện lặp, sai revision/index hoặc từ màn không phù hợp.

Nút có ở cả màn căn hướng để phục vụ người làm theo cả danh sách ngay từ đó. Đây là quyết định triển khai trong phạm vi yêu cầu. Người dùng tự xác nhận khối thật. Camera chưa kiểm chứng việc hoàn tất.

## Triển khai

`SolutionSheet` nhận callback kết thúc tùy chọn và trạng thái đang lưu. `SolutionOverview` chuyển callback ở Align, Guide chuyển callback với revision và số bước đã xác nhận. `AppViewModel.completeFromOverview` xử lý sự kiện riêng, ghi một lần qua cơ chế lưu hiện có. Không đổi định dạng lưu hay domain.

Giữ hành vi Complete hiện có. Sau khi mở lại ứng dụng, phiên đã kết thúc không còn để tiếp tục. Chưa thêm lịch sử hoặc dấu hoàn thành lưu lâu dài.

Cập nhật SCOPE, SPEC, GUIDE_UI, DESIGN, UI_UX_DESIGN và ARCHITECTURE cùng thay đổi.

## Kiểm thử

Đã bổ sung bốn unit test cho hoàn thành từ Align, hoàn thành từ Guide khi chưa xác nhận nước nào, sự kiện lặp/cũ/sai màn và lỗi ghi rồi thử lại. Bài kiểm tra reload xác minh phiên không còn được tiếp tục.

Đã chạy `:app:testDebugUnitTest` với 26 test đạt, không lỗi hoặc bỏ qua. `:app:assembleDebug`, `:app:assembleDebugAndroidTest` và `:app:lintDebug` thành công. Lint có 0 lỗi, 22 cảnh báo. Lệnh dùng JDK x64 cục bộ, Gradle offline và `-PinstrumentationRunner=vn.autocube.OverviewCompletionInstrumentation`.

Runner UI dùng phiên mẫu 25 bước có các cặp triệt tiêu, chỉ chạy trên máy QA vì sẽ ghi đè phiên của máy đó. Kiểm tra mở bảng không ghi dữ liệu, hủy câu hỏi, Back, hoàn thành từ confirmed=0 và mở Activity/ViewModel mới để đọc lại checkpoint. Đã sửa bài kiểm tra mở lại app từ `recreate()` sang Activity mới vì `recreate()` giữ ViewModel.

Ở chữ 200% và màn ngang, bài kiểm tra đã hoàn thành phiên nhưng không thấy nút Quét Rubik ở Home vì nút nằm dưới vùng cuộn. Đã sửa kiểm tra sang nhận diện nhãn Home luôn thấy và đọc checkpoint.

Lượt đợi build đầu của script QA hết thời gian khi lint còn chạy. Đã chạy lại từ các APK đã build xong. Build và lint sau đó thành công.

## Kết quả máy ảo

Cả bốn tình huống đạt trên AutoCubeQA Android 15 API 35 x86_64, mật độ 320 dpi. Hai lượt căn hướng và hướng dẫn chạy ở 390 × 844dp. Hai lượt còn lại dùng Guide ở 360 × 640dp chữ 200% và 640 × 360dp ngang. Các lượt xác minh mở bảng, hủy, Back, hoàn thành trực tiếp và đọc lại phiên.

| Hình ảnh | Nội dung |
| --- | --- |
| [Nút hoàn thành](../screenshots/finish-normal.png) | CTA dưới lưới cuộn |
| [Câu hỏi xác nhận](../screenshots/finish-normal-confirm.png) | Kiểm tra cả sáu mặt trước khi kết thúc |
| [Hoàn thành](../screenshots/finish-normal-done.png) | Đến thẳng màn thành công từ confirmed=0 |
| [Chữ 200%](../screenshots/finish-large.png) | Nút vẫn hiển thị dưới lưới |
| [Màn ngang](../screenshots/finish-wide.png) | Dùng được trên màn thấp |

## Giới hạn

Kiểm thử máy ảo chỉ xác minh giao diện và lưu phiên. Chưa thử điện thoại, Rubik thật hoặc TalkBack đầy đủ trong task này.
