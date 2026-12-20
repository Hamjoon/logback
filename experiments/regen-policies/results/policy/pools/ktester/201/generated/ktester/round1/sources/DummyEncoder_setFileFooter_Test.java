package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_setFileFooter_Test {

    /**
     * Instance of the class under test.
     */
    private DummyEncoder<String> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder before each test to avoid state leakage.
        encoder = new DummyEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the garbage collector and makes
        // the intent clear that the instance should not be reused.
        encoder = null;
    }

    /**
     * Supplies the arguments for {@link #setFileFooter_variousInputs(String, String)}.
     *
     * <ul>
     *   <li>Regular non‑null string</li>
     *   <li>Empty string</li>
     *   <li>Null value</li>
     *   <li>Very long string (10 000 characters)</li>
     * </ul>
     *
     * @return a stream of arguments (input, expected)
     */
    private static Stream<Arguments> provideFooterValues() {
        String longString = "A".repeat(10_000);
        return Stream.of(// regular non‑null footer
        Arguments.of("Footer line 1", "Footer line 1"), // empty string
        Arguments.of("", ""), // null footer
        Arguments.of(null, null), // very long footer
        Arguments.of(longString, longString));
    }

    @Test
    @DisplayName("setFileFooter should store the provided footer string")
    void setFileFooter_storesProvidedValue() {
        // given
        String expectedFooter = "my-footer" + CoreConstants.LINE_SEPARATOR;
        // when
        encoder.setFileFooter(expectedFooter);
        // then
        assertEquals(expectedFooter, encoder.getFileFooter(), "The fileFooter field should contain the value passed to setFileFooter");
    }

    @Test
    @DisplayName("setFileFooter should accept null and reflect it via getter")
    void setFileFooter_allowsNull() {
        // given
        String nullFooter = null;
        // when
        encoder.setFileFooter(nullFooter);
        // then
        assertNull(encoder.getFileFooter(), "When null is passed to setFileFooter, the getter should return null");
    }

    /**
     * Parameterized test covering the normal, empty, null and very‑large
     * footer strings.
     *
     * @param input    the value passed to {@code setFileFooter}
     * @param expected the value we expect {@code getFileFooter} to return
     */
    @ParameterizedTest(name = "[{index}] setFileFooter(''{0}'') → expected ''{1}''")
    @MethodSource("provideFooterValues")
    @DisplayName("setFileFooter stores various kinds of strings correctly")
    void setFileFooter_variousInputs(String input, String expected) {
        // when
        encoder.setFileFooter(input);
        // then
        assertEquals(expected, encoder.getFileFooter(), () -> "Getter should return exactly what was set. Input: " + input);
    }

    /**
     * Verifies that a second call to {@code setFileFooter} overwrites the value
     * set by the first call.
     */
    @Test
    @DisplayName("setFileFooter called twice should keep only the last value")
    void setFileFooter_overwritesPreviousValue() {
        // first call
        encoder.setFileFooter("First Footer");
        // second call with a different value
        encoder.setFileFooter("Second Footer");
        // the getter must return the value from the most recent call
        assertEquals("Second Footer", encoder.getFileFooter(), "The second invocation of setFileFooter should overwrite the previous value");
    }
}
