package al.bruno.tig.views;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;

/** Plain text in which empty lines separate paragraphs. */
class Paragraphs extends Div {

    Paragraphs(String text) {
        addClassName("paragraphs");
        for (var paragraph : text.strip().split("\\R\\s*\\R")) {
            add(new Paragraph(paragraph));
        }
    }
}
