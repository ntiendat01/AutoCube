# Báo cáo Smart Recovery

Ngày 12/12/2026. Phạm vi là đợt Smart Recovery theo [thiết kế](../SMART_RECOVERY.md). Mã nguồn và tài liệu được cập nhật trong workspace, chưa commit hoặc phát hành.

## Kết quả triển khai

| Thay đổi              | Hành vi                                                                                                                                 |
| --------------------- | --------------------------------------------------------------------------------------------------------------------------------------- |
| Quét lại giữ phiên cũ | Draft mới và phiên cũ ghi chung snapshot v3. Chỉ thay thế khi lời giải mới replay ra solved và lưu thành công.                          |
| Xác nhận nhầm         | Hỏi đã xoay thật chưa. Chưa xoay thì lùi một bước, đã xoay thì giữ tiến độ, không chắc thì quét lại.                                    |
| Tiếp tục phiên        | Hỏi có xoay thêm không trước khi cho căn hướng và tiếp tục, áp dụng sau nạp disk và trở về từ nền.                                      |
| So sánh               | Xem trạng thái đã lưu hoặc sau nước tiếp theo. Không tự sửa hoặc tăng tiến độ.                                                          |
| Xem bước trước        | Duyệt các bước đã xác nhận, chuyển hình trước/sau và về bước hiện tại. Không có nút xác nhận xoay trong chế độ tham khảo.               |
| Lỗi và hủy            | Lỗi ghi giữ checkpoint trước commit, cho thử lại. Kết quả solver đã hủy bị bỏ. Khi bước ghi lời giải đã bắt đầu, không hủy giữa commit. |

## Quyết định kỹ thuật

- Thêm SessionRepository và Checkpoint trong core:cube để test storage bằng bản giả. Không thêm thư viện hay quyền Android.
- Snapshot v3 có thêm previous với draft, samples, scheme và SolveSession của phiên cũ. Đọc v1/v2 tương thích. Không lưu ảnh camera.
- Khôi phục phiên cũ giữ số bước đã xác nhận, tăng revision và yêu cầu kiểm tra lại khối thật. Lời giải mới bắt đầu ở confirmed=0, revision lớn hơn phiên trước.
- Chỉ giữ một phiên dự phòng trong khi quét lại. Chọn kiểm tra phiên trước cần xác nhận bỏ bản quét mới. Tạo khối mới qua hộp xác nhận vẫn có thể thay toàn bộ phiên.
- Các hình trước/sau do engine hiện tại tính ra. Đó là trạng thái dự kiến, không phải quan sát camera.

## Kiểm thử tự động

Đã chạy bằng JDK 17 và Gradle 8.13 cục bộ.

```sh
./gradlew :app:testDebugUnitTest :core:cube:test :app:assembleDebug :app:lintDebug --offline --console=plain
```

- Sáu test RecoveryTest pass. Bao phủ reload draft, phục hồi phiên và hướng màu, chặn tiếp tục khi chưa trả lời resume, undo lặp, confirm lặp, tham khảo/pause, lỗi ghi và retry, timeout, lời giải sai, thay lời giải thành công và hủy solve.
- Sáu test core:cube pass. Giữ fixture R độc lập, phép xoay/inverse, validation, cubie composition, stale confirmation và 24 hướng cầm.
- Assemble debug và lint pass. Lint có 0 lỗi và 18 cảnh báo về tài nguyên cũ chưa dùng, dependency và API đã có trong dự án, xem app/build/reports/lint-results-debug.html.
- Không chạy lại corpus solver 1.000 scramble hoặc đo camera vì đợt này không đổi thuật toán solver hay pipeline nhận diện.

## Kiểm thử giao diện

Đã chạy trên emulator Android 15 AutoCubeQA. Dùng fixture R độc lập với lời giải kiểm chứng `R′ U U′`, confirmed=1, revision=7 và hướng vàng trên/xanh lá trước. Hai nước U/U′ bổ sung chỉ phục vụ kiểm thử nhiều bước, không phải đầu ra solver tối ưu.

| Bài thử                     | Kết quả                                                                                                |
| --------------------------- | ------------------------------------------------------------------------------------------------------ |
| Nạp snapshot v2             | Tiếp tục yêu cầu kiểm tra xoay thêm, giữ confirmed=1.                                                  |
| Tham khảo trước/sau         | Chuyển hình, về bước hiện tại, confirmed vẫn bằng 1.                                                   |
| Xác nhận nhầm, đã xoay      | Giữ confirmed=1.                                                                                       |
| Xác nhận nhầm, chưa xoay    | Lùi confirmed=0 và tăng revision từ 7 lên 8.                                                           |
| So sánh trạng thái          | Chuyển hình không tăng tiến độ.                                                                        |
| Quét lại rồi nhập tay một ô | Ghi draft mới cùng previous trong snapshot v3.                                                         |
| Force-stop giữa recovery    | Mở lại vẫn còn draft mới và previous có revision=8.                                                    |
| Kiểm tra phiên trước        | Sau xác nhận bỏ draft, giữ confirmed=0, tăng revision=9, giữ hướng vàng/xanh lá và hỏi lại khi resume. |

Ảnh emulator nằm trong docs/screenshots, gồm [resume](../screenshots/recovery-resume.png), [bản nháp giữ phiên cũ](../screenshots/recovery-draft.png), [tham khảo](../screenshots/recovery-history.png), [xác nhận nhầm](../screenshots/recovery-mistake.png) và [so sánh](../screenshots/recovery-compare.png).

## Giới hạn

- Chưa kiểm tra trên điện thoại và Rubik thật. Chưa hoàn tất TalkBack, font 200%, landscape và tablet cho các màn mới.
- Mô hình giữ góc nhìn hiện tại. Chưa có kéo xoay 360° hoặc phát hiện tự động nước sai.
- Lỗi ghi kiểm thử bằng repository giả. Chưa gây mất điện hoặc đầy bộ nhớ thật trên thiết bị.
- Chưa tối ưu tốc độ khởi tạo hoặc độ dài lời giải trong đợt này. Kết quả Smart Scan trên camera ảo vẫn chưa thay cho đo độ chính xác camera thực.

## Tệp bàn giao

- Thiết kế tại [SMART\_RECOVERY.md](../SMART_RECOVERY.md).
- Báo cáo này tại docs/report/2026-12-12-smart-recovery.md.
- APK tại app/build/outputs/apk/debug/app-debug.apk.
- Specs, kiến trúc, UI/UX, roadmap, trạng thái và README đã đồng bộ với cơ chế phục hồi mới.
