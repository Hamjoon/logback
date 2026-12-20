package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LayoutBase_getFileFooter_Test {

    private TestLayout layout;

    /**
     * Minimal concrete subclass used for testing.
     */
    private static class TestLayout extends LayoutBase<Object> {

        @Override
        public String getContentType() {
            return "text/plain";
        }

        @Override
        public String doLayout(Object event) {
            // No layout logic needed for these tests.
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        layout = null;
    }

    @Test
    void getFileFooter_ShouldReturnNull_WhenNotSet() {
        // given – layout created in @BeforeEach, no footer set
        // when
        String footer = layout.getFileFooter();
        // then
        assertNull(footer, "Expected fileFooter to be null when not set");
    }

    @Test
    void getFileFooter_ShouldReturnValue_ThatWasSetViaSetter() {
        // given
        String expectedFooter = "my custom footer";
        layout.setFileFooter(expectedFooter);
        // when
        String actualFooter = layout.getFileFooter();
        // then
        assertEquals(expectedFooter, actualFooter, "getFileFooter() should return the value previously set by setFileFooter()");
    }

    @Test
    void getFileFooter_ShouldReturnLatestValue_WhenSetMultipleTimes() {
        // given
        layout.setFileFooter("first");
        layout.setFileFooter("second");
        layout.setFileFooter("final");
        // when
        String actualFooter = layout.getFileFooter();
        // then
        assertEquals("final", actualFooter, "getFileFooter() should reflect the most recent value set");
    }

    /* --------------------------------------------------------------
     * Test case group: testGetFileFooterWhenNotSet
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("A newly instantiated LayoutBase subclass has never had a footer set; getFileFooter() should return null.")
    void testGetFileFooterWhenNotSet() {
        // given – layout created in @BeforeEach, no footer set
        // when
        String footer = layout.getFileFooter();
        // then
        assertNull(footer, "Expected fileFooter to be null when not set");
    }

    /* --------------------------------------------------------------
     * Test case group: testGetFileFooterAfterSetNonNull
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("After calling setFileFooter(\"Simple Footer\"), getFileFooter() must return the exact string that was set.")
    void testGetFileFooterAfterSetNonNull() {
        // given
        String expected = "Simple Footer";
        layout.setFileFooter(expected);
        // when
        String actual = layout.getFileFooter();
        // then
        assertEquals(expected, actual, "getFileFooter() should return the value previously set by setFileFooter()");
    }

    /* --------------------------------------------------------------
     * Test case group: testGetFileFooterAfterSetEmptyString
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Setting the footer to an empty string should be reflected by getFileFooter() returning an empty string (not null).")
    void testGetFileFooterAfterSetEmptyString() {
        // given
        String expected = "";
        layout.setFileFooter(expected);
        // when
        String actual = layout.getFileFooter();
        // then
        assertEquals(expected, actual, "Empty string footer should be returned unchanged");
    }

    /* --------------------------------------------------------------
     * Test case group: testGetFileFooterAfterSetUnicode
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Unicode and emoji characters are valid footer content; the getter must return them unchanged.")
    void testGetFileFooterAfterSetUnicode() {
        // given
        String expected = "футер 🌟";
        layout.setFileFooter(expected);
        // when
        String actual = layout.getFileFooter();
        // then
        assertEquals(expected, actual, "Unicode footer should be returned unchanged");
    }

    /* --------------------------------------------------------------
     * Test case group: testGetFileFooterAfterMultipleSets
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("When setFileFooter is called twice, the last value (\"Second Footer\") should be the one returned by getFileFooter().")
    void testGetFileFooterAfterMultipleSets() {
        // given
        layout.setFileFooter("First Footer");
        // last assignment
        layout.setFileFooter("Second Footer");
        // when
        String actual = layout.getFileFooter();
        // then
        assertEquals("Second Footer", actual, "getFileFooter() should reflect the most recent value set");
    }

    /* --------------------------------------------------------------
     * Test case group: testGetFileFooterAfterSetNull
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Explicitly setting the footer to null should cause getFileFooter() to return null.")
    void testGetFileFooterAfterSetNull() {
        // given
        layout.setFileFooter(null);
        // when
        String actual = layout.getFileFooter();
        // then
        assertNull(actual, "Footer should be null after setting it to null");
    }

    /* --------------------------------------------------------------
     * Test case group: testGetFileFooterUnaffectedByStartStop
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Calling start() and stop() on the layout must not modify the stored footer; after these lifecycle calls, getFileFooter() should still return the previously set value.")
    void testGetFileFooterUnaffectedByStartStop() {
        // given
        String expected = "Persistent Footer";
        layout.setFileFooter(expected);
        // when – invoke lifecycle methods
        layout.start();
        layout.stop();
        // then – footer must remain unchanged
        String actual = layout.getFileFooter();
        assertEquals(expected, actual, "Lifecycle methods should not alter the stored fileFooter");
    }
}