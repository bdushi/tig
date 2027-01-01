package al.bruno.tig.contact;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** A message from the contact form. {@code replyTo} is an email address or a phone number. */
public record ContactRequest(
        @NotBlank(message = REQUIRED) @Size(max = 100, message = TOO_LONG) String firstName,
        @NotBlank(message = REQUIRED) @Size(max = 100, message = TOO_LONG) String lastName,
        @NotBlank(message = REQUIRED) @Size(max = 200, message = TOO_LONG) String replyTo,
        @NotBlank(message = REQUIRED) @Size(max = 150, message = TOO_LONG) String subject,
        @NotBlank(message = REQUIRED) @Size(max = 5000, message = TOO_LONG) String message
) {
    private static final String REQUIRED = "Ju lutem plotësoni fushën";
    private static final String TOO_LONG = "Më e shumta {max} karaktere";

    public static ContactRequest empty() {
        return new ContactRequest("", "", "", "", "");
    }
}
