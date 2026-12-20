package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Map;

class HTMLLayoutBase_setTitle_Test {

    private HTMLLayoutBase<Object> layout;

    /**
     * Simple concrete implementation used only for testing {@code setTitle}/{@code getTitle}.
     * The {@code doLayout} method is required by the {@link Layout} contract; for these
     * tests the actual formatting is irrelevant, so we return an empty string.
     */
    private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // No converters are needed for the title tests.
            return Collections.emptyMap();
        }

        @Override
        public String doLayout(Object event) {
            // The layout output is not relevant for the title tests.
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        layout = new TestHTMLLayoutBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help the garbage collector; not strictly required.
        layout = null;
    }

    @Test
    @DisplayName("Default title should be the constant value")
    void defaultTitle_isCorrect() {
        // given – a newly constructed layout (handled in @BeforeEach)
        // when – we retrieve the title without having called setTitle
        String actualTitle = layout.getTitle();
        // then – it should match the default defined in HTMLLayoutBase
        assertEquals("Logback Log Messages", actualTitle, "The default title should be the one defined in HTMLLayoutBase");
    }

    @Test
    @DisplayName("setTitle should update the title field")
    void setTitle_updatesTitle() {
        // given – a custom non‑null title
        String newTitle = "My Custom Log Title";
        // when – setTitle is invoked and we read the title back
        layout.setTitle(newTitle);
        String actualTitle = layout.getTitle();
        // then – the title should be exactly the value we supplied
        assertEquals(newTitle, actualTitle, "setTitle should change the value returned by getTitle");
    }

    @Test
    @DisplayName("setTitle should accept null values")
    void setTitle_acceptsNull() {
        // given – a null title
        String nullTitle = null;
        // when – setTitle is called with null and we query the title
        layout.setTitle(nullTitle);
        String actualTitle = layout.getTitle();
        // then – the internal title field should become null
        assertNull(actualTitle, "Title should be null after setting a null value");
    }
}
