package al.bruno.tig.content;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Serves the site content from memory and refreshes it from Contentful in the background,
 * so a slow or failing Contentful never affects visitors. The latest content and its photos
 * are also saved as files, for restarts while Contentful cannot be reached.
 */
@Service
@EnableScheduling
@EnableConfigurationProperties({ContentfulProperties.class, ContentProperties.class})
public class ContentService {
    private static final Logger log = LoggerFactory.getLogger(ContentService.class);

    private final ContentfulContentSource contentful;
    private final EntryCache entryCache;
    private final PhotoCache photoCache;
    /** Null until there is something to show. */
    private volatile SiteContent content;

    @Autowired
    public ContentService(ContentfulProperties contentfulProperties, ContentProperties properties) {
        this(contentfulProperties, properties, new PhotoDownloader());
    }

    ContentService(ContentfulProperties contentfulProperties, ContentProperties properties, PhotoDownloader downloader) {
        if (!contentfulProperties.isConfigured()) {
            contentful = null;
            entryCache = null;
            photoCache = null;
            if (properties.hasLocation()) {
                log.info("Contentful is not configured, showing the content in {}", properties.location());
                content = new FolderContentSource(properties.location()).load();
            } else {
                log.error("No content: configure Contentful, or a folder with content.json in content.location");
            }
            return;
        }
        contentful = new ContentfulContentSource(contentfulProperties);
        // A different space never shows the content of the previous one
        var space = Hash.of(contentfulProperties.spaceId() + "/" + contentfulProperties.environment());
        entryCache = new EntryCache(properties.cacheDirectory().resolve("content-" + space + ".json"));
        photoCache = new PhotoCache(properties.photoDirectory(), downloader);
        loadSaved();
        if (content == null) {
            loadFromContentful();
        }
    }

    private void loadSaved() {
        var entries = entryCache.load();
        if (entries.isEmpty()) {
            return;
        }
        try {
            show(entries);
            log.info("Starting with the saved content");
        } catch (RuntimeException e) {
            log.warn("Could not use the saved content", e);
        }
    }

    /** Runs right after the start, and then at every interval. */
    @Scheduled(initialDelay = 0, fixedDelayString = "${contentful.refresh-interval}")
    void refresh() {
        if (contentful == null) {
            return;
        }
        var entries = loadFromContentful();
        if (!entries.isEmpty()) {
            savePhotos(entries);
        }
    }

    /** Visitors should not have to wait for the next interval when there is nothing to show. */
    @Scheduled(initialDelay = 15_000, fixedDelay = 15_000)
    void retry() {
        if (content == null) {
            refresh();
        }
    }

    /** Shows and saves the latest content. Returns its entries, or an empty list if that failed. */
    private List<Entry> loadFromContentful() {
        List<Entry> entries;
        try {
            entries = contentful.load();
            show(entries);
        } catch (RuntimeException e) {
            log.warn("Could not load content from Contentful, keeping the current content", e);
            return List.of();
        }
        try {
            entryCache.save(entries);
        } catch (IOException | RuntimeException e) {
            log.warn("Could not save the content: {}", e.toString());
        }
        return entries;
    }

    private void savePhotos(List<Entry> entries) {
        var urls = entries.stream().flatMap(Entry::photos)
                .flatMap(photo -> Stream.of(photo.url(), photo.thumbnailUrl()))
                .collect(Collectors.toSet());
        try {
            photoCache.download(urls);
            show(entries);
            photoCache.deleteUnused(urls);
        } catch (IOException | RuntimeException e) {
            log.warn("Could not save the photos, they still come from Contentful: {}", e.toString());
        }
    }

    private void show(List<Entry> entries) {
        content = ContentMapper.map(entries.stream().map(entry -> entry.withPhotos(photoCache::local)).toList());
    }

    /** False when nothing could be loaded since the very first start. The other methods then fail. */
    public boolean isAvailable() {
        return content != null;
    }

    public SiteSettings settings() {
        return content.settings();
    }

    public List<Page> pages() {
        return content.pages();
    }

    public Optional<Page> page(String path) {
        return pages().stream().filter(page -> page.path().equals(path)).findFirst();
    }

    public ContactInfo contact() {
        return content.contact();
    }

    public List<Project> projects() {
        return content.projects();
    }

    public Optional<Project> project(String path) {
        return projects().stream().filter(project -> project.path().equals(path)).findFirst();
    }
}
