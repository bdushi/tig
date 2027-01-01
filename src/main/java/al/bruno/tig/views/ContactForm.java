package al.bruno.tig.views;

import al.bruno.tig.contact.ContactMailer;
import al.bruno.tig.contact.ContactRequest;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.textfield.Autocomplete;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;

/** Emails the visitor's message, see {@link ContactMailer}. */
class ContactForm extends Div {
    private static final Logger log = LoggerFactory.getLogger(ContactForm.class);
    private static final String REQUIRED = "Ju lutem plotësoni fushën";

    private final ContactMailer mailer;
    private final Binder<ContactRequest> binder = new Binder<>(ContactRequest.class);
    private final Button send = new Button("Dërgo mesazhin");
    private final FormLayout form = new FormLayout();

    ContactForm(ContactMailer mailer) {
        this.mailer = mailer;
        addClassName("contact-form");

        var firstName = new TextField("Emri");
        firstName.setAutocomplete(Autocomplete.GIVEN_NAME);
        var lastName = new TextField("Mbiemri");
        lastName.setAutocomplete(Autocomplete.FAMILY_NAME);
        var replyTo = new TextField("Email ose telefon");
        replyTo.setHelperText("Që t'ju kthejmë përgjigje");
        var subject = new TextField("Subjekti");
        var message = new TextArea("Mesazhi");
        message.setMinRows(5);

        bind(firstName, "firstName", 100);
        bind(lastName, "lastName", 100);
        bind(subject, "subject", 150);
        bind(message, "message", 5000);
        binder.forField(replyTo)
                .asRequired(REQUIRED)
                .withValidator(value -> ContactMailer.isEmail(value) || ContactMailer.isPhone(value),
                        "Shkruani një email ose numër telefoni të saktë")
                .bind("replyTo");

        send.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        send.setDisableOnClick(true);
        send.addClickListener(event -> send());

        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("28rem", 2));
        form.add(firstName, lastName, replyTo, subject, message, send);
        form.setColspan(message, 2);
        add(form);
    }

    private void bind(HasValue<?, String> field, String property, int maxLength) {
        binder.forField(field)
                .asRequired(REQUIRED)
                .withValidator(value -> !value.isBlank(), REQUIRED)
                .withValidator(value -> value.length() <= maxLength,
                        "Më e shumta %d karaktere".formatted(maxLength))
                .bind(property);
    }

    private void send() {
        try {
            mailer.send(binder.writeRecord());
            removeAll();
            add(new H2("Mesazhi u dërgua"), new Paragraph("Faleminderit! Do t'ju kontaktojmë së shpejti."));
        } catch (ValidationException e) {
            send.setEnabled(true);
        } catch (MailException e) {
            log.error("Could not send contact form message", e);
            send.setEnabled(true);
            var notification = Notification.show(
                    "Mesazhi nuk u dërgua. Provoni përsëri ose na telefononi.",
                    8000, Notification.Position.BOTTOM_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}
