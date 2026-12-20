package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.util.List;
import java.util.ArrayList;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setUsername_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete test implementation of the abstract class.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for testing
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // not needed for these tests
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // not needed for these tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for testing
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped in case a test triggers start/stop logic.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies all test cases defined in the JSON document.
     *
     * <p>Each {@code Arguments} instance contains:
     * <ul>
     *   <li>a {@code List<String>} representing the sequence of calls to {@code setUsername}</li>
     *   <li>the expected final username string (or {@code null})</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> usernameProvider() {
        List<Arguments> args = new ArrayList<>();
        // ---- group: setUsername tests ----
        args.add(Arguments.of(List.of("john.doe@example.com"), "john.doe@example.com"));
        args.add(Arguments.of(List.of((String) null), null));
        args.add(Arguments.of(List.of(""), ""));
        args.add(Arguments.of(List.of("  alice  "), "  alice  "));
        // non‑breaking space
        args.add(Arguments.of(List.of("user\u00A0name"), "user\u00A0name"));
        // ---- group: setUsername edge cases ----
        // Very long username (10,000 'a' characters)
        String longUsername = "a".repeat(10_000);
        args.add(Arguments.of(List.of(longUsername), longUsername));
        // Username with many RFC‑5322 special characters
        args.add(Arguments.of(List.of("!#$%&'*+/=?^_`{|}~-user@example.com"), "!#$%&'*+/=?^_`{|}~-user@example.com"));
        // Username containing a newline character
        args.add(Arguments.of(List.of("user\nname@example.com"), "user\nname@example.com"));
        // Username containing a tab character
        args.add(Arguments.of(List.of("user\tname@example.com"), "user\tname@example.com"));
        // Username composed solely of emojis (Unicode surrogate pairs)
        args.add(Arguments.of(List.of("😀🚀🧪"), "😀🚀🧪"));
        // Username consisting only of spaces
        args.add(Arguments.of(List.of("   "), "   "));
        // The following two cases involve multiple assignments; they are also
        // covered by the parameterized test but are kept here for clarity.
        // (1) Overwrite with a second value
        args.add(Arguments.of(List.of("first", "second"), "second"));
        // (2) Null first, then a non‑null value
        args.add(Arguments.of(List.of(null, "restoredUser"), "restoredUser"));
        return args.stream();
    }

    @Test
    void setUsername_assignsProvidedValue() {
        // given
        String expectedUser = "alice@example.com";
        // when
        appender.setUsername(expectedUser);
        // then
        assertEquals(expectedUser, appender.getUsername(), "The username set via setUsername should be returned by getUsername");
    }

    @Test
    void setUsername_allowsNullValue() {
        // when
        appender.setUsername(null);
        // then
        assertNull(appender.getUsername(), "getUsername should return null after setUsername(null) is called");
    }

    /**
     * Verifies that {@code setUsername} stores exactly the value supplied,
     * regardless of its content (null, empty, whitespace, Unicode, etc.).
     *
     * @param inputs   a list of usernames to set in order; the last element
     *                 determines the expected final state.
     * @param expected the value that {@code getUsername()} should return after
     *                 all assignments.
     */
    @ParameterizedTest(name = "{index}: setUsername sequence {0} → expected \"{1}\"")
    @MethodSource("usernameProvider")
    void setUsername_variousScenarios(List<String> inputs, String expected) {
        // Apply each username in the provided order.
        for (String u : inputs) {
            appender.setUsername(u);
        }
        // Verify the final stored value matches expectation.
        assertEquals(expected, appender.getUsername(), "After the sequence of setUsername calls, getUsername should return the last assigned value");
    }

    @Test
    void setUsername_overwritesPreviousValue() {
        // given
        appender.setUsername("first");
        // when
        appender.setUsername("second");
        // then
        assertEquals("second", appender.getUsername(), "The most recent username should overwrite the previous one");
    }

    @Test
    void setUsername_nullThenNonNull_restoresValue() {
        // when
        appender.setUsername(null);
        appender.setUsername("restoredUser");
        // then
        assertEquals("restoredUser", appender.getUsername(), "A null assignment should not prevent a later non‑null value from being stored");
    }
}