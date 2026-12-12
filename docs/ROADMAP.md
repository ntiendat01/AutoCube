# AutoCube — Kế hoạch triển khai và xác minh

Thực hiện theo gate thay vì cam kết ngày phát hành trước khi có dữ liệu camera. Mỗi mốc kết thúc bằng demo chạy được và bằng chứng kiểm thử; các số đo ở đây chưa được thực hiện.

| Mốc | Kết quả cần có | Điều kiện chuyển mốc |
| --- | --- | --- |
| M0 — Thử nghiệm rủi ro | Solver JVM benchmark, demo 18 move, thử ROI trên camera, wizard orientation | Chọn solver/license, thiết bị tham chiếu, renderer, scan approach; khóa toolchain |
| M1 — Cube core | State, moves, facelet/cubie conversion, validator, solver adapter | Fixtures độc lập và corpus 1.000 scramble pass, timeout/cancel hoạt động |
| M2 — Luồng không camera | Nhập tay → solve → căn hướng → guide → complete, persistence | Một người giải được cube thật; resume và double tap đúng |
| M3 — Camera scan | CameraX, [Smart Scan và chuyển mặt](SMART_SCAN.md), 6 mặt, chất lượng mẫu, review/edit | Ground truth và orientation đúng; scan đạt gate chất lượng |
| M4 — UX và recovery | [Smart Recovery](SMART_RECOVERY.md), [Guide 3D](GUIDE_UI.md), lỗi camera, sửa màu, pause, accessibility | Full flow trên máy thật, các error state đều có đường ra |
| M5 — Beta | Bộ cài offline, test người mới, benchmark, tài liệu vận hành | Đạt tiêu chí SCOPE; không còn blocker, ghi known limitations |
| M6 — Nghiên cứu live | Theo dõi động tác, orientation và recovery | Đánh giá riêng trước khi nhận là scope phát hành |

## M0 — Các câu hỏi phải giải bằng thử nghiệm

1. Chọn máy Android tối thiểu và một máy tầm trung thực tế; ghi RAM, chipset, camera, OS. Không mặc định emulator đại diện máy thật.
2. So sánh implementation two-phase phù hợp phân phối: license, cold initialization, tables size, peak memory, cancellation, solution length. Nếu không đạt timeout, điều chỉnh search budget hoặc implementation và đo lại.
3. Dựng cube renderer nhỏ: kiểm tra R/R′, F/F′, B/B′, U/D/L và double turn. Dùng cube vật lý/fixture để tránh chiều quay sai cùng lúc ở engine và UI.
4. Quét khối có pattern bất đối xứng, kiểm tra cả 6 hướng trong FR-02. Mục tiêu chứng minh wizard giữ đúng facelet ordering trước khi tối ưu nhận diện.
5. Thu corpus tối thiểu 100 lượt quét hoàn chỉnh, ít nhất 5 cube vật lý (sticker/stickerless), 3 điều kiện ánh sáng trong nhà, 2 thiết bị. Phân tách calibration/evaluation theo phiên và cube để tránh dùng lại cùng frame. Dùng fixture có ground truth từ scramble đã biết; ghi seed, pose và nhãn. Corpus phục vụ phát triển được thu riêng với đồng ý của người tham gia; app production không lưu ảnh mặc định.

## Test matrix

| Nhóm | Kiểm tra | Bằng chứng |
| --- | --- | --- |
| Move engine | M⁴ = identity, M·M′ = identity, M² = M2 cho 6 mặt | JVM unit/property tests |
| Conventions | 18 move và chuỗi không giao hoán, roundtrip facelet/cubie | Expected fixtures độc lập, không sinh từ engine đang test |
| Validator | Solved, legal scrambles; count/tâm/cubie sai, cạnh lật, góc xoắn, parity sai | Test từng mã lỗi |
| Solver | 1.000 scramble seeded, solved input, timeout, cancel, output sai | Replay 100% success; báo cả tỷ lệ timeout và thời gian |
| Vision | 6 hướng chuẩn, glare, blur, đỏ/cam, trắng/vàng, nền màu | Corpus với ground truth, accuracy toàn khối và theo ô |
| Transform | Rotation 0/90/180/270, crop, stride, landscape | Synthetic frame tests + thiết bị thật |
| Session | Double tap, stale result, crash giữa ghi, resume, schema hỏng | Reducer/storage tests, process kill smoke test |
| UX | Nhập tay, permission deny/revoke, camera unavailable, quét lại | Instrumented/smoke scenarios |
| Accessibility | TalkBack, 200% font, giảm motion, tên màu, 48dp | Checklist và screenshots khi có app |
| Performance | Cold/warm solve, preview/analysis, 15 phút dùng camera | Báo model máy, OS, p50/p95, memory và nhiệt |
| Product | 10 người mới giải cube của họ | Tỷ lệ hoàn tất, thời gian, nơi cần hỗ trợ |

## Gate phát hành

- Hoàn thành mọi P0 và FR-01…07; đo các target tại SCOPE bằng protocol đã khóa.
- Không có lời giải sai được hiển thị, không mất checkpoint đã xác nhận, không tự tăng tiến độ.
- Cài mới ở airplane mode vẫn nhập/quét và giải được; không có download runtime ẩn.
- Cả từ chối quyền camera và camera lỗi đều chuyển được sang nhập tay.
- Các kết quả performance phải phân biệt cold init với solve và từng thiết bị; test không đạt thì sửa hoặc điều chỉnh scope minh bạch trước release.
- README có lệnh build/test thực tế; dependency versions, license và known limitations được ghi lại.

## Rủi ro và xử lý

| Rủi ro | Tín hiệu | Cách xử lý |
| --- | --- | --- |
| Sai hướng quét | Đủ màu nhưng invalid hoặc khối thực không khớp | Wizard cạnh trên, fixture bất đối xứng, xoay lại mặt hoặc quét lại |
| Nhầm đỏ/cam, trắng/vàng | Nhiều sửa tay dưới ánh sáng nhất định | Tham chiếu tâm, cảnh báo chất lượng, hiệu chuẩn corpus |
| Người dùng xoay sai | Khối khác mô hình dù k hợp lệ | Căn lại U/F; quét lại từ trạng thái thật |
| Nhầm tiến độ sau gián đoạn | Đã xoay nhưng chưa xác nhận | Màn resume hỏi thao tác; không tự suy đoán |
| Solver chậm hoặc không hủy được | Worker tiếp tục sau cancel, ANR/nóng | Chọn engine có deadline, bounded worker, benchmark cold/warm |
| Renderer sai chiều | Test đại số pass nhưng người dùng làm ngược | Fixture độc lập + review cube thật tất cả 18 move |
| Live tracking khó quan sát | Che tay, mặt khuất, nhiều candidate tương đương | M6 riêng, yêu cầu thêm góc nhìn hoặc fallback tay |

Ưu tiên bắt đầu M0 rồi M1/M2 để sớm có luồng giải hoàn chỉnh từ nhập tay. Camera được nối vào cùng domain contract ở M3, giúp tách lỗi nhận diện khỏi lỗi solver và hướng dẫn.

Đợt M4 có [Smart Review](SMART_REVIEW.md) và quét lại đúng mặt. Gate camera thật và kiểm thử người mới vẫn giữ như trên.
