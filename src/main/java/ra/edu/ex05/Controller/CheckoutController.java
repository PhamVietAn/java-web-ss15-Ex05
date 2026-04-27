package ra.edu.ex05.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ra.edu.ex05.Service.VoucherService;

@Controller
public class CheckoutController {

    @Autowired
    private VoucherService voucherService;

    @PostMapping("/cart/apply-voucher")
    public String applyVoucherProcess(
            @RequestParam("voucherCode") String voucherCode,
            Model model) {

        Long currentUserId = 1L; // Giả lập User ID đang đăng nhập

        try {
            voucherService.applyVoucher(currentUserId, voucherCode);
            model.addAttribute("successMsg", "Áp dụng mã giảm giá thành công!");
        } catch (IllegalArgumentException e) {
            // Bắt chính xác lỗi nghiệp vụ để trả về thông báo đỏ cho người dùng
            model.addAttribute("errorMsg", e.getMessage());
        } catch (Exception e) {
            // Tránh văng White Label Error Page khi hệ thống quá tải
            model.addAttribute("errorMsg", "Hệ thống đang quá tải, vui lòng thử lại sau giây lát.");
        }

        // Trả về lại View Giỏ hàng của Thymeleaf
        return "cart/checkout";
    }
}
