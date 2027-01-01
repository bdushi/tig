package al.bruno.tig.contact;

import al.bruno.tig.content.ContentProperties;
import al.bruno.tig.content.ContentService;
import al.bruno.tig.content.ContentfulProperties;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.nio.file.Path;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ContactMailerTest {
    private final ContentService content =
            new ContentService(
                    new ContentfulProperties("", "", "master", null, null),
                    new ContentProperties(Path.of("sites/saldime-tig"), Path.of("unused")));

    @Test
    void sendsMessageWithReplyAddress() {
        var mail = send(new ContactRequest("Ana", "Hoxha", "ana@example.com", "Ofertë\r\nBcc: x@example.com", "Përshëndetje"));

        assertThat(mail.getTo()).containsExactly(content.contact().email());
        assertThat(mail.getFrom()).isEqualTo("site@example.com");
        assertThat(mail.getReplyTo()).isEqualTo("ana@example.com");
        assertThat(mail.getSubject()).isEqualTo("Ofertë Bcc: x@example.com");
        assertThat(mail.getText()).contains("Përshëndetje", "Ana Hoxha", "ana@example.com");
    }

    @Test
    void phoneNumberIsNotUsedAsReplyAddress() {
        var mail = send(new ContactRequest("Ana", "Hoxha", "068 11 22 333", "Ofertë", "Tekst"));

        assertThat(mail.getReplyTo()).isNull();
        assertThat(mail.getText()).contains("068 11 22 333");
    }

    @Test
    void failsVisiblyWithoutMailServer() {
        var mailer = new ContactMailer(
                new StaticListableBeanFactory().getBeanProvider(JavaMailSender.class), content, "");

        assertThatThrownBy(() -> mailer.send(new ContactRequest("A", "B", "068112233", "S", "M")))
                .isInstanceOf(MailException.class);
    }

    private SimpleMailMessage send(ContactRequest request) {
        var sender = mock(JavaMailSender.class);
        var beans = new StaticListableBeanFactory(Map.of("mailSender", sender));
        new ContactMailer(beans.getBeanProvider(JavaMailSender.class), content, "site@example.com").send(request);
        var mail = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(sender).send(mail.capture());
        return mail.getValue();
    }
}
