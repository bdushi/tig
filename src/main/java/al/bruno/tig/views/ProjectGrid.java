package al.bruno.tig.views;

import al.bruno.tig.content.Project;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.router.RouterLink;

import java.util.List;

/** Project photos linking to their galleries. The pipe under each photo has the category's colour. */
class ProjectGrid extends Div {

    ProjectGrid(List<Project> projects) {
        addClassName("project-grid");
        show(projects);
    }

    void show(List<Project> projects) {
        removeAll();
        projects.forEach(project -> add(card(project)));
    }

    private static RouterLink card(Project project) {
        var photo = new Image(project.cover().thumbnailUrl(), "");
        photo.getElement().setAttribute("loading", "lazy");
        var frame = new Div(photo);
        frame.addClassName("project-photo");

        var name = new Span(project.name());
        name.addClassName("project-name");

        var link = new RouterLink("", ProjectView.class, new RouteParameters(ProjectView.SLUG, project.slug()));
        link.addClassName("project-card");
        link.add(frame, new CategoryTag(project.category()), name);
        return link;
    }
}
