# AutoCube — UI/UX implementation guide

Phiên bản 1.1 · 10/12/2026 · Android native / Jetpack Compose.

Đây là chuẩn thị giác và tương tác để triển khai MVP, bổ sung cho [DESIGN.md](DESIGN.md). Màu chủ đạo theo yêu cầu: **mint thiên xanh dương (cyan mint)**. File này là nguồn chuẩn cho token, typography, component và bố cục; [SPEC.md](SPEC.md) là nguồn chuẩn cho nghiệp vụ và tiến độ giải. Đây là đặc tả, chưa phải UI đã chạy trên thiết bị.

## Bản nâng cấp 3D và rút gọn nội dung — 10/12/2026

Yêu cầu mới của người dùng: tăng cảm giác 3D, giảm chữ dư. Các quyết định dưới đây thay thế phần mô tả thị giác cũ nếu có khác biệt:

- Cube dùng các cubie có vỏ tối, sticker bo góc và inset, perspective projection, ánh sáng theo mặt và bóng tiếp xúc. Cùng geometry/domain move transform như trước; demo không xác nhận bước.
- Vùng cube có nền mint nhẹ, góc bo 24dp, bóng tiếp xúc và viền vỏ bắt sáng. Màu sticker giữ nhận diện, ánh sáng theo góc nhìn chỉ áp dụng trên mô hình.
- Home chỉ giữ chip “3×3 · Offline”, headline hai dòng “Giải Rubik. / Từng bước một.”, cube và CTA. Không lặp lại câu mô tả luồng.
- CTA mint cao tối thiểu 58dp, radius 20dp, elevation 5dp/pressed 1dp; soft panel radius 24dp. Phân cấp text action nhỏ hơn CTA.
- Hướng cầm rút thành hai nhãn có swatch và tên màu. Setup chỉ giữ cảnh báo không xoay lớp; chi tiết đặt máy/ánh sáng vào “Hướng dẫn”.
- Guide nhóm ký hiệu, mặt và hướng xoay trong panel; vẫn giữ “Nhìn thẳng vào mặt đang xoay”. Trạng thái trước/sau nằm cùng hàng số bước. Replay, xác nhận và recovery giữ hành vi cũ.
- Review thay 6 dòng đếm màu bằng lưới 3×2 có nhãn truy cập tên màu/số lượng; net có mặt nổi nhẹ, vẫn chọn cả mặt để mở editor.
- Scan giữ mặt cần quét, hướng cạnh trên, tâm màu, một dòng chất lượng và CTA. Không xóa chỉ dẫn thiết yếu về orientation, sửa màu hoặc cảnh báo tâm sai.
- Trên màn thấp (<700dp), tên mặt và chiều xoay nằm trước cube; viewport dùng tỷ lệ ngang hơn để nhường chỗ cho thao tác.
- Màn Guide cố định thanh “Đã xoay”/recovery ở dưới; nội dung cube và lời hướng dẫn cuộn riêng trên màn nhỏ.
- Mỗi màn reset vị trí cuộn khi đổi route, để CTA/màn mới không mở ở giữa nội dung.

Đây là quy tắc bàn giao thiết kế, không phải tuyên bố visual QA đã pass. Ghi kết quả kiểm tra thực tế trong IMPLEMENTATION_STATUS.md.

## 1. Ý tưởng thiết kế

**Đối tượng:** người mới đang cầm Rubik thật, cần biết ngay bước tiếp theo và có thể nhìn màn hình từ giá đỡ điện thoại.

**Nhiệm vụ của giao diện:** đưa người dùng từ một khối đã xáo trộn tới khối đã giải bằng các hướng dẫn dễ làm theo, có thể sửa sai.

**Phong cách:** pastel sáng, chính xác và thân thiện; khoảng trống rộng quanh mô hình, typography rõ, một hành động nổi bật mỗi màn. Đồ họa có cấu trúc ô vuông lấy từ chính mặt Rubik.

**Dấu ấn** của Guide là lớp có viền mint và cung mũi tên trên mặt đang xoay. Nút bốn góc mở mô hình toàn màn hình. Scan dùng khung riêng để căn khối.

Bố cục: phần trên cho biết đang ở đâu, vùng giữa tập trung vào khối, phần dưới dành cho động tác kế tiếp và xác nhận. Chỉ Home có họa tiết 3×3 rất nhẹ phía sau cube; vùng Guide dùng nền phẳng để đọc màu chính xác. Không thêm dashboard thống kê, tab cộng đồng hoặc tính năng AI ngoài scope.

## 2. Color tokens

### Palette thương hiệu

| Tên | Hex | Vai trò |
| --- | --- | --- |
| Mint | `#80DED9` | Màu nhận diện; nền CTA chính, điểm nhấn |
| Mint deep | `#006568` | Text action và focus trên nền sáng |
| Mint wash | `#DDF6F3` | Panel nhẹ, trạng thái đã chọn |
| Canvas | `#F4FAFA` | Nền sáng lạnh, không ngả kem |
| Ink | `#143234` | Chữ chính |
| Paper | `#FFFFFF` | Sheet và surface nổi |

### Semantic tokens — ánh xạ Material 3

| Role | Light | Dark | Cách dùng |
| --- | --- | --- | --- |
| `primary` | `#80DED9` | `#80DED9` | Filled CTA |
| `onPrimary` | `#083B3D` | `#083B3D` | Chữ/icon trên CTA |
| `primaryContainer` | `#DDF6F3` | `#164649` | Panel chọn mặt, chip đang chọn |
| `onPrimaryContainer` | `#083B3D` | `#C7F5F0` | Nội dung trong container |
| `secondary` | `#006568` | `#80DED9` | TextButton, link, selection indicator |
| `onSecondary` | `#FFFFFF` | `#083B3D` | Nội dung khi secondary làm nền |
| `surface` | `#F4FAFA` | `#0D2023` | Nền màn |
| `surfaceContainer` | `#FFFFFF` | `#173034` | Card/sheet |
| `onSurface` | `#143234` | `#DDEEEE` | Tiêu đề, body |
| `onSurfaceVariant` | `#4C6668` | `#A8C2C4` | Nội dung phụ |
| `outline` | `#5D8183` | `#7D9D9F` | Viền input/control cần nhận biết |
| `outlineVariant` | `#D3E5E5` | `#355256` | Divider trang trí |
| `error` | `#B42318` | `#FFB4AB` | Icon/text lỗi |
| `errorContainer` | `#FEE4E2` | `#592521` | Panel lỗi |
| `onErrorContainer` | `#7A271A` | `#FFDAD6` | Text panel lỗi |

Token mở rộng: `focusRing` = secondary; `cameraLabelBackground` = `#0D2023`, `cameraLabelForeground` = `#FFFFFF`; `cameraReticle` = Mint với nét đệm Ink phía sau. Các nhãn trên camera dùng nền đặc để không phụ thuộc độ sáng frame. Component không được lấy `primary` làm màu chữ trên nền sáng vì mint nhạt thiếu tương phản.

CTA mint có chữ tối và viền Mint deep 1dp trong light mode để tách khỏi nền. TextButton/OutlinedButton dùng secondary. Progress track dùng outlineVariant, active segment dùng secondary; cả progress luôn có nhãn số. Selection có check/viền, không dùng riêng màu.

### Contrast đã tính trên màu đặc

| Cặp foreground / background | Tỉ lệ xấp xỉ |
| --- | --- |
| `#083B3D` / `#80DED9` — chữ CTA | 7.85:1 |
| `#006568` / `#F4FAFA` — text action | 6.50:1 |
| `#143234` / `#F4FAFA` — chữ chính | 12.96:1 |
| `#4C6668` / `#F4FAFA` — chữ phụ | 5.84:1 |
| `#DDEEEE` / `#0D2023` — chữ dark | 14.05:1 |
| `#5D8183` / `#F4FAFA` — viền control | 4.03:1 |

Các cặp trên được tính theo độ chói sRGB; chưa thay cho kiểm tra UI render thực, alpha, chữ trên camera hoặc mọi trạng thái component. Mục tiêu nội bộ: chữ thường ≥4.5:1; icon/viền thiết yếu ≥3:1. Không dùng chữ trắng trên Mint. Disabled có thêm lý do bằng text bên ngoài control.

### Tách màu Rubik khỏi màu ứng dụng

Palette sticker cố định theo DESIGN.md: trắng, vàng, đỏ, cam, xanh lá, xanh dương. Mint chỉ thuộc giao diện, không được đổi sticker xanh lá/xanh dương thành mint. Highlight lớp bằng outline và mũi tên, không phủ tint lên toàn bộ sticker. Màu input có tên đầy đủ, ví dụ “Xanh dương”; không ghi chung “Xanh”.

Mặc định giữ theme mint cả light/dark, theo chế độ sáng/tối hệ thống. MVP không tự bật dynamic color từ hình nền; đây là lựa chọn giữ màu thương hiệu. Nếu bổ sung tùy chọn dynamic color sau này, màu cube vẫn cố định.

## 3. Typography, spacing và icon

Dùng **Be Vietnam Pro** cho hai vai trò: display/heading 600–700, body/control 400–600. Bundle font vào `res/font` để hoạt động offline; kiểm tra dấu tiếng Việt, ký hiệu prime và ¼/½ trong bản font đưa vào app. Nguồn file và license: [Google Fonts — Be Vietnam Pro](https://github.com/google/fonts/tree/main/ofl/bevietnampro). Chưa tải font vào repo trong bước đặc tả này.

| Style | Size / line height | Weight | Dùng cho |
| --- | --- | --- | --- |
| Display | 32 / 42sp | 700 | Headline Home, thành công |
| Heading | 24 / 34sp | 600 | Tiêu đề nội dung |
| Title | 20 / 28sp | 600 | Động tác hiện tại |
| Body | 16 / 26sp | 400 | Hướng dẫn |
| Button | 16 / 24sp | 600 | CTA |
| Label | 14 / 20sp | 500 | Tên mặt, tiến độ, nội dung phụ |
| Move | 40 / 48sp | 600 | R, R′, F2; khung đủ rộng cho ký hiệu |

Không viết heading/control toàn chữ hoa; không letter-spacing rộng cho tiếng Việt. Ký hiệu nước đi đi cùng câu giải thích. Step counter có độ rộng ổn định để tránh nhảy layout.

- Spacing scale: 4 / 8 / 12 / 16 / 20 / 24 / 32 / 40dp. Lề điện thoại 20dp; khoảng giữa nhóm 24dp, giữa tiêu đề và body 8dp.
- Radius: CTA 16dp; sheet 24dp ở góc trên; panel 20dp; chip 12dp; sticker 4dp.
- Elevation: nội dung phẳng; card 0–1dp; sheet/dialog 3dp. Không đổ bóng mọi control.
- Icon vector thống nhất nét, visual size 24dp trong vùng chạm ≥48dp. Cặp icon + text cho Quét, Xem lại, Quét lại. Dùng icon độc lập cho Back/Settings với accessibility label.
- Không dùng emoji làm icon sản phẩm. Mũi tên xoay là vector theo hình học cube, phân biệt rõ clockwise/prime/double turn.

## 4. Layout và navigation

Thiết kế tham chiếu ở viewport 390×844dp, xác minh thêm 360×640dp. Kích thước vùng cube là linh hoạt, không lấy tổng các chiều cao cố định để ép mọi màn.

- `Scaffold`: top bar tối thiểu 56dp cộng system inset, content, bottom action area. Thanh dưới có padding 16dp trên/dưới + navigation inset; không chồng lên nội dung cuộn.
- Compact dưới 600dp chiều rộng khả dụng: một cột. Vùng cube khoảng 240–320dp khi đủ chỗ; màn thấp cho phép cuộn nội dung, không thu nhỏ chữ để ép vừa.
- Từ 600dp hoặc landscape đủ rộng: hai pane; cube/camera khoảng 55%, hướng dẫn khoảng 45%. Pane điều khiển tối đa 420dp. Trên màn lớn căn cụm nội dung giữa, tổng rộng tối đa 1100dp. Đây là breakpoint của dự án.
- Tôn trọng fold/hinge nếu có; không đặt CTA hoặc cube dưới bản lề. Có fallback một cột khi hai pane không đủ chỗ.
- Không có bottom navigation. System Back đóng lớp đang mở, thoát xem tham khảo, rồi từ bước đang làm về Home với tiến độ đã lưu; từ editor đóng editor về Review. Back từ loading hủy request và về Review.

## 5. Màn hình và nội dung cụ thể

### Home

Top: AutoCube bên trái, Settings bên phải. Headline “Giải khối Rubik của bạn.”, body “Quét 6 mặt và làm theo từng bước xoay.” Cube thật màu, nghiêng nhẹ trong khung mint, phía dưới là “Rubik 3×3 · Dùng được offline”.

Chưa có phiên: CTA “Quét Rubik”, secondary “Nhập màu thủ công”. Có phiên: panel “Bạn đang ở bước {current} / {total}”, CTA “Tiếp tục”, “Quét khối mới” là secondary. Phiên chưa có lời giải dùng nhãn “Đã lưu {count}/6 mặt”, không hiển thị bước giả. Tạo phiên mới theo FR-01; không tự xóa checkpoint.

### Setup / Căn hướng

Setup giải thích bằng 3 câu ngắn với hình: đặt điện thoại vững; chọn mặt trước và mặt trên; chỉ xoay toàn khối khi quét. CTA “Bắt đầu quét”. Xin quyền tại thao tác này, không ở Home.

Căn hướng trước giải dùng cube lớn và hai nhãn màu lấy từ session: “Trên: {màu}”, “Trước: {màu}”. CTA “Tôi đã cầm đúng”. Resume thêm “Từ lần trước, bạn có xoay thêm khối không?”; nếu không chắc, có “Quét lại khối”.

### Scan / Xác nhận mặt

Cập nhật 12/12/2026 theo [Smart Scan](SMART_SCAN.md). Setup cho đổi hai màu tâm kề nhau trước khi nhập dữ liệu. Preview có chấm màu, cảnh báo vàng kèm dấu hỏi và công tắc tự chụp mặc định tắt. Sau khi lưu, cube chỉ màu tâm minh họa cách xoay cả khối trong vùng preview. Có thể bỏ qua hoặc xem lại. Hướng chuyển mặt dùng hệ tọa độ camera sau. Giữ nguyên kích thước lưới xác nhận.

```text
┌──────────────────────────────┐
│ ‹  Quét Rubik         2 / 6  │
│ Mặt phải                     │
│ Cạnh trên hướng về: {màu U}  │
│ ┌─                        ─┐ │
│        CAMERA PREVIEW        │
│        ┌───┬───┬───┐        │
│        ├───┼───┼───┤        │
│        ├───┼───┼───┤        │
│        └───┴───┴───┘        │
│ └─                        ─┘ │
│       [ Giữ khối đứng yên ]   │
│ [F✓] [R•] [B] [L] [U] [D]   │
│ [         Chụp mặt        ]  │
└──────────────────────────────┘
```

Reticle gồm nét mint và nét đệm tối; vùng lấy mẫu nằm bên trong 9 ô, không tint camera. Face strip 6 target ×48dp + gap 4dp vừa bề ngang content 320dp. Nhãn chữ đầy đủ của mặt hiện tại nằm bên trên; TalkBack đọc tên mặt, số thứ tự và trạng thái.

Sau chụp, lưới xác nhận 3×3 được căn giữa, rộng tối đa **208dp** (ô 64dp, khoảng cách 8dp); không giãn theo chiều ngang màn hình. Tiêu đề: “Kiểm tra màu mặt phải”. Ô chưa chắc có icon chấm hỏi, nút “Sửa màu”. CTA “Lưu mặt”, secondary “Chụp lại”. Không tự lưu/chuyển mặt chỉ vì khung ổn định. Cạnh trên và chuỗi F/R/B/L/U/D tuân theo bảng FR-02.

### Review / Editor

Tiêu đề “Kiểm tra 6 mặt”. Net U trên, L–F–R–B giữa, D dưới F. Net là overview: mỗi mặt là một target mở editor; không biến 54 ô tí hon thành 54 nút. Dưới net là số lượng từng màu, ví dụ “Đỏ 8/9”. CTA “Tìm lời giải”.

Editor mở full-screen ở compact để đủ chỗ khi phóng chữ; expanded có thể dùng side pane. Lưới 3×3, mỗi sticker ≥64dp, cách 8dp; tên mặt và hướng cạnh trên luôn hiện. Palette 6 màu bố trí 3 cột ×2 hàng, target ≥48dp, tên màu + swatch + selected check. Hành động “Xoay mặt 90°” chỉ xoay dữ liệu đang review, có preview trước khi “Lưu mặt”. Tâm có nhãn khóa; thay mapping tâm đi qua flow thiết lập lại theo SPEC.

Lỗi ở gần net và giữ đường sửa: “Màu đỏ đang có 8 ô. Kiểm tra lại các mặt.” Không chỉ disable CTA mà không giải thích. Lỗi validity toàn cục không đánh dấu ngẫu nhiên một ô.

### Solving

Bản triển khai 12/12/2026 dùng màn chờ riêng trong lúc giải, giữ nút hủy trong vùng nhìn thấy. Nhãn theo trạng thái Preparing/Searching của solver, không phụ thuộc vị trí cuộn của Review.

Cube tĩnh, spinner nhỏ, “Đang tìm lời giải…”, nút “Hủy”. Khi chuẩn bị tables dùng “Đang chuẩn bị bộ giải…”. Không dùng % giả hoặc chuỗi bước giả. Timeout: “Chưa tìm được lời giải trong lần này.” với “Thử lại” và “Kiểm tra màu”. Không viết “AI đang suy nghĩ”.

### Guide

Cập nhật 12/12/2026 theo [Smart Recovery](SMART_RECOVERY.md). Guide và Check có “Xem bước trước” khi đã xác nhận ít nhất một nước. Màn tham khảo có hình trước/sau, nút đổi bước và “Về bước hiện tại”, luôn hiện số bước đã xác nhận. Recovery chia thành lựa chọn tình huống, câu hỏi xoay thật và so sánh trước/sau. Align khi resume đặt câu hỏi xoay thêm ở đầu màn, khóa “Đã cầm đúng” cho tới khi người dùng xác nhận chưa xoay thêm. Bản nháp quét lại có banner phiên trước và xác nhận trước khi bỏ bản nháp để khôi phục.

Bản nâng cấp ngày 12/12/2026 theo [GUIDE_UI.md](GUIDE_UI.md) dùng mũi tên cung trên mặt xoay và orbit/pinch 3D. Guide giữ thanh các nước sắp tới, bảng toàn bộ mở từ dưới. Align có ô thu gọn mở cùng bảng ở chế độ đọc. Chạm một nước khác trong Guide để xem trước/xem lại, có nhãn tham khảo và thay CTA xác nhận bằng nút về bước đang làm. Tốc độ 900/1500ms, Replay ở cạnh xác nhận trong footer. Nội dung cuộn khi màn thấp hoặc phóng chữ. Khung ngang đủ rộng chia cube và nội dung thành hai phần.

Mặc định B/L/D được nhìn ở góc thấy mặt đang xoay, U/R/F theo góc chuẩn. Mini cube tham chiếu cùng trạng thái ở hướng U/F chỉ hiện khi đổi góc. Nút reset đưa góc và zoom về chuẩn. Tâm và màu sticker giữ nguyên. Các thao tác đọc, xem trước và đổi góc không ghi session.

Từ 14/12/2026, hai màu tâm nằm cạnh nhãn Giữ khối, tách với góc quan sát. Điều khiển nằm dưới mô hình. Nút bốn góc mở toàn màn hình, giữ số bước, chế độ tham khảo, hướng xoay bằng chữ, Trước/Sau, duyệt hai chiều và phát lại. Đóng hoặc Back giữ bước đang xem, góc nhìn và độ phóng. Người dùng về bước đang làm để xác nhận. Khi tham khảo, ẩn các thao tác phục hồi và xác nhận. Thanh bước và bảng toàn bộ chọn cùng một nước, thanh tiến độ luôn theo số đã xác nhận.

```text
┌──────────────────────────────┐
│ ‹ Bước 7 / 23  [Trước | Sau] │
│ ━━━━━━━╸━━━━━━━━━━━━━━━━━━━ │
│ [7 R] [8 U] [9 F2] [Toàn bộ] │
│ R     Xoay mặt phải          │
│ ¼ vòng theo chiều kim đồng   │
│ hồ khi nhìn vào mặt phải.    │
│ Giữ khối · {màu U} · {màu F} │
│          CUBE 3D             │
│    lớp đang xoay + mũi tên   │
│ [−] [+] [Xem mặt] [↺] [⛶]    │
│ [Bình thường] [Chậm]         │
│ [Xem lại]       [Đã xoay]    │
│    Khối không giống hình     │
└──────────────────────────────┘
```

“Đã xoay” là CTA mint duy nhất. Tiến độ thanh = số bước đã xác nhận / tổng bước; “Bước 7/23” tức đang chờ làm bước 7, mới xác nhận 6 bước. Sau bước cuối sang màn kiểm tra khối thật. Camera tắt trong Guide.

Mô hình hiển thị trạng thái dự đoán của phiên. Hậu tố `2` đi kèm “½ vòng”. Khi hoạt ảnh kết thúc, chọn “Sau”, ẩn mũi tên và đánh dấu những ô dự kiến đổi màu. Xem lại bắt đầu từ trước bước, không tăng tiến độ. Nút “Về hướng chuẩn” được bật khi người dùng đổi góc hoặc mức phóng.

Menu có “Tạm dừng”, “Xem bước trước” khi k > 0, “Tôi bấm nhầm”. Chế độ xem bước trước có nhãn tham khảo và CTA “Về bước hiện tại”; không có “Đã xoay”. Recovery sheet có “Căn lại hướng” / “Quét lại khối”, giải thích ngắn rằng quét lại tính lời giải từ khối đang cầm.

Từ 15/12/2026, cuối bảng Toàn bộ có CTA mint **Hoàn thành** để người đã tự xoay theo cả chuỗi kết thúc phiên. Nút nằm ngoài lưới cuộn, cao tối thiểu 58dp. Câu hỏi “Khối Rubik đã giải xong?” yêu cầu kiểm tra cả sáu mặt và giải thích việc kết thúc phiên khi chưa bấm từng nước. Có **Khối đã giải** và **Tiếp tục xem**. Hủy giữ nguyên vị trí xem và tiến độ.

### Hoàn thành / Settings

Hết chuỗi bước: “Khối của bạn đã hoàn thành chưa?”, CTA “Khối đã giải”, secondary “Chưa đúng”. Chỉ sau xác nhận mới hiện “Bạn đã giải xong!” và nút “Giải khối khác”. Không hiển thị thời gian/độ chính xác nếu chưa có dữ liệu hợp lệ để tính.

Settings P0 gọn: giao diện theo hệ thống/sáng/tối, tốc độ demo bình thường/chậm, giảm chuyển động, rung phản hồi, hiện ký hiệu nước đi, xóa phiên hiện tại. Xóa phiên có xác nhận nêu rõ dữ liệu bị mất. Các mục này phục vụ hành vi đã nêu trong specs; không thêm tài khoản, paywall hoặc menu trống.

## 6. Component contracts

| Component dự kiến | Nội dung / kích thước | States và hành vi |
| --- | --- | --- |
| `PrimaryAction` | Min-height 56dp, radius 16dp, padding ngang 24dp | Enabled, pressed, disabled, saving; giữ label khi saving + spinner |
| `SecondaryAction` | Min-height 48dp, màu secondary | Text/outlined; luôn có label, không tranh CTA |
| `OrientationLabels` | 2 dòng hoặc 2 chip vừa chiều rộng | Swatch + tên màu + vai trò Trên/Trước |
| `FaceProgressStrip` | 6 target ≥48dp | Chưa quét / hiện tại / đã lưu / cần sửa, kèm icon |
| `CubeViewport` | Aspect ratio khoảng 1:1, có mô tả tổng hợp | Static, demo, orbit, reduced-motion; không tự đổi domain state |
| `StickerEditor` | Grid 3×3; mỗi target ≥64dp | Unknown, selected, confirmed, uncertain, center locked |
| `InlineIssue` | Icon + title/body + action nếu có | Info/error; xuất hiện gần nội dung gây lỗi |
| `RecoverySheet` | Heading + mô tả + 2 lựa chọn | Không dismiss bằng timeout; Back đóng, giữ tiến độ |
| `StepProgress` | Text + thanh mảnh 4dp | Dựa confirmedMoveCount; TalkBack đọc một thông điệp tổng hợp |

Pressed state dùng state layer màu on-container và ripple gọn; không scale toàn bộ layout. Disabled CTA có label đọc được, mất khả năng click và mô tả lý do bên cạnh. Trạng thái lưu checkpoint giữ “Đã xoay” + spinner; khóa action lặp cho tới commit thành công. Lưu lỗi hiện “Chưa lưu được bước này” / “Thử lưu lại”; retry lưu cùng bước, không yêu cầu người dùng xoay thêm.

## 7. Microcopy và error states

| Tình huống | Nội dung | Hành động |
| --- | --- | --- |
| Chưa cấp camera | “Cho phép camera để quét màu trên khối.” | Cho phép camera / Nhập màu thủ công |
| Từ chối vĩnh viễn | “Bật quyền camera trong cài đặt để quét.” | Mở cài đặt / Nhập màu thủ công |
| Camera bận/lỗi | “Chưa mở được camera. Bạn có thể thử lại hoặc nhập màu.” | Thử lại / Nhập màu thủ công |
| Bị chói | “Nghiêng khối nhẹ để tránh phản sáng.” | Chụp lại khi nhìn rõ |
| Trùng mặt | “Mặt này đã được lưu. Đưa mặt tiếp theo vào khung.” | Xem mặt đã lưu |
| Không hợp lệ | “Các màu hiện tại chưa tạo thành khối hợp lệ.” | Kiểm tra màu / Quét lại |
| Resume chưa chắc | “Bạn có xoay thêm khối sau bước đã lưu không?” | Tiếp tục nếu không / Quét lại nếu không chắc |
| Hoàn tất chuỗi | “Đã hết các bước. Khối của bạn đã hoàn thành chưa?” | Khối đã giải / Chưa đúng |

Không hiển thị mã parity, confidence số thập phân, solver version hoặc API error trong nội dung chính. Thông báo phải chỉ cách xử lý, không gán lỗi cho người dùng.

## 8. Motion, accessibility và Compose handoff

- UI transition 180–240ms; lưu mặt có check xuất hiện 150ms. Cube demo 900ms hoặc 1500ms; không loop liên tục khi người dùng đang xoay thật.
- Reduced motion: hai hình trước/sau + mũi tên, không quay cube hay confetti. Giữ đầy đủ giải thích chiều và góc.
- Touch target ≥48dp; không gộp hai action vào một target. Font scale 200% cho phép xuống dòng, control tăng chiều cao; không giới hạn một dòng cho tên màu/nút quan trọng.
- TalkBack đọc bước, orientation, hướng xoay, rồi actions. Thay đổi bước announce một lần sau xác nhận; không announce chất lượng camera ở từng frame. Trạng thái camera chỉ announce khi thay đổi đã ổn định.
- Cube overview là một accessibility node có mô tả; người cần xem chi tiết có thể mở net tĩnh. Editor từng ô có “Mặt trước, hàng 1 cột 2, đỏ, đang chọn”.
- `MaterialTheme.colorScheme` chứa semantic colors; `AutoCubeTheme` chứa token mở rộng (camera, cube palette, focus). Không hardcode hex rải trong màn hình.
- Ánh xạ typography sang `MaterialTheme.typography`; font và string resources đóng gói cùng APK. Dùng component wrapper cho CTA/TextButton để không vô tình dùng mint nhạt làm text trên nền sáng.
- ViewModel cung cấp immutable UiState; component phát callback. Animation kết thúc không phát ConfirmMove. Thao tác xác nhận gắn expectedIndex/revision như ARCHITECTURE.md.
- Preview cần sample cube hợp lệ, loading/error/disabled/long text; string mẫu phải phản ánh scope 3×3 thực tế.

## 9. Checklist bàn giao UI

- [ ] Màu chủ đạo đúng mint `#80DED9`, CTA chữ tối; hai theme giữ nhận diện.
- [ ] Sáu màu cube giữ nguyên và tên “xanh lá”/“xanh dương” rõ ràng.
- [ ] Home, Scan, Review, Guide, Complete khớp hierarchy và CTA của file này.
- [ ] Check 360×640, 390×844, landscape, tablet; font 100%/200%; keyboard/system insets nếu xuất hiện.
- [ ] Mọi touch target đạt kích thước; palette/editor không ép thành ô nhỏ ở compact.
- [ ] Kiểm tra contrast với render thực, camera nền trắng/tối/chói, selected/pressed/focus/error.
- [ ] Demo/xem lại/xem bước trước không tự tăng tiến độ; double tap không bỏ bước.
- [ ] Hành vi permission deny, camera unavailable, invalid cube, timeout, save failure và resume có đường phục hồi.
- [ ] TalkBack, giảm motion và cả 18 nước xoay được review trên máy thật.
- [ ] Screenshot bàn giao đủ Home, Scan, Review invalid, Guide, recovery, completion ở light/dark; không ghi đã xác minh trước khi chạy thực tế.

Phạm vi bàn giao lần này: tài liệu triển khai và wireframe chữ. Font assets, mockup render và mã Compose sẽ được tạo khi triển khai UI theo tài liệu này.

## Smart Review — 12/12/2026

[SMART_REVIEW.md](SMART_REVIEW.md) bổ sung thông báo inline theo loại lỗi, dấu hỏi ở ô thiếu, lọc màu thừa, mở đúng mặt cần sửa, preview xoay 90° và quét lại mặt từ editor. Nút giải cố định, chỉ bật khi hợp lệ. Lỗi toàn khối chưa có vị trí không đánh dấu tùy ý.

## Hoàn thiện trải nghiệm · 15/12/2026

[Đợt 2](EXPERIENCE_POLISH.md) đưa thông tin phiên và Tiếp tục lên trước mô hình ở Home, đếm đúng ô ngoài tâm và mặt có mẫu quét. Lưới net giữ ô vuông, nhãn lỗi nằm bên dưới. Editor có hàng/cột đang chọn và nút tìm ô thiếu tiếp theo. Phục hồi dùng màn đối chiếu đủ sáu mặt, giữ góc khi đổi hình. Nút cài đặt ở thanh trên mở ba tùy chọn rung, giảm chuyển động và tốc độ chậm, có lưu lâu dài. Giữ theme mint và màu sticker theo phiên.
