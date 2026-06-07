So sánh Access Token và Refresh Token

Access Token

Dùng để truy cập API nghiệp vụ.
Thời gian sống ngắn (15 phút).
Được gửi trong Header Authorization.
Nếu bị lộ, kẻ tấn công chỉ sử dụng được trong thời gian ngắn.

Refresh Token

Dùng để cấp lại Access Token mới.
Thời gian sống dài (7 ngày).
Nên lưu trong HttpOnly Cookie hoặc Secure Storage.
Nếu bị lộ, kẻ tấn công có thể liên tục tạo Access Token mới.
Rủi ro và biện pháp phòng chống
Lộ Access Token

Kẻ tấn công có thể truy cập API cho đến khi token hết hạn.

Giải pháp:

Access Token có vòng đời ngắn.
Bảng Token lưu trạng thái revoked.
Khi logout hoặc phát hiện bất thường, hệ thống đánh dấu token revoked=true và expired=true.
Lộ Refresh Token

Kẻ tấn công có thể tạo Access Token mới nhiều lần.

Giải pháp:

Refresh Token được lưu trong database.
Mỗi lần refresh phải kiểm tra:
Token tồn tại.
revoked=false.
expired=false.
Khi logout, toàn bộ token của nhân viên bị thu hồi bằng cách cập nhật revoked=true và expired=true.
Vì vậy dù JWT vẫn còn hạn trên chuỗi token, hệ thống vẫn từ chối sử dụng do kiểm tra thêm trạng thái trong database.