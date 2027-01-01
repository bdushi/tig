package al.bruno.tig.contact;

/** A message from the contact form. {@code replyTo} is an email address or a phone number. */
public record ContactRequest(String firstName, String lastName, String replyTo, String subject, String message) {
}
