package ra.edu.ex05.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@Entity
@Table(name = "user_vouchers")
public class UserVoucher {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "voucher_id")
    private Long voucherId;

    private LocalDateTime appliedAt;

    public UserVoucher() {
    }

    public UserVoucher(Long id, Long userId, Long voucherId, LocalDateTime appliedAt) {
        this.id = id;
        this.userId = userId;
        this.voucherId = voucherId;
        this.appliedAt = appliedAt;
    }

    public UserVoucher(Long userId, Long id) {
        this.userId = userId;
        this.voucherId = id;
        this.appliedAt = LocalDateTime.now();
    }
}
