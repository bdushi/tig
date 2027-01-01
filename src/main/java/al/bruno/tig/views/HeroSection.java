package al.bruno.tig.views;

import al.bruno.tig.content.Section.Hero;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Section;

/** Opening section with a large title next to a photo. */
class HeroSection extends Section {

    HeroSection(Component heading, Hero hero) {
        addClassName("hero");
        var text = new Div(heading, new Paragraphs(hero.text()));
        text.addClassName("hero-text");

        if (!hero.buttons().isEmpty()) {
            var actions = new Div();
            actions.addClassName("actions");
            hero.buttons().forEach(link -> actions.add(
                    Links.button(link, actions.getComponentCount() == 0 ? "button-primary" : "button-quiet")));
            text.add(actions);
        }

        var photo = new Image(hero.image().url(), hero.image().alt());
        photo.addClassName("hero-photo");
        photo.getElement().setAttribute("fetchpriority", "high");
        add(text, photo);
    }
}
