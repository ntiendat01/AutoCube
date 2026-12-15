# AutoCube — Thiết kế trải nghiệm Android

Chuẩn triển khai chi tiết: [UI_UX_DESIGN.md](UI_UX_DESIGN.md). File đó chốt màu mint thiên xanh dương, typography, component và layout; file này giữ tổng quan trải nghiệm.

## Hướng thiết kế

Một công cụ hướng dẫn tập trung vào khối đang cầm: ít lựa chọn trên mỗi màn, chỉ dẫn cụ thể, vùng thao tác chính ở dưới. Native Material 3/Compose; camera và mô hình cube là nội dung trung tâm. Không cần bottom navigation cho quy trình tuyến tính này.

MVP gồm Home → Setup → Scan → Review → Solve → Align → Guide → Complete, kèm Settings đơn giản. Nhập tay dùng chung Review/editor. Nút quay lại thoát tham khảo về bước đang làm, sau đó về Home và giữ tiến độ đã lưu. Rời scan giữ các mặt đã xác nhận và nhắc giữ nguyên khối khi quay lại.

## Hệ thống hiển thị

| Token | Baseline |
| --- | --- |
| Nền sáng / chữ | `#F4FAFA` / `#143234` |
| Nền tối / chữ | `#0D2023` / `#DDEEEE` |
| Primary / chữ CTA | Mint `#80DED9` / `#083B3D` |
| Text action sáng | `#006568` |
| Error sáng | `#B42318`, kết hợp icon và câu lỗi |
| Spacing | 4, 8, 12, 16, 24, 32dp; lề màn 20dp |
| Radius | 16dp cho CTA, 20dp cho panel; 4dp cho sticker |
| Typography | Be Vietnam Pro; heading 24/34sp, body 16/26sp, label 14/20sp, move 40/48sp |
| Nút chính | Cao tối thiểu 56dp; mọi vùng chạm ≥48dp |
| Motion | UI 150–250ms; demo move mặc định 900ms, tùy chọn chậm 1500ms |

Màu cube là palette riêng: trắng `#F4F4F0`, vàng `#FFD500`, đỏ `#C62828`, cam `#F57C00`, xanh lá `#138A46`, xanh dương `#1565C0`. Đây là màu minh họa, không phải threshold nhận diện camera. Sticker có viền tối và ký hiệu/tên màu khi bật trợ năng. Dùng chữ đen/trắng phù hợp từng nền, kiểm tra contrast thực tế khi triển khai. MVP giữ thương hiệu mint ở cả light/dark, không tự bật dynamic color. Màu sticker không đổi theo theme.

## Các màn hình

| Màn | Nội dung chính | Hành động chính | Trạng thái phải có |
| --- | --- | --- | --- |
| Home | Tên app, cube minh họa, mô tả một câu | Quét Rubik | Phiên mới / có phiên đang làm |
| Setup | Cách đặt điện thoại, U/F, animation xoay toàn khối | Bắt đầu quét | Quyền bị từ chối / camera lỗi |
| Scan | Preview, khung 3×3, cạnh trên, mặt x/6 | Chụp mặt | Tìm khối / rung / chói / sẵn sàng |
| Face confirmation | 9 ô vừa đọc, ô cần kiểm tra | Lưu mặt | Chụp lại / sửa ô / mặt trùng |
| Review | Net 6 mặt và số ô/màu | Tìm lời giải | Thiếu dữ liệu / không hợp lệ / hợp lệ |
| Solving | Tiến trình vô định, thông điệp ngắn | Hủy | Chuẩn bị / tính / timeout / lỗi |
| Align | U/F bằng màu tâm và mô hình | Tôi đã cầm đúng | Lần đầu / resume |
| Guide | Cube lớn, động tác, tiến độ | Đã xoay | Sẵn sàng / demo / pause / recovery |
| Complete | Hỏi khối thật đã giải chưa | Khối đã giải | Chưa đúng / xác nhận hoàn thành |

## Wireframe compact

```text
SCAN                                GUIDE
┌──────────────────────────┐        ┌──────────────────────────┐
│ ‹ Quét khối        2/6   │        │ ‹ Giải Rubik       ⋮     │
│ Mặt phải • cạnh trên: U │        │ Bước 7 / 23              │
│                          │        │ Trên: vàng • Trước: xanh│
│    CAMERA PREVIEW        │        │                          │
│      ┌───┬───┬───┐       │        │      CUBE 3D             │
│      ├───┼───┼───┤       │        │   highlight + mũi tên    │
│      ├───┼───┼───┤       │        │                          │
│      └───┴───┴───┘       │        │ R  •  Xoay mặt phải      │
│ Giữ yên để đọc màu       │        │ ¼ vòng theo chiều…       │
│ [F✓] [R] [B] [L] [U] [D]│        │ [↻ Xem lại động tác]     │
│                          │        │ [      Đã xoay       ]   │
│ [      Chụp mặt       ]  │        │ Khối không giống hình    │
└──────────────────────────┘        └──────────────────────────┘
```

Guide mặc định dùng mô hình trên nền trơn, camera ngừng chạy sau scan. Người dùng nhìn qua lại giữa cube thật và màn hình. Không hiển thị mũi tên giả vờ bám lên cube thật. Demo đầu mỗi bước có thể chạy một lần, nhưng luôn chờ người dùng xác nhận.

## Hành vi chi tiết

Luồng recovery triển khai chi tiết tại [SMART_RECOVERY.md](SMART_RECOVERY.md).

- Scan chỉ hiển thị một gợi ý ưu tiên: camera lỗi → khối ngoài khung → mờ/chói → giữ yên → sẵn sàng. Thiết kế [Smart Scan](SMART_SCAN.md) bổ sung chấm màu, tùy chọn tự chụp và hoạt ảnh chỉ hướng sau khi lưu. Gợi ý không nhấp nháy theo từng frame; dùng ổn định theo thời gian.
- Face strip 6 mặt cho biết đã lưu bằng dấu check và nhãn mặt, không chỉ màu. Có thể chạm mặt đã lưu để xem/chụp lại.
- Review net chỉ để tổng quan. Chạm mặt mở editor đủ lớn; mỗi ô đọc được bởi TalkBack: “Mặt trước, hàng 1 cột 2, đỏ”. Palette màu có tên đầy đủ và chọn trạng thái bằng viền + check.
- Guide giữ “Đã xoay” cùng vị trí. Trong khi minh họa, khóa xác nhận và chọn Trước/Sau. Cho phép phát lại sau khi kết thúc. Dừng giữa chừng vẫn là mục tiêu thiết kế. Chặn xác nhận lặp theo revision và số bước.
- Xem bước trước mở chế độ tham khảo có nhãn “Đang xem lại — tiến độ vẫn ở bước 7”, nút “Về bước hiện tại”; không đặt nút “Đã xoay” trong chế độ này.
- Cảnh báo lệch khối giải thích ngắn: “Đặt lại đúng màu trên và trước. Nếu vẫn khác, hãy quét lại khối hiện tại.”
- Haptic nhẹ khi lưu mặt/xác nhận bước, có thể tắt. Không dùng âm thanh làm tín hiệu duy nhất.
- Bảng Toàn bộ có Hoàn thành, mở xác nhận khối thật đã giải để kết thúc trực tiếp. Hủy giữ phiên và tiến độ.
- Hoàn thành chỉ có celebration sau xác nhận người dùng; giảm chuyển động thay animation bằng trạng thái tĩnh.

## Adaptive và accessibility

Thiết kế ưu tiên portrait điện thoại. Landscape/tablet chia mô hình hoặc preview bên trái, hướng dẫn bên phải; không khóa portrait để né layout. Tôn trọng system bars, cutout và safe insets. Khi đổi cấu hình giữa scan bỏ frame đang xử lý, giữ mặt đã lưu và tính lại transform.

Font scale 200% cho phép phần hướng dẫn scroll; CTA không che nội dung. TalkBack có thứ tự: bước → hướng cầm → động tác → điều khiển. Cube 3D có mô tả tổng hợp và alternative net tĩnh; không đưa hàng chục sticker vào focus tree mặc định. Bật giảm chuyển động cho chuỗi hình trước/sau với mũi tên; vẫn giữ thông tin chiều xoay. Không phụ thuộc vào gesture kéo để thực hiện hành động thiết yếu.

## Checklist visual QA khi có app

Kiểm tra light/dark, font 100%/200%, màn nhỏ, landscape, TalkBack, preview camera thực, cả 18 move ở mọi góc nhìn cho phép, lỗi và loading. Chụp ảnh màn hình các trạng thái để review. Bộ tài liệu hiện tại là wireframe/spec, chưa phải mockup pixel hoàn chỉnh hay UI đã được kiểm chứng trên thiết bị.

## Cập nhật trải nghiệm · 15/12/2026

[Đợt 2](EXPERIENCE_POLISH.md) ưu tiên Tiếp tục và số liệu phiên ở Home. Lưới kiểm tra màu giữ mặt vuông và đưa nhãn lỗi ra ngoài lưới. So sánh khi phục hồi cho xem sáu mặt tại cùng góc. Cài đặt rung, giảm chuyển động và tốc độ được lưu riêng. Khi bật giảm chuyển động, chuyển mặt quét chờ người dùng chọn Đã đổi mặt.
