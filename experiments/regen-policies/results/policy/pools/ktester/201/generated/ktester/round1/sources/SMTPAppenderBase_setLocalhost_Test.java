package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import jakarta.mail.internet.MimeMessage;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setLocalhost_Test {

    /**
     * Instance of a concrete {@code SMTPAppenderBase} used in the tests.
     */
    private TestSMTPAppender appender;

    /**
     * Simple concrete implementation of {@code SMTPAppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            // not relevant for the setter test
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // return a dummy layout – not used in the test
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // return a dummy layout – not used in the test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op
        }

        @Override
        protected void updateMimeMsg(MimeMessage mimeMsg, CyclicBuffer<Object> cb, Object lastEventObject) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender (if it were started) to release any
        // resources. Here it is just a safety net.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * Supplies the different input/expected pairs for the parameterized test above.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideLocalhostValues() {
        return Stream.of(// typical hostname
        org.junit.jupiter.params.provider.Arguments.of("mail.example.com", "mail.example.com"), // empty string
        org.junit.jupiter.params.provider.Arguments.of("", ""), // null value
        org.junit.jupiter.params.provider.Arguments.of(null, null), // whitespace‑only string (no trimming)
        org.junit.jupiter.params.provider.Arguments.of("   ", "   "));
    }

    @Test
    void setLocalhost_assignsValueCorrectly() {
        // GIVEN
        String expectedLocalhost = "mail.example.org";
        // WHEN
        appender.setLocalhost(expectedLocalhost);
        // THEN
        assertEquals(expectedLocalhost, appender.getLocalhost(), "The localhost value set via setLocalhost should be returned by getLocalhost");
    }

    @Test
    void setLocalhost_allowsNullValue() {
        // GIVEN
        String expectedLocalhost = null;
        // WHEN
        appender.setLocalhost(expectedLocalhost);
        // THEN
        assertNull(appender.getLocalhost(), "Setting localhost to null should result in a null value from getLocalhost");
    }

    @Test
    void setLocalhost_allowsEmptyString() {
        // GIVEN
        String expectedLocalhost = "";
        // WHEN
        appender.setLocalhost(expectedLocalhost);
        // THEN
        assertEquals(expectedLocalhost, appender.getLocalhost(), "An empty string should be stored and returned unchanged");
    }

    /**
     * Parameterized test that verifies {@link SMTPAppenderBase#setLocalhost(String)}
     * stores the value exactly as provided, regardless of its content.
     *
     * The test data covers:
     * <ul>
     *   <li>Typical hostname</li>
     *   <li>Empty string</li>
     *   <li>Null value</li>
     *   <li>Whitespace‑only string</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] localhost=''{0}'' → expected=''{1}''")
    @MethodSource("provideLocalhostValues")
    void setLocalhost_storesValueExactly(String input, String expected) {
        // WHEN
        appender.setLocalhost(input);
        // THEN
        assertEquals(expected, appender.getLocalhost(), () -> "After setLocalhost(\"" + input + "\") the getter should return " + (expected == null ? "null" : "'" + expected + "'"));
    }

    /**
     * Verifies that a later call to {@code setLocalhost} overwrites the previous value.
     * This mirrors the “Multiple calls” scenario from the supplied JSON test cases.
     */
    @Test
    void setLocalhost_multipleCalls_lastValueWins() {
        // GIVEN – first value
        appender.setLocalhost("mail.example.com");
        // WHEN – second value
        appender.setLocalhost("mail2.example.org");
        // THEN – the getter should reflect the last assignment
        assertEquals("mail2.example.org", appender.getLocalhost(), "The last call to setLocalhost should overwrite any previous value");
    }
}