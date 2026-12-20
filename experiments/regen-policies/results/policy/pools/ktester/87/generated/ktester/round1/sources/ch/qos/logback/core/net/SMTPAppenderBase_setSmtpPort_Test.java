package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import jakarta.mail.internet.InternetAddress;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.CyclicBufferTracker;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setSmtpPort_Test {

    private TestSMTPAppender appender;

    /**
     * A tiny concrete implementation of {@link SMTPAppenderBase} used only for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // no‑op for the test
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // not needed for this test
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // not needed for this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // no‑op for the test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test (good practice for AppenderBase subclasses).
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Parameter source for the first group of test cases (named {@code setSmtpPort} in the JSON).
     * Each argument consists of:
     * <ul>
     *   <li>an {@code int[]} describing the sequence of calls to {@code setSmtpPort}</li>
     *   <li>the {@code int} expected value returned by both getters after the calls</li>
     * </ul>
     */
    static Stream<Arguments> setSmtpPortProvider() {
        return Stream.of(arguments(new int[] { 25 }, 25), arguments(new int[] { 0 }, 0), arguments(new int[] { -1 }, -1), arguments(new int[] { 65535 }, 65535), arguments(new int[] { Integer.MAX_VALUE }, Integer.MAX_VALUE));
    }

    /**
     * Parameter source for the second group of test cases (named {@code setSmtpPort_additional} in the JSON).
     */
    static Stream<Arguments> setSmtpPortAdditionalProvider() {
        return Stream.of(// smallest positive port
        arguments(new int[] { 1 }, 1), // common non‑privileged port
        arguments(new int[] { 1024 }, 1024), // Integer.MIN_VALUE edge case
        arguments(new int[] { Integer.MIN_VALUE }, Integer.MIN_VALUE), // two successive calls, last one should win
        arguments(new int[] { 587, 465 }, 465), // same value twice – result unchanged
        arguments(new int[] { 25, 25 }, 25), // verify alternative getter after a single call
        arguments(new int[] { 2525 }, 2525));
    }

    @Test
    void setSmtpPort_assignsValueThatCanBeReadBack() {
        // given
        int expectedPort = 587;
        // when
        appender.setSmtpPort(expectedPort);
        // then
        assertEquals(expectedPort, appender.getSMTPPort(), "SMTP port set via setSmtpPort should be returned by getSMTPPort");
        // The class also exposes getSmtpPort() (lower‑case 'p'), verify it as well.
        assertEquals(expectedPort, appender.getSmtpPort(), "SMTP port set via setSmtpPort should be returned by getSmtpPort");
    }

    @Test
    void setSmtpPort_allowsZeroAndNegativeValues() {
        // given
        int[] edgeValues = { 0, -1, -25 };
        for (int port : edgeValues) {
            // when
            appender.setSmtpPort(port);
            // then
            assertEquals(port, appender.getSMTPPort(), "SMTP port should be set to the provided value even if it is zero or negative");
        }
    }

    @ParameterizedTest(name = "[{index}] setSmtpPort sequence {0} => expected {1}")
    @MethodSource("setSmtpPortProvider")
    void setSmtpPort_groupSetSmtpPort(int[] ports, int expected) {
        // Apply each port value in order, mimicking successive calls.
        for (int p : ports) {
            appender.setSmtpPort(p);
        }
        // Verify both getters expose the final stored value.
        assertEquals(expected, appender.getSmtpPort(), "getSmtpPort should return the last value set");
        assertEquals(expected, appender.getSMTPPort(), "getSMTPPort should return the same value as getSmtpPort");
    }

    @ParameterizedTest(name = "[{index}] setSmtpPort (additional) sequence {0} => expected {1}")
    @MethodSource("setSmtpPortAdditionalProvider")
    void setSmtpPort_groupSetSmtpPortAdditional(int[] ports, int expected) {
        for (int p : ports) {
            appender.setSmtpPort(p);
        }
        // Both getters must be in sync.
        assertEquals(expected, appender.getSmtpPort(), "getSmtpPort should reflect the final value after the sequence");
        assertEquals(expected, appender.getSMTPPort(), "getSMTPPort should reflect the same final value");
    }
}