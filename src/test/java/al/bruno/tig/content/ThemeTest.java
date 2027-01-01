package al.bruno.tig.content;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ThemeTest {
    private static final Color WHITE = new Color("#ffffff");
    private static final Color BLACK = new Color("#000000");

    @Test
    void picksReadableTextColor() {
        assertThat(new Color("#0b4a94").readable(WHITE, BLACK)).isEqualTo(WHITE);
        assertThat(new Color("#f4c81c").readable(WHITE, BLACK)).isEqualTo(BLACK);
        assertThat(WHITE.contrast(BLACK)).isEqualTo(21);
    }

    @Test
    void rejectsValuesThatAreNotColors() {
        assertThatThrownBy(() -> new Color("red;} body{display:none")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsScriptLinks() {
        assertThatThrownBy(() -> new Link("x", "javascript:alert(1)")).isInstanceOf(IllegalArgumentException.class);
    }
}
