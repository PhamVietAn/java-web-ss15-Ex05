### Phần A - Báo cáo Thiết kế Kiến trúc

**1. Thiết kế CSDL (ERD)**

Hệ thống cần 3 bảng chính để quản lý triệt để logic Khuyến mãi và chống gian lận:
* **Voucher:** Lưu thông tin mã giảm giá (code, quantity, status, expireDate).
* **User:** Lưu thông tin người dùng (id, username).
* **User_Voucher:** Bảng trung gian đóng vai trò như một quyển "Sổ nhật ký", ghi lại lịch sử người dùng nào đã dùng mã nào vào thời điểm nào. Đây là chốt chặn quan trọng để một người không thể dùng 1 mã 2 lần.



**2. Chiến lược xử lý Concurrency (Chống Overselling)**

* **Tại sao xảy ra lỗi "vượt quá số lượng" (Race Condition)?** Khi số lượng mã là 1, có 10 request (Thread) gửi đến cùng lúc. Cả 10 Thread đều thực thi lệnh `SELECT` kiểm tra và thấy `quantity = 1`. Cả 10 Thread đều lọt qua điều kiện `if (quantity > 0)` và đồng loạt thực thi lệnh `UPDATE quantity = quantity - 1`. Kết quả là kho bị âm, công ty lỗ nặng.
* **Đề xuất giải pháp bằng Spring Data JPA:** Đối với chiến dịch "Flash Sale" có mức độ tranh chấp cực cao (High Contention) trên cùng một bản ghi dữ liệu (cùng 1 mã giảm giá), mình lựa chọn sử dụng **Pessimistic Locking (Khóa bi quan)** bằng annotation `@Lock(LockModeType.PESSIMISTIC_WRITE)`.
    * *Lý do:* Khóa bi quan sẽ biến câu lệnh thành `SELECT ... FOR UPDATE` ở tầng Database. Khi Thread 1 chạm vào mã `IPHONE_1K`, nó sẽ khóa cứng row này lại dưới ổ cứng. 9 Thread kia phải đứng xếp hàng chờ. Khi Thread 1 xử lý xong, số lượng giảm xuống 0 và nhả khóa. Các Thread tiếp theo tràn vào đọc lại sẽ thấy số lượng là 0 và lập tức bị từ chối. Cách này đảm bảo tính toàn vẹn dữ liệu tuyệt đối 100% cho các deal có số lượng giới hạn khắt khe mà không bắt hệ thống phải Rollback liên tục như Optimistic Locking.
