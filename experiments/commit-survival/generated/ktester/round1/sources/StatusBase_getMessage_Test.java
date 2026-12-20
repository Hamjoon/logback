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

    private StatusBase status;

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete instance of StatusBase (InfoStatus) with a known message
        status = new InfoStatus("expected message", this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the instance reference
        status = null;
    }

    /**
     * Supplies a stream of arguments for {@link #getMessage_returnsProvidedNonNullMessage}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>The message passed to the constructor.</li>
     *   <li>The expected value returned by {@code getMessage()}.</li>
     * </ul>
     *
     * @return stream of test data
     */
    private static Stream<Arguments> nonNullMessageProvider() {
        // very long string (5 000 characters)
        String longString = "a".repeat(5000);
        return Stream.of(Arguments.of("Hello, World!", "Hello, World!"), // empty string
        Arguments.of("", ""), // whitespace only
        Arguments.of("   ", "   "), // newline characters
        Arguments.of("Line1\nLine2", "Line1\nLine2"), // Unicode emoji
        Arguments.of("😀🚀✨", "😀🚀✨"), // very long string
        Arguments.of(longString, longString));
    }

    private static Stream<Arguments> nullMessageProvider() {
        return Stream.of(// explicit null
        Arguments.of((String) null));
    }

    @Test
    void getMessage_returnsMessageProvidedInConstructor() {
        // GIVEN the status was created with a specific message in setupBeforeEach()
        // WHEN getMessage() is invoked
        String actual = status.getMessage();
        // THEN the returned message should match the one supplied to the constructor
        assertEquals("expected message", actual, "getMessage() did not return the message supplied to the constructor");
    }

    @Test
    void getMessage_returnsNullWhenMessageIsNull() {
        // GIVEN a status created with a null message
        StatusBase nullMessageStatus = new InfoStatus(null, this);
        // WHEN getMessage() is invoked
        String actual = nullMessageStatus.getMessage();
        // THEN the method should return null
        assertNull(actual, "getMessage() should return null when the message supplied is null");
    }

    /**
     * Parameterized test that verifies {@code getMessage()} returns exactly the
     * string that was passed to the constructor for a variety of non‑null inputs.
     *
     * @param input    the message supplied to the {@link InfoStatus} constructor
     * @param expected the expected result of {@code getMessage()}
     */
    @ParameterizedTest(name = "[{index}] getMessage() returns \"{1}\"")
    @MethodSource("nonNullMessageProvider")
    void getMessage_returnsProvidedNonNullMessage(String input, String expected) {
        // GIVEN a status created with the supplied message
        StatusBase testStatus = new InfoStatus(input, this);
        // WHEN getMessage() is called
        String actual = testStatus.getMessage();
        // THEN it should return the exact same string (including empty, whitespace, etc.)
        assertEquals(expected, actual, () -> "Expected getMessage() to return \"" + expected + "\" but got \"" + actual + "\"");
    }

    /**
     * Explicit test for the {@code null} message case using a parameterized approach.
     * This demonstrates handling of {@code null} without causing a {@link NullPointerException}
     * inside the test framework.
     *
     * @param input the {@code null} message supplied to the constructor
     */
    @ParameterizedTest
    @MethodSource("nullMessageProvider")
    void getMessage_returnsNullWhenMessageIsNullParameterized(String input) {
        // GIVEN a status created with a null message
        StatusBase nullMessageStatus = new InfoStatus(input, this);
        // WHEN getMessage() is invoked
        String actual = nullMessageStatus.getMessage();
        // THEN the method should return null
        assertNull(actual, "getMessage() should return null when the message supplied is null");
    }
}