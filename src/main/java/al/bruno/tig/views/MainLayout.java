package al.bruno.tig.views;

import al.bruno.tig.content.ContentService;
import al.bruno.tig.content.SiteSettings;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Footer;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.html.Nav;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.router.RouterLayout;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.time.Year;

/** Shared header and footer, applied automatically to every {@code @Route} view. */
@Layout
@AnonymousAllowed
public class MainLayout extends Div implements RouterLayout, AfterNavigationObserver {
    private final Main main = new Main();

    public MainLayout(ContentService contentService) {
        addClassName("site");
        var contact = contentService.contact();
        add(header(contentService.settings()), main, footer(
                new Span("© %s %s".formatted(Year.now(), contact.name())),
                new Anchor("mailto:" + contact.email(), contact.email())
        ));
    }

    private static Header header(SiteSettings settings) {
        var brand = new RouterLink(settings.siteName(), PageView.class);
        brand.addClassName("brand");

        var nav = new Nav();
        nav.setAriaLabel("Menuja kryesore");
        settings.menu().forEach(link -> nav.add(Links.create(link)));

        var header = new Header(brand, nav);
        header.addClassName("site-header");
        return header;
    }

    private static Footer footer(Component... content) {
        var footer = new Footer(content);
        footer.addClassName("site-footer");
        return footer;
    }

    @Override
    public void showRouterLayoutContent(HasElement content) {
        main.getElement().appendChild(content.getElement());
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        getElement().executeJs("window.scrollTo(0, 0)");
    }
}
