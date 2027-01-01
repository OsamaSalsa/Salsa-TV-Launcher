[English](README.md) | [Español](README_es.md) | [Português](README_pt.md) | [Français](README_fr.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Deutsch (Österreich)](README_de_AT.md) | [Italiano](README_it.md) | [Türkçe](README_tr.md) | [Nederlands](README_nl.md) | [Nederlands (België)](README_nl_BE.md) | [Polski](README_pl.md) | [Русский](README_ru.md) | [Українська](README_uk.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [ไทย](README_th.md) | **Tiếng Việt** | [မြန်မာ](README_my.md) | [עברית](README_he.md) | [Dansk](README_da.md) | [Suomi](README_fi.md) | [Norsk](README_nb.md) | [Bahasa Melayu](README_ms.md) | [Svenska](README_sv.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [中文](README_zh.md) | [Filipino](README_fil.md) | [ລາວ](README_lo.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# Salsa – Trình khởi chạy TV (v6.15)

**Trình khởi chạy và màn hình chính Android TV không quảng cáo với trình phát IPTV tích hợp, trung tâm đa phương tiện và hỗ trợ Google TV. Hoạt động trên cả điện thoại và máy tính bảng Android.**

Xây dựng bằng Kotlin và Jetpack Compose. Tương thích với Android 8.0+ (Android TV, Google TV, TV box cũng như điện thoại/máy tính bảng).

![Màn hình chính của Salsa TV Launcher trên Android TV](docs/screenshots/home_vi.jpg)

[![Android](https://img.shields.io/badge/Platform-Android%20TV%20%26%20Mobile-green.svg?style=for-the-badge&logo=android)](https://developer.android.com/tv)
[![Android 8+](https://img.shields.io/badge/Android-8.0%2B-3DDC84.svg?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/tv)
[![Version](https://img.shields.io/badge/Version-6.15-0EA5E9.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest)
[![APK Size](https://img.shields.io/badge/APK-8.17%20MB-0284C7.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)
[![Downloads](https://img.shields.io/github/downloads/OsamaSalsa/Salsa-TV-Launcher/total?style=for-the-badge&logo=github&label=Downloads&color=FF0055)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)
[![Clean & Fast](https://img.shields.io/badge/Performance-Fast%20%26%20Lightweight-FFD700.svg?style=for-the-badge&logo=speedtest)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Ad-Free](https://img.shields.io/badge/Launcher-Ad--Free-10B981.svg?style=for-the-badge&logo=adguard)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg?style=for-the-badge&logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=for-the-badge&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)

</div>

---

## Tính năng

Hầu hết các màn hình chính Smart TV đều tràn ngập biểu ngữ quảng cáo, video tự phát và các hàng nội dung được tài trợ. Salsa TV Launcher là một trình khởi chạy hoàn toàn không có quảng cáo: không hiển thị quảng cáo riêng và không chứa SDK phân tích hoặc theo dõi. Ứng dụng kết hợp các công cụ TV và di động hàng ngày của bạn trong một trung tâm gọn nhẹ duy nhất.

1. **Trình phát IPTV có danh sách yêu thích**: Trình phát hỗ trợ nhiều danh sách phát M3U và lịch phát sóng XMLTV EPG với mục yêu thích 1 lần chạm ngay trên Trang chủ, chuyển kênh nhanh bằng phím số 0–9 và tự động khắc phục lỗi thông minh (Kênh tiếp theo cùng tính năng tự động thử lại sau 15 giây). Nhấn OK ba lần trên thẻ IPTV trống sẽ mở khóa một phần quà ẩn.
2. **YouTube TV (TV và Di động)**: Trải nghiệm YouTube TV Leanback đầy đủ ở cả Chế độ TV và Chế độ Di động, với độ ổn định từ SurfaceView và H.264, lớp phủ trong suốt và tiêu đề bằng 33 ngôn ngữ. Ở Chế độ Di động, bàn phím D-Pad và nút Quay lại trong suốt ở góc dưới cùng bên phải sẽ tự động ẩn trong khi phát, nhường lại 15% diện tích phía dưới cho nút Bỏ qua quảng cáo và các nút điều khiển.
3. **Trình tải xuống (Downloader)**: Trình tải tệp và APK tốc độ cao được bản địa hóa bằng 33 ngôn ngữ (ví dụ: Downloader và داونلودر), hỗ trợ cài đặt APK chỉ với 1 lần chạm và lưu trực tiếp vào thư mục Tải xuống.
4. **Cửa hàng trực tiếp (Live Store)**: Danh mục ứng dụng trực tuyến linh hoạt không có danh sách cố định. Bao gồm trình duyệt web, mạng xã hội, trình phát đa phương tiện và tiện ích thuộc 9 danh mục.
5. **Bốn cổng trò chơi và dấu trang web**: Chơi các trò chơi web HTML5 với hỗ trợ chuột ảo trên CrazyGames, Poki, Playhop và EasyGames (easy-games.io). Dấu trang web bao gồm TechnoBaldy, YouTube Kids TV, Google và các trang web tùy chỉnh, tự động tải biểu tượng độ phân giải cao và bật bàn phím ảo trong các ô nhập liệu.
6. **Lá chắn AdGuard DNS**: Bộ lọc DNS cục bộ dựa trên VPN với hai chế độ: Chặn quảng cáo & theo dõi và Chế độ gia đình được bảo vệ bằng mã PIN. (Các trang web bên ngoài, YouTube và cổng trò chơi vẫn có thể hiển thị quảng cáo của bên thứ ba).
7. **Tìm kiếm bằng giọng nói và tìm kiếm gần đúng thông minh**: Tìm kiếm đồng thời trong các ứng dụng đã cài đặt, kênh IPTV, mục trong Cửa hàng và truy vấn web hoặc YouTube bằng 33 ngôn ngữ với khả năng chịu lỗi chính tả cao.
8. **Trung tâm Thông báo, Nhắc nhở & Google Calendar**: Mở từ biểu tượng chuông trên thanh trên cùng để xem **Cả tháng**, **Cả ngày (24 giờ)** và **Nhắc nhở sắp tới**. Tạo hoặc sửa sự kiện kèm **Báo thức liên kết** hoặc **Chỉ sự kiện**, đồng bộ tài khoản Google Calendar riêng cho từng hồ sơ (lịch thiết bị hoặc liên kết `.ics`), tự động thêm ngày lễ tôn giáo và quốc gia từ Google theo quốc gia và ẩn mục mà không cần xóa.

> Xem toàn bộ lịch sử phát hành từ v3.1 đến v6.15 trong [CHANGELOG.md](CHANGELOG.md) và trên [Bản phát hành GitHub](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases).

### Điểm mới trong v6.15

Phiên bản ổn định mới nhất: **v6.15** (Build 90 • APK gọn `8,17 MB` • SHA-256 đã xác minh)

* **Kéo thả thanh dock di động, hình nền GitHub & Inputs (v6.15)**: Nhấn giữ và kéo trực tiếp biểu tượng trên dock dưới ở Chế độ Di động **không hiện menu** (lưu theo hồ sơ, RTL/LTR); chuyển toàn bộ **202 hình nền** lên GitHub kèm ảnh thu nhỏ và tiêu đề/tác giả khi trình chiếu; biểu tượng di động lớn hơn với nhãn 2 dòng và logo mới; menu nổi **Inputs** với biểu tượng Android TV cùng danh mục Cơ đốc 4K.
* **Sửa lỗi Live UI & điều khiển từ xa tức thì (v6.11)**: Sửa điều hướng D-pad trong Live UI Settings, xóa vòng lặp aurora trùng lặp, ngăn đóng nhầm trong Chế độ trẻ em và giải phóng tiêu điểm khi thoát.
* **Khôi phục tiêu điểm toàn ứng dụng (v6.09 & v6.11)**: Khi thoát Cài đặt, Thời tiết, Kinh tế, Thể thao, Tin tức, Thông báo, Mạng, IPTV, Tìm kiếm, Hồ sơ hoặc Live UI, tiêu điểm tự trở về biểu tượng gốc; tooltip tích hợp không dùng `PopupWindow` và sửa thứ tự phím trong trình phát IPTV & báo thức.
* **Nhãn menu ngắn gọn & phông Cairo (v6.11)**: Tên menu trên cùng ngắn hơn với **33 ngôn ngữ**, sát ngay dưới biểu tượng và dùng phông **Cairo** cho tiếng Ả Rập.
* **Trình hướng dẫn cài đặt (v6.08–v6.11)**: Nền động chính làm tối **50%** với khối mờ **hiển thị 80%** (`alpha = 0.80f`), bộ chọn ngôn ngữ gọn, Launcher Manager ở chế độ ngang khi cần và chọn kênh yêu thích 2 cột.
* **Trình chiếu 4K, RSS & đồng bộ (v6.08–v6.10)**: Trình chiếu 4K mỗi 15 phút với chuyển cảnh mượt, độ rõ hình nền **80%**, thẻ đen không viền (`0dp`, `50%`), **Trình quản lý nguồn RSS/Atom**, biểu đồ nến `12H`, tự động đồng bộ Google Calendar mỗi 15 phút, âm thanh khởi động ngoại tuyến và tương thích Play Protect.

---

## Màn hình chính và tùy biến

* **Màn hình chính tinh gọn**: Lưới ứng dụng phía dưới không có nút chỉnh sửa gây rối mắt. Sắp xếp lại ứng dụng bằng cách nhấn giữ OK trên TV hoặc kéo thả ở Chế độ Di động. Con trỏ TV tự động ẩn kín đáo và đồng hồ chính thu nhỏ thành thanh trên cùng gọn gàng khi cuộn quá 240dp.
* **Thiết kế phẳng hiện đại**: Đường viền phẳng và điểm nhấn tiêu điểm sắc nét trên mọi màn hình, thẻ, hộp thoại và nút bấm, không có bóng đổ hay quầng sáng mờ.
* **Kiểm soát bố cục, kính mờ và màu sắc**: Chọn biểu tượng thanh trên cùng (Trung tâm điều khiển, Cài đặt trực tiếp hoặc Cả hai) và bật hoặc ẩn nhãn menu phía trên (mặc định ẩn). Điều chỉnh vị trí bắt đầu ứng dụng (6 mức, mặc định 450), 3 đến 7 biểu tượng mỗi hàng và độ trong suốt từ 10% đến 100%. Ngoài ra còn có: màu sắc động Material You, 8 tông màu nhấn cho mỗi hồ sơ và bảng cài đặt Live UI HUD ngay trên màn hình chính.
* **Đồng hồ, ngày tháng và lời chào đa ngôn ngữ**: Giao diện người dùng và kiểu chữ hoàn chỉnh bằng 33 ngôn ngữ, bao gồm Cairo cho tiếng Ả Rập và Playpen Sans Arabic / Comic Relief cho trẻ em. Định dạng đồng hồ 12h hoặc 24h kèm giây tùy chọn và 3 kích cỡ. Định dạng ngày tháng quốc tế hoặc Mỹ, cùng lời chào đổi mới theo từng giờ.
* **Chế độ Di động và thanh truy cập nhanh**: Thiết kế tối ưu cho điện thoại và máy tính bảng Android bên cạnh TV. Vuốt để mở thanh truy cập nhanh dạng dọc khi ở chế độ xoay ngang hoặc thanh cố định phía dưới khi ở chế độ dọc. Ứng dụng ngoài xuất hiện với biểu tượng không viền và hỗ trợ sắp xếp trực tiếp bằng cảm ứng.
* **Dòng tin tức trực tiếp phía dưới (tùy chọn)**: Tắt theo mặc định và ẩn trong Chế độ Trẻ em. Bật tính năng này trong cài đặt Live UI để hiển thị dải tin mượt mà tràn màn hình ở Trang chủ. Dải tin luân phiên hiển thị Tin nóng nổi bật, Kinh tế (chỉ số chứng khoán, 4 cặp ngoại hối và 4 loại tiền điện tử/kim loại có mũi tên xu hướng xanh/đỏ, cùng các sự kiện lịch kinh tế kèm cờ quốc gia), Thể thao (tiêu đề bóng đá và 3 trận đấu gần nhất theo giải kèm logo câu lạc bộ) và Thời tiết (bản tin và dự báo 5 ngày kèm biểu tượng nhỏ). Việc điều hướng bằng D-pad và cảm ứng luôn mượt mà.

---

## Hiệu năng

* **Tải trước song song siêu tốc**: Các gói ứng dụng, biểu tượng và biểu ngữ được giải mã đồng thời trên bộ xử lý đa lõi khi khởi động, giúp giao diện luôn phản hồi tức thì.
* **Chuyển cảnh mượt mà 60fps**: Hiệu ứng chuyển tiêu điểm bằng phần cứng qua graphicsLayer chỉ mất 110 ms, và các dải màu nhẹ nhàng giúp thao tác cuộn luôn mượt mà ngay cả trên TV box cấu hình cơ bản.
* **Kích thước nhỏ gọn (khoảng ~8.17 MB)**: Tối ưu hóa mã nguồn bằng R8, nén biểu ngữ WebP và loại bỏ tài nguyên không dùng giúp dung lượng cài đặt cực nhẹ. Ứng dụng không chạy bất kỳ dịch vụ theo dõi hay phân tích nền nào.

---

## Trình bảo vệ màn hình và chế độ ngủ thư giãn

* **Chuyển giao cho hệ thống (Đã tắt)**: Giải phóng khóa FLAG_KEEP_SCREEN_ON để trình bảo vệ màn hình hệ thống của Android TV hoặc ứng dụng ngoài tiếp quản.
* **Chế độ ngủ thư giãn tích hợp (Đã bật)**: Thời gian chờ mặc định là 10 phút, với các tùy chọn 2, 5, 10, 15 và 30 phút cùng tính năng xem trước tức thì. Có năm chế độ sẵn có:
  * **Chế độ đồng hồ (8 chủ đề)**: Tối giản cổ điển, Phản chiếu cực quang ngọc lục bảo (đồng hồ và thời tiết đối xứng), Vòng hoạt động công nghệ (thông số RAM, bộ nhớ và CPU), Đồng hồ bấm giờ vàng hoàng gia (kim chuyển động, mặt số phụ và hình vương miện mờ) và 4 chủ đề báo thức kawaii phù hợp với Chế độ Trẻ em.
  * **Hình nền 4K và thông tin**: Dải màu góc 45 độ hiển thị phong cảnh thiên nhiên hoặc cực quang 4K (9 bảng màu) cùng đồng hồ, ngày tháng và lời chào.
  * **Video điện ảnh và phát USB cục bộ (m.youtube.com và Media3)**: 5 cài đặt video thư giãn sẵn có, URL hoặc ID YouTube tùy chỉnh, tiêu đề YouTube chính thức được lưu trong bộ nhớ đệm theo ngôn ngữ ứng dụng và tệp video cục bộ hoặc USB thông qua Storage Access Framework (SAF).
  * **Trình chiếu ảnh**: Trình chiếu thư mục ảnh từ bộ nhớ máy hoặc USB, các ảnh đã chọn hoặc bộ sưu tập 4K. Tùy chọn chuyển động: Ken Burns, thu phóng nhẹ và tĩnh. 6 hiệu ứng chuyển cảnh, 7 lớp phủ hạt (tuyết, đom đóm, mưa, lá thu, hoa anh đào, ngôi sao, bokeh), nhạc nền hoặc MP3 và chế độ làm mờ ban đêm.
  * **Bảng thông tin thông minh và văn bản động (12 chủ đề)**: Tự động luân chuyển giữa các bảng Thời tiết, Tin tức, Kinh tế và Thể thao, hoặc hiển thị 12 hình nền động kèm văn bản với giọng đọc TTS và âm nhạc êm dịu.

---

## Hồ sơ, Chế độ Trẻ em và quyền riêng tư

* **Hồ sơ đa người dùng**: Mỗi người dùng có các cài đặt riêng về màu nhấn, hình nền, trình bảo vệ màn hình, ngôn ngữ, danh sách phát và kênh IPTV yêu thích, thành phố thời tiết và đội thể thao yêu thích. Mỗi hồ sơ cũng thiết lập quyền truy cập Mở, Khóa PIN hoặc Ẩn đối với Ứng dụng, Trò chơi, Web, IPTV, Cài đặt và Live UI.
* **Chế độ Trẻ em với mã PIN bắt buộc**: Có bốn chủ đề: Kỳ lân cầu vồng, Khu vườn phép thuật, Nhà thám hiểm không gian và Rừng rậm khủng long (chủ đề 1920×1080 từ GitHub). Bảo vệ bằng thao tác chạm hai lần (2×) giúp khóa các nút giới hạn, hiệu ứng âm thanh vui nhộn và tính năng bảo vệ gia đình AdGuard DNS tự động kích hoạt.
* **Mã PIN và khôi phục quyền quản trị**: Không có mã PIN mặc định (mã cũ 1234 đã bị xóa). Việc tạo mã PIN yêu cầu nhập hai lần. Các cài đặt tùy chọn bao gồm khóa đăng nhập hồ sơ, sao lưu và khôi phục JSON được mã hóa (bằng mật khẩu hoặc loại trừ mã PIN) và mã PIN chính của quản trị viên để khôi phục.
* **Quản lý bộ nhớ ứng dụng và 10 phím tắt hệ thống**: Xem danh sách ứng dụng được sắp xếp theo kích thước tệp APK (MB), gỡ cài đặt ứng dụng không dùng đến và truy cập nhanh Wi-Fi, Ethernet, Màn hình, Âm thanh, Ngày giờ, Tùy chọn nhà phát triển, Cài đặt hệ thống, Thông tin ứng dụng, Bộ nhớ và Launcher Manager qua ADB cục bộ.

> **Lưu ý quan trọng về Chế độ Trẻ em và Bảo vệ gia đình**: Để thoát khỏi chế độ bảo vệ gia đình trong trình khởi chạy cần có mã PIN gồm 4 chữ số của bạn. Tuy nhiên, một trình khởi chạy không thể ngăn trẻ thoát ra ngoài qua ứng dụng khác hoặc nút Home của điều khiển. Để khắc phục điều này, hãy đặt Salsa TV Launcher làm ứng dụng Trang chủ mặc định của thiết bị và khóa cả Cài đặt hệ thống bằng mã PIN khóa ứng dụng.

---

## Bảng thông tin trực tiếp tích hợp

Mở các bảng thông tin này từ Thanh trên cùng hoặc từ trình bảo vệ màn hình bảng thông tin:

* **Thời tiết trực tiếp**: Giao diện xoay ngang 4 giai đoạn bắt đầu với bầu trời động; vuốt lên để hiển thị các thẻ dự báo. Bao gồm chế độ dọc, dự báo 7 ngày, dữ liệu theo từng giờ, tìm kiếm thành phố trực tiếp và định vị GPS, hiển thị theo °C hoặc °F.
* **Trung tâm tin tức trực tiếp**: Bố cục dạng thẻ hoàn chỉnh thuộc 5 chuyên mục chọn lọc bằng 33 ngôn ngữ, hỗ trợ trình đọc tin tức bằng giọng nói tùy chọn (TTS).
* **Bảng kinh tế**: Chỉ số thị trường thời gian thực, tỷ giá hối đoái và chỉ số tài chính trong bố cục TV trực quan, rõ ràng.
* **Trung tâm thể thao trực tiếp 9 môn (365Scores)**: Tỷ số trực tiếp, xác suất chiến thắng, bảng xếp hạng, vua phá lưới, tin tức tiêu điểm và hình nền sân vận động sống động cho bóng đá, bóng rổ, quần vợt, bóng ném, bóng chuyền, bóng bầu dục Mỹ, khúc côn cầu trên băng, bóng chày và bóng bầu dục rugby.
* **Thông báo & Google Calendar**: Lịch tháng, ngày 24 giờ và danh sách nhắc nhở từ thanh trên cùng, hỗ trợ báo thức liên kết, đồng bộ theo hồ sơ, ngày lễ Google và ẩn không xóa.

---

## Bảo mật và quyền hạn

Salsa TV Launcher không chứa bất kỳ SDK phân tích hoặc theo dõi nào và tuân thủ các nguyên tắc bảo mật cục bộ nghiêm ngặt:

* **Mặc định sử dụng HTTPS** (`network_security_config.xml`): Lưu lượng truy cập văn bản thuần túy HTTP bị vô hiệu hóa trên toàn cầu (cleartextTrafficPermitted="false"), chỉ cho phép các trường hợp ngoại lệ hạn chế tối đa cho các luồng phát cũ.
* **Duyệt web an toàn trong WebView**: Google Safe Browsing luôn hoạt động trong các WebView nhúng (EnableSafeBrowsing=true) và đã từ chối thu thập dữ liệu đo lường từ xa (MetricsOptOut=true).
* **Cập nhật OTA được xác minh**: AppUpdateManager kiểm tra tệp version.json và các bản phát hành trên GitHub. Trước khi cài đặt bản cập nhật, ứng dụng sẽ xác minh mã băm SHA-256, tên gói và chứng chỉ chữ ký APK tương ứng.
* **Không đòi hỏi quyền truy cập bộ nhớ rộng**: Không yêu cầu MANAGE_EXTERNAL_STORAGE hoặc READ_MEDIA_*. Hình nền, trình chiếu, video và âm thanh sử dụng Trình chọn ảnh gốc của Android không cần cấp quyền và Storage Access Framework (SAF). Các tệp tải về được lưu vào thư mục Tải xuống thông qua MediaStore trên Android 10+.

| Quyền hạn | Lý do cần thiết |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Phát trực tuyến các kênh IPTV, tải dữ liệu Thời tiết, Tin tức, Kinh tế và Thể thao, danh mục Cửa hàng và cập nhật OTA qua GitHub. |
| `ACCESS_COARSE_LOCATION` | Vị trí gần đúng ở cấp độ thành phố cho tiện ích thời tiết và bảng thông tin địa phương (tùy chọn). Không theo dõi GPS chính xác liên tục. |
| `RECORD_AUDIO` | Tùy chọn. Chỉ được dùng khi khởi động Tìm kiếm bằng giọng nói để tra cứu ứng dụng, kênh IPTV hoặc nội dung web bằng giọng nói. |
| `REQUEST_INSTALL_PACKAGES` | Chỉ được dùng khi bạn chủ động cài đặt một tệp APK thông qua Trình tải xuống, Cửa hàng hoặc trình cập nhật GitHub. |
| `REQUEST_DELETE_PACKAGES` | Chỉ được dùng khi bạn chủ động nhấn Gỡ cài đặt trong Trình quản lý bộ nhớ ứng dụng hoặc Quản lý ứng dụng. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Chỉ được dùng khi kích hoạt lá chắn AdGuard DNS / Bảo vệ gia đình cục bộ để định tuyến các truy vấn DNS đến máy chủ AdGuard DNS mà không qua máy chủ ngoài. |
| `RECEIVE_BOOT_COMPLETED` | Khởi động trình khởi chạy và khôi phục lá chắn DNS tùy chọn sau khi khởi động lại thiết bị. |
| `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `VIBRATE` | Tùy chọn. Chỉ dùng khi bạn gắn báo thức nhắc nhở vào một sự kiện lịch. |
| `READ_CALENDAR` & `WRITE_CALENDAR` | Tùy chọn. Chỉ dùng khi hồ sơ liên kết tài khoản Google Calendar trên thiết bị để đồng bộ hoặc thêm sự kiện. |

---

## Ảnh chụp màn hình

<div align="center">

| Màn hình chính và ánh sáng môi trường | Hình nền 4K và ảnh cá nhân |
| :---: | :---: |
| ![Màn hình chính của Salsa TV Launcher với ánh sáng môi trường](docs/screenshots/home_screen.png) | ![Lưới hình nền 4K trong Salsa TV Launcher](docs/screenshots/wallpaper_grid.png) |

| Trình phát IPTV tích hợp | Cửa hàng ứng dụng |
| :---: | :---: |
| ![Trình phát IPTV bên trong Salsa TV Launcher](docs/screenshots/iptv_player.png) | ![Màn hình Cửa hàng trong Salsa TV Launcher](docs/screenshots/store_screen.png) |

| Cổng trò chơi | Trình tải xuống (Downloader) |
| :---: | :---: |
| ![Các cổng trò chơi web trong Salsa TV Launcher](docs/screenshots/gaming_portals.png) | ![Màn hình Downloader trong Salsa TV Launcher](docs/screenshots/mini_downloader.png) |

| Cài đặt và phím tắt TV | Trình bảo vệ màn hình thư giãn |
| :---: | :---: |
| ![Màn hình cài đặt và phím tắt TV](docs/screenshots/settings_screen.png) | ![Các chế độ bảo vệ màn hình thư giãn](docs/screenshots/screensaver_modes.jpg) |

| Trung tâm tin tức | Trung tâm thể thao trực tiếp |
| :---: | :---: |
| ![Trung tâm tin tức trực tiếp trong Salsa TV Launcher](docs/screenshots/news_center.png) | ![Trung tâm thể thao trực tiếp trên Android TV](docs/screenshots/sports_hub.png) |

| Bảng kinh tế | Thời tiết trực tiếp |
| :---: | :---: |
| ![Bảng kinh tế trên Android TV](docs/screenshots/economic_dashboard.png) | ![Màn hình thời tiết trực tiếp trên Android TV](docs/screenshots/weather_screen.png) |

| Tìm kiếm giọng nói và tổng hợp |
| :---: |
| ![Tìm kiếm tổng hợp và giọng nói trong Salsa TV Launcher](docs/screenshots/voice_search.png) |

| Dòng tin tức trực tiếp phía dưới |
| :---: |
| ![Dòng tin tức trực tiếp ở phía dưới màn hình chính](docs/screenshots/home_news_ticker.png) |

| Cài đặt Chế độ Di động | Trình khởi chạy ở Chế độ Di động |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Cài đặt Chế độ Di động trong Salsa TV Launcher" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Salsa TV Launcher đang chạy ở Chế độ Di động trên điện thoại" /> |

</div>

---

## Cài đặt

> **Lưu ý về nền tảng**: Salsa TV Launcher hoạt động gốc trên Android TV, Google TV và TV box với khả năng điều hướng bằng điều khiển từ xa D-pad. Ứng dụng cũng hỗ trợ điện thoại và máy tính bảng Android qua Chế độ Di động, với tính năng kéo thả sắp xếp bằng cảm ứng, xoay dọc, xoay ngang và tự động, biểu tượng ứng dụng không viền và thanh cố định phía dưới (dọc) hoặc thanh truy cập nhanh dạng vuốt (ngang). Các tính năng dành riêng cho TV như Launcher Manager qua ADB cục bộ và phím tắt điều khiển được thiết kế cho tivi. Trên điện thoại và máy tính bảng, hãy đặt trình khởi chạy mặc định trong phần Cài đặt Trang chủ của Android.

### Cách 1: Tải tệp APK trực tiếp

Tải tệp APK mới nhất về thiết bị Android TV hoặc di động của bạn:

👉 **[Tải về tệp APK Salsa TV Launcher mới nhất](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**

👉 **Liên kết ngắn Downloader (mã AFTVnews 8829018)**: [https://aftv.news/8829018](https://aftv.news/8829018) *(dịch vụ rút gọn liên kết Downloader của bên thứ ba)*

**Mã kiểm tra SHA-256 (`v6.15`)**: `e0de91b1187adab7609856cd7014814aad25f8245aea3a65dcc519fde1627293`

### Cách 2: Cài đặt thông qua ADB

```bash
# Kết nối tới địa chỉ IP của Android TV của bạn
adb connect <YOUR_TV_IP_ADDRESS>:5555

# Cài đặt tệp APK
adb install -r salsa-tv-launcher.apk
```

### Cách 3: Đặt làm trình khởi chạy Trang chủ mặc định

Sử dụng công cụ Launcher Manager tích hợp qua ADB cục bộ mà không cần máy tính:

1. Mở Cài đặt > Phím tắt hệ thống & TV trong Salsa TV Launcher và chọn Launcher Manager. Trên điện thoại, chọn Đặt trình khởi chạy mặc định trong cài đặt Android.
2. Làm theo hướng dẫn 3 bước trên TV: bật Tùy chọn nhà phát triển và Gỡ lỗi USB/Mạng, nhấn Kết nối (chọn «Luôn cho phép» trên TV), sau đó nhấn «Set as HOME».

Ứng dụng sẽ hiển thị cảnh báo an toàn trước khi vô hiệu hóa trình khởi chạy gốc của nhà sản xuất. Bạn có thể khôi phục trình khởi chạy ban đầu bất kỳ lúc nào chỉ với một lần nhấn.

---

## Phím tắt trên điều khiển từ xa

| Phím điều khiển | Hành động |
| :--- | :--- |
| **Các phím mũi tên D-pad** | Điều hướng nhanh và mượt mà giữa các ứng dụng, kênh và cài đặt. |
| **OK / Phím giữa D-pad** | Mở ứng dụng được chọn hoặc phát kênh IPTV. |
| **Nhấn giữ OK** | Mở menu quản lý ứng dụng và kênh: sắp xếp lại, khóa PIN, ẩn, chuyển sang Trò chơi, thông tin ứng dụng và gỡ cài đặt. |
| **Các phím số (0–9)** | Chuyển kênh nhanh: nhảy trực tiếp tới số kênh IPTV từ Trang chủ, danh sách kênh hoặc trình phát. Nhấn OK để xác nhận hoặc Quay lại để sửa đổi. |
| **Phím Menu (☰)** | Theo ngữ cảnh: mở Cài đặt tại Trang chủ, Cài đặt IPTV trong trình phát (nơi INFO hoặc GUIDE bật lớp phủ) và Chế độ Chuột ảo trong cổng web và trò chơi. |
| **Phím cài đặt (KEYCODE_SETTINGS)** | Mở nhanh Trung tâm điều khiển hoặc chuyển thẳng tới Cài đặt, tùy theo tùy chọn thanh trên cùng của bạn. |
| **Quay lại (Back)** | Trở về màn hình trước đó, hoặc giữ nguyên ở Trang chủ mà không thoát ra hệ điều hành. |
| **Chạm hai lần (2×)** | Bảo vệ Chế độ Trẻ em: lần nhấn đầu tiên vào Cài đặt, Menu, Hồ sơ, IPTV hoặc nhấn giữ OK sẽ hiển thị gợi ý trong 2 giây. Lần nhấn thứ hai trong vòng 2 giây sẽ mở hộp thoại nhập mã PIN. |

---

## Công nghệ phát triển

* **Ngôn ngữ**: [Kotlin](https://kotlinlang.org/)
* **Giao diện người dùng**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Kiến trúc**: MVVM với Coroutines và StateFlow
* **Tải hình ảnh**: [Coil](https://coil-kt.github.io/coil/)
* **Phát đa phương tiện**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## Hỗ trợ và liên hệ

Salsa TV Launcher hoàn toàn miễn phí. Để nhận hỗ trợ, đặt câu hỏi hoặc đóng góp ý kiến, vui lòng gửi email về: [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## Bản quyền và giấy phép

Được thiết kế và phát triển bởi © Osama Salsa. Kho lưu trữ này chứa tệp APK chính thức, tài liệu đa ngôn ngữ, nhật ký thay đổi, ảnh chụp màn hình và bảng kê cập nhật OTA đã xác minh (version.json).

## Câu hỏi thường gặp

### Phiên bản mới nhất của Salsa TV Launcher là gì?
Phiên bản mới nhất là **v6.15** (Build 90, `8,17 MB`).

### Cài đặt qua Downloader như thế nào?
Nhập mã **`8829018`** (hoặc `https://aftv.news/8829018`) trong ứng dụng Downloader để cài **v6.15**.

### Ứng dụng có miễn phí, không quảng cáo và hỗ trợ IPTV không?
Có, hoàn toàn miễn phí, không quảng cáo riêng hay theo dõi, hỗ trợ M3U/XMLTV EPG và **33 ngôn ngữ**.

**Từ khóa**: `android-tv-launcher`, `google-tv-launcher`, `ad-free-tv-launcher`, `iptv-player`, `m3u-player`, `xmltv-epg`, `downloader-8829018`, `4k-slideshow-wallpaper`, `salsa-tv-launcher`

*Launcher Android TV, Google TV & IPTV không quảng cáo — Phiên bản mới nhất: v6.15 (8,17 MB).*

---
<div align="center">
  <sub>Tạo ra nhằm mang lại trải nghiệm xem truyền hình tinh gọn, mượt mà và không quảng cáo trên toàn thế giới.</sub>
</div>
