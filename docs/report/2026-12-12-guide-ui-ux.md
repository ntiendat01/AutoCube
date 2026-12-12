# UI/UX màn hướng dẫn 3D

Ngày 12/12/2026. Thiết kế tại [GUIDE\_UI.md](../GUIDE_UI.md). Hoàn thành triển khai; còn QA điện thoại và Rubik thật.

## Thay đổi

- Mũi tên theo mặt và highlight lớp. Kéo orbit, pinch zoom, nút zoom/focus/reset và mini cube hướng chuẩn.
- Thanh bước sắp tới hiển thị nguyên ô theo chiều rộng/chữ. Bảng toàn bộ mở từ dưới, có số thứ tự và trạng thái đã xác nhận. Align dùng cùng bảng.
- Chạm nước khác để xem tham khảo và chạy demo một lần. Nhãn phân biệt xem trước/xem lại; footer có nút về bước hiện tại và không có nút xác nhận trong chế độ này.
- Replay đặt cạnh xác nhận, có tốc độ Bình thường 900ms/Chậm 1500ms và chuyển hình trước/sau. Footer cố định, nội dung cuộn khi màn thấp hoặc chữ lớn; màn ngang từ 600dp dùng hai cột.
- Typography phụ dùng Be Vietnam Pro đã đóng gói để label và dialog đồng nhất. Giữ palette sticker cố định và theme mint light/dark.

## Quyết định và tradeoff

- Frame Rubik và confirmed không đổi do orbit, preview hay animation. Chỉ nút Đã xoay ở bước hiện tại gọi `ViewModel.confirm(revision, index)`.
- B/L/D mặc định mở theo góc thấy mặt đang xoay. Mini cube giữ trạng thái trước nước đang minh họa ở hướng chuẩn U/F, không chạy animation; đây là mốc hướng cầm từ trạng thái dự đoán, không phải dữ liệu camera. Có nút về chuẩn để kiểm tra hướng cầm.
- Geometry cache theo cube, mặt đang xoay và palette. Orbit chỉ đổi camera, không xây lại vỏ cubie. Renderer tiếp tục lấy target từ cùng geometry domain.
- State xem trước và tốc độ thuộc UI, giữ qua đổi cấu hình/đổi bước tương ứng; chưa thêm storage settings. Không cam kết lưu tốc độ sau process death.
- Màn thấp/chữ 200% cần cuộn phần nội dung để dùng tất cả điều khiển; footer vẫn cố định. Màn ngang 640×360dp ưu tiên cube và xác nhận, danh sách/tốc độ nằm trong cột phải có thể cuộn.
- Không thêm thư viện, font hoặc asset ngoài. Hình 3D và mũi tên do Compose Canvas vẽ.

## Kiểm thử tự động

| Kiểm tra                                         | Kết quả                                                     |
| ------------------------------------------------ | ----------------------------------------------------------- |
| `:app:testDebugUnitTest`                         | 10 test pass: Recovery 6, CubeScene 4                       |
| `:core:cube:test`                                | 6 test pass                                                 |
| `:app:assembleDebug`                             | Thành công                                                  |
| `:app:assembleDebugAndroidTest` với Guide runner | Thành công                                                  |
| `:app:lintDebug`                                 | 0 lỗi, 22 cảnh báo; còn cảnh báo resource cũ/dependency/API |

CubeScene kiểm tra 18 move, endpoint R/F độc lập, chiều cung CW/prime/half, focus đủ sáu mặt, giới hạn camera/zoom và tọa độ chiếu hữu hạn. Không thay đổi solver/vision trong task này; không chạy lại corpus solver 1.000 scramble.

## Smoke UI trên emulator

Android 15/API 35 x86\_64, AVD riêng, density 320. Bộ fixture R độc lập dùng chuỗi 25 nước replay ra solved với các cặp triệt tiêu để phủ đủ ký hiệu và nhiều hàng trong bảng. Đây là dữ liệu QA được đưa vào session, không phải kết quả đo chất lượng lời giải solver.

| Cấu hình                   | Phạm vi                                                                                                  | Kết quả |
| -------------------------- | -------------------------------------------------------------------------------------------------------- | ------- |
| 360×640dp, light, chữ 100% | Touch drag/pinch thật; reset/focus; chậm/replay; bảng; chọn B; bước kế tiếp; Back; xác nhận; xem bước cũ | PASS    |
| 390×844dp, light           | Màn Guide và bảng toàn bộ; kiểm tra checkpoint                                                           | PASS    |
| 390×844dp, dark            | Màn Guide và bảng toàn bộ; kiểm tra checkpoint                                                           | PASS    |
| 360×640dp, chữ 200%        | Màn Guide và bảng toàn bộ; kiểm tra checkpoint                                                           | PASS    |
| 640×360dp, landscape       | Màn Guide hai cột và bảng toàn bộ; kiểm tra checkpoint                                                   | PASS    |

Runner xác minh checkpoint giữ confirmed = 0 qua orbit, pinch, replay, xem trước, mở/đóng bảng và Back. Chỉ sau chạm Đã xoay mới có confirmed = 1; xem lại bước cũ tiếp tục giữ 1. Các cấu hình bổ sung kiểm tra bố cục/bảng và confirmed = 0, không chạy lại toàn bộ thao tác.

Ảnh: [màn thấp](../screenshots/guide-small.png), [pinch](../screenshots/guide-small-zoom.png), [bảng toàn bộ](../screenshots/guide-small-sheet.png), [xem mặt B](../screenshots/guide-small-back-face.png), [sau xác nhận](../screenshots/guide-small-confirmed.png), [màn thường](../screenshots/guide-normal.png), [dark](../screenshots/guide-dark.png), [chữ 200%](../screenshots/guide-font200.png), [bảng chữ 200%](../screenshots/guide-font200-sheet.png), [màn ngang](../screenshots/guide-landscape.png).

### Chạy lại

Dùng môi trường JDK/SDK trong README. Guide runner là tùy chọn Gradle; mặc định vẫn giữ SolverSmokeInstrumentation.

```sh
./gradlew :app:assembleDebug :app:assembleDebugAndroidTest \
  :app:testDebugUnitTest :core:cube:test :app:lintDebug \
  -PinstrumentationRunner=vn.autocube.GuideUiSmokeInstrumentation --offline
adb -s emulator-5554 install -r app/build/outputs/apk/debug/app-debug.apk
adb -s emulator-5554 install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb -s emulator-5554 shell am instrument -w \
  -e shotPrefix guide-small \
  vn.autocube.test/vn.autocube.GuideUiSmokeInstrumentation
```

Runner thay session app-private bằng fixture QA; chỉ chạy trên thiết bị/emulator kiểm thử. Dùng `-e visualOnly true` để chỉ chụp Guide/bảng và kiểm tra checkpoint. Ảnh nằm trong cache của test app, có thể đọc qua run-as.

## Tài liệu Android đã đối chiếu

[Multitouch gestures](https://developer.android.com/develop/ui/compose/touch-input/pointer-input/multi-touch) cho detector và [ModalBottomSheet](https://developer.android.com/develop/ui/compose/components/bottom-sheets) cho lifecycle của bảng. Không sao chép source mẫu.

## Giới hạn thực tế

Chưa kiểm tra trên điện thoại và cube thật, chưa đo FPS/nhiệt/pin hoặc kết luận TalkBack đầy đủ. Đã bổ sung nhãn, trạng thái và custom accessibility actions; kiểm tra UiAutomation không thay thế thử nghiệm trình đọc màn hình. Cần thử với người mới về mũi tên ở mặt khuất và góc focus B/L/D. Animation không chứng minh Rubik vật lý đã được xoay đúng. Không có thay đổi hoặc kiểm chứng camera trong task này.
