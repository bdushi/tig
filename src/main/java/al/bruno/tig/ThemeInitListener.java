package al.bruno.tig;

import al.bruno.tig.content.ContentService;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.jsoup.nodes.DataNode;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

/** Puts the theme, name and description from the content into the HTML page, so they apply from the first paint. */
@Component
public class ThemeInitListener implements VaadinServiceInitListener {
    private final ContentService contentService;

    public ThemeInitListener(ContentService contentService) {
        this.contentService = contentService;
    }

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.addIndexHtmlRequestListener(response -> {
            var settings = contentService.settings();
            var document = response.getDocument();
            document.title(settings.siteName());
            document.head()
                    .appendChild(new Element("meta")
                            .attr("name", "description").attr("content", settings.description()))
                    .appendChild(new Element("style").appendChild(new DataNode(settings.theme().toCss())));
        });
    }
}
