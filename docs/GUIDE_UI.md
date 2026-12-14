# Nâng cấp màn hướng dẫn giải

Thiết kế 12/12/2026. Người dùng đang cầm Rubik thật cần thấy rõ lớp, chiều và bước đang làm. Giữ phong cách pastel mint của app, dùng cube 3D và cung chỉ hướng gắn trên mặt xoay làm điểm nhấn.

## Bố cục

Nền #F4FAFA hoặc theme tối hiện có, chữ #143234, CTA #80DED9 với chữ #083B3D, action #006568, viền #D3E5E5. Be Vietnam Pro cho nội dung, monospace chỉ cho ký hiệu. Khoảng cách 8–16dp, lề 20dp. Cube chiếm vùng trung tâm, tránh card và đoạn giải thích lặp.

    Bước 7/23                  Trước khi xoay
    tiến độ
    [7 R′] [8 U] [9 F2] [10 L] [Toàn bộ]
    R′   Mặt phải      ¼ vòng ngược chiều
    ┌─────────────────────────────────────┐
    │          Cube 3D + mũi tên          │
    └─────────────────────────────────────┘
    [−] [+] [Xem mặt] [U/F] [Mở rộng]
    Trên / Trước             Bình thường / Chậm
    ───────────────────────────────────────
    [Xem lại]                   [Đã xoay]
    Khối không giống hình

Màn thấp dùng viewport ngang hơn. Màn ngang từ 600dp chia hai cột với cube và hướng cầm bên trái, chỉ dẫn và xác nhận bên phải. Thanh điều khiển nằm dưới vùng vẽ. Nội dung cuộn khi chữ lớn, khu vực xem lại/xác nhận cố định. Mọi nút và ô chọn ít nhất 48dp.

## Tương tác 3D

### Cập nhật 14/12/2026

Người mới cần đối chiếu lớp sắp xoay với khối đang cầm. Mô hình dùng vỏ graphite #122329, mép bắt sáng, sticker bo nhẹ, bóng tiếp xúc trên nền mint và mũi tên mint #80DED9 có viền tối. Giữ màu sticker theo hướng cầm, Be Vietnam Pro, nền #F4FAFA hoặc #0D2023 và chữ theo theme. Hướng sáng cố định theo màn hình để tránh đổi sắc đột ngột khi xoay.

    [         Khối 3D và mũi tên        ]
    [ − ][ + ][ Xem mặt ][ ↺ ][ Mở rộng ]

Thanh điều khiển nằm ngoài vùng vẽ. Khi đổi góc, mô hình nhỏ ở nút về chuẩn cho biết hướng U/F. Xem mặt và về chuẩn chuyển góc theo đường ngắn. Ở toàn màn hình, cho phép đổi góc, phóng to và phát lại cùng nước. Back hoặc Đóng trở về Guide, giữ góc nhìn và bước đã xác nhận. Khi phóng lớn có thể thấy một phần khối, nút về chuẩn luôn cho phép khôi phục khung ban đầu.

Kéo một ngón để đổi góc nhìn, chụm hai ngón để zoom. Có nút zoom và xem mặt đang xoay cho người không dùng gesture. Giới hạn góc dọc tránh lật camera, giới hạn zoom để mô hình vẫn sử dụng được. Nút Về hướng chuẩn reset cả góc và zoom.

Mặc định góc chuẩn cho U/R/F. B/L/D mở theo góc thấy mặt đang xoay. Nút về chuẩn hiện mô hình nhỏ ở hướng U/F khi góc nhìn thay đổi. Mô hình nhỏ giữ trạng thái dự đoán trước nước đang minh họa trong suốt hoạt ảnh. Nhãn trợ năng đọc góc chuẩn hoặc góc đã đổi kèm tỷ lệ phóng.

Cung mũi tên nằm trên mặt đang xoay, dùng basis right/up/normal từ domain. Clockwise quét góc âm khi nhìn trực diện mặt đó, prime quét góc dương, double turn quét nửa vòng. Khi mặt khuất sau thao tác orbit, hiện gợi ý Xem mặt. Outline lớp không đổi màu sticker. Mọi hình vẽ dùng phép quay cứng 3D.

## Chuỗi bước và xem trước

Thanh chính hiển thị bước hiện tại cùng tối đa bốn bước tiếp theo, tự về bước hiện tại sau khi xác nhận. Toàn bộ mở bảng từ dưới với lưới có số thứ tự, trạng thái hiện tại và đã xác nhận. Align cũng dùng bảng này.

Chạm một nước khác để xem tham khảo. Hiển thị nhãn xem trước/xem lại, số bước và nút Về bước hiện tại. Footer trong chế độ này thay nút xác nhận bằng nút về bước hiện tại. Có thể xem lại animation của nước đang tham khảo. Mở/đóng bảng, xem trước, orbit, zoom và animation không ghi checkpoint hoặc tăng confirmed.

Bình thường 900ms, Chậm 1500ms, giữ lựa chọn trong UI khi đổi bước/cấu hình. Tôn trọng animation scale hệ thống bằng hình trước/sau khi giảm chuyển động. Không tự phát vòng lặp. Chỉ xác nhận bước hiện tại bằng nút Đã xoay, gửi revision + index.

## Xác minh

Unit test hình học cung cho cả 18 move, camera nhìn đúng mặt, giới hạn zoom/góc, projection và endpoint animation dùng cùng domain. Chạy app tests, lint và build. Smoke UI kéo/zoom/reset, bảng toàn bộ, preview bước khác, tốc độ, replay, cấu hình màn thấp/ngang và checkpoint giữ nguyên trước xác nhận. Chạy light/dark và font lớn nếu môi trường cho phép. Kiểm tra cube thật và TalkBack đầy đủ vẫn cần máy thật.
