package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class LayoutBase_setFileHeader_Test {

    private TestLayout layout;

    /**
     * Simple concrete subclass used only for testing the base class behaviour.
     */
    private static class TestLayout extends LayoutBase<Object> {

        // The Layout interface requires a doLayout method; we provide a trivial implementation.
        @Override
        public String doLayout(Object event) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests.
        layout = null;
    }

    /**
     * Supplies the different header values required by {@link #setFileHeader_variousInputs}.
     *
     * @return a stream of arguments: (inputHeader, expectedHeader)
     */
    private static Stream<Arguments> provideHeaders() {
        return Stream.of(// Typical non‑empty header
        arguments("SimpleHeader", "SimpleHeader"), // Empty string – should be stored unchanged, not converted to null
        arguments("", ""), // Null value – should result in a null field
        arguments(null, null), // Very long header (10 000 characters) – test that no truncation occurs
        arguments(generateLongString(10_000), generateLongString(10_000)), // Whitespace‑only header – should be stored exactly as provided
        arguments("   \t\n   ", "   \t\n   "));
    }

    /**
     * Helper that creates a string consisting of {@code 'A'} repeated {@code count} times.
     *
     * @param count number of repetitions
     * @return the generated string
     */
    private static String generateLongString(int count) {
        return "A".repeat(count);
    }

    @Test
    void setFileHeader_assignsValueCorrectly() {
        // given
        String expectedHeader = "HEADER";
        // when
        layout.setFileHeader(expectedHeader);
        // then
        assertEquals(expectedHeader, layout.getFileHeader(), "The fileHeader should be set to the value passed to setFileHeader");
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

    /**
     * Parameterized test covering typical, edge‑case and large inputs.
     *
     * @param header   the value passed to {@code setFileHeader}
     * @param expected the value expected from {@code getFileHeader}
     */
    @ParameterizedTest(name = "setFileHeader with header={0}")
    @MethodSource("provideHeaders")
    void setFileHeader_variousInputs(String header, String expected) {
        // when
        layout.setFileHeader(header);
        // then
        assertEquals(expected, layout.getFileHeader(), () -> "Expected getFileHeader() to return the same value that was set");
    }

    /**
     * Verify that a second call to {@code setFileHeader} overwrites the previous value.
     */
    @Test
    void setFileHeader_overwritesPreviousValue() {
        // first assignment
        layout.setFileHeader("FirstHeader");
        // second assignment – should replace the first
        layout.setFileHeader("SecondHeader");
        assertEquals("SecondHeader", layout.getFileHeader(), "The second call to setFileHeader should overwrite the earlier value");
    }
}
