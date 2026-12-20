package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class HTMLLayoutBase_getTitle_Test {

    private TestHTMLLayout layout;

    /**
     * Minimal concrete subclass used for testing.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public String getFileHeader() {
            return "";
        }

        @Override
        public String getFileFooter() {
            return "";
        }

        @Override
        protected java.util.Map<String, String> getDefaultConverterMap() {
            return java.util.Collections.emptyMap();
        }

        // Required abstract method from Layout
        @Override
        public String doLayout(Object event) {
            // For testing purposes we can return an empty string.
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        layout = new TestHTMLLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in large test suites.
        layout = null;
    }

    @Test
    void defaultTitleShouldBeLogbackLogMessages() {
        // given – layout is freshly created in @BeforeEach
        // when
        String title = layout.getTitle();
        // then
        assertEquals("Logback Log Messages", title, "The default title defined in HTMLLayoutBase should be returned.");
    }

    @Test
    void setTitleShouldChangeReturnedTitle() {
        // given
        String customTitle = "My Custom Log Title";
        // when
        layout.setTitle(customTitle);
        String title = layout.getTitle();
        // then
        assertEquals(customTitle, title, "After calling setTitle the same value must be returned by getTitle.");
    }

    @Test
    void setTitleToEmptyStringShouldReturnEmptyString() {
        // given
        String emptyTitle = "";
        // when
        layout.setTitle(emptyTitle);
        String title = layout.getTitle();
        // then
        assertEquals(emptyTitle, title, "Setting the title to an empty string should be reflected unchanged.");
    }

    @Test
    void setTitleToNullShouldReturnNull() {
        // given
        // (explicitly setting to null)
        String nullTitle = null;
        // when
        layout.setTitle(nullTitle);
        String title = layout.getTitle();
        // then
        assertNull(title, "Setting the title to null should result in getTitle returning null.");
    }
}
