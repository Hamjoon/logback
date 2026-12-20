package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StatusBase_getMessage_Test {

    // but the fields are kept for illustration and possible future extensions.
    private InfoStatus statusUnderTest;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        statusUnderTest = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        statusUnderTest = null;
    }

    /**
     * Provides a stream of non‑null message strings together with a short
     * description. Each entry corresponds to a test case from the supplied JSON.
     */
    private static Stream<Arguments> nonNullMessageProvider() {
        return Stream.of(// Basic functionality
        Arguments.of("Hello, World!", "simple non‑null string"), Arguments.of("", "empty string"), Arguments.of("Line1\nLine2\r\nTab\tEnd", "newlines, carriage‑return and tab characters"), Arguments.of("🚀✨💡", "Unicode emoji characters"), // Edge cases
        Arguments.of("  padded  ", "leading and trailing whitespace"), Arguments.of("\b\f\0", "control characters (backspace, form feed, null)"), Arguments.of("𝔘𝔫𝔦𝔠𝔬𝔡𝔢", "surrogate‑pair characters outside the BMP"), Arguments.of("Value: %d %s", "format specifiers should be returned raw"), Arguments.of("Z", "single‑character message"), Arguments.of(" \t\n", "string consisting solely of whitespace characters"), Arguments.of("C:\\path\\to\\file", "backslash escape sequences"));
    }

    @Test
    void getMessage_returnsMessageProvidedInConstructor() {
        // given
        String expectedMessage = "This is a test message";
        statusUnderTest = new InfoStatus(expectedMessage, this);
        // when
        String actualMessage = statusUnderTest.getMessage();
        // then
        assertEquals(expectedMessage, actualMessage, "getMessage() should return the exact message supplied to the constructor");
    }

    @Test
    void getMessage_returnsNullWhenConstructorMessageIsNull() {
        // given
        statusUnderTest = new InfoStatus(null, this);
        // when
        String actualMessage = statusUnderTest.getMessage();
        // then
        assertNull(actualMessage, "getMessage() should return null when the status was constructed with a null message");
    }

    @Test
    void getMessage_isUnaffectedByAddingChildren() {
        // given
        String baseMessage = "parent status";
        statusUnderTest = new InfoStatus(baseMessage, this);
        Status child = new ErrorStatus("child error", this);
        statusUnderTest.add(child);
        // when
        String messageAfterAdd = statusUnderTest.getMessage();
        // then
        assertEquals(baseMessage, messageAfterAdd, "Adding children must not modify the message returned by getMessage()");
    }

    @Test
    void getMessage_isUnaffectedByRemovingChildren() {
        // given
        String baseMessage = "parent status";
        statusUnderTest = new InfoStatus(baseMessage, this);
        Status child = new WarnStatus("child warning", this);
        statusUnderTest.add(child);
        statusUnderTest.remove(child);
        // when
        String messageAfterRemove = statusUnderTest.getMessage();
        // then
        assertEquals(baseMessage, messageAfterRemove, "Removing children must not modify the message returned by getMessage()");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("nonNullMessageProvider")
    void getMessage_returnsExactProvidedString(String expectedMessage, String _description) {
        // given
        statusUnderTest = new InfoStatus(expectedMessage, this);
        // when
        String actualMessage = statusUnderTest.getMessage();
        // then
        assertEquals(expectedMessage, actualMessage, "getMessage() must return the exact string supplied to the constructor");
    }

    /**
     * Very long message test (10 000 characters). This case is not suitable for
     * the parameterised source because the string is generated at runtime.
     */
    @Test
    void getMessage_returnsVeryLongMessageUnmodified() {
        // given: a string consisting of 10 000 'a' characters
        int length = 10_000;
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append('a');
        }
        String longMessage = sb.toString();
        statusUnderTest = new InfoStatus(longMessage, this);
        // when
        String actualMessage = statusUnderTest.getMessage();
        // then
        assertEquals(longMessage, actualMessage, "getMessage() must return the full long message without truncation");
        assertEquals(length, actualMessage.length(), "The length of the returned message should match the original length");
    }
}