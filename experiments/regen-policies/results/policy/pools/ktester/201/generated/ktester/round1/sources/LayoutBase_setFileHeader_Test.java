package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LayoutBase_setFileHeader_Test {

    private TestLayout layout;

    /**
     * Simple concrete subclass used for testing the protected fields of {@link LayoutBase}.
     */
    private static class TestLayout extends LayoutBase<Object> {

        @Override
        public String getContentType() {
            return null;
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
        public String getFileHeader() {
            return fileHeader;
        }

        @Override
        public String getFileFooter() {
            return fileFooter;
        }

        @Override
        public void start() {
            // no‑op for this test
        }

        @Override
        public void stop() {
            // no‑op for this test
        }

        // Required abstract method from LayoutBase
        @Override
        public String doLayout(Object event) {
            // Not needed for these tests; return null.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance (helps the GC in long test suites).
        layout = null;
    }

    private static Stream<Arguments> basicHeaderProvider() {
        return Stream.of(Arguments.of("Simple Header", "Simple Header", "normal non‑empty string"), Arguments.of("", "", "empty string"), Arguments.of(null, null, "null value"), Arguments.of("A very long header string that exceeds typical lengths..." + " Lorem ipsum dolor sit amet, consectetur adipiscing elit. " + "Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua.", "A very long header string that exceeds typical lengths..." + " Lorem ipsum dolor sit amet, consectetur adipiscing elit. " + "Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua.", "very long string"));
    }

    private static Stream<Arguments> whitespaceHeaderProvider() {
        return Stream.of(Arguments.of("   ", "   "), Arguments.of("\t\n\r", "\t\n\r"));
    }

    private static Stream<Arguments> unicodeHeaderProvider() {
        return Stream.of(Arguments.of("Header with emojis 😊🚀 and accents éàö"), Arguments.of("<xml><tag>value</tag></xml>"));
    }

    @Test
    void setFileHeader_assignsHeaderCorrectly() {
        // given
        String expectedHeader = "My Custom Header";
        // when
        layout.setFileHeader(expectedHeader);
        // then
        assertEquals(expectedHeader, layout.getFileHeader(), "The fileHeader field should contain the value supplied to setFileHeader");
    }

    @Test
    void setFileHeader_allowsNullValue() {
        // given
        // ensure a previous non‑null value exists
        layout.setFileHeader("initial");
        // when
        layout.setFileHeader(null);
        // then
        assertNull(layout.getFileHeader(), "Setting a null header should result in a null fileHeader");
    }

    @ParameterizedTest(name = "[{index}] header={0}")
    @MethodSource("basicHeaderProvider")
    void setFileHeader_basicFunctionality(String header, String expected, String description) {
        // when
        layout.setFileHeader(header);
        // then
        assertEquals(expected, layout.getFileHeader(), "Header should be stored exactly as provided: " + description);
        // other fields must stay null
        assertNull(layout.getFileFooter(), "fileFooter must remain null");
        assertNull(layout.getPresentationHeader(), "presentationHeader must remain null");
        assertNull(layout.getPresentationFooter(), "presentationFooter must remain null");
    }

    @ParameterizedTest(name = "[{index}] whitespace header={0}")
    @MethodSource("whitespaceHeaderProvider")
    void setFileHeader_whitespaceHandling(String header, String expected) {
        layout.setFileHeader(header);
        assertEquals(expected, layout.getFileHeader(), "Whitespace‑only strings must be stored unchanged");
    }

    @ParameterizedTest(name = "[{index}] unicode header={0}")
    @MethodSource("unicodeHeaderProvider")
    void setFileHeader_specialCharacters(String header) {
        layout.setFileHeader(header);
        assertEquals(header, layout.getFileHeader(), "Unicode and special characters must be preserved exactly");
    }

    @Test
    void setFileHeader_successiveOverwrite() {
        // first call
        layout.setFileHeader("First Header");
        assertEquals("First Header", layout.getFileHeader(), "First assignment should be visible");
        // second call overwrites
        layout.setFileHeader("Second Header");
        assertEquals("Second Header", layout.getFileHeader(), "Second assignment must replace the first one");
    }

    @Test
    void setFileHeader_overwriteWithNull() {
        layout.setFileHeader("Initial");
        assertEquals("Initial", layout.getFileHeader(), "Initial value should be stored");
        layout.setFileHeader(null);
        assertNull(layout.getFileHeader(), "Null should overwrite a previous non‑null header");
    }

    @Test
    void setFileHeader_defaultState() {
        assertNull(layout.getFileHeader(), "Before any call, fileHeader must be null");
        assertFalse(layout.isStarted(), "Layout should not be started by default");
    }

    @Test
    void setFileHeader_multipleSameValue() {
        String repeated = "Repeated Header";
        layout.setFileHeader(repeated);
        assertEquals(repeated, layout.getFileHeader(), "First assignment");
        layout.setFileHeader(repeated);
        assertEquals(repeated, layout.getFileHeader(), "Second assignment with same value");
        layout.setFileHeader(repeated);
        assertEquals(repeated, layout.getFileHeader(), "Third assignment with same value");
    }

    @Test
    void setFileHeader_doesNotAffectOtherFields() {
        // set each field independently
        layout.setFileHeader("Header A");
        layout.setFileFooter("Footer A");
        layout.setPresentationHeader("Pres Header");
        layout.setPresentationFooter("Pres Footer");
        // verify each getter returns its own value
        assertEquals("Header A", layout.getFileHeader(), "fileHeader should retain its own value");
        assertEquals("Footer A", layout.getFileFooter(), "fileFooter should retain its own value");
        assertEquals("Pres Header", layout.getPresentationHeader(), "presentationHeader should retain its own value");
        assertEquals("Pres Footer", layout.getPresentationFooter(), "presentationFooter should retain its own value");
    }

    @Test
    void setFileHeader_doesNotStartLayout() {
        layout.setFileHeader("Header before start");
        assertFalse(layout.isStarted(), "Calling setFileHeader must not change the started flag");
    }
}
