package al.bruno.tig.views;

import al.bruno.tig.content.Photo;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.Shortcuts;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;

import java.util.List;

/** Full screen photo viewer with buttons and arrow keys for browsing. */
class PhotoDialog extends Dialog {
    private final List<Photo> photos;
    private final Image image = new Image();
    private final Span counter = new Span();
    private int index;

    PhotoDialog(List<Photo> photos, int index) {
        this.photos = photos;
        addClassName("photo-dialog");
        setSizeFull();
        getElement().setAttribute("aria-label", "Fotot e punës");

        var previous = button(VaadinIcon.ANGLE_LEFT, "Fotoja e mëparshme", () -> show(this.index - 1));
        var next = button(VaadinIcon.ANGLE_RIGHT, "Fotoja tjetër", () -> show(this.index + 1));
        var close = button(VaadinIcon.CLOSE, "Mbyll", this::close);
        previous.setVisible(photos.size() > 1);
        next.setVisible(photos.size() > 1);
        Shortcuts.addShortcutListener(this, () -> show(this.index - 1), Key.ARROW_LEFT).listenOn(this);
        Shortcuts.addShortcutListener(this, () -> show(this.index + 1), Key.ARROW_RIGHT).listenOn(this);

        counter.getElement().setAttribute("aria-live", "polite");
        var controls = new Div(previous, counter, next, close);
        controls.addClassName("photo-controls");
        add(image, controls);
        show(index);
    }

    private void show(int newIndex) {
        index = Math.floorMod(newIndex, photos.size());
        var photo = photos.get(index);
        image.setSrc(photo.url());
        image.setAlt(photo.alt());
        counter.setText("%d nga %d".formatted(index + 1, photos.size()));
    }

    private static Button button(VaadinIcon icon, String label, Runnable action) {
        var button = new Button(icon.create(), event -> action.run());
        button.setAriaLabel(label);
        return button;
    }
}
