package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setSmtpPort_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass used only for testing the abstract base class.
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
            // Not needed for this test
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // Not needed for this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No‑op for test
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
            appender = null;
        }
    }

    /**
     * Provides typical, edge‑case and extreme port numbers.
     */
    private static Stream<Arguments> typicalAndExtremePorts() {
        return Stream.of(Arguments.of(25, "typical SMTP port"), Arguments.of(587, "STARTTLS port"), Arguments.of(0, "edge case zero"), Arguments.of(-1, "negative port (invalid but accepted)"), Arguments.of(65535, "maximum 16‑bit port"), Arguments.of(Integer.MAX_VALUE, "Integer.MAX_VALUE"), Arguments.of(Integer.MIN_VALUE, "Integer.MIN_VALUE"), Arguments.of(465, "SSL SMTP port"), Arguments.of(2525, "non‑standard but common port"));
    }

    @Test
    void setSmtpPort_assignsPortCorrectly() {
        // GIVEN
        final int expectedPort = 2525;
        // WHEN
        appender.setSmtpPort(expectedPort);
        // THEN
        assertEquals(expectedPort, appender.getSmtpPort(), "SMTP port should be set to the value passed to setSmtpPort");
    }

    @Test
    void setSMTPPort_delegatesToSetSmtpPort() {
        // GIVEN
        final int expectedPort = 587;
        // WHEN
        // public API that forwards to setSmtpPort
        appender.setSMTPPort(expectedPort);
        // THEN
        assertEquals(expectedPort, appender.getSMTPPort(), "setSMTPPort should delegate to setSmtpPort and affect getSMTPPort");
    }

    @ParameterizedTest(name = "[{index}] setSmtpPort({0}) – {2}")
    @MethodSource("typicalAndExtremePorts")
    void setSmtpPort_variousValues(int port, String description) {
        // WHEN
        appender.setSmtpPort(port);
        // THEN
        assertEquals(port, appender.getSmtpPort(), () -> "After setSmtpPort(" + port + "), getSmtpPort() should return the same value");
    }

    /**
     * Tests that a second call overwrites the first value.
     */
    @Test
    void setSmtpPort_multipleAssignments_lastOneWins() {
        // GIVEN
        final int firstPort = 1025;
        final int secondPort = 2025;
        // WHEN
        appender.setSmtpPort(firstPort);
        appender.setSmtpPort(secondPort);
        // THEN
        assertEquals(secondPort, appender.getSmtpPort(), "The last call to setSmtpPort should determine the stored value");
    }

    /**
     * Verifies that both getter variants are consistent after using the
     * protected setter.
     */
    @Test
    void setSmtpPort_consistencyBetweenGetters() {
        // GIVEN
        final int expectedPort = 2526;
        // WHEN
        appender.setSmtpPort(expectedPort);
        // THEN
        assertAll("Both getters should reflect the same internal field", () -> assertEquals(expectedPort, appender.getSmtpPort(), "getSmtpPort() should return the value set via setSmtpPort"), () -> assertEquals(expectedPort, appender.getSMTPPort(), "getSMTPPort() should return the same value as getSmtpPort"));
    }
}