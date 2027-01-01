package al.bruno.tig.web;

import al.bruno.tig.contact.ContactLimiter;
import al.bruno.tig.contact.ContactMailer;
import al.bruno.tig.contact.ContactRequest;
import al.bruno.tig.content.ContentService;
import al.bruno.tig.content.Page;
import al.bruno.tig.content.Project;
import al.bruno.tig.content.Section;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.Map;
import java.util.Optional;

/** Shows the pages and projects defined in the content, and receives the contact form. */
@Controller
class PageController {
    private static final Logger log = LoggerFactory.getLogger(PageController.class);

    private final ContentService contentService;
    private final ContactMailer mailer;
    private final ContactLimiter limiter;

    PageController(ContentService contentService, ContactMailer mailer, ContactLimiter limiter) {
        this.contentService = contentService;
        this.mailer = mailer;
        this.limiter = limiter;
    }

    @GetMapping("/{*path}")
    ModelAndView show(
            @PathVariable String path,
            @RequestParam Optional<String> category,
            @RequestParam(defaultValue = "false") boolean sent,
            Model model) {
        var address = normalize(path);
        var page = contentService.page(address);
        if (page.isPresent()) {
            model.addAttribute("contactRequest", ContactRequest.empty());
            model.addAttribute("sent", sent);
            return page(page.get(), category.orElse(null), HttpStatus.OK);
        }
        return contentService.project(address).map(this::project).orElseGet(this::notFound);
    }

    /** The form is sent to the page it is on, so that page can be shown again with the errors. */
    @PostMapping("/{*path}")
    ModelAndView send(
            @PathVariable String path,
            @Valid @ModelAttribute("contactRequest") ContactRequest contactRequest,
            BindingResult errors,
            @RequestParam(defaultValue = "") String website,
            HttpServletRequest request,
            Model model) {
        var found = contentService.page(normalize(path)).filter(PageController::hasContactForm);
        if (found.isEmpty()) {
            return notFound();
        }
        var page = found.get();
        var replyTo = contactRequest.replyTo();
        if (!errors.hasFieldErrors("replyTo") && !ContactMailer.isEmail(replyTo) && !ContactMailer.isPhone(replyTo)) {
            errors.rejectValue("replyTo", "invalid", "Shkruani një email ose numër telefoni të saktë");
        }
        if (errors.hasErrors()) {
            return page(page, null, HttpStatus.UNPROCESSABLE_CONTENT);
        }
        // Visitors cannot see this field, so only a spam program fills it in
        if (!website.isBlank()) {
            return sent(page);
        }
        if (!limiter.allow(request.getRemoteAddr())) {
            model.addAttribute("failure", "Keni dërguar shumë mesazhe. Provoni përsëri më vonë ose na telefononi.");
            return page(page, null, HttpStatus.TOO_MANY_REQUESTS);
        }
        try {
            mailer.send(contactRequest);
            return sent(page);
        } catch (MailException e) {
            log.error("Could not send contact form message", e);
            model.addAttribute("failure", "Mesazhi nuk u dërgua. Provoni përsëri ose na telefononi.");
            return page(page, null, HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private ModelAndView page(Page page, String category, HttpStatus status) {
        var settings = contentService.settings();
        var isHome = page.path().equals("/");
        var image = page.sections().stream()
                .filter(Section.Hero.class::isInstance)
                .map(section -> ((Section.Hero) section).image().url())
                .findFirst()
                .orElse(null);
        var projects = contentService.projects();
        var categories = projects.stream().map(Project::category).distinct().toList();
        var view = new ModelAndView("page", status);
        view.addObject("path", page.path());
        view.addObject("meta", PageMeta.of(
                isHome ? settings.siteName() : page.title() + " | " + settings.siteName(),
                settings.description(), page.path(), image));
        view.addObject("views", SectionView.of(page));
        view.addObject("projects", projects);
        view.addObject("categories", categories);
        // An unknown category shows all projects
        view.addObject("category", categories.stream()
                .filter(known -> known.name().equals(category)).findFirst().orElse(null));
        return view;
    }

    private ModelAndView project(Project project) {
        var settings = contentService.settings();
        var projects = contentService.projects();
        var next = projects.get((projects.indexOf(project) + 1) % projects.size());
        return new ModelAndView("project", Map.of(
                "path", project.path(),
                "meta", PageMeta.of(
                        project.name() + " | " + settings.siteName(),
                        project.name() + ". " + settings.description(),
                        project.path(), project.cover().url()),
                "project", project,
                "next", next));
    }

    private ModelAndView notFound() {
        return new ModelAndView("error/404", HttpStatus.NOT_FOUND);
    }

    private static ModelAndView sent(Page page) {
        var anchor = SectionView.of(page).stream()
                .filter(view -> view.section() instanceof Section.Contact contact && contact.showForm())
                .findFirst().orElseThrow().anchor();
        return new ModelAndView("redirect:" + page.path() + "?sent=true" + anchor);
    }

    private static boolean hasContactForm(Page page) {
        return page.sections().stream()
                .anyMatch(section -> section instanceof Section.Contact contact && contact.showForm());
    }

    private static String normalize(String path) {
        return path.length() > 1 && path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
    }
}
