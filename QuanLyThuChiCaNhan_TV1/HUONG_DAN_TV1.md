# Phần TV1 - tích hợp vào project QuanLyThuChiCaNhan

Mở thư mục `AndroidApp` bằng Android Studio (File > Open), chờ Gradle sync xong rồi Run.

## File TV1 thêm mới (package com.example.quanlythuchicanhan)
| File | Việc |
|---|---|
| ui/LoginActivity.java | Đăng nhập bằng tên đăng nhập / email / SĐT, nhớ đăng nhập |
| ui/RegisterActivity.java | Đăng ký, kiểm tra trùng, tự tạo danh mục mặc định |
| ui/HomeActivity.java | Trang chủ: lời chào, số dư, tổng thu, tổng chi, nút chuyển màn hình |
| ui/ProfileActivity.java | Sửa thông tin, đổi mật khẩu, đăng xuất |
| utils/SecurityUtil.java | Băm mật khẩu SHA-256 + salt |
| utils/SessionManager.java | Lưu user đang đăng nhập (SharedPreferences) |
| utils/MoneyUtil.java | Định dạng tiền: 12.500.000 đ |
| utils/InsetsUtil.java | Tránh nội dung bị thanh trạng thái che |
| res/layout/activity_login, activity_register, activity_home, activity_profile, dialog_change_password | Giao diện |
| res/drawable/bg_input, bg_card_blue, bg_card_white, ic_wallet | Hình nền, biểu tượng |
| res/values/colors_tv1.xml | Màu (xanh dương, xanh lá, đỏ, nền xám) |

## File có sửa
- `AndroidManifest.xml`: `LoginActivity` thành màn hình khởi động, khai báo thêm 3 activity của TV1.
  `MainActivity` (bản thử nghiệm của TV2) vẫn còn nhưng không còn là màn hình khởi động.

## TV1 dùng lại code có sẵn của nhóm (không sửa)
`User`, `UserDao`, `DatabaseClient`, `AppDatabase`, `TransactionDao.getTotalIncome/getTotalExpense`, `DefaultCategorySeeder`.

## Cho TV2 và TV3
- Lấy người dùng đang đăng nhập: `new SessionManager(this).getUserId()`
- Trang chủ mở màn hình giao dịch bằng `TransactionListActivity` kèm `user_id`.
- TV3: trong `HomeActivity`, nút Thống kê đang hiện Toast. Khi có `StatisticActivity` thì thay bằng `startActivity` và truyền `user_id` (đã có dòng TODO trong code).
- Tài khoản `demo_tv2` do `TestDataSeeder` tạo có mật khẩu giả nên không đăng nhập được. Hãy đăng ký tài khoản mới.

## Chạy thử
1. Mở app > bấm "Đăng ký ngay" > nhập đủ thông tin (email và SĐT là bắt buộc, không được trùng) > Đăng ký.
2. Đăng nhập > vào Trang chủ (số dư 0 đ nếu chưa có giao dịch).
3. "Quản lý giao dịch" > thêm vài khoản thu/chi > quay lại Trang chủ, số dư tự cập nhật.
4. "Tài khoản cá nhân" > sửa thông tin, đổi mật khẩu, đăng xuất > đăng nhập lại bằng mật khẩu mới.
5. Tắt hẳn app rồi mở lại: vẫn ở trạng thái đăng nhập.
