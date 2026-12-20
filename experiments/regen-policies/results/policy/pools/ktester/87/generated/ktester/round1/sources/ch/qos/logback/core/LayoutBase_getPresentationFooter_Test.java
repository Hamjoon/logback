package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LayoutBase_getPresentationFooter_Test {

    /**
     * Instance of the class under test.
     */
    private LayoutBase<Object> layout;

    @BeforeEach
    void setupBeforeEach() {
        /*
         * LayoutBase is abstract, therefore we create a mock that calls real
         * methods (CALLS_REAL_METHODS). This gives us a usable instance where
         * the concrete behaviour of getPresentationFooter / setPresentationFooter
         * is exercised while avoiding the need for a concrete subclass.
         */
        @SuppressWarnings("unchecked")
        LayoutBase<Object> mock = mock(LayoutBase.class, CALLS_REAL_METHODS);
        this.layout = mock;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to a clean state for the next test.
        // This is defensive; Mockito automatically discards the mock after the test.
        reset(layout);
    }

    private static Stream<Arguments> simplePresentationFooterProvider() {
        return Stream.of(// description, valueToSet, expected
        Arguments.of("When a new LayoutBase instance is created and no presentation footer has been set, getPresentationFooter() should return null.", null, null), Arguments.of("After calling setPresentationFooter(\"Simple Footer\"), getPresentationFooter() must return the exact string that was set.", "Simple Footer", "Simple Footer"), Arguments.of("Setting the presentation footer to an empty string should be reflected unchanged by getPresentationFooter().", "", ""), Arguments.of("If the presentation footer is explicitly set to null via setPresentationFooter(null), getPresentationFooter() should return null.", null, null), Arguments.of("Setting the presentation footer to a string that contains only whitespace should be returned unchanged by getPresentationFooter().", "   ", "   "), Arguments.of("Setting the presentation footer to a multi‑line string (including LF and CRLF) should be preserved exactly.", "Line1\nLine2\r\nLine3", "Line1\nLine2\r\nLine3"), Arguments.of("Setting the presentation footer to a string containing Unicode emoji characters should be returned unchanged.", "🚀✨💡", "🚀✨💡"), Arguments.of("Setting the presentation footer to a single‑character string should be returned unchanged.", "a", "a"), Arguments.of("Assign a very long string (10,000 characters of 'x') as the presentation footer; getPresentationFooter() must return the full string without truncation.", generateLongString(10_000), generateLongString(10_000)));
    }

    // Helper to generate a long string for the parameterized test.
    private static String generateLongString(int length) {
        return "x".repeat(length);
    }

    @Test
    void getPresentationFooter_ShouldReturnNull_WhenNotSet() {
        // Given: a freshly created LayoutBase mock (no footer set)
        // When
        String result = layout.getPresentationFooter();
        // Then
        assertNull(result, "Presentation footer should be null if it has not been set");
    }

    @Test
    void getPresentationFooter_ShouldReturnValue_ThatWasSetEarlier() {
        // Given
        String expectedFooter = "my-footer";
        layout.setPresentationFooter(expectedFooter);
        // When
        String actualFooter = layout.getPresentationFooter();
        // Then
        assertEquals(expectedFooter, actualFooter, "getPresentationFooter should return the value previously set via setPresentationFooter");
    }

    /* --------------------------------------------------------------
     *  Simple scenarios – setting a value and reading it back.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("simplePresentationFooterProvider")
    void getPresentationFooter_ShouldReturnSetValue(String description, String valueToSet, String expected) {
        // Given: a presentation footer is set (may be null, empty, whitespace, etc.)
        layout.setPresentationFooter(valueToSet);
        // When
        String actual = layout.getPresentationFooter();
        // Then
        assertEquals(expected, actual, "Unexpected presentation footer for case: " + description);
    }

    /* --------------------------------------------------------------
     *  Replacement scenario – second call overwrites the first.
     * -------------------------------------------------------------- */
    @Test
    void getPresentationFooter_ShouldReturnUpdatedValue_WhenSetMultipleTimes() {
        // Given: an initial value
        layout.setPresentationFooter("initial");
        // When: a new value overwrites the previous one
        layout.setPresentationFooter("updated");
        // Then
        assertEquals("updated", layout.getPresentationFooter(), "The second setPresentationFooter call should replace the previous value.");
    }

    /* --------------------------------------------------------------
     *  Interaction with start() / stop() – they must not modify the footer.
     * -------------------------------------------------------------- */
    @Test
    void getPresentationFooter_ShouldRemainUnchanged_AfterStart() {
        // Given
        layout.setPresentationFooter("After start");
        // When
        // start should be a no‑op for the footer field
        layout.start();
        // Then
        assertEquals("After start", layout.getPresentationFooter(), "Calling start() must not change the presentation footer.");
    }

    @Test
    void getPresentationFooter_ShouldRemainUnchanged_AfterStop() {
        // Given
        layout.setPresentationFooter("After stop");
        // When
        // stop should be a no‑op for the footer field
        layout.stop();
        // Then
        assertEquals("After stop", layout.getPresentationFooter(), "Calling stop() must not change the presentation footer.");
    }

    @Test
    void getPresentationFooter_ShouldReturnValueSetAfterStart() {
        // Given: start first
        layout.start();
        // When: set after start
        layout.setPresentationFooter("afterStartSet");
        // Then
        assertEquals("afterStartSet", layout.getPresentationFooter(), "Setting the footer after start() should be reflected.");
    }

    @Test
    void getPresentationFooter_ShouldReturnValueSetAfterStop() {
        // Given: stop first
        layout.stop();
        // When: set after stop
        layout.setPresentationFooter("afterStopSet");
        // Then
        assertEquals("afterStopSet", layout.getPresentationFooter(), "Setting the footer after stop() should be reflected.");
    }

    /* --------------------------------------------------------------
     *  Null‑override scenario – explicitly setting null after a value.
     * -------------------------------------------------------------- */
    @Test
    void getPresentationFooter_ShouldReturnNull_WhenExplicitlySetToNullAfterNonNull() {
        // Given a non‑null footer
        layout.setPresentationFooter("non‑null");
        // When it is explicitly set to null
        layout.setPresentationFooter(null);
        // Then
        assertNull(layout.getPresentationFooter(), "Explicitly setting the presentation footer to null must result in a null return value.");
    }

    /* --------------------------------------------------------------
     *  Independence from fileFooter.
     * -------------------------------------------------------------- */
    @Test
    void getPresentationFooter_ShouldBeIndependentFromFileFooter() {
        // Given: set a different fileFooter
        layout.setFileFooter("fileFooter");
        // And: set presentationFooter to a distinct value
        layout.setPresentationFooter("footerOnly");
        // When
        String actual = layout.getPresentationFooter();
        // Then
        assertEquals("footerOnly", actual, "Presentation footer must be independent of fileFooter.");
    }
}