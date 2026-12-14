# Ưu tiên UI/UX sau khi nâng cấp mô hình Rubik 3D

Ngày 14/12/2026 · Phân tích sản phẩm · Chưa triển khai đề xuất

## Đợt tiếp theo nên giải quyết điều gì?

Giúp người dùng luôn biết **đang xem bước nào, cần làm bước nào và phải giữ khối theo hướng nào**. Ưu tiên luồng xem trước và cách chỉ hướng trong Guide. Hai việc dùng chung thông tin của bước đang hiển thị, có thể làm cùng đợt mà giữ nguyên solver, camera và dữ liệu phiên.

## 1. Duyệt lời giải liên tục và trở lại đúng bước

Trong [ảnh bước 22/25](../screenshots/cube3d-normal-back-face.png), người dùng chưa xác nhận nước nào. Tiêu đề là “Xem trước 22/25”, thanh bên dưới vẫn hiện 1–4 và nút “Khối không giống hình” vẫn hoạt động. Nếu so khối thật ở bước 1 với hình bước 22 thì khác nhau là điều bình thường.

| Quan sát từ mã nguồn | Thay đổi đề xuất |
| --- | --- |
| [Thanh bước](../../app/src/main/kotlin/vn/autocube/ui/UpcomingMoves.kt) và [bảng Toàn bộ](../../app/src/main/kotlin/vn/autocube/ui/SolutionSheet.kt) đều lấy mốc từ số bước đã xác nhận. | Dùng bước đang xem để chọn ô, cuộn bảng và hiển thị các bước lân cận. Ở bước 22 với bốn ô, hiện 22–25. Giữ riêng dấu bước cần làm và thanh tiến độ theo số đã xác nhận. |
| [Toàn màn hình](../../app/src/main/kotlin/vn/autocube/ui/CubeInspector.kt) nhận nước xoay và tiến trình hoạt ảnh nhưng thiếu số bước và chế độ xem. | Giữ nhãn “Xem trước 22/25” hoặc “Xem lại 3/25” khi mở rộng. Đóng quay về đúng bước đang xem. |
| [Back hệ thống](../../app/src/main/kotlin/vn/autocube/ui/GuideScreen.kt) thoát xem trước. [Nút quay lại trên thanh tiêu đề](../../app/src/main/kotlin/vn/autocube/MainActivity.kt) gọi thẳng [back()](../../app/src/main/kotlin/vn/autocube/AppViewModel.kt) về Home. | Thống nhất thứ tự đóng lớp đang mở, thoát tham khảo về bước đang làm, sau đó mới về Home. |
| [Thanh dưới](../../app/src/main/kotlin/vn/autocube/ui/GuideFooter.kt) vẫn mở [phục hồi](../../app/src/main/kotlin/vn/autocube/ui/RecoveryUi.kt) cho phiên thật khi xem tham khảo. | Khi tham khảo, chỉ giữ phát lại và “Về bước 1”. Muốn báo lệch khối, người dùng quay về bước đang làm trước. Không cho xác nhận hoặc lùi tiến độ từ bước tham khảo. |

**Kiểm tra khi triển khai.** Từ bước 1 mở 22, sang 23 trực tiếp, mở lại Toàn bộ, mở rộng rồi đóng. Số bước đã xác nhận vẫn là 0. Thử riêng hai cách Back. Cả hai phải đưa về bước 1. Xác nhận một lần, xem lại bước 1 và kiểm tra vẫn có đúng một bước đã xác nhận. Lặp lại ở bước cuối, với một ô hiển thị và khi xoay ngang. Bổ sung các ca này vào [bài kiểm tra Guide](../../app/src/androidTest/kotlin/vn/autocube/GuideUiSmokeInstrumentation.kt).

## 2. Giữ đúng hướng cầm và nhận ra khi nào đã xoay xong

- [Ở mặt B](../screenshots/cube3d-normal-back-face.png), mô hình cho thấy tâm xanh dương trong khi nhãn “Trước” ghi xanh lá. Hai thông tin đều đúng trong phiên mẫu. Một bên mô tả góc quan sát, bên kia là hướng cầm gốc. Khi đổi góc, đề xuất gộp hai màu thành dòng **Giữ khối · Trên trắng · Trước xanh lá** và ghi **Đang nhìn mặt sau** cạnh mô hình khi xem mặt B. Lấy màu theo hướng cầm đã chọn. Chỉ đổi góc nhìn trên màn hình.
- [Màn mở rộng](../screenshots/cube3d-normal-expanded.png) chỉ có ký hiệu và tên mặt để diễn tả nước đi bằng chữ. Dùng chung lời chỉ dẫn ngắn với Guide, chẳng hạn **Phải · ¼ vòng ngược chiều kim đồng hồ** hoặc **Trên · ½ vòng**. Đọc đủ hướng bằng TalkBack, kể cả khi mũi tên bị ẩn.
- Trong [hình sau động tác B](../screenshots/cube3d-normal-back-face.png), mũi tên vẫn còn. Thử ẩn cung sau khi kết thúc và thay bằng dấu ở các ô thực sự đổi màu. Dùng nút **Trước / Sau** rõ trạng thái thay cho nhãn trông như chữ tĩnh. Ở chế độ giảm chuyển động, chuyển giữa hai hình tĩnh và giữ chỉ dẫn chiều trên hình trước.
- [Màn 360 × 640 dp](../screenshots/cube3d-small.png) cần cuộn để xem hai màu tâm và tốc độ. Ưu tiên màu tâm sát mô hình. Có thể gom tốc độ vào nút phát lại có lựa chọn rõ ràng, giữ vùng chạm tối thiểu 48dp. Không thu nhỏ chữ để ép vừa màn.

**Cách quyết định có nên giữ các thay đổi.** Cho người mới thử các cặp R/R′, B/B′, L/D và nước 180° trên Rubik thật. Đổi thứ tự hai phiên bản giữa người thử. Ghi riêng số lần quay cả khối, sai chiều, xoay lặp sau khi phát lại và nhầm bước tham khảo. Dùng cả hướng cầm khác mặc định. Đây là giả thuyết cần đo, chưa có tỷ lệ lỗi thực tế.

## 3. Các việc tiếp theo ngoài Guide

| Ưu tiên | Bằng chứng và hướng xử lý |
| --- | --- |
| Bảo vệ màu vừa sửa | [Màn xác nhận](../screenshots/scan-confirmation.png) vẫn cho chọn mặt khác. [ScanScreen](../../app/src/main/kotlin/vn/autocube/ui/ScanScreen.kt) xóa khung chụp khi đổi mặt, còn [FaceConfirmation](../../app/src/main/kotlin/vn/autocube/ui/FaceConfirmation.kt) giữ chỉnh sửa cục bộ tới khi lưu. Khi có sửa tay chưa lưu, cho phép quay lại sửa tiếp hoặc xác nhận bỏ khi đổi mặt, chụp lại hay rời màn. Không lưu ảnh. |
| Tiếp tục từ Home | [Home](../../app/src/main/kotlin/vn/autocube/ui/HomeScreen.kt) đếm cả 6 tâm có sẵn. Sau một mặt đầy đủ có thể thành 14/54. Dùng “Đã quét 1/6 mặt” cho camera, số ô ngoài tâm trên 48 cho nhập tay. Với phiên kết hợp, ưu tiên số ô còn thiếu. Đặt Tiếp tục trước khối trang trí. |
| Giữ lưới kiểm tra dễ đọc | [Ảnh thiếu hai ô](../screenshots/review-missing.png) cho thấy lưới mặt Sau bị nén do dấu hỏi chiếm một dòng trong [thẻ cố định](../../app/src/main/kotlin/vn/autocube/ui/ReviewScreen.kt). Giữ lưới vuông đồng đều, đặt số ô thiếu cạnh tên mặt hoặc trong nhãn riêng. Thử lại ở chữ 200% và TalkBack. |
| Đối chiếu khi lệch khối | [So sánh hiện tại](../screenshots/recovery-compare.png) dùng một góc tĩnh. Cho phép xem cùng một mặt ở hai trạng thái dự đoán, giữ góc khi đổi hình. Chỉ đánh dấu khác biệt giữa hai hình. Người dùng tự đối chiếu với khối thật, chưa có camera xác minh. |

## Phạm vi và bằng chứng

Rà mã nguồn, ảnh máy ảo có sẵn và các báo cáo [Guide 3D](2026-12-14-cube-3d.md), [Smart Review](2026-12-12-smart-review.md), [ưu tiên trước đó](2026-12-12-ui-ux-priorities.md). Chỉ thêm báo cáo và cập nhật mục lục. Không thay đổi hành vi ứng dụng, không chạy lại Gradle, máy ảo hoặc kiểm thử trên thiết bị trong lần phân tích này.

Đề xuất trên ưu tiên theo hậu quả khi làm nhầm. Song song với cải tiến Guide, nên đo chất lượng quét trên điện thoại thật theo [ROADMAP](../ROADMAP.md) để phát hiện sớm lỗi nhận màu và sai hướng. [SCOPE](../SCOPE.md) đặt mục tiêu ít nhất 90% lượt quét đúng cả khối trước sửa tay và ít nhất 8/10 người mới hoàn tất trong 15 phút. Chưa có bằng chứng đạt hai mốc này.
