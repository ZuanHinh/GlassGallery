# Thư viện (Gallery)

Ứng dụng thư viện ảnh và video cho Android, giao diện **Liquid Glass**. Xây bằng Kotlin và Compose Multiplatform, dựa trên thư viện [Backdrop](https://kyant.gitbook.io/backdrop) của Kyant.

Ứng dụng đang trong quá trình phát triển. Bản dựng mới nhất có ở mục [Releases](../../releases).

## Tính năng

### Lưới ảnh
- Xem ảnh và video của máy theo ngày, có nhãn tháng nổi phía trên.
- Chụm hai ngón để đổi mật độ lưới: 1, 3, 5, 10 hoặc 20 ảnh mỗi hàng, có hiệu ứng chuyển mượt.
- Thanh cuộn nhanh có rung nhẹ khi kéo.
- Chọn nhiều ảnh bằng cách chạm và kéo.
- Ảnh thu nhỏ rõ nét, chỉnh được độ nét cho lưới 10 và 20 ảnh mỗi hàng.
- Máy Android 11 trở xuống vẫn có hiệu ứng mờ nền do ứng dụng tự dựng.

### Ấn giữ để xem nhanh
- Ấn giữ một ảnh để xem bản nét nhất, video tự phát.
- Kéo ra để chuyển sang kéo thả: ảnh về tỉ lệ 1:1 để thả sang ứng dụng khác.
- Chạm thêm ngón khác để gom nhiều ảnh, có hình tròn xanh báo số lượng.
- Menu nhanh: chia sẻ, sao chép, nhân bản (tạo `Copy_<tên ảnh>`).

### Trình xem ảnh
- Vuốt ngang liên tục giữa ảnh và video, kéo xuống để thoát, hỗ trợ cử chỉ Back dự đoán của Android 14.
- Dải ảnh nhỏ bên dưới để duyệt nhanh, có lướt theo lực và nảy ở hai đầu.
- Phóng to bằng hai ngón hoặc chạm đúp, tới 20 lần với ảnh độ phân giải rất cao.
- Chạm để ẩn hoặc hiện các nút, chế độ toàn màn hình.
- Trình phát video có thanh tua kiểu kính: đưa ngón lên cao thì tua chậm hơn, hiện thời gian đã qua và còn lại.
- **Bảng thông tin ảnh**: vuốt lên hoặc chạm biểu tượng `i`.
  - Chú thích do bạn tự thêm.
  - Ngày giờ chụp, tên tệp, máy ảnh và ống kính (nhận biết các camera của iPhone).
  - Độ phân giải, dung lượng, ISO, tiêu cự, bù sáng, khẩu độ, tốc độ màn trập.
  - Với video: FPS, thời lượng, codec. Nhận biết ảnh màn hình và ghi màn hình.
  - Bản đồ vị trí nếu ảnh có tọa độ GPS (OpenStreetMap, hoặc Google Maps nếu bạn điền khóa).
- **Nhận dạng chữ** trong ảnh bằng Google ML Kit, chạy ngoại tuyến: Latinh (có tiếng Việt), Trung, Nhật, Hàn, Devanagari. Chọn chữ rồi sao chép.
- **Bảng chia sẻ** riêng với danh sách ảnh to để chọn nhiều ảnh.

### Giao diện và cài đặt
- Thanh dock, nút và tiêu đề bằng Liquid Glass, có giao diện sáng và tối.
- Trang Tìm kiếm với thanh tìm kiếm kính (đang làm dở, chưa tìm được nội dung).
- Hàng trăm tùy chọn tinh chỉnh: độ mờ, độ sáng, độ trong suốt, cỡ chữ, độ dày chữ, độ rung, đường cong và thời lượng của từng hiệu ứng.
- Tiếng Việt và tiếng Anh, font Pretendard.

### Chưa hoàn thiện
Tìm kiếm theo nội dung, các nút yêu thích, ẩn, xóa và điều chỉnh trong trình xem ảnh mới là giao diện, chưa có chức năng.

## Tải về

Vào mục [Releases](../../releases) và tải tệp `.apk` mới nhất. Đây là bản debug, bạn cần cho phép cài ứng dụng từ nguồn ngoài. Ứng dụng cần quyền đọc ảnh và video, và quyền "vị trí trong phương tiện" nếu muốn xem bản đồ.

## Tự build

```
./gradlew :androidApp:assembleDebug
```

Cần JDK 21. Tệp APK nằm ở `androidApp/build/outputs/apk/debug/`.

Muốn dùng Google Maps cho bản đồ ảnh, điền khóa Maps Static API vào `androidApp/src/main/res/values/maps_key.xml`. Để trống thì ứng dụng dùng OpenStreetMap.

## Giấy phép

Mã nguồn dùng giấy phép [Apache 2.0](LICENSE). Bạn được dùng, sửa và phân phối lại, kể cả cho mục đích thương mại, với điều kiện:

- Giữ nguyên tệp [NOTICE](NOTICE) và các thông báo bản quyền.
- Ghi công trong chính phần mềm của bạn, ở màn hình "Giới thiệu" hoặc "Giấy phép mã nguồn mở": *Dựa trên Gallery (Thư viện) của ZuanHinh - github.com/ZuanHinh/GlassGallery*.
- Ghi rõ những chỗ bạn đã sửa.

Các thành phần bên thứ ba (Backdrop, Pretendard, Cupertino Icons, ML Kit, OpenStreetMap) có giấy phép riêng, xem trong NOTICE.

---

## English

**Gallery** is an Android photo and video library with a Liquid Glass interface, built with Kotlin and Compose Multiplatform on top of the [Backdrop](https://kyant.gitbook.io/backdrop) library by Kyant.

Highlights: a pinch-to-zoom grid (1 to 20 photos per row), press-and-hold preview with drag and drop, a full viewer with filmstrip and video scrubbing, an info panel with EXIF, lens and map details, offline text recognition (ML Kit), a custom share sheet, and hundreds of tunable settings. Releases are in the [Releases](../../releases) tab.

Licensed under Apache 2.0. If you use this code, keep the NOTICE file and show this credit inside your software where third-party notices normally appear: *Based on Gallery by ZuanHinh - github.com/ZuanHinh/GlassGallery*.
