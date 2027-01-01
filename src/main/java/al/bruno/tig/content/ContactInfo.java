package al.bruno.tig.content;

import java.util.List;

public record ContactInfo(String name, List<String> phones, String email, String address) {
}
