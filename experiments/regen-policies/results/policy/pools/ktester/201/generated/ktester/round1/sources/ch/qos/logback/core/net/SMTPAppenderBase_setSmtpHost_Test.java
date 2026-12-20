package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setSmtpHost_Test {

    private TestSMTPAppender appender;

    /**
     * A tiny concrete subclass of {@link SMTPAppenderBase} used only for testing.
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
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies the data for {@link #setSmtpHost_handlesVariousInputs(String, String)}.
     */
    private static Stream<Arguments> smtpHostProvider() {
        // an empty string
        Arguments empty = Arguments.of("", "empty string");
        // whitespace only (three spaces)
        Arguments spaces = Arguments.of("   ", "three space characters");
        // control character (newline inside the string)
        Arguments newline = Arguments.of("mail\nexample.com", "newline character inside host");
        // a string with many special characters
        Arguments specials = Arguments.of("!@#$%^&*()_+-=[]{}|;':,.<>/?", "special‑character string");
        // a very long string (10 000 'a' characters)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        Arguments longString = Arguments.of(sb.toString(), "very long host (10 000 characters)");
        // null is also an interesting case – it is already covered by a dedicated test,
        // but including it here demonstrates that the method tolerates it in a
        // parameterised context as well.
        Arguments nullValue = Arguments.of(null, "null value");
        return Stream.of(empty, spaces, newline, specials, longString, nullValue);
    }

    @Test
    void setSmtpHost_assignsValue_correctly() {
        // given
        String expectedHost = "mail.example.com";
        // when
        appender.setSmtpHost(expectedHost);
        // then
        assertEquals(expectedHost, appender.getSmtpHost(), "getSmtpHost() should return the value supplied to setSmtpHost()");
        // The class also exposes getSMTPHost(); both should be consistent.
        assertEquals(expectedHost, appender.getSMTPHost(), "getSMTPHost() should return the same value as getSmtpHost()");
    }

    @Test
    void setSmtpHost_allowsNullValue() {
        // given
        String expectedHost = null;
        // when
        appender.setSmtpHost(expectedHost);
        // then
        assertNull(appender.getSmtpHost(), "getSmtpHost() should return null when setSmtpHost(null) is called");
        assertNull(appender.getSMTPHost(), "getSMTPHost() should also return null after setting a null host");
    }

    /**
     * Parameterised test that checks a variety of edge‑case inputs.
     * Each argument is a pair {@code (smtpHost, description)}; the description
     * is only used for the test name.
     */
    @ParameterizedTest(name = "{index} => smtpHost=''{0}'' ({1})")
    @MethodSource("smtpHostProvider")
    void setSmtpHost_handlesVariousInputs(String smtpHost, String _description) {
        // when
        appender.setSmtpHost(smtpHost);
        // then
        assertEquals(smtpHost, appender.getSmtpHost(), "Getter should return the exact value that was set");
        assertEquals(smtpHost, appender.getSMTPHost(), "Both getters must stay in sync");
    }
}