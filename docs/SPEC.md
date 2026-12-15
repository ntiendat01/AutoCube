# AutoCube — Product & functional specification

Baseline 10/12/2026. Phạm vi: [SCOPE.md](SCOPE.md). Quy ước kỹ thuật: [ARCHITECTURE.md](ARCHITECTURE.md).

## Luồng chính

```mermaid
flowchart TD
    A[Trang bắt đầu] --> B{Camera hoặc nhập tay}
    B --> C[Chọn hướng chuẩn và quét 6 mặt]
    B --> D[Nhập màu 6 mặt]
    C --> E[Xem và sửa 54 ô]
    D --> E
    E --> F{Trạng thái hợp lệ?}
    F -- Không --> E
    F -- Có --> G[Tính và kiểm chứng lời giải]
    G --> H[Căn hướng cầm khối]
    H --> I[Xem động tác và tự xoay]
    I --> J[Xác nhận đã xoay]
    J -- Còn bước --> I
    J -- Hết bước --> K[Kiểm tra khối thật]
    K -- Đúng --> L[Hoàn tất]
    K -- Chưa đúng --> M[Quét lại và tính lại]
    I -- Bị lệch --> M
    M --> C
```

## FR-01 — Bắt đầu và quyền camera

Màn đầu có “Quét Rubik”, “Nhập màu thủ công”, và “Tiếp tục” nếu có phiên. Chỉ hỏi quyền khi chọn quét; từ chối vẫn có đường nhập màu. Trường hợp từ chối vĩnh viễn có nút mở cài đặt. Quay lại từ cài đặt phải đọc lại quyền. Không yêu cầu quyền thư viện ảnh.

**AC:** lần mở đầu offline đi đến nhập màu được; không crash nếu camera bị app khác dùng hoặc quyền bị thu hồi. Tạo phiên mới khi có phiên cũ cần lựa chọn rõ “Tiếp tục phiên cũ”/“Bắt đầu lại”.

Từ 15/12/2026, Home ưu tiên Tiếp tục trước mô hình. Tiến độ camera tính mặt đã có mẫu tâm, nhập tay tính ô ngoài tâm trên 48. Khi kết hợp hai cách, hiện số mặt quét và ô còn thiếu riêng. Phiên giải hiển thị nước cần làm hoặc nhắc kiểm tra khối thật. Chi tiết tại [đợt 2](EXPERIENCE_POLISH.md).

## FR-02 — Hướng khối và quét

Chi tiết Smart Scan và hoạt ảnh xoay cả khối nằm trong [SMART_SCAN.md](SMART_SCAN.md). Bản alpha chọn một trong 24 hướng của khối màu chuẩn.

Người dùng chọn một mặt làm F (trước), mặt kề phía trên làm U. Hai màu tâm xác định frame chuẩn; không hardcode trắng luôn là U. UI ghi màu tâm “trên” và “trước”. Theo wizard đưa lần lượt F, R, B, L, U, D về phía camera, có animation xoay toàn khối và dấu cạnh trên. Thứ tự thu thập khác thứ tự serialize.

Định hướng ảnh chuẩn, khi nhìn trực diện từng mặt:

| Mặt đang chụp | Cạnh trên hướng về mặt | Cạnh phải hướng về mặt |
| --- | --- | --- |
| F | U | R |
| R | U | B |
| B | U | L |
| L | U | F |
| U | B | R |
| D | F | R |

Wizard phải minh họa chuyển tiếp đúng bảng này, đặc biệt L→U và U→D. Mỗi mặt được nhìn trực diện, 9 ô ở trong khung, không mirror preview camera sau. Tâm trùng mặt đã lưu thì cảnh báo quét trùng. Không suy ra rotation trong mặt chỉ từ màu tâm.

Preview có khung 3×3, nhãn mặt, số mặt đã lưu, hướng cạnh trên và gợi ý duy nhất tại mỗi thời điểm: “Đưa khối vào khung”, “Giữ yên”, “Tránh chỗ phản sáng” hoặc “Sẵn sàng chụp”. Mặc định dùng nút chụp. Người dùng có thể bật tự chụp để xem lại khi ổn định và đủ điều kiện chất lượng. Chỉ chuyển mặt sau khi lưu thành công. Sau chụp hiển thị 9 ô để xác nhận. Có chụp lại và quay lại mặt trước.

Vision lấy mẫu vùng trong sticker, tránh viền; dùng màu tâm làm tham chiếu, giữ mẫu màu số học để phân loại lại sau đủ 6 tâm. Ô chưa chắc phải được gắn cờ và sửa/xác nhận, không ép đủ 9 ô mỗi màu để che sai số. Threshold chất lượng là tham số cần hiệu chuẩn ở M0/M3.

**AC:** quét đúng cube bất đối xứng theo wizard tạo đúng cùng 54 facelet với ground truth; màn hình xoay/crop không đảo hàng cột. Quét sai hướng hoặc xoay lớp giữa chừng không được âm thầm “sửa” thành một cube khác.

## FR-03 — Review và nhập tay

Lưới net U ở trên, L-F-R-B ở giữa, D dưới F; chọn mặt để mở editor 3×3 có touch target lớn. Mỗi ô có màu + tên/nhãn hỗ trợ; hiển thị số lượng mỗi màu x/9. Tâm xác định danh tính mặt, không sửa lẻ tùy tiện: đổi tâm yêu cầu thiết lập lại mapping hướng và validate lại toàn bộ.

Nhập tay dùng cùng quy tắc hướng như camera; cho chọn 6 màu tâm khác nhau và điền phần còn lại. Hỗ trợ xoay dữ liệu một mặt 90° trong review với bản xem trước và xác nhận, phục vụ sửa ảnh quét sai cạnh trên. Sau mọi edit, bỏ lời giải cũ và kết quả validation cũ.

**AC:** nút “Tìm lời giải” chỉ hoạt động khi đủ dữ liệu, không còn ô chưa xác nhận và validation hợp lệ; thiếu màu/sai count hiển thị lỗi có vị trí nếu xác định được.

Lưới net giữ từng mặt vuông, nhãn số ô thiếu nằm ngoài lưới. Editor đọc hàng, cột và màu đang chọn, có Ô thiếu tiếp theo. Thao tác này chỉ đổi ô chọn. Lưu màu vẫn phải do người dùng chọn rõ ràng.

## FR-04 — Validate

Thứ tự: đủ 54 ô → 6 tâm khác nhau và 9 ô/màu → mapping facelet/cubie hợp lệ → mỗi edge/corner đúng một lần → tổng twist corner mod 3 = 0 → tổng flip edge mod 2 = 0 → parity permutation edge/corner bằng nhau.

Lỗi có mã typed: `Incomplete`, `ColorCount`, `DuplicateCenter`, `InvalidCubie`, `DuplicateCubie`, `CornerTwist`, `EdgeFlip`, `ParityMismatch`. UI không buộc người mới hiểu parity: “Các màu hiện tại chưa tạo thành khối hợp lệ. Kiểm tra hướng và các ô được đánh dấu hoặc quét lại.” Chỉ đánh dấu ô liên quan khi có bằng chứng; lỗi toàn cục không quy chụp một ô cụ thể.

**AC:** khối đã giải được nhận diện mà không gọi solve thừa; một cạnh lật, một góc xoắn và hoán đổi hai cạnh riêng lẻ bị từ chối, kể cả đủ 9 ô/màu.

## FR-05 — Tính lời giải

Tính trên thiết bị bằng solver two-phase qua interface, thử tìm nhanh trong phạm vi bốn nước trước. Bảng tìm kiếm được đóng gói offline và kiểm tra checksum, có thể sinh lại khi asset không đọc được. Chi tiết tại [SOLVER_OPTIMIZATION.md](SOLVER_OPTIMIZATION.md). Trạng thái `Initializing`, `Solving`, `Ready`, `Timeout`, `Failed`; có hủy và thử lại. Thời hạn solve mặc định 10 giây sau initialization. Callback của request cũ không được ghi đè session mới.

Solver trả list move trong 18 nước U/R/F/D/L/B với suffix rỗng, `'`, `2`. Mỗi nước 180° tính là một bước UI, hướng dẫn rõ “xoay nửa vòng”. Replay bằng domain engine từ trạng thái đầu phải solved trước khi chấp nhận. Không gọi lời giải “ngắn nhất”; mục tiêu là đủ ngắn, đúng và tính nhanh.

**AC:** lời giải sai bị chặn; timeout không treo UI; cancellation không trả lời giải muộn vào phiên khác; solved input cho danh sách rỗng và đi đến xác nhận hoàn tất.

## FR-06 — Hướng dẫn giải

Luồng phục hồi theo [SMART_RECOVERY.md](SMART_RECOVERY.md), giao diện 3D và xem trước theo [GUIDE_UI.md](GUIDE_UI.md).

Trước bước đầu, hiển thị hai màu tâm U/F và yêu cầu căn khối đúng hướng. Mỗi bước có cube 3D, highlight lớp, mũi tên, số bước và câu hướng dẫn. Ví dụ R: “Xoay mặt phải ¼ vòng theo chiều kim đồng hồ khi nhìn thẳng vào mặt phải.” Kèm animation để tránh hiểu nhầm từ góc nhìn trước.

- “Toàn bộ bước xoay”: Align có ô thu gọn, Guide có thanh bước hiện tại và tối đa bốn bước tiếp theo. Mở bảng từ dưới để xem toàn bộ lời giải. Chạm nước khác trong Guide mở chế độ tham khảo, thay nút xác nhận bằng Về bước hiện tại. Mở, đóng, xem trước hoặc chạy animation không đổi k.
- “Xem lại động tác”: animation từ S(k) sang S(k+1), sau đó giữ minh họa; không đổi k.
- “Đã xoay”: tăng k đúng một lần, lưu checkpoint, sang bước tiếp theo.
- “Xem bước trước”: chế độ xem tham khảo, luôn ghi rõ đang xem lại; thoát trở về bước hiện tại, không làm lùi khối thật hay k.
- “Tôi bấm nhầm”: hỏi đã xoay khối thật chưa. Nếu chưa, giảm k một bước và lưu; nếu đã xoay, giữ k. Nếu không chắc, quét lại.
- “Khối không giống hình”: tạm dừng, cho căn lại U/F, hoặc quét lại đủ 6 mặt để tạo lời giải mới từ khối hiện tại.
- “Tạm dừng”: lưu tiến độ; resume phải nhắc kiểm tra hướng và xác nhận khối không bị xoay thêm.

Guide có kéo orbit, pinch/zoom bằng nút, góc nhìn thấy mặt B/L/D khi mở nước đó và mini cube ở hướng U/F. Góc camera không thay đổi frame cầm trong lời giải; xoay góc xem mô hình không thay đổi ký hiệu nước đi. Có nút reset góc xem về U/F và mini cube giữ frame tham chiếu.

Nút mở rộng cho phép quan sát và phát lại nước đang xem ở toàn màn hình. Đóng hoặc Back giữ bước, góc và mức phóng hiện tại. Chỉ màn Guide ở bước đang làm có hành động xác nhận. Khi mặt xoay gần như nhìn ngang hoặc bị khuất, ẩn mũi tên và gợi ý “Xem mặt”.

Thanh bước và bảng Toàn bộ trong Guide bám theo bước đang xem. Khi tham khảo, ẩn xác nhận và phục hồi, cho phép duyệt hai chiều và về bước cần làm bằng nút quay lại hoặc nút có số bước đích. Toàn màn hình cho duyệt bước ở chế độ chỉ xem. Đóng giữ bước đang xem, không thay số đã xác nhận.

Cả hai bố cục tách hướng cầm U/F khỏi góc quan sát. Cho chọn Trước hoặc Sau tại cùng góc nhìn. Sau khi xoay, thay mũi tên bằng dấu ở những vị trí có màu dự đoán thay đổi và tổng số ô đổi màu trên khối. Khi hệ thống tắt hoạt ảnh, chuyển hình tĩnh theo thao tác người dùng.

**AC:** nhấn nhanh hai lần không bỏ bước; replay không tăng tiến độ; k là số bước người dùng xác nhận và S(k) luôn bằng apply(initial, moves.take(k)). Sau mất tiến trình ở giữa animation, phục hồi k cuối đã lưu và hỏi người dùng đã xoay thêm hay chưa.

## FR-07 — Kết thúc và phục hồi

Từ 15/12/2026, bảng Toàn bộ ở Align và Guide có nút **Hoàn thành** cố định dưới danh sách. Nút mở câu hỏi “Khối Rubik đã giải xong?” với lựa chọn **Khối đã giải** hoặc **Tiếp tục xem**. Xác nhận khối thật đã đồng màu cả sáu mặt kết thúc phiên trực tiếp, kể cả khi chưa xác nhận từng nước. Hủy hoặc Back giữ nguyên bảng và tiến độ. Đây là hành động kết thúc phiên riêng, không tự tăng k để lấp các bước chưa xác nhận. Nếu lưu thất bại, giữ phiên và cho thử lại. Không thêm nút này vào mô hình toàn màn hình.

Hết move chỉ hiển thị “Đã hết các bước — khối của bạn đã hoàn thành chưa?”. “Khối đã giải” ghi `CompletedByUser`; “Chưa đúng” đi đến quét lại. Không hiển thị “Camera đã xác minh” trong MVP. Phiên có một checkpoint active. Quét lại có thêm một phiên dự phòng cho đến khi thay lời giải thành công. Xem bước trước là chế độ tham khảo trong phiên, không phải lịch sử nhiều phiên. Xóa phiên xóa dữ liệu đã lưu.

Quét lại từ guide giữ phiên cũ cho đến khi trạng thái mới được xác nhận; khi người dùng bắt đầu thay đổi khối hoặc không chắc trạng thái cũ, đánh dấu phiên cũ cần kiểm tra trước khi resume. Lời giải mới thay thế toàn bộ plan, reset k = 0 và tăng revision, không nối đuôi lời giải cũ.

So sánh trạng thái trong phục hồi cho chọn sáu mặt, kéo và zoom. Đổi giữa hai hình giữ cùng góc nhìn, không ghi checkpoint. Xác nhận nhầm vẫn chỉ lùi khi người dùng trả lời chưa xoay khối thật.

## Phi chức năng

- MinSdk 26 là baseline đề xuất; targetSdk/compileSdk chọn theo yêu cầu và toolchain hiện hành lúc triển khai.
- UI phản hồi thao tác trong 100ms mục tiêu; camera preview ≥24fps và analysis ≥5fps trên thiết bị tham chiếu trong điều kiện hỗ trợ. Đo riêng latency từ frame đến gợi ý, mục tiêu p95 ≤250ms.
- Pause/background giải phóng camera; session snapshot bền vững sau mỗi edit được xác nhận và mỗi bước; ảnh thô không lưu.
- Có dark/light theme, font scale 200%, TalkBack, giảm chuyển động, không dùng riêng màu để truyền lỗi hoặc chọn mặt.
- Cài đặt rung, giảm chuyển động và tốc độ minh họa lưu riêng qua các lần mở app. Rung theo hệ thống, chỉ phát sau lưu mặt hoặc xác nhận nước thành công. Giảm chuyển động thay hoạt ảnh bằng hình tĩnh trong Guide và chuyển mặt quét, luôn tôn trọng hệ thống tắt hoạt ảnh.
- Benchmark và bài test camera ghi model máy, Android version, ánh sáng, cube, cấu hình và sample size. Không lấy emulator làm bằng chứng chất lượng camera.

Chi tiết triển khai Review và quét lại một mặt tại [SMART_REVIEW.md](SMART_REVIEW.md). Nút giải dựa trên validation hiện tại. Lượt quét lại đơn lẻ giữ nguyên năm mặt còn lại.
