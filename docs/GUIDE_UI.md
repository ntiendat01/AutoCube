# Nâng cấp màn hướng dẫn giải

Thiết kế 12/12/2026. Người dùng đang cầm Rubik thật cần thấy rõ lớp, chiều và bước đang làm. Giữ phong cách pastel mint của app, dùng cube 3D và cung chỉ hướng gắn trên mặt xoay làm điểm nhấn.

## Bố cục

Nền #F4FAFA hoặc theme tối hiện có, chữ #143234, CTA #80DED9 với chữ #083B3D, action #006568, viền #D3E5E5. Be Vietnam Pro cho nội dung, monospace chỉ cho ký hiệu. Khoảng cách 8–16dp, lề 20dp. Cube chiếm vùng trung tâm, tránh card và đoạn giải thích lặp.

    Bước 7/23                  Trước khi xoay
    tiến độ
    [7 R′] [8 U] [9 F2] [10 L] [Toàn bộ]
    R′   Mặt phải      ¼ vòng ngược chiều
    ┌─────────────────────────────────────┐
    │ Cube 3D + mũi tên     mini hướng U/F │
    │ [−] [+] [Xem mặt] [↺ Góc chuẩn]     │
    └─────────────────────────────────────┘
    Trên / Trước             Bình thường / Chậm
    ───────────────────────────────────────
    [Xem lại]                   [Đã xoay]
    Khối không giống hình

Màn thấp dùng viewport ngang hơn. Màn ngang từ 600dp chia hai cột: cube và hướng cầm bên trái; bước, chỉ dẫn, tốc độ và footer bên phải. Thanh điều khiển góc nhìn nằm trong đáy vùng cube. Nội dung cuộn khi chữ lớn, khu vực xem lại/xác nhận cố định. Mọi nút và ô chọn ít nhất 48dp.

## Tương tác 3D

Kéo một ngón để đổi góc nhìn, chụm hai ngón để zoom. Có nút zoom và xem mặt đang xoay cho người không dùng gesture. Giới hạn góc dọc tránh lật camera, giới hạn zoom để mô hình vẫn sử dụng được. Nút Về hướng chuẩn reset cả góc và zoom.

Mặc định góc chuẩn cho U/R/F. B/L/D mở theo góc thấy mặt đang xoay, có nhãn góc xem và mini cube ở hướng U/F. Chỉ thay camera, giữ frame ký hiệu và hai màu tâm. Mini cube vẽ trạng thái trước nước đang minh họa ở hướng chuẩn U/F; giữ yên trong lúc mô hình chính chạy animation để làm mốc hướng cầm. Đây là trạng thái dự đoán của phiên, không phải dữ liệu quan sát camera.

Cung mũi tên nằm trên mặt đang xoay, dùng basis right/up/normal từ domain. Clockwise quét góc âm khi nhìn trực diện mặt đó, prime quét góc dương, double turn quét nửa vòng. Khi mặt khuất sau thao tác orbit, hiện gợi ý Xem mặt. Outline lớp không đổi màu sticker. Mọi hình vẽ dùng phép quay cứng 3D.

## Chuỗi bước và xem trước

Thanh chính hiển thị bước hiện tại cùng tối đa bốn bước tiếp theo, tự về bước hiện tại sau khi xác nhận. Toàn bộ mở bảng từ dưới với lưới có số thứ tự, trạng thái hiện tại và đã xác nhận. Align cũng dùng bảng này.

Chạm một nước khác để xem tham khảo. Hiển thị nhãn xem trước/xem lại, số bước và nút Về bước hiện tại. Footer trong chế độ này thay nút xác nhận bằng nút về bước hiện tại. Có thể xem lại animation của nước đang tham khảo. Mở/đóng bảng, xem trước, orbit, zoom và animation không ghi checkpoint hoặc tăng confirmed.

Bình thường 900ms, Chậm 1500ms, giữ lựa chọn trong UI khi đổi bước/cấu hình. Tôn trọng animation scale hệ thống bằng hình trước/sau khi giảm chuyển động. Không tự phát vòng lặp. Chỉ xác nhận bước hiện tại bằng nút Đã xoay, gửi revision + index.

## Xác minh

Unit test hình học cung cho cả 18 move, camera nhìn đúng mặt, giới hạn zoom/góc, projection và endpoint animation dùng cùng domain. Chạy app tests, lint và build. Smoke UI kéo/zoom/reset, bảng toàn bộ, preview bước khác, tốc độ, replay, cấu hình màn thấp/ngang và checkpoint giữ nguyên trước xác nhận. Chạy light/dark và font lớn nếu môi trường cho phép. Kiểm tra cube thật và TalkBack đầy đủ vẫn cần máy thật.
