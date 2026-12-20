package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;

class SMTPAppenderBase_getUsername_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete implementation of the abstract SMTPAppenderBase used only for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No‑op for test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // Returning null is acceptable for the purpose of this test
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // Returning null is acceptable for the purpose of this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        appender = null;
    }

    /**
     * Provides a stream of arguments for {@link #testGetUsername_variousValues}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>a description (used only for the test name)</li>
     *   <li>the value passed to {@code setUsername}</li>
     *   <li>the expected value returned by {@code getUsername}</li>
     * </ul>
     */
    private static Stream<Arguments> usernameProvider() {
        return Stream.of(Arguments.of("Default (no set) -> null", null, null), Arguments.of("Set to regular email", "user@example.com", "user@example.com"), Arguments.of("Set to empty string", "", ""), Arguments.of("Set to explicit null", null, null), Arguments.of("Set to whitespace only", "   ", "   "), Arguments.of("Set to special‑character email", "user!#$%&'*+^_`{|}~@example.com", "user!#$%&'*+^_`{|}~@example.com"), Arguments.of("Set to Unicode email", "用户@例子.公司", "用户@例子.公司"), Arguments.of("Set to very long username", "aVeryLongUsernameThatExceedsTypicalLengthsAndContainsNumbers1234567890", "aVeryLongUsernameThatExceedsTypicalLengthsAndContainsNumbers1234567890"));
    }

    @Test
    void getUsername_returnsNullWhenNotSet() {
        // By default the username field is null
        assertNull(appender.getUsername(), "Expected username to be null before it is set");
    }

    @Test
    void getUsername_returnsValuePreviouslySetViaSetter() {
        // Arrange
        String expected = "testUser@example.com";
        appender.setUsername(expected);
        // Act
        String actual = appender.getUsername();
        // Assert
        assertEquals(expected, actual, "getUsername() should return the value that was set via setUsername()");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("usernameProvider")
    void testGetUsername_variousValues(String description, String usernameToSet, String expected) {
        // Arrange: set the username if a value is provided (null is also a valid set)
        appender.setUsername(usernameToSet);
        // Act
        String actual = appender.getUsername();
        // Assert
        assertEquals(expected, actual, () -> "Failed case: " + description + " – expected [" + expected + "] but got [" + actual + "]");
    }

    /**
     * Specific test for the scenario where {@code setUsername} is called multiple
     * times. The last call should win.
     */
    @Test
    void testGetUsername_multipleSetCalls_LastValueWins() {
        // First set
        appender.setUsername("first@example.com");
        // Overwrite with second value
        appender.setUsername("second@example.com");
        // Act
        String actual = appender.getUsername();
        // Assert
        assertEquals("second@example.com", actual, "When setUsername is called multiple times, getUsername() must return the most recent value");
    }
}