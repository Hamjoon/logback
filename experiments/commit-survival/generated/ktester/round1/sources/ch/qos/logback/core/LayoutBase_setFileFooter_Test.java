package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LayoutBase_setFileFooter_Test {

    private TestLayout layout;

    /**
     * Simple concrete subclass of {@link LayoutBase} used for testing.
     */
    private static class TestLayout extends LayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // No real layout logic needed for these tests.
            return null;
        }

        @Override
        public String getContentType() {
            // Return a dummy content type.
            return "text/plain";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance (helps GC in larger test suites).
        layout = null;
    }

    private static Stream<Arguments> standardUsageProvider() {
        return Stream.of(Arguments.of("Simple Footer", "Simple Footer"), Arguments.of("", ""), Arguments.of(null, null));
    }

    private static Stream<Arguments> multipleUpdatesProvider() {
        return Stream.of(Arguments.of("First Footer", "First Footer"), Arguments.of("Second Footer", "Second Footer"));
    }

    private static Stream<Arguments> whitespaceProvider() {
        return Stream.of(Arguments.of("   leading spaces", "   leading spaces"), Arguments.of("trailing spaces   ", "trailing spaces   "), Arguments.of("  both sides  ", "  both sides  "));
    }

    private static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(Arguments.of("Line1\nLine2\tTabbed", "Line1\nLine2\tTabbed"), Arguments.of("Unicode-✓-✗-ß", "Unicode-✓-✗-ß"));
    }

    private static Stream<Arguments> startedFlagProvider() {
        return Stream.of(Arguments.of(false, "Footer while not started"), Arguments.of(true, "Footer after start"));
    }

    @Test
    void setFileFooter_assignsProvidedString() {
        // given
        String expectedFooter = "My Footer";
        // when
        layout.setFileFooter(expectedFooter);
        // then
        assertEquals(expectedFooter, layout.getFileFooter(), "The fileFooter should be the same string that was set");
    }

    @Test
    void setFileFooter_allowsNullValue() {
        // given
        String expectedFooter = null;
        // when
        layout.setFileFooter(expectedFooter);
        // then
        assertNull(layout.getFileFooter(), "The fileFooter should be null when a null value is set");
    }

    /* --------------------------------------------------------------
     *  Group: setFileFooter - standard usage
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => footer={0}")
    @MethodSource("standardUsageProvider")
    void setFileFooter_standardUsage(String footer, String expected) {
        // when
        layout.setFileFooter(footer);
        // then
        assertEquals(expected, layout.getFileFooter(), "getFileFooter() should return the exact value that was set");
    }

    /* --------------------------------------------------------------
     *  Group: setFileFooter - side‑effect verification
     * -------------------------------------------------------------- */
    @Test
    void setFileFooter_sideEffectVerification() {
        // given: layout is freshly created, all other fields are null
        assertNull(layout.getFileHeader(), "pre‑condition: fileHeader should be null");
        assertNull(layout.getPresentationHeader(), "pre‑condition: presentationHeader should be null");
        assertNull(layout.getPresentationFooter(), "pre‑condition: presentationFooter should be null");
        // when
        layout.setFileFooter("SideEffect Test");
        // then: only fileFooter changed
        assertEquals("SideEffect Test", layout.getFileFooter(), "fileFooter must contain the value that was set");
        assertNull(layout.getFileHeader(), "fileHeader must remain unchanged");
        assertNull(layout.getPresentationHeader(), "presentationHeader must remain unchanged");
        assertNull(layout.getPresentationFooter(), "presentationFooter must remain unchanged");
    }

    /* --------------------------------------------------------------
     *  Group: setFileFooter - multiple updates
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => footer={0}")
    @MethodSource("multipleUpdatesProvider")
    void setFileFooter_multipleUpdates(String footer, String expected) {
        // when
        layout.setFileFooter(footer);
        // then
        assertEquals(expected, layout.getFileFooter(), "After each update getFileFooter() should reflect the latest value");
    }

    /* --------------------------------------------------------------
     *  Group: setFileFooter - whitespace handling
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => footer=''{0}''")
    @MethodSource("whitespaceProvider")
    void setFileFooter_whitespaceHandling(String footer, String expected) {
        // when
        layout.setFileFooter(footer);
        // then
        assertEquals(expected, layout.getFileFooter(), "Whitespace must be preserved exactly as supplied");
    }

    /* --------------------------------------------------------------
     *  Group: setFileFooter - large content
     * -------------------------------------------------------------- */
    @Test
    void setFileFooter_largeContent() {
        // given: a string of 10,000 'a' characters
        String largeString = String.join("", Collections.nCopies(10_000, "a"));
        // when
        layout.setFileFooter(largeString);
        // then
        assertEquals(10_000, layout.getFileFooter().length(), "The stored string length must match the input length");
        assertEquals(largeString, layout.getFileFooter(), "The stored large string must be identical to the input");
    }

    /* --------------------------------------------------------------
     *  Group: setFileFooter - special characters
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => footer=''{0}''")
    @MethodSource("specialCharactersProvider")
    void setFileFooter_specialCharacters(String footer, String expected) {
        // when
        layout.setFileFooter(footer);
        // then
        assertEquals(expected, layout.getFileFooter(), "Special characters must be stored and returned unchanged");
    }

    /* --------------------------------------------------------------
     *  Group: setFileFooter - started flag invariance
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => startedBefore={0}, footer={1}")
    @MethodSource("startedFlagProvider")
    void setFileFooter_startedFlagInvariance(boolean startFirst, String footer) {
        // given: optionally start the layout
        if (startFirst) {
            layout.start();
            assertTrue(layout.isStarted(), "Layout should be started before setting footer");
        } else {
            assertFalse(layout.isStarted(), "Layout should not be started before setting footer");
        }
        // when
        layout.setFileFooter(footer);
        // then: started flag unchanged, other fields unchanged
        assertEquals(startFirst, layout.isStarted(), "setFileFooter must not modify the started flag");
        assertEquals(footer, layout.getFileFooter(), "fileFooter must contain the value that was set");
        assertNull(layout.getFileHeader(), "fileHeader must remain unchanged");
        assertNull(layout.getPresentationHeader(), "presentationHeader must remain unchanged");
        assertNull(layout.getPresentationFooter(), "presentationFooter must remain unchanged");
    }

    /* --------------------------------------------------------------
     *  Group: setFileFooter - reference equality
     * -------------------------------------------------------------- */
    @Test
    void setFileFooter_referenceEquality() {
        // given: a freshly created String instance
        String footer = new String("RefEquality");
        // when
        layout.setFileFooter(footer);
        // then: the getter returns the *same* reference (no defensive copy)
        assertSame(footer, layout.getFileFooter(), "The returned reference should be the same as the one supplied");
    }
}
