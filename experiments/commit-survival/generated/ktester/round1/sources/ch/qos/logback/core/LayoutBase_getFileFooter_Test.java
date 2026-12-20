package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LayoutBase_getFileFooter_Test {

    private LayoutBase<Object> layout;

    /**
     * Minimal concrete subclass of {@link LayoutBase} used for testing.
     */
    private static class TestLayout extends LayoutBase<Object> {

        @Override
        public String getContentType() {
            return null;
        }

        @Override
        public String doLayout(Object event) {
            return null;
        }

        @Override
        public void start() {
            // No-op – we only need the method to exist.
        }

        @Override
        public void stop() {
            // No-op – we only need the method to exist.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference; helps the GC in long test suites.
        layout = null;
    }

    /**
     * Provides a set of footer values together with the expected result
     * after calling {@code getFileFooter()}. The data covers normal strings,
     * empty strings, whitespace only strings, Unicode characters and a
     * very long string.
     */
    private static Stream<Arguments> footerValuesProvider() {
        // a long string (≈ 2 KB) to test handling of large inputs
        StringBuilder longBuilder = new StringBuilder();
        for (int i = 0; i < 2000; i++) {
            longBuilder.append('a');
        }
        String longString = longBuilder.toString();
        return Stream.of(Arguments.of("SimpleFooter", "SimpleFooter"), // empty string
        Arguments.of("", ""), // whitespace only
        Arguments.of("   ", "   "), // Unicode (Cyrillic)
        Arguments.of("Футер", "Футер"), // very long string
        Arguments.of(longString, longString));
    }

    @Test
    void fileFooterIsNullByDefault() {
        // Given – a newly created LayoutBase instance (handled in @BeforeEach)
        // When
        String footer = layout.getFileFooter();
        // Then
        assertNull(footer, "File footer should be null before any setter call");
    }

    @Test
    void setFileFooterUpdatesGetterResult() {
        // Given
        String expectedFooter = "my custom footer";
        // When
        layout.setFileFooter(expectedFooter);
        String actualFooter = layout.getFileFooter();
        // Then
        assertEquals(expectedFooter, actualFooter, "Getter should return the value previously set via setFileFooter");
    }

    @Test
    void setFileFooterDoesNotAffectOtherFields() {
        // Given
        String footer = "footer";
        String header = "header";
        layout.setFileHeader(header);
        // When
        layout.setFileFooter(footer);
        // Then
        assertEquals(header, layout.getFileHeader(), "Setting fileFooter must not change the fileHeader");
        assertEquals(footer, layout.getFileFooter(), "Getter must return the newly set footer");
    }

    @ParameterizedTest(name = "[{index}] setFileFooter(\"{0}\") → getFileFooter() == \"{1}\"")
    @MethodSource("footerValuesProvider")
    void setFileFooterReturnsExpected(String input, String expected) {
        // When
        layout.setFileFooter(input);
        String actual = layout.getFileFooter();
        // Then
        assertEquals(expected, actual, "Getter should return exactly the value that was set");
    }

    @Test
    void setFileFooterAfterStartIsPreserved() {
        // When
        // lifecycle method – does nothing in TestLayout
        layout.start();
        layout.setFileFooter("AfterStartFooter");
        // Then
        assertEquals("AfterStartFooter", layout.getFileFooter(), "Footer set after start() must be returned unchanged");
    }

    @Test
    void setFileFooterAfterStopIsPreserved() {
        // When
        // lifecycle method – does nothing in TestLayout
        layout.stop();
        layout.setFileFooter("AfterStop");
        // Then
        assertEquals("AfterStop", layout.getFileFooter(), "Footer set after stop() must be returned unchanged");
    }

    @Test
    void setFileFooterToNullClearsPreviousValue() {
        // Given a non‑null footer first
        layout.setFileFooter("NonNullFooter");
        assertNotNull(layout.getFileFooter(), "Pre‑condition: footer should be non‑null before clearing");
        // When clearing it
        layout.setFileFooter(null);
        // Then
        assertNull(layout.getFileFooter(), "Setting fileFooter to null should clear the previously stored value");
    }
}
