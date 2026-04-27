package ra.edu.ex05.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ra.edu.ex05.Repository.UserVoucherRepository;
import ra.edu.ex05.Repository.VoucherRepository;
import ra.edu.ex05.model.entity.UserVoucher;
import ra.edu.ex05.model.entity.Voucher;

import java.time.LocalDateTime;

@Service
public class VoucherService {

    @Autowired
    private VoucherRepository voucherRepository;

    @Autowired
    private UserVoucherRepository userVoucherRepository;

    @Transactional
    public void applyVoucher(Long userId, String code) {
        // 1. Tìm voucher và Khóa cứng Row này lại chờ xử lý (Pessimistic Lock)
        Voucher voucher = voucherRepository.findByCodeForUpdate(code);

        if (voucher == null) {
            throw new IllegalArgumentException("Mã giảm giá không tồn tại.");
        }

        // 2. Bẫy dữ liệu: Check INACTIVE hoặc Hết hạn
        if (!"ACTIVE".equals(voucher.getStatus()) || voucher.getExpireDate().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Mã giảm giá không hợp lệ hoặc đã hết hạn.");
        }

        // 3. Bẫy dữ liệu: Check gian lận (1 người dùng nhiều lần)
        if (userVoucherRepository.existsByUserIdAndVoucherId(userId, voucher.getId())) {
            throw new IllegalArgumentException("Bạn đã sử dụng mã giảm giá này rồi.");
        }

        // 4. Race Condition Check: Hết lượt sử dụng
        if (voucher.getQuantity() <= 0) {
            throw new IllegalArgumentException("Rất tiếc, mã giảm giá đã hết lượt sử dụng.");
        }

        // 5. Xử lý logic
        voucher.setQuantity(voucher.getQuantity() - 1);
        voucherRepository.save(voucher);

        // Ghi lại lịch sử để chặn dùng lần 2
        userVoucherRepository.save(new UserVoucher(userId, voucher.getId()));
    }
}