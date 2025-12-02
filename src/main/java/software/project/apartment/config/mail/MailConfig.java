package software.project.apartment.config.mail;

import java.util.Properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

@Configuration
public class MailConfig {

    @Bean
    @ConfigurationProperties(prefix = "spring.mail")
    public JavaMailSender javaMailSender() {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        Properties props = sender.getJavaMailProperties();
        props.putIfAbsent("mail.transport.protocol", "smtp");
        props.putIfAbsent("mail.smtp.auth", "true");
        props.putIfAbsent("mail.smtp.starttls.enable", "true");
        props.putIfAbsent("mail.debug", "false");
        return sender;
    }
}
