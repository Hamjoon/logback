package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class LayoutBase_setPresentationFooter_Test {

    private LayoutBase<Object> layout;

    /**
     * Simple concrete implementation of the abstract {@link LayoutBase}.
     */
    private static class TestLayout extends LayoutBase<Object> {

        @Override
        public String getContentType() {
            return null;
        }

        @Override
        public String getFileHeader() {
            return fileHeader;
        }

        @Override
        public String getFileFooter() {
            return fileFooter;
        }

        @Override
        public String getPresentationHeader() {
            return presentationHeader;
        }

        @Override
        public String getPresentationFooter() {
            return presentationFooter;
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        // Required abstract method from LayoutBase
        @Override
        public String doLayout(Object event) {
            // For the purpose of these tests the actual layout is irrelevant.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test.
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference – helps the GC and isolates tests.
        layout = null;
    }

    /**
     * Provides a variety of footer strings together with a short description.
     * The test verifies that the supplied value is stored unchanged and that
     * no other layout fields are affected.
     */
    private static Stream<Arguments> provideFooters() {
        return Stream.of(// simple non‑empty string
        Arguments.of("Simple Footer", "Simple Footer", "normal non‑empty string"), // empty string
        Arguments.of("", "", "empty string"), // Unicode characters
        Arguments.of("Unicode – 測試", "Unicode – 測試", "Unicode characters"), // leading and trailing spaces
        Arguments.of("   leading and trailing spaces   ", "   leading and trailing spaces   ", "preserve whitespace"), // newline and CRLF characters
        Arguments.of("Line1\nLine2\r\nLine3", "Line1\nLine2\r\nLine3", "embedded newline/CRLF"), // special punctuation characters
        Arguments.of("Special chars !@#$%^&*()_+-=[]{}|;':,./<>?", "Special chars !@#$%^&*()_+-=[]{}|;':,./<>?", "wide range of special characters"), // very long string (10 000 'a's)
        Arguments.of("a".repeat(10_000), "a".repeat(10_000), "large payload"));
    }

    @Test
    void shouldStorePresentationFooter() {
        // given
        String expectedFooter = "My Footer";
        // when
        layout.setPresentationFooter(expectedFooter);
        // then
        assertEquals(expectedFooter, layout.getPresentationFooter(), "The presentationFooter field should contain the value set via setPresentationFooter");
    }

    @Test
    void shouldAllowNullPresentationFooter() {
        // given
        String expectedFooter = null;
        // when
        layout.setPresentationFooter(expectedFooter);
        // then
        assertNull(layout.getPresentationFooter(), "The presentationFooter field should be null when set to null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideFooters")
    void shouldStoreVariousFooters(String inputFooter, String expectedFooter, String description) {
        // when
        layout.setPresentationFooter(inputFooter);
        // then
        assertEquals(expectedFooter, layout.getPresentationFooter(), "Presentation footer should be stored exactly as supplied for case: " + description);
        // other fields must remain untouched (they are null by default)
        assertNull(layout.getFileHeader(), "fileHeader must stay null");
        assertNull(layout.getFileFooter(), "fileFooter must stay null");
        assertNull(layout.getPresentationHeader(), "presentationHeader must stay null");
    }

    /**
     * Null handling is covered by a dedicated test because {@code null} cannot be
     * expressed via {@code @MethodSource} without an extra argument.
     */
    @Test
    void shouldHandleNullFooterGracefully() {
        // when
        layout.setPresentationFooter(null);
        // then
        assertNull(layout.getPresentationFooter(), "Footer should be null after setting null");
        assertNull(layout.getFileHeader(), "fileHeader must stay null");
        assertNull(layout.getFileFooter(), "fileFooter must stay null");
        assertNull(layout.getPresentationHeader(), "presentationHeader must stay null");
    }

    @Test
    void shouldOverwritePreviousFooter() {
        // first call
        layout.setPresentationFooter("First Footer");
        assertEquals("First Footer", layout.getPresentationFooter(), "First call should store 'First Footer'");
        // second call overwrites the previous value
        layout.setPresentationFooter("Second Footer");
        assertEquals("Second Footer", layout.getPresentationFooter(), "Second call should overwrite with 'Second Footer'");
        // other fields remain unchanged
        assertAll("Other fields unchanged", () -> assertNull(layout.getFileHeader()), () -> assertNull(layout.getFileFooter()), () -> assertNull(layout.getPresentationHeader()));
    }

    @Test
    void shouldMaintainStateWhenSettingSameValueRepeatedly() {
        // initial set
        layout.setPresentationFooter("Repeated Footer");
        assertEquals("Repeated Footer", layout.getPresentationFooter(), "Initial set should store the value");
        // second set with the same value
        layout.setPresentationFooter("Repeated Footer");
        assertEquals("Repeated Footer", layout.getPresentationFooter(), "Setting the same value again must not change the observable state");
        // verify no side effects on other fields
        assertAll("Other fields unchanged after repeated set", () -> assertNull(layout.getFileHeader()), () -> assertNull(layout.getFileFooter()), () -> assertNull(layout.getPresentationHeader()));
    }

    @Test
    void shouldTransitionFromNonEmptyToEmptyString() {
        // start with a non‑empty footer
        layout.setPresentationFooter("Initial Footer");
        assertEquals("Initial Footer", layout.getPresentationFooter(), "Precondition: non‑empty footer stored");
        // transition to empty string
        layout.setPresentationFooter("");
        assertEquals("", layout.getPresentationFooter(), "After setting empty string, getter must return empty string");
        // other fields must still be null
        assertAll("Other fields unchanged after transition", () -> assertNull(layout.getFileHeader()), () -> assertNull(layout.getFileFooter()), () -> assertNull(layout.getPresentationHeader()));
    }
}
