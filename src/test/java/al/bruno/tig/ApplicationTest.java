package al.bruno.tig;

import al.bruno.tig.content.ContentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Starts the whole application with the content in sites/saldime-tig and a mail server that cannot be reached. */
@SpringBootTest(properties = {
        "contentful.space-id=", "contentful.delivery-token=", "spring.mail.host=127.0.0.1", "spring.mail.port=1"})
@AutoConfigureMockMvc
class ApplicationTest {
    @Autowired
    private MockMvc mvc;
    @MockitoSpyBean
    private ContentService contentService;

    @Test
    void isHealthyWithoutMailServerAndRevealsNothingElse() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk()).andExpect(content().string("{\"status\":\"UP\"}"));
        mvc.perform(get("/actuator")).andExpect(status().isNotFound());
        mvc.perform(get("/actuator/env")).andExpect(status().isNotFound());
    }

    /** Restarting would not help, the website tries to load the content by itself. */
    @Test
    void isHealthyWithoutContent() throws Exception {
        when(contentService.isAvailable()).thenReturn(false);
        doThrow(new NullPointerException()).when(contentService).settings();

        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
        mvc.perform(get("/")).andExpect(status().isServiceUnavailable());
    }
}
