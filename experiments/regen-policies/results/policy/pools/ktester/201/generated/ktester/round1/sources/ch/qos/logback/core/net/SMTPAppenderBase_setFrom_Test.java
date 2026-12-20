package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setFrom_Test {

    /**
     * Instance of a concrete subclass used for the tests.
     */
    private SMTPAppenderBase<Object> appender;

    /**
     * Minimal concrete implementation of the abstract class.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No‑op for testing
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // not needed for this test
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // not needed for this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No‑op for testing
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped and dereferenced after each test.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * Provides the test data for the “setFrom method behavior” group.
     * Each argument consists of:
     *   - an array of values to feed to {@code setFrom} (allows testing multiple calls)
     *   - the expected result from {@code getFrom}
     *   - a description used as the display name of the test case.
     */
    private static Stream<Arguments> provideBehaviorCases() {
        return Stream.of(Arguments.of(new String[] { "john.doe@example.com" }, "john.doe@example.com", "Standard email address should be stored unchanged; getFrom() must return the same string."), Arguments.of(new String[] { "" }, "", "An empty string is a valid value for the 'from' field; getFrom() should return an empty string."), Arguments.of(new String[] { null }, null, "Passing null should set the internal 'from' field to null; getFrom() must return null."), Arguments.of(new String[] { "   " }, "   ", "A string containing only whitespace should be stored as‑is; getFrom() must return the same whitespace string."));
    }

    /**
     * Provides the test data for the “setFrom method edge cases” group.
     */
    private static Stream<Arguments> provideEdgeCaseCases() {
        return Stream.of(Arguments.of(new String[] { "john+doe@example.co.uk" }, "john+doe@example.co.uk", "Email address containing a plus sign should be stored unchanged; getFrom() must return the same string."), Arguments.of(new String[] { "\"John Doe\" <john.doe@example.com>" }, "\"John Doe\" <john.doe@example.com>", "Email address with a display name and angle brackets should be stored as‑is; getFrom() must return the exact string."), Arguments.of(new String[] { "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa@example.com" }, "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa@example.com", "Very long local‑part (100+ characters) should be accepted and returned unchanged."), Arguments.of(new String[] { "john\n.doe@example.com" }, "john\n.doe@example.com", "String containing a newline character is stored without validation; getFrom() must return the same string including the newline."), Arguments.of(new String[] { "john@example.com, jane@example.org" }, "john@example.com, jane@example.org", "Multiple addresses separated by a comma are treated as a single string value; getFrom() must return the exact concatenated string."), Arguments.of(new String[] { "用户@例子.公司" }, "用户@例子.公司", "Unicode characters in the address should be stored unchanged; getFrom() must return the same Unicode string."), // The last case demonstrates overwriting: two successive calls.
        Arguments.of(new String[] { "first@example.com", "second@example.com" }, "second@example.com", "Calling setFrom twice should overwrite the previous value; the final getFrom() must reflect the last call."));
    }

    @Test
    void setFrom_ShouldStoreProvidedValue() {
        // GIVEN
        String expectedFrom = "tester@example.com";
        // WHEN
        appender.setFrom(expectedFrom);
        // THEN
        assertEquals(expectedFrom, appender.getFrom(), "The value set via setFrom should be returned by getFrom");
    }

    @Test
    void setFrom_ShouldAllowNullValue() {
        // GIVEN
        String expectedFrom = null;
        // WHEN
        appender.setFrom(expectedFrom);
        // THEN
        assertNull(appender.getFrom(), "getFrom should return null when setFrom is called with null");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideBehaviorCases")
    void setFrom_Behavior(String[] inputs, String expected, String description) {
        // Apply each setFrom call in order (most cases have a single element)
        for (String value : inputs) {
            appender.setFrom(value);
        }
        // Verify that the final stored value matches the expectation
        assertEquals(expected, appender.getFrom(), description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideEdgeCaseCases")
    void setFrom_EdgeCases(String[] inputs, String expected, String description) {
        // Apply each setFrom call in order – this also covers the overwriting scenario.
        for (String value : inputs) {
            appender.setFrom(value);
        }
        assertEquals(expected, appender.getFrom(), description);
    }
}