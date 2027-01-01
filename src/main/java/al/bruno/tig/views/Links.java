package al.bruno.tig.views;

import al.bruno.tig.content.Link;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.router.HighlightConditions;
import com.vaadin.flow.router.RouteParam;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.router.RouterLink;

/** Turns links from the content into components. */
final class Links {

    private Links() {
    }

    /** Pages open without a reload, everything else is a normal link. */
    static Component create(Link link) {
        if (!link.isPage()) {
            return new Anchor(link.url(), link.label());
        }
        var path = link.url().substring(1);
        var routerLink = path.isEmpty()
                ? new RouterLink(link.label(), PageView.class)
                : new RouterLink(link.label(), PageView.class,
                        new RouteParameters(new RouteParam(PageView.PATH, path)));
        // A menu item is also current on the pages below it, but everything is below the home page
        routerLink.setHighlightCondition(path.isEmpty()
                ? HighlightConditions.sameLocation()
                : HighlightConditions.locationPrefix(path));
        return routerLink;
    }

    static Component button(Link link, String style) {
        var button = create(link);
        button.addClassNames("button", style);
        return button;
    }
}
