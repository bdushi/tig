package al.bruno.tig.web;

import al.bruno.tig.content.ContentService;
import al.bruno.tig.content.Page;
import al.bruno.tig.content.Project;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.HtmlUtils;

import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Tells search engines which pages exist. */
@RestController
class SitemapController {
    private final ContentService contentService;

    SitemapController(ContentService contentService) {
        this.contentService = contentService;
    }

    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    String sitemap() {
        var pages = contentService.pages().stream().map(Page::path);
        var projects = contentService.projects().stream().map(Project::path);
        return Stream.concat(pages, projects)
                .map(path -> "<url><loc>%s</loc></url>\n".formatted(HtmlUtils.htmlEscape(PageMeta.absolute(path))))
                .collect(Collectors.joining("",
                        """
                        <?xml version="1.0" encoding="UTF-8"?>
                        <urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
                        """,
                        "</urlset>\n"));
    }

    @GetMapping(value = "/robots.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    String robots() {
        return "User-agent: *\nAllow: /\nSitemap: %s\n".formatted(PageMeta.absolute("/sitemap.xml"));
    }
}
