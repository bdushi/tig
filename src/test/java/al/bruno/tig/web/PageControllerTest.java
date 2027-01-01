package al.bruno.tig.web;

import al.bruno.tig.contact.ContactLimiter;
import al.bruno.tig.contact.ContactMailer;
import al.bruno.tig.contact.ContactRequest;
import al.bruno.tig.content.Category;
import al.bruno.tig.content.Color;
import al.bruno.tig.content.ContentService;
import al.bruno.tig.content.Page;
import al.bruno.tig.content.Photo;
import al.bruno.tig.content.Project;
import al.bruno.tig.content.Section;
import al.bruno.tig.content.SiteSettings;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mail.MailSendException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Uses the content in sites/saldime-tig, never the Contentful space or mail server from .env. */
@WebMvcTest(properties = {"contentful.space-id=", "contentful.delivery-token="})
@Import(ContentService.class)
class PageControllerTest {
    @Autowired
    private MockMvc mvc;
    @MockitoSpyBean
    private ContentService contentService;
    @MockitoBean
    private ContactMailer mailer;
    @MockitoBean
    private ContactLimiter limiter;

    @BeforeEach
    void allowMessages() {
        when(limiter.allow(any())).thenReturn(true);
    }

    @Test
    void everyPageAndProjectIsCompleteHtmlWithoutSession() throws Exception {
        for (var page : contentService.pages()) {
            var html = html(page.path());
            page.sections().forEach(section -> assertThat(html).contains(section.title()));
            assertThat(html).containsOnlyOnce("<h1");
        }
        for (var project : contentService.projects()) {
            var html = html(project.path());
            assertThat(html).contains("<title>" + project.name() + " | Saldime Tig</title>");
            project.photos().forEach(photo -> assertThat(html).contains("href=\"" + photo.url() + "\""));
        }
    }

    private String html(String path) throws Exception {
        var result = mvc.perform(get(path)).andExpect(status().isOk()).andReturn();
        assertThat(result.getRequest().getSession(false)).isNull();
        return result.getResponse().getContentAsString();
    }

    @Test
    void unknownAddressesAreNotFound() throws Exception {
        for (var path : List.of("/nuk-ekziston", "/punet/nuk-ekziston", "/about")) {
            mvc.perform(get(path)).andExpect(status().isNotFound()).andExpect(content().string(containsString("<title>Faqja nuk u gjet</title>")));
        }
        mvc.perform(get("/assets/missing.css")).andExpect(status().isNotFound());
    }

    @Test
    void filtersProjectsByCategory() throws Exception {
        mvc.perform(get("/punet").param("category", "Gaz"))
                .andExpect(content().string(containsString("Impianti i gazit")))
                .andExpect(content().string(not(containsString("Kolektori"))));
        mvc.perform(get("/punet").param("category", "unknown"))
                .andExpect(content().string(containsString("Kolektori")));
    }

    @Test
    void marksTheMenuItemOfTheCurrentPageAndOfPagesAboveIt() throws Exception {
        mvc.perform(get("/punet"))
                .andExpect(content().string(containsString("href=\"/punet\" aria-current=\"page\"")))
                .andExpect(content().string(not(containsString("href=\"/\" aria-current"))));
        mvc.perform(get(contentService.projects().getFirst().path()))
                .andExpect(content().string(containsString("href=\"/punet\" aria-current=\"true\"")));
    }

    @Test
    void contentIsShownAsTextNotAsHtml() throws Exception {
        var evil = "<script>alert(1)</script>";
        var photo = new Photo("/photos/x.jpg", "/photos/x-800.jpg", "\"" + evil);
        var project = new Project("x", evil, new Category(evil, new Color("#000000")), photo, List.of(photo));
        var step = new Section.Step(evil, evil);
        doReturn(List.of(project)).when(contentService).projects();
        var settings = contentService.settings();
        doReturn(new SiteSettings(evil, evil, null, settings.theme(), settings.menu())).when(contentService).settings();
        doReturn(List.of(new Page(evil, "/x", List.of(
                new Section.Hero(evil, evil, photo, List.of()),
                new Section.Welding(evil, List.of(step, step, step, step)),
                new Section.Projects(evil, true),
                new Section.Text(evil, evil + "\n\n" + evil),
                new Section.Contact(evil, true, null))))).when(contentService).pages();

        assertThat(html("/x")).contains("&lt;script&gt;").doesNotContain("<script>");
        assertThat(html(project.path())).contains("&lt;script&gt;").doesNotContain("<script>");
    }

    @Test
    void sendsTheContactForm() throws Exception {
        mvc.perform(message("ana@example.com")).andExpect(redirectedUrl("/kontakt?sent=true"));

        verify(mailer).send(new ContactRequest("Ana", "Hoxha", "ana@example.com", "Ofertë", "Përshëndetje"));
        mvc.perform(get("/kontakt?sent=true")).andExpect(content().string(containsString("Mesazhi u dërgua")));
    }

    @Test
    void showsErrorsAndKeepsTheText() throws Exception {
        mvc.perform(message("nobody").param("firstName", ""))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("Shkruani një email ose numër telefoni të saktë")))
                .andExpect(content().string(containsString("value=\"nobody\"")))
                .andExpect(content().string(containsString("Përshëndetje</textarea>")));
        mvc.perform(post("/kontakt"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("Ju lutem plotësoni fushën")));
        mvc.perform(message("x".repeat(201))).andExpect(content().string(containsString("Më e shumta 200 karaktere")));
        verify(mailer, never()).send(any());
    }

    @Test
    void tellsTheVisitorWhenTheMessageWasNotSent() throws Exception {
        doThrow(new MailSendException("down")).when(mailer).send(any());
        mvc.perform(message("ana@example.com"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().string(containsString("Mesazhi nuk u dërgua")))
                .andExpect(content().string(containsString("Përshëndetje</textarea>")));

        when(limiter.allow(any())).thenReturn(false);
        mvc.perform(message("ana@example.com")).andExpect(status().isTooManyRequests());
    }

    @Test
    void ignoresSpamAndPagesWithoutForm() throws Exception {
        mvc.perform(message("ana@example.com").param("website", "https://spam.example"))
                .andExpect(redirectedUrl("/kontakt?sent=true"));
        mvc.perform(post("/")).andExpect(status().isNotFound());
        verify(mailer, never()).send(any());
    }

    private static MockHttpServletRequestBuilder message(String replyTo) {
        return post("/kontakt").param("lastName", "Hoxha").param("replyTo", replyTo)
                .param("subject", "Ofertë").param("message", "Përshëndetje").param("firstName", "Ana");
    }

    @Test
    void asksToComeBackWhenThereIsNoContent() throws Exception {
        when(contentService.isAvailable()).thenReturn(false);

        for (var path : List.of("/", "/punet", "/nuk-ekziston", "/sitemap.xml")) {
            mvc.perform(get(path))
                    .andExpect(status().isServiceUnavailable())
                    .andExpect(header().string("Retry-After", "60"))
                    .andExpect(content().string(containsString("Kthehemi së shpejti")));
        }
        mvc.perform(get("/assets/unavailable.css")).andExpect(status().isOk());
    }

    @Test
    void servesThemeSitemapAndVersionedFiles() throws Exception {
        var html = html("/");
        var theme = html.replaceAll("(?s).*href=\"(/theme-[^\"]+)\".*", "$1");
        var styles = html.replaceAll("(?s).*href=\"(/assets/styles-[^\"]+)\".*", "$1");
        mvc.perform(get(theme)).andExpect(content().string(containsString("--primary: #0b4a94")))
                .andExpect(header().string("Cache-Control", containsString("max-age=31536000")));
        mvc.perform(get("/theme-old.css")).andExpect(header().string("Cache-Control", "no-store"));
        mvc.perform(get(styles)).andExpect(status().isOk());
        assertThat(html).contains("rel=\"icon\" type=\"image/png\" sizes=\"512x512\" href=\"/photos/icon.png\"");
        assertThat(html).contains("<img alt=\"\" src=\"/photos/icon.png\">");
        mvc.perform(get("/photos/icon.png")).andExpect(status().isOk());
        mvc.perform(get("/sitemap.xml")).andExpect(content().string(containsString("<loc>http://localhost/punet/hidrocentralet-kukes</loc>")));
        mvc.perform(get("/robots.txt")).andExpect(content().string(containsString("Sitemap: http://localhost/sitemap.xml")));
        mvc.perform(get("/").header("Accept-Language", "en"))
                .andExpect(header().string("Content-Language", "sq"))
                .andExpect(header().string("Content-Security-Policy", containsString("default-src 'self'")));
    }
}
