package al.bruno.tig.views;

import al.bruno.tig.contact.ContactMailer;
import al.bruno.tig.content.ContentService;
import al.bruno.tig.content.Page;
import al.bruno.tig.content.Section;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.NotFoundException;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/** Shows any page defined in the content, section by section. */
@Route(":path*")
@AnonymousAllowed
public class PageView extends Div implements BeforeEnterObserver, HasDynamicTitle {
    static final String PATH = "path";

    private final ContentService contentService;
    private final ContactMailer mailer;
    private String title = "";

    public PageView(ContentService contentService, ContactMailer mailer) {
        this.contentService = contentService;
        this.mailer = mailer;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        var path = "/" + event.getRouteParameters().get(PATH).orElse("");
        contentService.page(path).ifPresentOrElse(
                this::show,
                () -> event.rerouteToError(NotFoundException.class)
        );
    }

    private void show(Page page) {
        var siteName = contentService.settings().siteName();
        title = page.path().equals("/") ? siteName : page.title() + " | " + siteName;
        removeAll();
        for (var section : page.sections()) {
            // The first section's title is the title of the page
            var heading = getComponentCount() == 0 ? new H1(section.title()) : new H2(section.title());
            add(component(section, heading));
        }
    }

    private Component component(Section section, Component heading) {
        return switch (section) {
            case Section.Hero hero -> new HeroSection(heading, hero);
            case Section.Welding welding -> new ContentSection(heading, new WeldDiagram(welding.steps()));
            case Section.Projects projects -> new ContentSection(heading,
                    new ProjectList(contentService.projects(), projects.showFilter()));
            case Section.Contact contact -> new ContactSection(heading, contact, contentService.contact(), mailer);
            case Section.Text text -> new ContentSection(heading, new Paragraphs(text.text()));
        };
    }

    @Override
    public String getPageTitle() {
        return title;
    }
}
