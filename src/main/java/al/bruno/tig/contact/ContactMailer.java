package al.bruno.tig.contact;

import al.bruno.tig.content.ContentService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/** Emails contact form messages to the address in the site's contact details. */
@Service
public class ContactMailer {
    private final ObjectProvider<JavaMailSender> mailSender;
    private final ContentService contentService;
    private final String from;

    public ContactMailer(
            ObjectProvider<JavaMailSender> mailSender,
            ContentService contentService,
            @Value("${contact.mail-from}") String from) {
        this.mailSender = mailSender;
        this.contentService = contentService;
        this.from = from;
    }

    /** @throws MailException if the message could not be handed to the mail server */
    public void send(ContactRequest request) {
        var sender = mailSender.getIfAvailable();
        if (sender == null) {
            throw new MailSendException("No mail server configured, set SPRING_MAIL_HOST");
        }
        var mail = new SimpleMailMessage();
        if (!from.isBlank()) {
            mail.setFrom(from);
        }
        mail.setTo(contentService.contact().email());
        if (isEmail(request.replyTo())) {
            mail.setReplyTo(request.replyTo().strip());
        }
        // Line breaks in a header would allow injecting further headers
        mail.setSubject(request.subject().replaceAll("[\\r\\n]+", " "));
        mail.setText("""
                %s

                Nga: %s %s
                Kontakt: %s
                """.formatted(request.message(), request.firstName(), request.lastName(), request.replyTo()));
        sender.send(mail);
    }

    public static boolean isEmail(String value) {
        return value.strip().matches("[^\\s@,;<>]+@[^\\s@,;<>]+\\.[^\\s@,;<>]+");
    }

    public static boolean isPhone(String value) {
        return value.strip().matches("\\+?[\\d\\s/().-]{6,30}");
    }
}
