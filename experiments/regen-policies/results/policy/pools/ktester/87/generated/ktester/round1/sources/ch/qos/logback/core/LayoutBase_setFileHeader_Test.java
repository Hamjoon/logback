package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LayoutBase_setFileHeader_Test {

    /**
     * Instance LayoutBase_setFileHeader_Testa concrete {@link LayoutBase} used in the tests.
     */
    private LayoutBase<Object> layout;

    /**
     * Called before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Create a very small concrete implementation LayoutBase_setFileHeader_TestLayoutBase.
        layout = new LayoutBase<Object>() {

            @Override
            public String getContentType() {
                return "text/plain";
            }

            @Override
            public String doLayout(Object event) {
                // Not needed for the current tests.
                return null;
            }
        };
    }

    /**
     * Called after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        // Release the reference – helps the garbage collector and isolates tests.
        layout = null;
    }

    private static Stream<Arguments> provideHeadersForBasicBehavior() {
        return Stream.of(// normal non‑empty string
        Arguments.of("Simple Header", "Simple Header"), // empty string
        Arguments.of("", ""), // null value
        Arguments.of(null, null), // string with whitespace, escape sequences and Unicode snowman
        Arguments.of("\nHeader\tWith\u2603Unicode", "\nHeader\tWith\u2603Unicode"));
    }

    private static Stream<Arguments> provideSpecialCharacterHeaders() {
        return Stream.of(// control characters
        Arguments.of("\r\n\t\f\b\0", "\r\n\t\f\b\0"), // punctuation and symbols
        Arguments.of("!@#$%^&*()_+-=[]{}|;':,./<>?`~", "!@#$%^&*()_+-=[]{}|;':,./<>?`~"), // leading and trailing spaces
        Arguments.of("   Leading and trailing spaces   ", "   Leading and trailing spaces   "));
    }

    /**
     * Verifies that {@code setFileHeader(String)} stores the supplied value
     * and that {@code getFileHeader()} returns exactly the same value.
     */
    @Test
    void setFileHeader_assignsHeaderCorrectly() {
        // given
        String expectedHeader = "My custom header";
        // when
        layout.setFileHeader(expectedHeader);
        // then
        assertEquals(expectedHeader, layout.getFileHeader(), "The file header retrieved via getFileHeader() should match the value set by setFileHeader()");
    }

    /**
     * Checks the behaviour when {@code null} is supplied. The contract of
     * {@code setFileHeader} does not forbid null, so the implementation should
     * simply store it.
     */
    @Test
    void setFileHeader_allowsNull() {
        // given
        String expectedHeader = null;
        // when
        layout.setFileHeader(expectedHeader);
        // then
        assertNull(layout.getFileHeader(), "When null is passed to setFileHeader, getFileHeader should return null");
    }

    /**
     * Verifies that {@code setFileHeader(String)} stores the supplied value
     * and that {@code getFileHeader()} returns exactly the same value.
     *
     * Covers normal string, empty string, {@code null}, and a string with
     * whitespace, escape sequences and Unicode characters.
     */
    @ParameterizedTest(name = "[{index}] header={0}")
    @MethodSource("provideHeadersForBasicBehavior")
    void setFileHeader_behavior(String header, String expected) {
        // when
        layout.setFileHeader(header);
        // then
        assertEquals(expected, layout.getFileHeader(), "getFileHeader() should return the same value that was set");
    }

    /**
     * Ensures that a second call to {@code setFileHeader} overwrites the
     * previously stored value.
     */
    @Test
    void setFileHeader_overrideBehavior() {
        // first assignment
        layout.setFileHeader("First Header");
        assertEquals("First Header", layout.getFileHeader(), "After first setFileHeader, getFileHeader should return the first value");
        // second assignment – should replace the first one
        layout.setFileHeader("Second Header");
        assertEquals("Second Header", layout.getFileHeader(), "After second setFileHeader, getFileHeader should return the new value");
    }

    /**
     * Verifies that a very long header (10 000 characters) is stored without
     * truncation or errors.
     */
    @Test
    void setFileHeader_largeInput() {
        // generate a 10 000‑character string consisting of repeated 'a'
        String largeHeader = "a".repeat(10_000);
        layout.setFileHeader(largeHeader);
        assertEquals(largeHeader.length(), layout.getFileHeader().length(), "The length of the stored header should match the length of the input");
        assertEquals(largeHeader, layout.getFileHeader(), "The stored large header should be identical to the input");
    }

    /**
     * Checks that various special‑character strings are stored verbatim.
     */
    @ParameterizedTest(name = "[{index}] header={0}")
    @MethodSource("provideSpecialCharacterHeaders")
    void setFileHeader_specialCharacters(String header, String expected) {
        layout.setFileHeader(header);
        assertEquals(expected, layout.getFileHeader(), "Special‑character header should be stored unchanged");
    }

    /**
     * Verifies that a header set before {@code start()} is retained after the
     * layout is started.
     */
    @Test
    void setFileHeader_beforeStart_isRetainedAfterStart() {
        layout.setFileHeader("Header before start");
        // lifecycle transition
        layout.start();
        assertEquals("Header before start", layout.getFileHeader(), "Header set before start() should remain unchanged after start()");
    }

    /**
     * Verifies that a header can be set after the layout has been stopped.
     */
    @Test
    void setFileHeader_afterStop_isStoredCorrectly() {
        // ensure layout is in stopped state
        layout.stop();
        layout.setFileHeader("Header after stop");
        assertEquals("Header after stop", layout.getFileHeader(), "Header set after stop() should be stored correctly");
    }
}
