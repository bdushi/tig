package al.bruno.tig.content;

import java.util.List;

public record Project(String slug, String name, Category category, Photo cover, List<Photo> photos) {

    public String path() {
        return "/punet/" + slug;
    }
}
