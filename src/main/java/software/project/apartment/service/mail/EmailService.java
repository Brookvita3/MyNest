package software.project.apartment.service.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;
import software.project.apartment.entity.Contract;
import software.project.apartment.entity.User;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender javaMailSender;
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    public void sendEmail(
            String toEmail,
            String subject,
            String body
    ) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject(subject);
        message.setText(body);

        try {
            javaMailSender.send(message);
        } catch (Exception ex) {
            log.warn("Failed to send email to {}: {}", toEmail, ex.getMessage());
        }
    }

    public void notifyContractCreations(Contract contract) {
        String subject = "Thông báo đăng ký hợp đồng " + contract.getRoomName();

        User landlord = contract.getLandlord();
        if (landlord != null && StringUtils.hasText(landlord.getEmail())) {
            String landlordBody = "Xin chào " + landlord.getFirstName() + ",\n\n" +
                "Một hợp đồng mới vừa được tạo cho " + contract.getRoomName() + "." +
                "\nNgười thuê: " + contract.getLesseeFirstName() + " " + contract.getLesseeLastName() +
                "\nNgày bắt đầu: " + contract.getStartDate() +
                "\nNgày kết thúc: " + contract.getEndDate() +
                "\n\nVui lòng đăng nhập hệ thống để xem chi tiết.";
            sendEmail(landlord.getEmail(), subject, landlordBody);
        }

        if (StringUtils.hasText(contract.getEmail())) {
            String lesseeBody = "Xin chào " + contract.getLesseeFirstName() + ",\n\n" +
                "Chủ trọ đã nhận được đăng ký thuê phòng " + contract.getRoomName() + "." +
                "\nThời hạn thuê: " + contract.getStartDate() + " đến " + contract.getEndDate() +
                "\nTrạng thái hiện tại: " + contract.getStatus() +
                "\n\nChúng tôi sẽ thông báo khi hợp đồng được duyệt.";
            sendEmail(contract.getEmail(), subject, lesseeBody);
        }
    }

    public void notifyContractApproval(Contract contract, String username, String password) {
        if (!StringUtils.hasText(contract.getEmail())) {
            return;
        }

        String subject = "Hợp đồng đã được chấp thuận";
        String body = "Xin chào " + contract.getLesseeFirstName() + ",\n\n" +
            "Yêu cầu thuê phòng " + contract.getRoomName() + " đã được chủ trọ chấp thuận." +
            "\nThời gian thuê: " + contract.getStartDate() + " đến " + contract.getEndDate() +
            "\nTài khoản đăng nhập của bạn: " + username +
            "\nMật khẩu: " + password
            + "\n\nVui lòng đăng nhập hệ thống để xem chi tiết hợp đồng";

        sendEmail(contract.getEmail(), subject, body);
    }
}
