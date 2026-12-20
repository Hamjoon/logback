package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class LayoutBase_getPresentationHeader_Test {

    private TestLayout layout;

    /**
     * Simple concrete subclass of {@link LayoutBase} used only for testing.
     * The abstract {@code doLayout(Object)} method is implemented with a trivial
     * stub because the tests exercise only the header‑related behaviour.
     */
    private static class TestLayout extends LayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // No actual layout logic is required for these tests.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance; helps the GC in long test suites.
        layout = null;
    }

    /**
     * Provides all test cases for {@code getPresentationHeader()}.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>header to set (may be {@code null} meaning “do not call setter”)</li>
     *   <li>boolean flag whether {@code start()} should be invoked</li>
     *   <li>boolean flag whether {@code stop()} should be invoked</li>
     *   <li>expected result from {@code getPresentationHeader()}</li>
     * </ul>
     */
    private static Stream<Arguments> presentationHeaderProvider() {
        return Stream.of(// No header set → expect null
        Arguments.of(null, false, false, null), // Simple non‑empty header
        Arguments.of("Header1", false, false, "Header1"), // Empty string header
        Arguments.of("", false, false, ""), // Whitespace‑only header
        Arguments.of("   ", false, false, "   "), // Header set, then start() called
        Arguments.of("Header2", true, false, "Header2"), // Header set, then stop() called
        Arguments.of("Header3", false, true, "Header3"));
    }

    @Test
    @DisplayName("getPresentationHeader() returns the value set via setPresentationHeader()")
    void testGetPresentationHeaderReturnsSetValue() {
        // GIVEN
        String expectedHeader = "=== LOG HEADER ===";
        layout.setPresentationHeader(expectedHeader);
        // WHEN
        String actualHeader = layout.getPresentationHeader();
        // THEN
        assertEquals(expectedHeader, actualHeader, "The presentation header returned by getPresentationHeader() should match the value set by setPresentationHeader()");
    }

    @Test
    @DisplayName("getPresentationHeader() returns null when no header has been set")
    void testGetPresentationHeaderDefaultIsNull() {
        // GIVEN – no header is set; default state of the field is null.
        // WHEN
        String actualHeader = layout.getPresentationHeader();
        // THEN
        assertNull(actualHeader, "The presentation header should be null when it has not been explicitly set");
    }

    @ParameterizedTest(name = "[{index}] header={0}, start={1}, stop={2} → expected={3}")
    @MethodSource("presentationHeaderProvider")
    @DisplayName("Parameterized tests for getPresentationHeader() behaviour")
    void testGetPresentationHeader(String headerToSet, boolean callStart, boolean callStop, String expected) {
        // GIVEN – set the header only if a non‑null value is supplied.
        if (headerToSet != null) {
            layout.setPresentationHeader(headerToSet);
        }
        // WHEN – optionally invoke lifecycle methods.
        if (callStart) {
            layout.start();
        }
        if (callStop) {
            layout.stop();
        }
        // THEN – verify that the getter returns the expected value.
        String actual = layout.getPresentationHeader();
        assertEquals(expected, actual, () -> String.format("Expected presentation header to be <%s> after header=%s, start=%b, stop=%b", expected, headerToSet, callStart, callStop));
    }
}
