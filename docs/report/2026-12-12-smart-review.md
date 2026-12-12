# Smart Review và quét lại đúng mặt

Ngày 12/12/2026. Thiết kế và quyết định tại [SMART_REVIEW.md](../SMART_REVIEW.md).

## Kết quả triển khai

- Review kiểm tra lại mỗi khi bản nháp đổi, báo ô thiếu, số màu thừa/thiếu và thông báo riêng theo CubeIssue. Chọn màu thừa để tô viền nhóm ô cần đối chiếu. Không tự chọn một ô là nguyên nhân khi chỉ có lỗi toàn khối.
- Kiểm tra ô còn thiếu mở đúng mặt, chọn ô thiếu và chuyển sang ô tiếp theo trong mặt sau khi lưu màu. Mặt có ô thiếu hiển thị dấu hỏi và nhãn trợ năng. Tâm khóa.
- Nút Tìm lời giải cố định ở dưới và chỉ bật khi đủ ô, validation hợp lệ, không bận lưu. ViewModel giữ kiểm tra cuối trước solver.
- Editor có ảnh xem trước xoay dữ liệu 90°, hủy hoặc lưu hướng mặt. Không thay dữ liệu khi chỉ mở bản xem trước.
- Quét lại mặt từ editor mở Scan đúng mặt đích với hướng cầm hiện tại. Khóa đổi mặt. Back, nút hủy và fallback khi chưa cấp quyền trở lại Review. Không đổi checkpoint trước khi người dùng lưu màu thành công.
- Quét lại chỉ thay đúng 9 nhãn/mẫu của mặt đích. Giữ nguyên năm mặt khác, gồm sửa tay. Bỏ merge toàn khối trong lượt quét lại lẻ, tránh thay các mặt đã kiểm tra. Quét sáu mặt ban đầu vẫn merge theo đủ tâm.

## Quyết định kỹ thuật

ReviewAnalysis là logic Kotlin thuần trong app, dùng validator hiện có. Không đổi cube engine, solver, schema storage hoặc dependency. rescanFace chỉ thuộc route RAM. Process death phục hồi draft đã commit qua luồng resume hiện có. Save lỗi giữ dữ liệu cũ và cho thử lại. Callback sai mặt hoặc callback đến sau khi trở lại Review không ghi dữ liệu.

Lỗi cạnh/góc, twist, flip hoặc parity được giải thích riêng nhưng chưa có vị trí chính xác vì validator chỉ trả loại lỗi. Người dùng được hướng dẫn đối chiếu màu và cạnh trên. Chưa thêm undo lịch sử editor hoặc chẩn đoán tự động mặt bị xoay sai.

## Kiểm thử

Build debug, androidTest và lint thành công. Lint có 0 lỗi, 24 cảnh báo còn lại gồm resource cũ không còn được dùng và cảnh báo dependency/API. Không thêm thư viện hoặc asset ngoài.

35 unit test pass, gồm app 14, core:cube 6 và core:vision 15. Bốn test SmartReview mới kiểm tra thiếu/count/EdgeFlip/hợp lệ, chặn input sai trước solver, hủy/reload/giữ scheme, bỏ callback sai/lặp, lưu lỗi/thử lại và bảo toàn 45 ô/mẫu ngoài mặt đích. Các test Recovery/CubeScene hiện có tiếp tục pass.

Lệnh xác minh với môi trường JDK/SDK trong README

```sh
./gradlew :app:testDebugUnitTest :core:cube:test :core:vision:testDebugUnitTest \
  :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug \
  -PinstrumentationRunner=vn.autocube.ReviewUiSmokeInstrumentation --offline
```

Runner ReviewUiSmokeInstrumentation đưa fixture vào session app-private, chỉ dùng trên thiết bị QA. Chạy bằng `am instrument -w vn.autocube.test/vn.autocube.ReviewUiSmokeInstrumentation`. Tùy chọn `-e countMode true` kiểm tra lọc màu thừa, `-e shotPrefix review` đặt tên ảnh cache.

Smoke emulator Android 15/API 35 x86_64 chạy trên AVD QA riêng. Lượt đầu dùng density 320. Sau reset, lượt chốt dùng density vật lý 420 với kích thước 780×1688px hoặc 720×1280px. Bảng dưới ghi kích thước dp xấp xỉ của lượt chốt, ảnh bàn giao thuộc lượt này.

| Cấu hình | Kịch bản | Kết quả |
| --- | --- | --- |
| 297×643dp, light, chữ 100% | Hai ô thiếu ở mặt B, nút giải khóa, mở đúng editor, chọn màu liên tiếp, preview xoay/hủy, quét lại B, Back, draft giữ nguyên và nút giải bật | PASS |
| 274×488dp, light, chữ 200% | Cùng toàn bộ kịch bản sửa/hủy/quét lại | PASS |
| 297×643dp, dark | Dữ liệu thừa đỏ thiếu trắng, bật lọc màu thừa, checkpoint không đổi | PASS |

Camera chưa cấp quyền trong smoke, xác minh được màn đích, tâm/cạnh trên và đường Back. Chưa thử chụp/lưu từ camera thực. Unit test xác minh commit ở ranh giới ViewModel bằng observation tổng hợp.

Ảnh gồm [ô thiếu](../screenshots/review-missing.png), [editor](../screenshots/review-editor.png), [preview xoay](../screenshots/review-rotate.png), [quét lại mặt Sau](../screenshots/review-rescan.png), [hợp lệ](../screenshots/review-valid.png), [chữ 200%](../screenshots/review-font200-missing.png) và [dark/lọc màu](../screenshots/review-dark-counts.png).

Lượt instrumentation ban đầu chạy khi emulator còn khởi động bị dừng process. Sau boot đã chạy lại. Một assertion đầu đọc enabled ở node chữ thay vì node nút Compose, đã sửa runner duyệt node cha rồi chạy lại. Không lấy các lượt lỗi này làm bằng chứng pass.

## Giới hạn thực tế

Chưa kiểm chứng quét lại với điện thoại và Rubik thật, ánh sáng thực, TalkBack đầy đủ hoặc độ chính xác camera. Test save dùng observation tổng hợp ở ranh giới ViewModel. Không xem đó là kiểm chứng nhận diện camera. Các cấu hình cần cuộn nội dung để tới bảng đếm và điều khiển editor. Không thay đổi tiến độ hướng dẫn giải.
