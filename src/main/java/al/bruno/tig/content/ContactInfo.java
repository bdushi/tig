package al.bruno.tig.content;

import java.util.List;

public record ContactInfo(String name, List<String> phones, String email, String address) {

    public List<Link> phoneLinks() {
        return phones.stream()
                .map(phone -> new Link(phone, "tel:" + phone.replaceAll("[^+\\d]", "")))
                .toList();
    }
}
