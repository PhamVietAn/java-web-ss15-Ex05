package ra.edu.ex05.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ra.edu.ex05.model.entity.UserVoucher;

public interface UserVoucherRepository extends JpaRepository<UserVoucher, Long> {
    // Kiểm tra xem user này đã dùng mã này chưa
    boolean existsByUserIdAndVoucherId(Long userId, Long voucherId);
}
