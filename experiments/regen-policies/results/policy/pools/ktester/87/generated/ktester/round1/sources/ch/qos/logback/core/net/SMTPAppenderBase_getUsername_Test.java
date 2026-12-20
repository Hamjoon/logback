package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;

class SMTPAppenderBase_getUsername_Test {

    /**
     * Instance under test.
     */
    private SMTPAppenderBase<Object> appender;

    /**
     * Minimal concrete subclass used for testing.
     */
    private static class TestAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for the purpose of these tests
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // not needed for the current tests
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // not needed for the current tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for the purpose of these tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test; this mirrors the
        // typical lifecycle of a Logback appender.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies the arguments for {@link #getUsername_variousInputs(String, String)}.
     *
     * @return a stream of {@link Arguments} where each argument consists of
     *         the input to {@code setUsername} and the expected output of
     *         {@code getUsername}.
     */
    private static Stream<Arguments> usernameProvider() {
        return Stream.of(// empty string case
        Arguments.of("", ""), // explicit null case
        Arguments.of(null, null));
    }

    @Test
    void getUsername_returnsNullWhenNotSet() {
        // Given: a newly created appender with no username configured
        // (setup is performed in @BeforeEach)
        // When
        String actual = appender.getUsername();
        // Then
        assertNull(actual, "Username should be null when it has not been set");
    }

    @Test
    void getUsername_returnsValuePreviouslySetViaSetter() {
        // Given
        String expected = "testUser@example.com";
        appender.setUsername(expected);
        // When
        String actual = appender.getUsername();
        // Then
        assertEquals(expected, actual, "getUsername() should return the value set by setUsername()");
    }

    /**
     * Parameterized test covering the remaining scenarios from the JSON test
     * specification:
     *
     * <ul>
     *   <li>empty string as username</li>
     *   <li>explicit {@code null} assignment</li>
     * </ul>
     *
     * @param input    the value passed to {@code setUsername}
     * @param expected the value that {@code getUsername()} should return
     */
    @ParameterizedTest(name = "[{index}] setUsername({0}) → getUsername() = {1}")
    @MethodSource("usernameProvider")
    void getUsername_variousInputs(String input, String expected) {
        // Given: set the username (the method accepts null)
        appender.setUsername(input);
        // When
        String actual = appender.getUsername();
        // Then
        assertEquals(expected, actual, () -> "After setUsername(" + (input == null ? "null" : "\"" + input + "\"") + "), getUsername() should return " + (expected == null ? "null" : "\"" + expected + "\""));
    }
}