[English](README.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Français](README_fr.md) | [Italiano](README_it.md) | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md) | [Türkçe](README_tr.md) | [Polski](README_pl.md) | [Nederlands](README_nl.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | **Tiếng Việt** | [ไทย](README_th.md) | [中文](README_zh.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# 📺 Salsa TV Launcher

![Màn hình chính](docs/screenshots/home_vi.jpg)

![Chọn chế độ trải nghiệm - TV hoặc Di động](docs/screenshots/mode_selection.png)

**Trình khởi chạy & trung tâm đa phương tiện Android TV & Di động hiện đại, tùy biến cao, nhanh và không quảng cáo được xây dựng bằng Jetpack Compose.**  
*Giải pháp tất cả trong một cho TV & Di động, kết hợp ứng dụng, IPTV trực tiếp, cổng giải trí và bảng thông tin.*

✅ **Tương thích với Android 8.0+ (Android TV, Google TV, TV Box & Điện thoại/Máy tính bảng)**

[![Android](https://img.shields.io/badge/Platform-Android%20TV%20%26%20Mobile-green.svg?style=for-the-badge&logo=android)](https://developer.android.com/tv)
[![Android 8+](https://img.shields.io/badge/Android-8.0%2B-3DDC84.svg?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/tv)
[![Version](https://img.shields.io/badge/Version-5.31-0EA5E9.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/OsamaSalsa/Salsa-TV-Launcher/total?style=for-the-badge&logo=github&label=Downloads&color=FF0055)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)
[![Clean & Fast](https://img.shields.io/badge/Performance-Fast%20%26%20Lightweight-FFD700.svg?style=for-the-badge&logo=speedtest)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Ad-Free](https://img.shields.io/badge/Launcher-Ad--Free-10B981.svg?style=for-the-badge&logo=adguard)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg?style=for-the-badge&logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=for-the-badge&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)

---

</div>

## 🚀 Các Mô-đun Tích Hợp Cốt Lõi

Hầu hết giao diện Smart TV hiện nay chứa đầy biểu ngữ quảng cáo, video xem trước tự động và các hàng được tài trợ. **Salsa TV Launcher** là trình khởi chạy không quảng cáo (bản thân trình khởi chạy không hiển thị quảng cáo và không chứa SDK phân tích hay theo dõi) hợp nhất các tiện ích TV và di động trong một trung tâm gọn nhẹ:

1. **📺 IPTV Tích hợp & Hàng Yêu Thích**: Trình phát đa danh sách M3U / `XMLTV EPG` với mục yêu thích 1 chạm trên Màn hình chính, chuyển kênh bằng phím số `0–9`, tự động khôi phục lỗi (`Kênh tiếp theo` + thử lại 15 giây) và mở khóa bí mật **3× `OK`** trên thẻ IPTV trống.
2. **🎥 YouTube TV Bản Địa Hóa**: Trải nghiệm Leanback đầy đủ (`YouTube TV`) ở cả Chế độ TV và Chế độ Di động với độ ổn định H.264 / `SurfaceView`, cụm nút nổi trong suốt thông minh **D-Pad + Quay lại** trên điện thoại (tự ẩn khi phát video/quảng cáo, giữ trống 15% dưới cùng cho Skip Ad) và tên gọi theo 21 ngôn ngữ.
3. **📥 Downloader**: Trình tải APK và tệp tốc độ cao hỗ trợ 21 ngôn ngữ với cài đặt 1 chạm và lưu vào `Downloads`.
4. **🛒 Cửa Hàng Trực Tuyến (`Store`)**: Danh mục trực tuyến động (không lưu sẵn danh sách tĩnh trong APK) gồm **Trình duyệt web**, **Mạng xã hội**, trình phát và tiện ích qua 9 danh mục.
5. **🕹️ 4 Cổng Trò Chơi Tức Thì**: Game web HTML5 hỗ trợ chuột ảo trên **CrazyGames**, **Poki**, **Playhop** và **EasyGames** (`easy-games.io`), cùng dấu trang web (**TechnoBaldy**, **YouTube Kids TV**, **Google**, trang tùy chỉnh) với biểu tượng HD và bàn phím IME tự động.
6. **🛡️ Lá Chắn AdGuard DNS Toàn Hệ Thống**: Bộ lọc DNS VPN cục bộ cung cấp **Chặn Quảng Cáo & Trình Theo Dõi** hoặc **Chế Độ Gia Đình Khóa PIN** *(các trang web bên ngoài, YouTube hoặc cổng game vẫn có thể hiển thị quảng cáo riêng của bên thứ ba)*.
7. **🎙️ Tìm Kiếm Giọng Nói Đa Năng (`🎤`)**: Tìm đồng thời trong ứng dụng, kênh IPTV, Store và web/YouTube trên cả 21 ngôn ngữ, hỗ trợ nhận diện lỗi chính tả.

---

## 🆕 Có Gì Mới (Phiên Bản Gần Đây)

### Phiên bản 5.30
* 🎥 **YouTube TV Ở Chế Độ Di Động & Cụm D-Pad Nổi Thông Minh**: YouTube nay mở giao diện **YouTube TV** ngay cả trong Chế độ Di động kèm cụm nút nổi trong suốt **D-Pad + Quay lại** ở góc dưới bên phải — tự động ẩn khi video hoặc quảng cáo bắt đầu phát, hiện lại 10 giây khi chạm vùng phía trên và giữ trống hoàn toàn 15% màn hình dưới cùng để chạm **Bỏ qua quảng cáo (Skip Ad)** dễ dàng.
* 🛡️ **Bộ Chọn Ảnh Không Cần Quyền & APK Nhỏ Gọn (5,19 MB)**: Gỡ bỏ hoàn toàn các quyền rộng `READ_MEDIA_*` và thay bằng **Photo Picker** cùng **SAF** không cần quyền của Android, sửa hướng mũi tên RTL và hoàn thiện bản APK gọn nhẹ 5,19 MB.

### Phiên bản 5.27
* 📱 **Biểu tượng di động đồng nhất & Thẻ thông tin 2×2 ở chế độ dọc**: Trong Chế độ Di động, tất cả biểu tượng hiển thị dạng vuông không có khung chữ nhật TV, và Thẻ thông tin ở chế độ dọc hiển thị 4 mục đầu tiên trên 2 hàng không đè lên biểu tượng.
* 🎛️ **Cửa sổ đơn cho Cài đặt Live dọc & Cải thiện Trung tâm điều khiển**: Ở chế độ dọc, khi mở cửa sổ phụ trong Cài đặt Live thì cửa sổ chính tự động ẩn đi, cùng bố cục Bluetooth gọn gàng và tô sáng đúng tab đang chọn trong Cài đặt.

### Phiên bản 5.26
* 📱 **Thanh Dock Đáy Cố Định Cho Di Động Dọc**: Ở hướng dọc, Dock Truy Cập Nhanh chuyển thành thanh ngang cố định ở đáy phía trên phần lề hệ thống, hỗ trợ nhấn giữ kéo để sắp xếp.
* 📐 **Màn Hình Dọc Thích Ứng & Cài Đặt Di Động**: Bố cục dọc đầy đủ cho **Cài đặt** (thanh điều hướng dưới), **Thời tiết**, **Kinh tế**, **Thể thao** và **Tin tức**; chuyển **Số ứng dụng mỗi hàng** vào **Cài đặt Di động**.

> 📜 Xem toàn bộ lịch sử từ **v3.1 đến v5.30** tại **[CHANGELOG.md](CHANGELOG.md)** và **[GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)**.

---

## 🏠 Màn Hình Chính, Tùy Chỉnh & Chế Độ Di Động

* **Màn Hình Chính Gọn Gàng (Clean Home Screen)**: Lưới ứng dụng phía dưới sạch sẽ không còn nút Chỉnh sửa vướng víu (sắp xếp qua **Nhấn giữ `OK`** trên TV hoặc **kéo thả** ở Chế độ Di động), con trỏ tinh tế và đồng hồ tự thu gọn khi cuộn `240dp`.
* **Thiết Kế Phẳng 100% Không Đổ Bóng**: Viền phẳng sắc nét trên mọi màn hình, thẻ, hộp thoại và nút bấm.
* **Tùy Chỉnh Bố Cục, Kính & Màu Sắc**: Tùy biến thanh trên (**Trung tâm Điều khiển**, **Cài đặt Trực tiếp** hoặc **Cả hai**), nhãn nút thanh trên (mặc định ẩn), **Vị trí bắt đầu ứng dụng** (6 mức, mặc định `450`), **3–7 biểu tượng mỗi hàng**, độ mờ kính (10%–100%), **Material You**, **8 màu nhấn theo hồ sơ** và **Live UI HUD**.
* **Đồng Hồ, Ngày Tháng & Lời Chào 21 Ngôn Ngữ**: Phông chữ đầy đủ (**Cairo**, **Playpen Sans Arabic** / **Comic Relief**), định dạng `12h/24h` có giây & 3 cỡ, 9 định dạng ngày và lời chào tùy chỉnh.
* **Chế Độ Di Động & Dock Truy Cập Nhanh**: Phù hợp cho cả điện thoại & máy tính bảng Android — Dock vuốt cạnh khi xoay ngang (thanh đáy cố định khi xoay dọc), biểu tượng điện thoại không khung và kéo thả cảm ứng.

---

## ⚡ Hiệu Năng & Kiến Trúc Gọn Nhẹ

* **Tải Trước Biểu Tượng Song Song**: Giải mã đồng thời gói ứng dụng, biểu tượng và banner trên nhiều nhân CPU khi khởi động.
* **Chuyển Cảnh GPU 60fps**: Hiệu ứng `graphicsLayer` (110ms) và nền tỏa sáng nhẹ giúp cuộn mượt mà trên cả TV Box cấu hình thấp.
* **APK Nhỏ Gọn (~5,2 MB)**: Thu gọn mã R8 và tối ưu ảnh WebP, không chứa thư viện quảng cáo hay theo dõi.

---

## 🌙 Trình Bảo Vệ Màn Hình Thông Minh & Ngủ Môi Trường

* **Chuyển Giao Hệ Thống (`Tắt`)**: Giải phóng `FLAG_KEEP_SCREEN_ON` để trình bảo vệ màn hình mặc định của Android TV hoạt động bình thường.
* **Chế Độ Ngủ Tích Hợp (`Bật`)**: Mặc định **10 phút** (`2`, `5`, `10`, `15`, `30` phút) với **Xem Trước Trực Tiếp** và 5 chế độ:
  * **Đồng Hồ (8 Giao Diện)**: Tối Giản Cổ Điển, **Cực Quang Ngọc Lục Bảo Phản Chiếu**, **Vòng Tròn Công Nghệ** (RAM/Bộ nhớ/CPU), **Đồng Hồ Vàng Hoàng Gia** và **4 Đồng Hồ Báo Thức Kawaii Trẻ Em**.
  * **Hình Nền 4K & Thông Tin**: Dải màu góc 45° hiển thị ảnh 4K hoặc Cực Quang động (9 bảng màu) cùng giờ, ngày và lời chào.
  * **Video Điện Ảnh & USB Cục Bộ (`m.youtube.com` / `Media3`)**: 5 video có sẵn, link YouTube tùy chỉnh với tiêu đề dịch tự động hoặc video từ USB/máy qua SAF.
  * **Trình Chiếu Ảnh (`Slideshow`)**: Thư mục nội bộ/USB, ảnh chọn lọc hoặc bộ 4K với chuyển động **Ken Burns / Thu Phóng Nhẹ / Tĩnh**, 6 chuyển cảnh, 7 hiệu ứng hạt (Tuyết, Đom đóm, Mưa, Lá thu, Hoa anh đào, Sao, Bokeh), nhạc nền/MP3 và làm tối ban đêm.
  * **Bảng Thông Tin & Chữ Phát Sóng (12 Chủ Đề)**: Tự động luân phiên Thời tiết / Tin tức / Kinh tế / Thể thao hoặc 12 chủ đề chữ động có **Đọc Giọng Nói (TTS)** và nhạc dịu nhẹ.

---

## 🔒 Hồ Sơ, Chế Độ Trẻ Em, Riêng Tư & Công Cụ Hệ Thống

* **Hồ Sơ Đa Người Dùng Tách Biệt**: Cài đặt riêng cho từng hồ sơ (màu nhấn, hình nền, bảo vệ màn hình, ngôn ngữ, danh sách/yêu thích IPTV, thành phố thời tiết, thể thao yêu thích và quyền **Mở / Khóa PIN / Ẩn** cho **Ứng dụng, Trò chơi, Web, IPTV, Cài đặt và Live UI**).
* **Chế Độ Trẻ Em Bắt Buộc Mã PIN (`4 Chủ Đề`)**: **Kỳ Lân Cầu Vồng**, **Khu Vườn Phép Thuật**, **Thám Hiểm Vũ Trụ** và **Rừng Khủng Long** (`1920×1080` từ GitHub), bảo vệ **Nhấn Đúp (`2×`)**, hiệu ứng âm thanh và khóa cứng **DNS Bảo Vệ Gia Đình**.
* **Mã PIN Mã Hóa & `Master PIN` Quản Trị**: Không dùng PIN mặc định (`1234` đã xóa); nhập 2 lần khi tạo PIN, khóa vào hồ sơ tùy chọn, sao lưu/khôi phục JSON có mật khẩu và **`Master PIN` từ hồ sơ `Main`**.
* **Quản Lý Bộ Nhớ & 10 Lối Tắt Hệ Thống**: Xem ứng dụng theo dung lượng (`MB`) và gỡ cài đặt trực tiếp; truy cập nhanh Wi-Fi, Ethernet, Hiển thị, Âm thanh, Ngày/Giờ, Tùy chọn nhà phát triển, Cài đặt hệ thống, Thông tin ứng dụng và **Launcher Manager (ADB cục bộ)**.

> ⚠️ **Lưu Ý Quan Trọng về Chế Độ Trẻ Em / Bảo Vệ Gia Đình**: Việc thoát khỏi Bảo Vệ Gia Đình bên trong trình khởi chạy được bảo vệ bằng mã PIN 4 chữ số. Tuy nhiên, **chỉ riêng trình khởi chạy không thể ngăn trẻ thoát qua một ứng dụng khác đã cài đặt hoặc nút `Home` hệ thống**, trừ khi **Salsa TV Launcher** được đặt làm **Ứng dụng Màn hình chính Mặc định** và bạn cũng khóa **Cài đặt Hệ thống** (cũng như các trình khởi chạy/trình duyệt khác) bằng PIN.

---

## 🌐 4 Bảng Thông Tin Trực Tiếp Tích Hợp

Truy cập trực tiếp từ Thanh Trên hoặc Trình Bảo Vệ Màn Hình:
* **🌤️ Thời Tiết Trực Tiếp**: Giao diện 3 tầng (cảnh thời tiết động, dự báo 7 ngày, chi tiết theo giờ), tìm kiếm thành phố và GPS (`°C` / `°F`).
* **📰 Trung Tâm Tin Tức**: Thẻ tin toàn màn hình qua 5 chuyên mục trong 21 ngôn ngữ kèm **Trình Đọc Tin Giọng Nói (TTS)**.
* **💹 Bảng Kinh Tế**: Chỉ số thị trường, tỷ giá tiền tệ và xu hướng tài chính theo thời gian thực.
* **🏆 Trung Tâm Thể Thao 9 Môn (365Scores)**: Tỷ số trực tiếp, xác suất thắng, bảng xếp hạng, cầu thủ nổi bật, tin tức và hình nền sân đấu động cho **9 môn chính**: **Bóng đá**, **Bóng rổ**, **Quần vợt**, **Bóng ném**, **Bóng chuyền**, **Bóng bầu dục Mỹ**, **Khúc côn cầu trên băng**, **Bóng chày** và **Bóng bầu dục Rugby**.

---

## 🛡️ Bảo Mật & Minh Bạch Quyền Truy Cập

Salsa TV Launcher **không chứa SDK phân tích hay theo dõi** và bảo vệ quyền riêng tư trên thiết bị:
* **HTTPS Mặc Định (`network_security_config.xml`)**: Tắt lưu lượng HTTP không mã hóa trên toàn ứng dụng (`cleartextTrafficPermitted="false"`), chỉ cho phép ngoại lệ hẹp cho dịch vụ cũ.
* **WebView Safe Browsing**: Kích hoạt Google Safe Browsing trên mọi WebView (`EnableSafeBrowsing=true`, `MetricsOptOut=true`).
* **Cập Nhật OTA Đã Xác Minh**: `AppUpdateManager` kiểm tra **mã băm SHA-256** (`version.json`), **tên gói** và **chứng chỉ ký APK** trước khi cài đặt.
* **Không Xin Quyền Lưu Trữ/Phương Tiện Rộng (`Không MANAGE_EXTERNAL_STORAGE`, `Không READ_MEDIA_*`)**: Sử dụng **Photo Picker** và trình chọn **SAF** không cần quyền của Android cùng vùng tải xuống riêng của ứng dụng (đồng bộ sang `Downloads` qua `MediaStore` trên Android 10+).

| Quyền | Lý Do Cần Thiết |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Phát IPTV, tải bảng Thời tiết/Tin tức/Kinh tế/Thể thao, danh mục Store và cập nhật GitHub OTA. |
| `ACCESS_COARSE_LOCATION` | Vị trí ước lượng tùy chọn (cấp thành phố, không dùng GPS chính xác) cho thời tiết địa phương. |
| `RECORD_AUDIO` | Tùy chọn; chỉ dùng khi bạn kích hoạt **Tìm Kiếm Giọng Nói (`🎤`)**. |
| `REQUEST_INSTALL_PACKAGES` | Chỉ dùng khi bạn chủ động cài APK qua **Downloader**, **Store** hoặc **Cập nhật OTA**. |
| `REQUEST_DELETE_PACKAGES` | Chỉ dùng khi bạn nhấn **Gỡ cài đặt** trong **Quản lý bộ nhớ ứng dụng**. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Chỉ dùng khi bạn bật **Lá Chắn AdGuard DNS / Bảo Vệ Gia Đình** cục bộ. |
| `RECEIVE_BOOT_COMPLETED` | Khởi động trình khởi chạy và khôi phục bộ lọc DNS tùy chọn khi bật thiết bị. |

---

## 📱 Ảnh Chụp Màn Hình

<div align="center">

| Màn Hình Chính & Ánh Sáng Nền | Hình Nền 4K & Ảnh Cá Nhân |
| :---: | :---: |
| ![Màn Hình Chính](docs/screenshots/home_screen.png) | ![Hình Nền](docs/screenshots/wallpaper_grid.png) |

| Trình Phát IPTV Tích Hợp | Cửa Hàng (`Store`) |
| :---: | :---: |
| ![Trình Phát IPTV](docs/screenshots/iptv_player.png) | ![Cửa Hàng](docs/screenshots/store_screen.png) |

| Cổng Trò Chơi | Downloader |
| :---: | :---: |
| ![Cổng Trò Chơi](docs/screenshots/gaming_portals.png) | ![Downloader](docs/screenshots/mini_downloader.png) |

| Cài Đặt & Phím Tắt TV | Chế Độ Bảo Vệ Màn Hình |
| :---: | :---: |
| ![Cài Đặt & Phím Tắt TV](docs/screenshots/settings_screen.png) | ![Bảo Vệ Màn Hình](docs/screenshots/screensaver_modes.jpg) |

| Trung Tâm Tin Tức | Trung Tâm Thể Thao |
| :---: | :---: |
| ![Trung Tâm Tin Tức](docs/screenshots/news_center.png) | ![Trung Tâm Thể Thao](docs/screenshots/sports_hub.png) |

| Bảng Kinh Tế | Thời Tiết Trực Tiếp |
| :---: | :---: |
| ![Bảng Kinh Tế](docs/screenshots/economic_dashboard.png) | ![Thời Tiết Trực Tiếp](docs/screenshots/weather_screen.png) |

| Tìm Kiếm Đa Năng & Giọng Nói |
| :---: |
| ![Tìm Kiếm Đa Năng & Giọng Nói](docs/screenshots/voice_search.png) |

| Chọn chế độ trải nghiệm (TV / Di động) |
| :---: |
| ![Chọn chế độ trải nghiệm (TV / Di động)](docs/screenshots/mode_selection.png) |

| Cài Đặt Chế Độ Di Động | Trình Khởi Chạy Ở Chế Độ Di Động |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Cài Đặt Chế Độ Di Động" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Trình Khởi Chạy Ở Chế Độ Di Động" /> |

</div>

---

## 📥 Tải Xuống & Cài Đặt APK

> ℹ️ **Ghi Chú Nền Tảng**: Salsa TV Launcher hoạt động nguyên bản trên **Android TV, Google TV và TV Box** (điều khiển bằng remote D-Pad) và hỗ trợ **điện thoại thông minh và máy tính bảng Android** qua **Chế độ Di động** tích hợp (kéo thả cảm ứng để sắp xếp, xoay Dọc/Ngang/Tự động, biểu tượng điện thoại không khung và thanh Dock đáy cố định khi xoay dọc hoặc Dock cạnh khi xoay ngang). Các công cụ dành riêng cho TV như `Launcher Manager` qua ADB cục bộ và phím tắt remote được thiết kế cho TV, còn điện thoại chọn launcher mặc định trong Cài đặt Màn hình chính của Android.

### Cách 1: Tải Trực Tiếp Tệp APK
Tải bản APK phát hành mới nhất trực tiếp về thiết bị Android TV hoặc di động của bạn:

👉 **[Tải Bản APK Salsa TV Launcher Mới Nhất](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**  
👉 **Liên Kết Ngắn Downloader Bên Ngoài (Mã AFTVnews `8829018`)**: **[https://aftv.news/8829018](https://aftv.news/8829018)** *(dịch vụ rút gọn liên kết bên thứ ba)*

### Cách 2: Cài Đặt Qua ADB
```bash
# Kết nối tới địa chỉ IP của Android TV
adb connect <DIA_CHI_IP_TV_CUA_BAN>:5555

# Cài đặt APK
adb install -r salsa-tv-launcher.apk
```

### Cách 3: Đặt Làm Trình Khởi Chạy Mặc Định (`Launcher Manager` Qua ADB Cục Bộ)
1. Mở **Cài đặt > Hệ thống & Lối tắt TV** và chọn **Launcher Manager** (trên điện thoại hãy dùng Cài đặt Màn hình chính của Android).
2. Làm theo 3 bước trên TV: bật **Tùy chọn nhà phát triển & Gỡ lỗi mạng**, nhấn **Kết nối** và **Đặt làm HOME** (có cảnh báo an toàn và khôi phục 1 chạm).

---

## 🎮 Phím Tắt Điều Khiển Từ Xa

| Phím Remote | Hành Động |
| :--- | :--- |
| **Phím Mũi Tên (D-Pad)** | Di chuyển nhanh giữa các ứng dụng, kênh và cài đặt. |
| **OK / Giữa** | Mở ứng dụng hoặc phát kênh IPTV đang chọn. |
| **Nhấn Giữ OK** | Mở Menu Quản Lý (Sắp xếp, Khóa PIN, Ẩn, Trò chơi, Thông tin/Gỡ cài đặt). |
| **Phím Số (`0–9`)** | **Chuyển Kênh Nhanh**: nhập số kênh tại Màn hình chính, Danh sách IPTV hoặc Trình phát (`OK` xác nhận, `Quay lại` sửa). |
| **Menu (`☰` Ba Gạch)** | Theo ngữ cảnh: mở **Cài đặt** ở Màn hình chính, **Cài đặt IPTV** trong IPTV (`INFO`/`GUIDE` bật OSD) và **Chuột Ảo** trong Web/Trò chơi. |
| **Giọng Nói / Trợ Lý (`🎤`)** | Mở Tìm Kiếm Giọng Nói Đa Năng. |
| **Phím Cài Đặt** | Mở Trung Tâm Điều Khiển Nhanh hoặc vào thẳng Cài đặt tùy lựa chọn. |
| **Phím Quay Lại** | Quay lại màn hình trước hoặc ở lại Màn hình chính an toàn không thoát ra hệ điều hành. |
| **Nhấn Đúp (`Double-tap • 2×`)** | **Bảo Vệ Chế Độ Trẻ Em**: lần nhấn 1 vào Cài đặt, Menu (`☰`), Hồ sơ, IPTV hoặc giữ `OK` hiện gợi ý 2 giây; lần nhấn 2 mở hộp thoại PIN. |

---

## 🛠️ Công Nghệ Sử Dụng

* **Ngôn ngữ**: [Kotlin](https://kotlinlang.org/)
* **Giao diện**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Kiến trúc**: MVVM + Coroutines & StateFlow
* **Hình ảnh**: [Coil](https://coil-kt.github.io/coil/)
* **Phát đa phương tiện**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## 📬 Hỗ Trợ & Liên Hệ

Salsa TV Launcher là một công cụ miễn phí và hữu ích. Để được hỗ trợ, giải đáp thắc mắc hoặc đóng góp ý kiến, vui lòng liên hệ 📧 [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## 📄 Giấy Phép & Bản Quyền

Thiết kế và phát triển bởi **© Osama Salsa**.  
Kho lưu trữ này chứa tệp APK phát hành chính thức, tài liệu đa ngôn ngữ, nhật ký thay đổi, ảnh chụp màn hình và tệp kê khai cập nhật OTA đã xác minh (`version.json`).

<div align="center">
  <sub>Được tạo bằng ❤️ cho trải nghiệm trình khởi chạy gọn gàng, nhanh chóng và không quảng cáo trên toàn thế giới.</sub>
</div>
