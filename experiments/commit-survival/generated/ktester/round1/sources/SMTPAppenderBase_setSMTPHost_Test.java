package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setSMTPHost_Test {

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
            // no‑op for this test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // returning null is acceptable because the method is never invoked in this test
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // returning null is acceptable because the method is never invoked in this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for this test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance before each test.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies a stream of valid host strings and the expected return values.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideValidHostValues() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of("mail.example.com", "mail.example.com"), org.junit.jupiter.params.provider.Arguments.of("", ""), org.junit.jupiter.params.provider.Arguments.of("  smtp.example.org  ", "  smtp.example.org  "), org.junit.jupiter.params.provider.Arguments.of(// 256‑character string
        "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"));
    }

    @Test
    void setSMTPHost_shouldDelegateTo_setSmtpHost_andUpdateState() {
        // GIVEN
        String expectedHost = "mail.example.com";
        // WHEN
        appender.setSMTPHost(expectedHost);
        // THEN
        // The public getter {@code getSMTPHost()} is defined in the superclass and
        // should return the value that was set via the delegating method.
        assertEquals(expectedHost, appender.getSMTPHost(), "setSMTPHost should store the provided host name");
        // The legacy getter {@code getSmtpHost()} must also reflect the same value.
        assertEquals(expectedHost, appender.getSmtpHost(), "Legacy getter getSmtpHost should return the same value");
    }

    @Test
    void setSMTPHost_withNull_shouldStoreNull() {
        // GIVEN
        String expectedHost = null;
        // WHEN
        appender.setSMTPHost(expectedHost);
        // THEN
        assertNull(appender.getSMTPHost(), "Setting a null host should result in a null value from getSMTPHost");
        assertNull(appender.getSmtpHost(), "Setting a null host should result in a null value from getSmtpHost");
    }

    /**
     * Normal, non‑empty host name should be stored and returned by both getters.
     */
    @Test
    void setSMTPHost_shouldStoreNormalHost() {
        // GIVEN
        String expectedHost = "mail.example.com";
        // WHEN
        appender.setSMTPHost(expectedHost);
        // THEN
        assertEquals(expectedHost, appender.getSMTPHost(), "setSMTPHost should store the provided host name");
        assertEquals(expectedHost, appender.getSmtpHost(), "Legacy getter getSmtpHost should return the same value");
    }

    /**
     * Empty string is a valid value – the setter must accept it unchanged.
     */
    @Test
    void setSMTPHost_withEmptyString_shouldStoreEmpty() {
        // GIVEN
        String expectedHost = "";
        // WHEN
        appender.setSMTPHost(expectedHost);
        // THEN
        assertEquals(expectedHost, appender.getSMTPHost(), "Empty string should be stored unchanged");
        assertEquals(expectedHost, appender.getSmtpHost(), "Legacy getter should also return the empty string");
    }

    /**
     * Whitespace surrounding the host name must be preserved (no implicit trimming).
     */
    @Test
    void setSMTPHost_withWhitespace_shouldPreserveSpaces() {
        // GIVEN
        String expectedHost = "  smtp.example.org  ";
        // WHEN
        appender.setSMTPHost(expectedHost);
        // THEN
        assertEquals(expectedHost, appender.getSMTPHost(), "Leading/trailing whitespace must be preserved");
        assertEquals(expectedHost, appender.getSmtpHost(), "Legacy getter must preserve whitespace as well");
    }

    /**
     * Very long host names (256+ characters) must be stored without truncation.
     */
    @Test
    void setSMTPHost_withVeryLongString_shouldStoreUnchanged() {
        // GIVEN a 300‑character long string consisting of 'a'
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 300; i++) {
            sb.append('a');
        }
        String expectedHost = sb.toString();
        // WHEN
        appender.setSMTPHost(expectedHost);
        // THEN
        assertEquals(expectedHost, appender.getSMTPHost(), "Long host name should be stored unchanged");
        assertEquals(expectedHost, appender.getSmtpHost(), "Legacy getter should also return the long host name");
    }

    /**
     * Passing {@code null} is not allowed – the underlying {@code setSmtpHost}
     * is expected to throw a {@link NullPointerException}.
     */
    @Test
    void setSMTPHost_withNull_shouldThrowNullPointerException() {
        // GIVEN
        String nullHost = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.setSMTPHost(nullHost), "Calling setSMTPHost(null) should throw NullPointerException");
    }

    /**
     * Parameterized test covering the edge‑case inputs that do not throw exceptions.
     * This demonstrates an alternative style; the above dedicated tests remain for
     * clarity and explicit documentation.
     */
    @ParameterizedTest
    @MethodSource("provideValidHostValues")
    void setSMTPHost_parameterized_validValues(String input, String expected) {
        // WHEN
        appender.setSMTPHost(input);
        // THEN
        assertEquals(expected, appender.getSMTPHost(), "getSMTPHost should return the exact value that was set");
        assertEquals(expected, appender.getSmtpHost(), "Legacy getter should return the same value");
    }
}