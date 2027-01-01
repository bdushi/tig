package al.bruno.tig.content;

/** An image in two sizes: {@code url} for full screen, {@code thumbnailUrl} (800px) for cards. */
public record Photo(String url, String thumbnailUrl, String alt) {
}
