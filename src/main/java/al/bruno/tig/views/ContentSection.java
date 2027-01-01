package al.bruno.tig.views;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Section;

/** A page section with the standard spacing. */
class ContentSection extends Section {

    ContentSection(Component... content) {
        super(content);
        addClassName("section");
    }
}
