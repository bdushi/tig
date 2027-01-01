package al.bruno.tig.views;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("about")
@PageTitle("About")
@AnonymousAllowed
public class AboutView extends VerticalLayout {

    public AboutView() {
        add(new H2("About"));
    }
}
