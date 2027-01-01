package al.bruno.tig.views;

import al.bruno.tig.contact.ContactMailer;
import al.bruno.tig.content.ContactInfo;
import al.bruno.tig.content.Section.Contact;
import com.vaadin.flow.component.Component;

/** Contact details, either with the contact form or as a compact band. */
class ContactSection extends ContentSection {

    ContactSection(Component heading, Contact section, ContactInfo contact, ContactMailer mailer) {
        super(heading);
        if (section.showForm()) {
            addClassName("contact");
            add(new ContactForm(mailer), new ContactDetails(contact));
            return;
        }
        addClassName("contact-band");
        add(new ContactDetails(contact));
        if (section.button() != null) {
            add(Links.button(section.button(), "button-primary"));
        }
    }
}
