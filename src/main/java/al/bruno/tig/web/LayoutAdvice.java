package al.bruno.tig.web;

import al.bruno.tig.content.ContactInfo;
import al.bruno.tig.content.ContentService;
import al.bruno.tig.content.SiteSettings;
import org.springframework.boot.webmvc.autoconfigure.error.BasicErrorController;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.time.Year;

/** What layout.html needs on every page, including error pages. */
@ControllerAdvice(assignableTypes = {PageController.class, BasicErrorController.class})
class LayoutAdvice {
    private final ContentService contentService;

    LayoutAdvice(ContentService contentService) {
        this.contentService = contentService;
    }

    @ModelAttribute("settings")
    SiteSettings settings() {
        return contentService.settings();
    }

    @ModelAttribute("contact")
    ContactInfo contact() {
        return contentService.contact();
    }

    @ModelAttribute("themeUrl")
    String themeUrl() {
        return ThemeController.url(contentService.settings().theme());
    }

    @ModelAttribute("year")
    Year year() {
        return Year.now();
    }
}
