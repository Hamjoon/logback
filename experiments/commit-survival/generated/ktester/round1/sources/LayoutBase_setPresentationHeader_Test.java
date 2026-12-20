package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class LayoutBase_setPresentationHeader_Test {

    private LayoutBase<String> layout;

    /**
     * Concrete implementation of the abstract {@link LayoutBase} for testing.
     */
    private static class TestLayoutBase extends LayoutBase<String> {

        @Override
        public String doLayout(String event) {
            // No real layout logic needed for these tests.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        layout = new TestLayoutBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        layout = null;
    }

    /**
     * Supplies a stream of header strings covering all required edge cases.
     */
    private static Stream<Arguments> provideHeadersForAssignment() {
        return Stream.of(// normal value
        Arguments.of("Simple Header"), // empty string
        Arguments.of(""), // whitespace only (three spaces)
        Arguments.of("   "), // special characters
        Arguments.of("!@#$%^&*()_+-=[]{}|;':,.<>/?`~"), // Unicode characters including emoji
        Arguments.of("漢字テスト🚀"), // very long string (5000 'a' characters)
        Arguments.of(generateLongString(5000)));
    }

    /**
     * Helper that creates a string consisting of {@code length} repetitions of the character 'a'.
     */
    private static String generateLongString(int length) {
        return "a".repeat(Math.max(0, length));
    }

    @Test
    void setPresentationHeader_assignsValueCorrectly() {
        // given
        String expectedHeader = "My Presentation Header";
        // when
        layout.setPresentationHeader(expectedHeader);
        // then
        assertEquals(expectedHeader, layout.getPresentationHeader(), "The presentationHeader field should be set to the supplied value.");
    }

    @Test
    void setPresentationHeader_allowsNull() {
        // given
        String expectedHeader = null;
        // when
        layout.setPresentationHeader(expectedHeader);
        // then
        assertNull(layout.getPresentationHeader(), "The presentationHeader field should accept null values.");
    }

    /**
     * Parameterized test that checks a variety of valid inputs
     * (including empty, whitespace, special characters, Unicode and a very long string).
     * For each input we also verify that no other fields of {@link LayoutBase}
     * are modified as a side‑effect.
     */
    @ParameterizedTest(name = "{index} ⇒ header=''{0}''")
    @MethodSource("provideHeadersForAssignment")
    void setPresentationHeader_variousInputs_assignsCorrectly(String header) {
        // when
        layout.setPresentationHeader(header);
        // then – the header is stored exactly as supplied
        assertEquals(header, layout.getPresentationHeader(), "getPresentationHeader() should return the value that was set.");
        // and – no other state changes
        assertFalse(layout.isStarted(), "The started flag must remain false.");
        assertNull(layout.getFileHeader(), "fileHeader must stay null.");
        assertNull(layout.getFileFooter(), "fileFooter must stay null.");
        assertNull(layout.getPresentationFooter(), "presentationFooter must stay null.");
    }

    /**
     * Dedicated test for the side‑effects scenario.
     * It ensures that only {@code presentationHeader} changes while all other fields retain
     * their initial values.
     */
    @Test
    void setPresentationHeader_sideEffectsCheck() {
        // given – capture the initial state
        boolean initialStarted = layout.isStarted();
        String initialFileHeader = layout.getFileHeader();
        String initialFileFooter = layout.getFileFooter();
        String initialPresentationFooter = layout.getPresentationFooter();
        String newHeader = "SideEffect Test";
        // when
        layout.setPresentationHeader(newHeader);
        // then – only presentationHeader is altered
        assertEquals(newHeader, layout.getPresentationHeader(), "presentationHeader should be updated to the new value.");
        assertEquals(initialStarted, layout.isStarted(), "started flag must remain unchanged.");
        assertEquals(initialFileHeader, layout.getFileHeader(), "fileHeader must remain unchanged.");
        assertEquals(initialFileFooter, layout.getFileFooter(), "fileFooter must remain unchanged.");
        assertEquals(initialPresentationFooter, layout.getPresentationFooter(), "presentationFooter must remain unchanged.");
    }
}
