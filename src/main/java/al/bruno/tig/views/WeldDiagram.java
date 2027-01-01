package al.bruno.tig.views;

import al.bruno.tig.content.Section.Step;
import com.vaadin.flow.component.Svg;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;

import java.util.List;

/**
 * Cross-section of a pipe joint that fills up as the visitor steps through three welding passes and an X-ray.
 * The {@code data-step} attribute drives the drawing, see "Weld diagram" in styles.css.
 */
class WeldDiagram extends Div {
    private static final String DRAWING = """
            <svg viewBox="0 0 640 320" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
              <rect class="film" width="640" height="320"/>
              <path class="steel" d="M0 110H230L306 240V260H0Z"/>
              <path class="steel" d="M640 110H410L334 240V260H640Z"/>
              <path class="pass pass-3" d="M256.3 155Q320 167 383.7 155L410 110H418Q320 78 222 110H230Z"/>
              <path class="pass pass-2" d="M285.5 205Q320 215 354.5 205L383.7 155Q320 167 256.3 155Z"/>
              <path class="pass pass-1" d="M306 240V260Q320 278 334 260V240L354.5 205Q320 215 285.5 205Z"/>
            </svg>""";

    private final List<Step> steps;
    private final Paragraph description = new Paragraph();

    WeldDiagram(List<Step> steps) {
        this.steps = steps;
        addClassName("weld");
        var tabs = new Tabs();
        tabs.setOrientation(Tabs.Orientation.VERTICAL);
        tabs.getElement().setAttribute("aria-label", "Hapat e saldimit");
        steps.forEach(step -> tabs.add(new Tab(step.name())));
        tabs.addSelectedChangeListener(event -> show(tabs.getSelectedIndex()));

        description.getElement().setAttribute("aria-live", "polite");
        var controls = new Div(tabs, description);
        controls.addClassName("weld-steps");

        var drawing = new Svg(DRAWING);
        drawing.addClassName("weld-drawing");
        add(drawing, controls);
        show(0);
    }

    private void show(int index) {
        getElement().setAttribute("data-step", String.valueOf(index + 1));
        description.setText(steps.get(index).description());
    }
}
