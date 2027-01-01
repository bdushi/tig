package al.bruno.tig.views;

import al.bruno.tig.content.Project;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;

import java.util.List;

/** The projects, optionally with tabs to filter them by category. */
class ProjectList extends Div {
    private final List<Project> projects;
    private final ProjectGrid grid;

    ProjectList(List<Project> projects, boolean showFilter) {
        this.projects = projects;
        grid = new ProjectGrid(projects);
        if (showFilter) {
            add(filter());
        }
        add(grid);
    }

    private Tabs filter() {
        var tabs = new Tabs(new Tab("Të gjitha"));
        tabs.addClassName("filter");
        tabs.getElement().setAttribute("aria-label", "Filtro punët");
        var categories = projects.stream().map(Project::category).distinct().toList();
        categories.forEach(category -> tabs.add(new Tab(new CategoryTag(category))));
        tabs.addSelectedChangeListener(event -> {
            var index = tabs.getSelectedIndex();
            grid.show(index == 0 ? projects : projects.stream()
                    .filter(project -> project.category().equals(categories.get(index - 1)))
                    .toList());
        });
        return tabs;
    }
}
