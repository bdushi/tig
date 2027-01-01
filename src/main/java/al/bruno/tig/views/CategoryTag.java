package al.bruno.tig.views;

import al.bruno.tig.content.Category;
import com.vaadin.flow.component.html.Span;

/** Category name with a length of pipe in the category's colour. */
class CategoryTag extends Span {

    CategoryTag(Category category) {
        super(category.name());
        addClassName("category");
        getStyle().set("--pipe", category.color().hex());
    }
}
