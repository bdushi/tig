package al.bruno.tig.views;

import al.bruno.tig.content.ContentService;
import al.bruno.tig.content.Photo;
import al.bruno.tig.content.Project;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.NotFoundException;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.List;

/** All photos of one project; clicking a photo opens it full screen. */
@Route("punet/:slug")
@AnonymousAllowed
public class ProjectView extends Div implements BeforeEnterObserver, HasDynamicTitle {
    static final String SLUG = "slug";

    private final ContentService contentService;
    private String title = "";

    public ProjectView(ContentService contentService) {
        this.contentService = contentService;
        addClassName("section");
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        var slug = event.getRouteParameters().get(SLUG).orElse("");
        contentService.project(slug).ifPresentOrElse(
                this::show,
                () -> event.rerouteToError(NotFoundException.class)
        );
    }

    private void show(Project project) {
        title = project.name();
        removeAll();
        var heading = new Div(new CategoryTag(project.category()), new H1(project.name()));
        heading.addClassName("project-heading");
        add(heading, gallery(project.photos()), nextProject(project));
    }

    private static Div gallery(List<Photo> photos) {
        var gallery = new Div();
        gallery.addClassName("gallery");
        for (int i = 0; i < photos.size(); i++) {
            var index = i;
            var photo = photos.get(i);
            var button = new NativeButton("", event -> new PhotoDialog(photos, index).open());
            // The first photo is shown large, so it needs the full-size file
            var image = new Image(i == 0 ? photo.url() : photo.thumbnailUrl(), photo.alt());
            if (i > 0) {
                image.getElement().setAttribute("loading", "lazy");
            }
            button.add(image);
            button.setAriaLabel("Zmadho: " + photo.alt());
            gallery.add(button);
        }
        return gallery;
    }

    private RouterLink nextProject(Project project) {
        var projects = contentService.projects();
        var next = projects.get((projects.indexOf(project) + 1) % projects.size());
        var name = new Span(next.name());
        name.addClassName("next-name");
        var link = new RouterLink("", ProjectView.class, new RouteParameters(SLUG, next.slug()));
        link.addClassName("next-project");
        link.add(new Span("Puna tjetër"), name);
        return link;
    }

    @Override
    public String getPageTitle() {
        return title + " | " + contentService.settings().siteName();
    }
}
