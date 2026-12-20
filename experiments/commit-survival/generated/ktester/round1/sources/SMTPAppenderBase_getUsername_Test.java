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

    private TestSMTPAppender appender;

    /**
     * Minimal concrete implementation of the abstract {@code SMTPAppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No‑op for testing getter
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // Not needed for these tests
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // Not needed for these tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No‑op for testing getter
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies the different input‑output pairs for the parameterized test.
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>the value passed to {@code setUsername}</li>
     *   <li>the expected value returned by {@code getUsername}</li>
     *   <li>a human‑readable description used as the test name</li>
     * </ul>
     */
    private static Stream<Arguments> usernameProvider() {
        return Stream.of(Arguments.of(null, null, "Calling setUsername(null) should store a null value; getUsername() must return null."), Arguments.of("user@example.com", "user@example.com", "After calling setUsername(\"user@example.com\"), getUsername() must return the exact value that was set."), Arguments.of("", "", "Setting the username to an empty string should be reflected by getUsername() returning an empty string."), Arguments.of("   ", "   ", "Whitespace‑only usernames are allowed; getUsername() should return the whitespace string unchanged."), Arguments.of("usérñämé-123_!@#", "usérñämé-123_!@#", "Username containing Unicode characters and special symbols should be returned exactly as set."));
    }

    @Test
    @DisplayName("getUsername() returns null when username has not been set")
    void getUsername_ReturnsNull_ByDefault() {
        // Given: a freshly created appender with no username set
        // When
        String result = appender.getUsername();
        // Then
        assertNull(result, "Username should be null before it is set");
    }

    @Test
    @DisplayName("getUsername() returns the value set via setUsername()")
    void getUsername_ReturnsSetValue() {
        // Given
        String expected = "testUser@example.com";
        appender.setUsername(expected);
        // When
        String actual = appender.getUsername();
        // Then
        assertEquals(expected, actual, "Username getter should return the value set by the setter");
    }

    @Test
    @DisplayName("getUsername() correctly returns an empty string when set to empty")
    void getUsername_ReturnsEmptyStringWhenSetToEmpty() {
        // Given
        String expected = "";
        appender.setUsername(expected);
        // When
        String actual = appender.getUsername();
        // Then
        assertEquals(expected, actual, "Username getter should return an empty string when that is set");
    }

    /**
     * Parameterized test that covers all scenarios where {@code setUsername}
     * is called with a specific value (including {@code null}) and verifies that
     * {@code getUsername()} returns exactly the same value.
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("usernameProvider")
    @DisplayName("getUsername() returns the value set via setUsername()")
    void getUsername_ReturnsSetValue_Parameterized(String setValue, String expected, String description) {
        // Given
        appender.setUsername(setValue);
        // When
        String actual = appender.getUsername();
        // Then
        assertEquals(expected, actual, description);
    }
}