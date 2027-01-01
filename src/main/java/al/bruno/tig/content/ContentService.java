package al.bruno.tig.content;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Serves the site content from memory and refreshes it from Contentful in the background,
 * so a slow or failing Contentful never affects visitors.
 */
@Service
@EnableScheduling
@EnableConfigurationProperties(ContentfulProperties.class)
public class ContentService {
    private static final Logger log = LoggerFactory.getLogger(ContentService.class);

    private final ContentfulContentSource contentful;
    private volatile SiteContent content = BundledContentSource.load();

    public ContentService(ContentfulProperties properties) {
        contentful = properties.isConfigured() ? new ContentfulContentSource(properties) : null;
        if (contentful == null) {
            log.info("Contentful is not configured, showing the bundled content");
        }
        refresh();
    }

    @Scheduled(
            initialDelayString = "${contentful.refresh-interval}",
            fixedDelayString = "${contentful.refresh-interval}")
    void refresh() {
        if (contentful == null) {
            return;
        }
        try {
            content = contentful.load();
        } catch (RuntimeException e) {
            log.warn("Could not load content from Contentful, keeping the current content", e);
        }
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
