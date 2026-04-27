package ra.edu.ex05.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import ra.edu.ex05.model.entity.UserVoucher;
import ra.edu.ex05.model.entity.Voucher;

public interface VoucherRepository extends JpaRepository<Voucher, Long> {

    // Kích hoạt Pessimistic Lock để khóa row (SELECT ... FOR UPDATE)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Voucher v WHERE v.code = :code")
    Voucher findByCodeForUpdate(@Param("code") String code);
}

