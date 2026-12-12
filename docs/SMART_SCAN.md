# Smart Scan và chuyển mặt 3D

Thiết kế ngày 12/12/2026 · M3 · thay đổi FR-02. Mục tiêu là giúp người mới biết khi nào có thể chụp và cách đưa mặt tiếp theo về phía camera. Giữ nguyên bước xác nhận từng mặt và từng nước giải.

## Trải nghiệm

- Setup mặc định trắng trên, xanh lá trước. Cho chọn hai tâm kề nhau theo 24 hướng cầm của khối có bố trí màu chuẩn. Hiển thị trước bằng cube. Khóa hướng sau khi đã nhập hoặc lưu mặt. Tâm của khối có bố trí màu khác chuẩn nằm ngoài thay đổi này.
- Camera vuông, lưới 3×3. Mỗi ô có chấm màu ở góc, viền mint khi đọc rõ, viền vàng và dấu hỏi khi cần kiểm tra. Dùng một gợi ý ưu tiên, tên mặt, tâm đích và màu ở cạnh trên. Giữ nguyên lưới xác nhận 208dp.
- Người dùng chủ động bật “Tự chụp” cho lượt quét. Mặc định tắt. Chỉ đóng băng chín mẫu để xem lại, không tự lưu. Chụp lại và chuyển mặt phải tích lũy độ ổn định mới.
- Sau khi lưu thành công, minh họa xoay **cả khối** một lần ngay trong vùng preview. Có thể xem lại hoặc bỏ qua. Chỉ tô màu các tâm để phân biệt hướng, không mô phỏng màu các ô chưa biết. Chỉ dẫn bằng chữ vẫn có khi giảm chuyển động.
- Chọn mặt bất kỳ trên thanh tiến độ cũng có thể xem cách đi từ mặt trước đó. Khi mở lại giữa phiên, hiển thị hai mốc màu của mặt đích, không giả định người dùng còn giữ hướng cũ. Sau mặt thứ sáu chuyển sang Review.

### Hình thức

Nền sáng #F4FAFA hoặc tối #0D2023, chữ #143234 trên nền sáng, đường ngắm #80DED9 có viền tối và cảnh báo #FFD166. Dùng Be Vietnam Pro, tiêu đề 20–24sp, hướng dẫn 14–16sp. Chỉ dẫn chuyển mặt thay đúng vùng khung ngắm. Thanh sáu mặt có nhãn, dấu chọn và vùng chạm tối thiểu 48dp.

    Mặt phải                      1/6
    Cạnh trên trắng          Tâm đỏ
    ┌───────────────────────────────┐
    │   Lưới màu hoặc cube 3D       │
    └───────────────────────────────┘
    Gợi ý duy nhất          Tự chụp
    [          Chụp mặt             ]
    F✓    R    B    L    U    D
    Xem lại cách xoay

## Quy tắc nhận diện

- Phân tích nền trên CameraX, tối đa 10 lượt/giây. Cùng một hệ tọa độ cho lưới và điểm lấy mẫu. Chỉ giữ mẫu RGB trung vị và đặc trưng chất lượng trong RAM. Không lưu ảnh, không thêm quyền hoặc model.
- Kiểm tra ánh sáng, vùng cháy sáng, vị trí và độ sắc của các đường phân cách qua các lát cắt ngang/dọc. So sánh tâm với mặt đích và các tâm đã lưu, báo trùng hoặc sai hướng. Mẫu tối, cháy sáng hoặc sai tâm không được báo sẵn sàng.
- Mốc ban đầu 400ms ổn định cho chụp tay, 900ms cho tự chụp. Chỉ tự chụp khi lưới rõ và không có ô nghi vấn. Khi đường viền yếu hoặc màu khó phân biệt, cho phép chụp để kiểm tra tay kèm cảnh báo. Vẫn có đường nhập tay nếu không thể đọc tâm.
- Dùng tâm đã lưu làm tham chiếu theo màu vật lý. Sau sáu mặt phân loại lại theo đủ sáu tâm. Ô không chắc chắn cần xác nhận hoặc sửa. Giữ lựa chọn tay, không ép số lượng từng màu. Không suy ra hướng trong mặt từ màu tâm.
- Ngưỡng là heuristic cần hiệu chỉnh trên máy thật. Các cạnh mờ hoặc lệch là chỉ báo chất lượng, không chứng minh đã tìm được Rubik trong ảnh. Không dùng kết quả ổn định làm xác suất đúng.

## Hướng và dữ liệu

Lưu ánh xạ màu vật lý theo URFDLB cùng bản nháp và lời giải. Đọc phiên trước nâng cấp với hướng mặc định. Solver và permutation hoạt động trong hệ mặt logic cũ. UI, phân loại màu và căn hướng dùng chung ánh xạ.

| Chuyển | Thao tác khi nhìn theo preview camera sau | Tâm đích / cạnh trên |
| --- | --- | --- |
| F → R | Đưa mặt bên phải ra trước | R / U |
| R → B | Đưa mặt bên phải ra trước | B / U |
| B → L | Đưa mặt bên phải ra trước | L / U |
| L → U | Đưa mặt bên phải ra trước rồi đưa mặt trên ra trước | U / B |
| U → D | Lật nửa vòng quanh trục ngang | D / F |

Mỗi chuyển động dùng phép quay cứng quanh trục màn hình. Không áp dụng move cho khối. Không tạo bước giải, không ghi checkpoint từ animation. Ưu tiên đường ngắn giữa hai hướng chuẩn khi đổi mặt thủ công.

## Nghiệm thu

1. Test mẫu tối đứng yên, cháy sáng, mờ/lệch, trùng mặt, sai tâm, thiếu tin cậy, tự chụp, ngắt luồng và sửa tay.
2. Kiểm tra 24 hướng cầm, đích và cạnh trên cho mọi cặp mặt, đặc biệt L → U → D. Kiểm tra đọc phiên cũ và khôi phục hướng mới.
3. Build, lint, unit test và smoke UI trên emulator. Test thiết bị riêng theo [ROADMAP](ROADMAP.md) với khối bất đối xứng đã biết 54 ô, đủ 100 lượt, 5 khối, 3 điều kiện sáng và 2 máy. Mục tiêu ≥90% lượt đúng cả khối trước sửa tay. Đo cả lần báo nhầm, số lần chụp lại và tốc độ phân tích.
4. Kiểm tra từ chối camera, đổi mặt khi camera đang chạy, thoát nền, quét lại, TalkBack và phóng chữ. Chỉ ghi đã đạt khi có bằng chứng.
