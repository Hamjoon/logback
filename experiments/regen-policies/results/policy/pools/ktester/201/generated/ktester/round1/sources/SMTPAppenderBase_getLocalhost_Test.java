package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;

class SMTPAppenderBase_getLocalhost_Test {

    private TestSMTPAppender appender;

    /**
     * Minimal concrete implementation used only for testing the base class.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op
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
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        appender.stop();
    }

    /**
     * Supplies the combinations of input values and expected outcomes for the
     * {@link #getLocalhost_behaviourAfterSet(String, String)} test.
     */
    private static java.util.stream.Stream<Arguments> provideLocalhostValues() {
        return java.util.stream.Stream.of(// normal non‑null value
        Arguments.of("mail.example.com", "mail.example.com"), // explicit null clears the field
        Arguments.of(null, null));
    }

    @Test
    void getLocalhost_returnsNullWhenNotSet() {
        // When: the getter is invoked on a freshly created appender
        String result = appender.getLocalhost();
        // Then: the result must be null
        assertNull(result, "Expected localhost to be null when not configured");
    }

    @Test
    void getLocalhost_returnsValueAfterSet() {
        // Given:
        String expected = "my-host.local";
        appender.setLocalhost(expected);
        // When:
        String actual = appender.getLocalhost();
        // Then:
        assertEquals(expected, actual, "Getter should return the value set via setLocalhost");
    }

    @Test
    void getLocalhost_canBeChangedMultipleTimes() {
        // First assignment
        String first = "first.host";
        appender.setLocalhost(first);
        assertEquals(first, appender.getLocalhost(), "Getter should return the first value after first set");
        // Second assignment
        String second = "second.host";
        appender.setLocalhost(second);
        assertEquals(second, appender.getLocalhost(), "Getter should reflect the most recent set value");
    }

    /**
     * Parameterized test covering:
     * <ul>
     *   <li>setting a non‑null value and reading it back</li>
     *   <li>explicitly clearing the value by passing {@code null}</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] setLocalhost({0}) → expected getLocalhost() = {1}")
    @MethodSource("provideLocalhostValues")
    void getLocalhost_behaviourAfterSet(String setValue, String expected) {
        // Given: a specific value (may be null) is set via the setter
        appender.setLocalhost(setValue);
        // When: the getter is called
        String actual = appender.getLocalhost();
        // Then: the getter must return the expected value
        assertEquals(expected, actual, () -> "Getter should return the value set via setLocalhost; set value = " + setValue);
    }
}