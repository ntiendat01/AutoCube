# Hoàn thiện trải nghiệm sử dụng · Đợt 2 · 15/12/2026

## Mục tiêu

Hoàn thiện Home và tiếp tục phiên, phục hồi khi xoay sai, kiểm tra màu và cài đặt rung/chuyển động. Thiết kế tại [EXPERIENCE_POLISH](../EXPERIENCE_POLISH.md).

## Thay đổi

- Home dọc ưu tiên thẻ phiên trước mô hình và đặt Tiếp tục trong thanh thao tác cố định. Home ngang chia thông tin và hành động thành hai cột, bỏ khối trang trí ở bố cục này để dành chỗ. Đếm mặt có mẫu quét trên 6, ô ngoài tâm trên 48, ghi số ô còn thiếu. Có nước cần làm tiếp và đường khôi phục phiên dự phòng.
- Màn đối chiếu toàn màn hình cho chọn sáu mặt, kéo, zoom và về chuẩn. Chuyển giữa predicted tại checkpoint với predicted sau nước tiếp theo giữ nguyên camera. Không ghi phiên khi duyệt hình. Có căn lại hướng hoặc quét lại với bản dự phòng.
- Mỗi mặt trên sơ đồ kiểm tra luôn vuông, tên mặt và số ô thiếu ở dưới. Editor thu gọn lưới tối đa 320dp, có hàng/cột/màu đang sửa và Ô thiếu tiếp theo.
- Cài đặt trên thanh trên lưu rung, giảm chuyển động và minh họa chậm. Tốc độ trong Guide cùng nguồn lưu với dialog cài đặt.
- Rung dùng phản hồi của Android, chỉ yêu cầu sau commit thành công cho lưu mặt hoặc xác nhận nước. Khi giảm chuyển động, Guide dùng hai hình tĩnh, đổi góc tức thời và chuyển mặt quét chờ Đã đổi mặt.

## Kiến trúc và lựa chọn

Cấu hình nhỏ lưu trong app-private SharedPreferences, qua ExperienceViewModel và StateFlow. Không thêm thư viện, quyền hoặc thay schema checkpoint. Phản hồi thành công dùng bộ đếm tạm trong AppState. Reload không phát lại rung. Sự kiện cũ, xem tham khảo và lỗi ghi không phát sự kiện thành công.

Cài đặt rung mặc định bật, giảm chuyển động và tốc độ chậm mặc định tắt. Tắt hoạt ảnh hệ thống luôn được ưu tiên. Thiết bị có thể không rung hoặc đã tắt rung trong cài đặt hệ thống.

Phục hồi chỉ đối chiếu hai hình dự đoán. App chưa biết khối vật lý đã được xoay đúng hay sai. Giữ xác nhận khi lùi tiến độ và phiên dự phòng khi quét lại.

## Kiểm thử

Bốn unit test mới kiểm tra tiến độ bản nháp, tiếp tục phiên, sự kiện phản hồi sau commit thành công và lưu mặt lặp/lỗi. Tiếp tục chạy các test recovery, completion, review và hình học hiện có.

Gradle offline đã chạy thành công các tác vụ sau.

| Tác vụ | Kết quả |
| --- | --- |
| `:app:testDebugUnitTest` | 30 test đạt |
| `:core:cube:test` | 6 test đạt |
| `:core:vision:testDebugUnitTest` | 15 test đạt |
| `:app:assembleDebug`, `:app:assembleDebugAndroidTest` | Thành công |
| `:app:lintDebug` | 0 lỗi, 26 cảnh báo |

Lint gồm 20 tài nguyên chưa dùng, 5 gợi ý phiên bản và 1 gợi ý KTX ở ScanScreen. Bốn chuỗi cũ không còn dùng sau thay Home và recovery, còn giữ trong resources.

Kịch bản UI đã đạt ở 390 × 844dp sáng trên AutoCubeQA Android 15 API 35 x86_64, mật độ 320 dpi. Kiểm tra cài đặt qua Activity/ViewModel mới, phát lại tĩnh, so sánh cùng camera, giữ checkpoint khi xem, lùi một xác nhận, sửa hai ô thiếu, đếm một mặt quét và tiếp tục qua Setup. Kiểm tra riêng component ScanTransition với giảm chuyển động giữ nguyên sau 2,2 giây và chỉ kết thúc khi chọn Đã đổi mặt. Phần này không mở camera.

Runner `vn.autocube.ExperienceInstrumentation` dùng phiên mẫu và cài đặt riêng, chỉ chạy trên máy dành cho QA. Bài kiểm tra sẽ ghi đè phiên và cài đặt của máy đó. Build runner bằng `-PinstrumentationRunner=vn.autocube.ExperienceInstrumentation`.

Đã kiểm tra thêm 360 × 640dp chữ 200%, 640 × 360dp ngang và 390 × 844dp nền tối. Các cấu hình đều có lượt hoàn tất toàn bộ kịch bản. Sau lần sửa cuối chỉ dành cho Home ngang, đã chạy lại toàn bộ luồng ở màn ngang. Các lượt dọc, tối và chữ lớn được chạy trước lần chỉnh nhánh bố cục ngang này.

Tệp SharedPreferences của app mẫu đã được đọc trực tiếp để xác minh haptics=false, reduced_motion=true và slow=true sau các lựa chọn trong bài kiểm tra. Đây là cấu hình của máy QA, không phải mặc định của app.

### Các vấn đề tìm thấy trong lúc kiểm tra

- Lượt đầu đổi hình sau khi cuộn làm mô hình ngoài vùng nhìn thấy trên màn ngang. Đã đưa bộ chọn hình lên vùng cố định và chia hai cột trên màn ngang.
- Thanh chọn mặt ban đầu phải kéo mới thấy mặt Sau. Đã cho xuống dòng để dễ tìm đủ sáu mặt.
- Mô tả state góc nhìn có lúc đọc giá trị cũ qua thuộc tính trợ năng riêng. Đã gắn thông tin góc và tỷ lệ phóng vào content description của mô hình, đồng thời làm mới node khi kiểm tra. Bài kiểm tra đợi trạng thái cập nhật và đưa mô hình vào vùng nhìn thấy trước khi đọc.
- Chữ 200% cần cuộn cài đặt. Đã cho bài kiểm tra thao tác theo thứ tự từ trên xuống và đưa mô hình vào vùng nhìn thấy khi kiểm tra phát lại tĩnh.
- Home màn ngang có thể cuộn qua thao tác và nhãn tiến độ khi thẻ quá cao. Bản cuối chia thông tin và hành động thành hai cột gọn để đọc được tiến độ và bấm Tiếp tục. Bài kiểm tra cũng chờ cuộn dừng và dùng vuốt ngắn khi cuộn theo trang bỏ qua một nhãn.
- Bài kiểm tra editor chữ lớn cuộn về nhãn ô đang chọn sau khi chọn màu để kiểm tra tự chuyển ô.
- Khung thử riêng ScanTransition ban đầu thiếu vùng cuộn nên nút ra ngoài cửa sổ ngang. Đã cho component vào vùng cuộn như màn quét thật và kiểm tra lại.

### Ảnh máy ảo

| Khu vực | Ảnh |
| --- | --- |
| Home | [Tiếp tục phiên](../screenshots/experience-normal-home.png) · [Quét dở một mặt](../screenshots/experience-normal-scan-home.png) |
| Phục hồi | [Đối chiếu mặt Sau](../screenshots/experience-normal-compare.png) · [Lùi xác nhận](../screenshots/experience-normal-undo.png) |
| Kiểm tra màu | [Hai ô thiếu](../screenshots/experience-normal-review.png) · [Editor](../screenshots/experience-normal-editor.png) · [Đã hợp lệ](../screenshots/experience-normal-valid.png) |
| Chữ 200% | [Home](../screenshots/experience-large-home.png) · [Editor](../screenshots/experience-large-editor.png) |
| Màn ngang | [Tiếp tục luôn nhìn thấy](../screenshots/experience-wide-home.png) · [Đối chiếu hai cột](../screenshots/experience-wide-compare.png) |
| Nền tối | [Home](../screenshots/experience-dark-home.png) · [Kiểm tra màu](../screenshots/experience-dark-review.png) |
| Cài đặt | [Ba tùy chọn](../screenshots/experience-normal-settings.png) · [Phát lại tĩnh](../screenshots/experience-normal-static.png) |


## Giới hạn

Máy ảo không chứng minh cảm giác rung, nhận màu camera, FPS hoặc khả năng đối chiếu Rubik thật. Chưa kiểm tra TalkBack đầy đủ và điện thoại vật lý trong task này. Cần thử các lựa chọn chuyển động và phản hồi trên thiết bị có rung thật.
