# AutoCube — Kiến trúc kỹ thuật

## Quyết định nền tảng

| Quyết định | Lý do và giới hạn |
| --- | --- |
| Android native Kotlin + Compose + Material 3 | Tích hợp camera/lifecycle và UI Android trực tiếp |
| ViewModel, StateFlow, unidirectional data flow | UI render từ state; event rõ ràng, tránh tiến độ lệch giữa màn |
| Domain Kotlin/JVM thuần | Test logic Rubik nhanh, không phụ thuộc camera hoặc Android |
| CameraX Preview + ImageAnalysis | Quản lý camera gắn lifecycle; pipeline mẫu màu trên thiết bị |
| Solver two-phase qua adapter | Tách thuật toán khỏi UI, kiểm chứng và thay implementation được |
| Một phiên active lưu app-private | Phục hồi phiên; chưa cần database lịch sử |
| Offline hoàn toàn | Không backend/tài khoản; solver và dữ liệu cần thiết đóng gói sẵn |
| Render cube bằng Compose Canvas với phép chiếu 3D | Khối đơn giản; prototype kiểm tra occlusion/animation trước khi chốt |

MinSdk 26 là đề xuất cho MVP. Không khóa con số phiên bản thư viện trong tài liệu: M0 chọn bộ tương thích và pin bằng version catalog, ghi lại trong README. Dependency injection ban đầu bằng constructor và app container nhỏ; chỉ thêm framework khi graph cần đến.

## Module và hướng phụ thuộc

```mermaid
flowchart TD
    App[app: Compose, ViewModels, navigation] --> Cube[core:cube - Kotlin JVM]
    App --> Solver[core:solver - JVM adapter]
    App --> Vision[core:vision - Android camera + recognition]
    App --> Data[core:data - session storage]
    Solver --> Cube
    Vision --> Cube
    Data --> Cube
```

Trong `app`, dùng package `feature/home`, `scan`, `review`, `guide`, `settings` và `ui/cube`, `ui/theme`. Không cần mỗi màn là một Gradle module. `core:cube` chứa state, move engine, validation, orientation, session model/ports; không import Android/Compose hoặc implementation solver. `core:solver` bọc thư viện solver JVM đã chọn; `core:vision` sở hữu camera adapter và xử lý ảnh; `core:data` hiện thực SessionRepository.

Renderer ban đầu ở `app/ui/cube`: vẽ sticker polygon từ tọa độ 3D, camera projection và depth sorting; animation xoay layer quanh trục dùng geometry từ engine. Camera orbit chỉ đổi view matrix. Nếu prototype không đáp ứng occlusion/performance, đổi renderer sau interface `CubeRenderer`, ghi ADR trước khi kéo engine đồ họa lớn vào app.

CubeScene chứa vector, camera và cung chỉ hướng, không thay state cube. CubeMesh cache vỏ cubie và sticker theo cube/move face/palette, để orbit không xây lại geometry. CubeViewport áp dụng phép quay layer dùng normal từ domain rồi chiếu camera. Test so endpoint với phép xoay nguyên domain và fixture R/F độc lập. Preview lấy apply(initial, prefix), không tạo plan hoặc cập nhật confirmed.

Guide giữ camera, tốc độ và index tham khảo trong Compose state. Chỉ footer ở chế độ bước hiện tại phát confirm với revision/index. ModalBottomSheet được gỡ khỏi composition khi đóng. Sự lựa chọn này giữ domain và storage gọn, đổi lại tốc độ xem chưa được lưu qua process death. Chi tiết ở [GUIDE_UI.md](GUIDE_UI.md).

Từ 14/12/2026, mỗi mặt nhỏ ghép vỏ và sticker vào cùng một phần tử để sắp theo độ sâu. Mesh chỉ dựng 54 bề mặt ngoài và thêm 18 mặt nhựa ở hai bên lớp cắt nếu có nước xoay. Canvas dùng chung khoảng cách camera để chiếu và loại mặt khuất. Thứ tự vẽ vẫn dựa trên tâm từng ô, có thể sai tại góc nhìn rất xiên trong lúc chuyển động. Chế độ toàn màn hình dùng chung góc nhìn và phát lại của Guide. Khi mở, thay vùng vẽ bên dưới bằng khoảng trống cùng kích thước để giữ vị trí cuộn và tránh vẽ khối chính hai lần.

Trong Guide, `GuideStep` tính trạng thái trước từ tiền tố của lời giải và trạng thái sau bằng `Cube.apply`. So sánh theo cùng vị trí URFDLB. Chỉ ở ảnh sau mới dựng mesh tĩnh có dấu đổi màu. Cách này dùng cùng engine cho mọi điểm kết thúc, đổi lại phải tính lại tiền tố khi chuyển bước. `GuidePlayback` có vòng đời theo bước đang xem. Đổi bước hủy hoạt ảnh cũ, còn mở rộng dùng cùng trạng thái phát lại. Chỉ số xem không lưu xuống checkpoint. Nút trên thanh tiêu đề dùng cùng bộ xử lý Back của Android để thoát tham khảo trước khi rời Guide.

## Domain contracts

```kotlin
enum class Face { U, R, F, D, L, B }
enum class CubeColor { WHITE, YELLOW, RED, ORANGE, GREEN, BLUE }
data class Move(val face: Face, val quarterTurns: Int) // chỉ 1, 2, 3
// FaceletCube: đúng 54 Face IDs; constructor kiểm tra kích thước.
// ColorScheme: ánh xạ bijective Face <-> CubeColor từ 6 tâm.
// ValidCube: chỉ validator được tạo sau mọi invariant.
interface CubeSolver {
    suspend fun solve(cube: ValidCube, limits: SolveLimits): SolveResult
}
interface SessionRepository {
    suspend fun loadActive(): SolveSession?
    suspend fun save(session: SolveSession)
    suspend fun clear()
}
```

Các đoạn trên là hợp đồng dự kiến, chưa phải source compile được. Collections phải defensive-copy hoặc immutable. `SolveResult` phân biệt Success, Timeout, Cancelled, Failure; Success chỉ phát ra sau replay verification.

`SolveSession` gồm `schemaVersion`, `id`, `revision`, `phase`, `colorScheme`, `scanDraft`, `initialCube?`, `solution?`, `confirmedMoveCount`, `orientation`, `completionStatus`, `updatedAt`. Solution ghi `solverId/version`, hash input và moves. `scanDraft` lưu mặt đã xác nhận, nhãn màu và thống kê mẫu cần thiết; không lưu ảnh. `predictedState` tính lại từ initial + prefix thay vì lưu một bản thứ hai dễ lệch.

## Quy ước tọa độ và serialization

- Hệ tay phải: +X = R, +Y = U, +Z = F. Whole-cube rotation thuộc orientation, không làm đổi trạng thái puzzle trong frame canonical.
- Serialize facelet theo U1..U9, R1..R9, F1..F9, D1..D9, L1..L9, B1..B9. Mỗi mặt hàng trước cột sau, nhìn trực diện mặt đó với cạnh trên ở bảng FR-02.
- Solved string: `UUUUUUUUURRRRRRRRRFFFFFFFFFDDDDDDDDDLLLLLLLLLBBBBBBBBB`.
- Màu vật lý đổi sang Face ID bằng tâm, không theo quy ước trắng/vàng hardcode. Scheme không tiêu chuẩn vẫn được nếu đủ 6 màu phân biệt và trạng thái cubie hợp lệ.
- Clockwise là nhìn thẳng từ ngoài vào mặt đó; `quarterTurns = 3` nghĩa là prime, animation −90°, không quay demo +270°.
- Khi convert cubie representation, edge/corner ordering phải theo contract adapter đã chọn, có fixture độc lập. Không trộn ordering nội bộ solver với ordering renderer.
- Giữ một engine permutation làm nguồn chân lý; solver độc lập được kiểm tra đầu ra bằng engine này.

## Pipeline camera

[Smart Scan](SMART_SCAN.md) dùng ColorScheme trong core:cube để đổi giữa 6 màu vật lý và Face logic. Snapshot v2 ghi chuỗi sáu chỉ số màu theo URFDLB và kiểm tra hướng hợp lệ. Snapshot v1 dùng hướng mặc định. Bản alpha chỉ xoay bố trí tâm chuẩn, chưa hỗ trợ bố trí tâm tùy ý.

FrameSampler lấy màu và lát cắt đường phân cách trong cùng tọa độ ngắm. ScanQuality xử lý tín hiệu trước khi gửi kết quả lên UI. Mức tin cậy thấp chỉ cho kiểm tra tay. Giữ cách phân tích nhẹ này để chạy offline, đổi lại cần đo ngưỡng trên từng nhóm thiết bị. ScanRotation tìm chuỗi xoay toàn khối ngắn giữa hai tư thế qua 24 hướng, dùng chung phép chiếu 3D và không thay đổi engine. Việc dừng camera khi minh họa tránh lấy mẫu lúc đang đổi mặt, đổi lại camera cần khởi động lại sau chuyển động.

```text
CameraX ImageProxy
  → rotation/crop transform
  → kiểm tra khung căn + chất lượng
  → lấy mẫu 9 vùng sticker (tránh viền/phản sáng)
  → đặc trưng màu + độ ổn định theo thời gian
  → Observation cho preview
  → người dùng chụp/xác nhận
  → normalize face orientation
  → ScanDraft → review → validate
```

MVP bắt đầu bằng ROI 3×3 cố định với hướng dẫn căn khối; không giả định tự nhận diện khối ở vị trí/góc bất kỳ. Nếu méo phối cảnh vượt ngưỡng, yêu cầu căn lại. Spike có thể bổ sung quadrilateral detection và homography khi có bằng chứng ROI không đạt mục tiêu; OpenCV là dependency tùy kết quả spike, không bắt buộc mặc định.

Phân loại bằng đặc trưng màu chuẩn hóa và tham chiếu 6 tâm; màu trắng cần tách bằng chroma/lightness, các màu còn lại cần đo ở nhiều ánh sáng. Chọn thuật toán/threshold dựa corpus, không dùng ngưỡng RGB tùy ý làm cam kết. Quality score chưa được hiệu chuẩn không được hiển thị như xác suất chính xác.

CameraX dùng `STRATEGY_KEEP_ONLY_LATEST`, executor nền, `ImageProxy.close()` trong `finally`. Giữ một tác vụ analysis đang chạy; hủy theo lifecycle; không giữ ImageProxy sau khi đóng. Observation chứa timestamp, face target, session revision và transform version; bỏ kết quả cũ khi đổi mặt/cấu hình/phiên. Mapping sensor→preview→ROI và row stride/pixel stride cần test riêng.

## Solver lifecycle

1. Validate trước khi gọi adapter; chốt input và revision bất biến.
2. Thử tìm lời giải trong bốn nước bằng bảng gặp nhau hai chiều. Nếu chưa có kết quả, nạp bảng asset v1 với checksum cố định, lỗi đọc thì tạo lại offline. First-run phải offline; nếu tạo tables tại máy phải benchmark riêng thời gian và bộ nhớ.
3. Chạy search trên CPU dispatcher giới hạn, giữ UI có thể hủy.
4. Timeout phải được engine hỗ trợ bằng deadline/cancellation checks. Bọc code blocking không hợp tác bằng `withTimeout` đơn thuần không đảm bảo dừng CPU; đây là tiêu chí chọn implementation ở M0.
5. Parse moves, replay và kiểm tra solved; chỉ commit solution nếu session revision chưa đổi.
6. Nếu hủy thì bỏ output đến muộn và giải phóng worker; không khởi chạy vô hạn nhiều search đồng thời.

Đợt [tối ưu solver](SOLVER_OPTIMIZATION.md) bổ sung nhánh gần solved, asset tạo từ code dự án và StateFlow Preparing/Searching/Idle. Tên asset có đuôi .acb để Android giữ nguyên nội dung gzip, đã kiểm tra tên trong APK.

Bản alpha đã hiện thực two-phase trong `core:solver`, không vendor thư viện hoặc tables ngoài. Quyết định và giới hạn tại [IMPLEMENTATION_STATUS.md](IMPLEMENTATION_STATUS.md). Việc chọn engine phát hành vẫn cần benchmark trên Android. M0 đánh giá nguồn gốc/license của code và tables, JVM compatibility, cold/warm latency, cancellation và fixture correctness. Không vendor code chỉ vì tìm được online.

## Session state machine và persistence

Smart Recovery dùng snapshot v3, giữ draft mới và một SavedPlan previous trong cùng AtomicFile. Đọc tương thích v1/v2. SessionRepository nằm ở core:cube, SessionStore ở core:data và AppViewModel nhận repository/solver qua constructor để test lỗi và hủy. Đây là một thay đổi nhỏ tại ranh giới storage, không thêm framework DI. Xóa previous và lưu lời giải thay thế là cùng transaction. Nếu lỗi ghi, UI giữ state trước commit. Restore giữ confirmed, tăng revision, đi qua kiểm tra khi resume. Chi tiết ở [SMART_RECOVERY.md](SMART_RECOVERY.md).

Hoàn thành từ bảng toàn bộ dùng sự kiện `completeFromOverview(revision, index)` ở ViewModel. Chỉ nhận ở Align hoặc Guide, khi rảnh và không trong recovery. Kiểm tra revision/index để loại callback cũ. Sau xác nhận khối thật, ghi một checkpoint rỗng và chuyển Complete mà không tạo chuỗi xác nhận bước giả. Lỗi lưu giữ phiên cũ. Tradeoff là không lưu thời điểm hoặc lịch sử hoàn thành qua khởi động lại, phù hợp luồng Complete hiện có.

Route History và trạng thái so sánh chỉ thuộc UI. Không ghi checkpoint khi duyệt hình. Ra nền từ History/Guide/Check về Align, resumeCheck khóa tiếp tục cho đến khi người dùng trả lời. Trạng thái hỏi lại không cần ghi disk vì mọi phiên nạp từ disk đều hỏi lại. Khi commit lời giải đã bắt đầu, nút hủy solver kết thúc để tránh coroutine bị hủy giữa ghi disk và công bố state.

```mermaid
stateDiagram-v2
    [*] --> Draft
    Draft --> Reviewing: đủ 6 mặt
    Reviewing --> Draft: chụp lại / nhập thêm
    Reviewing --> Solving: valid
    Solving --> Reviewing: cancel / error / timeout
    Solving --> Aligning: solution verified
    Aligning --> Guiding: hướng cầm được xác nhận
    Guiding --> Paused: background / pause
    Paused --> Aligning: resume
    Guiding --> AwaitingCompletion: k bằng số moves
    AwaitingCompletion --> Completed: người dùng xác nhận
    AwaitingCompletion --> Draft: quét lại
    Guiding --> Draft: quét lại
```

Reducer duy nhất nhận event và tạo session mới. `ConfirmMove(sessionId, revision, expectedIndex)` chỉ hợp lệ khi index khớp k và đang Guiding. Mỗi commit tăng revision, nên callback hoặc double tap cũ không tăng k lần nữa.

Storage dùng snapshot JSON có version, ghi nguyên tử qua temp/rename hoặc AtomicFile trong app-private storage; serialize writes bằng mutex/actor để checkpoint cũ không ghi đè mới. Chỉ mở bước kế sau khi lưu thành công; lưu thất bại giữ draft trong RAM và thông báo retry. Mọi thay đổi đã commit là một transaction gồm k, phase và revision. Cấu hình trải nghiệm hiện dùng SharedPreferences app-private qua ExperienceViewModel. Nếu thêm history nhiều phiên mới đánh giá Room.

SavedStateHandle giữ route/session ID nhỏ; snapshot disk là nguồn phục hồi bền vững. Reload kiểm tra schema, hash, range của k và replay solution. Snapshot hỏng phải mở đường bắt đầu mới, không crash. Process death trong Solving phục hồi về Reviewing hoặc chạy request mới; trong Guiding phục hồi qua Aligning. Process death giữa xoay vật lý và bấm nút không thể suy ra trạng thái thật: hỏi đã xoay chưa, hoặc quét lại.

## Mở rộng live tracking sau MVP

Thêm `MoveObserver` xuất observation: visible facelets, pose, chất lượng, timestamp. Tracker so sánh trạng thái quan sát với S(k), S(k+1) và candidate sai bước; phải có trạng thái `Ambiguous`, `Occluded`, `Reorienting`, `Mismatch`. Một mặt nhìn thấy không luôn đủ để phân biệt nước đi hoặc xoay toàn khối. Auto-confirm chỉ bật khi bằng chứng đủ và ổn định; fallback xác nhận tay/quan sát thêm mặt. Không đưa tracker vào logic P0 chỉ để dự phòng.

## Nguồn tham khảo

Đã đối chiếu ngày 10/12/2026; các mục tiêu hiệu năng và thiết kế module ở trên là đề xuất của dự án.

- [Android architecture recommendations](https://developer.android.com/topic/architecture/recommendations): cơ sở cho UI/data separation và UDF.
- [CameraX Image analysis](https://developer.android.com/media/camera/camerax/analyze): backpressure, lifecycle và đóng ImageProxy.
- [Kociemba two-phase](https://kociemba.org/math/twophase.htm): nền tảng thuật toán giải hai pha.
- [Kociemba facelet level](https://kociemba.org/math/faceletlevel.htm): phép xoay và biểu diễn permutation.

## Smart Review

ReviewAnalysis là phép phân tích draft thuần Kotlin ở app, dùng CubeValidator hiện có. rescanFace là route tạm trong AppState, không thay schema checkpoint. Quét lại một mặt bỏ phân loại merge toàn khối để bảo toàn các mặt khác. Chỉ commit nhãn và mẫu mặt đích sau xác nhận màu. Chi tiết và tradeoff ở [SMART_REVIEW.md](SMART_REVIEW.md).

## Cài đặt trải nghiệm và phản hồi

`ExperienceViewModel` giữ `ExperienceOptions` bất biến qua StateFlow. Ba giá trị boolean lưu vào SharedPreferences app-private, tách với SessionRepository. Chọn hạ tầng có sẵn cho cấu hình nhỏ, chưa thêm thư viện lưu mới. Compose nhận tùy chọn qua CompositionLocal. Cài đặt tốc độ trong Guide và dialog dùng cùng nguồn dữ liệu.

`feedbackTick` trong AppState là bộ đếm tạm, chỉ tăng khi commit lưu mặt hoặc xác nhận nước thành công. UI phát haptic một lần theo sự kiện, tôn trọng cài đặt app và hệ thống. Bộ đếm không lưu xuống checkpoint nên reload không rung. Lỗi lưu hoặc callback cũ không tạo sự kiện.

`DraftProgress` tính riêng số ô ngoài tâm và mặt có mẫu tâm. Phục hồi so sánh hai trạng thái từ engine tại cùng camera, không ghi phiên khi duyệt hình. Chi tiết hành vi tại [đợt 2](EXPERIENCE_POLISH.md).
