package al.bruno.tig.views;

import al.bruno.tig.content.ContactInfo;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;

/** Phone numbers, email and address, as links where possible. */
class ContactDetails extends Div {

    ContactDetails(ContactInfo contact) {
        addClassName("contact-details");
        contact.phones().forEach(phone -> {
            var link = new Anchor("tel:" + phone.replaceAll("[^+\\d]", ""), phone);
            link.addClassName("phone");
            add(link);
        });
        add(new Anchor("mailto:" + contact.email(), contact.email()));
        if (!contact.address().isBlank()) {
            add(new Span(contact.address()));
        }
    }
}
