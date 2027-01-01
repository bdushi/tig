package al.bruno.tig.web;

import al.bruno.tig.content.ContentService;
import al.bruno.tig.content.Theme;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

/** Serves the theme from the content as CSS. Its address changes with the theme, so it can be cached for long. */
@RestController
class ThemeController {
    private final ContentService contentService;

    ThemeController(ContentService contentService) {
        this.contentService = contentService;
    }

    static String url(Theme theme) {
        return "/theme-%08x.css".formatted(theme.toCss().hashCode());
    }

    @GetMapping("/theme-{version}.css")
    ResponseEntity<String> css(@PathVariable String version) {
        var theme = contentService.settings().theme();
        var isCurrent = url(theme).equals("/theme-" + version + ".css");
        return ResponseEntity.ok()
                .cacheControl(isCurrent ? CacheControl.maxAge(Duration.ofDays(365)).cachePublic() : CacheControl.noStore())
                .contentType(MediaType.valueOf("text/css"))
                .body(theme.toCss());
    }
}
