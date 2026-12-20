package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.OptionHelper;
import jakarta.mail.Session;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getSmtpPort_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass used only for testing the non‑abstract behaviour.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(ch.qos.logback.core.helpers.CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for test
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
        protected void subAppend(ch.qos.logback.core.helpers.CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in larger suites.
        appender = null;
    }

    private static Stream<Arguments> providePortsForSetSmtpPort() {
        return Stream.of(// typical non‑default port
        Arguments.of(587), // zero – edge case
        Arguments.of(0), // negative value
        Arguments.of(-25), // maximum int value
        Arguments.of(Integer.MAX_VALUE));
    }

    private static Stream<Arguments> providePortsForSetSMTPPort() {
        return Stream.of(// typical non‑default port (different from setSmtpPort test)
        Arguments.of(2525), // zero – edge case
        Arguments.of(0), // negative value
        Arguments.of(-25), // maximum int value
        Arguments.of(Integer.MAX_VALUE));
    }

    @Test
    @DisplayName("Default SMTP port should be 25")
    void defaultSmtpPortIsTwentyFive() {
        // given – a freshly constructed appender (setupBeforeEach)
        // when
        int port = appender.getSmtpPort();
        // then
        assertEquals(25, port, "The default SMTP port must be 25");
    }

    @Test
    @DisplayName("Setter should change the SMTP port returned by getter")
    void setSmtpPortChangesReturnedValue() {
        // given
        int newPort = 587;
        // when
        appender.setSmtpPort(newPort);
        int returnedPort = appender.getSmtpPort();
        // then
        assertEquals(newPort, returnedPort, "getSmtpPort() must return the value supplied via setSmtpPort()");
    }

    @ParameterizedTest(name = "[{index}] setSMTPPort({0}) → getSmtpPort() = {0}")
    @MethodSource("providePortsForSetSMTPPort")
    @DisplayName("setSMTPPort should store the supplied value")
    void setSMTPPortChangesReturnedValue(int port) {
        // when
        appender.setSMTPPort(port);
        // then
        assertEquals(port, appender.getSmtpPort(), "getSmtpPort() must reflect the value supplied via setSMTPPort()");
    }

    @Test
    @DisplayName("Later setter call overwrites previous SMTP port configuration")
    void overwritePreviousSetting() {
        // given – first configuration
        appender.setSmtpPort(2525);
        // when – second configuration using the synonym setter
        appender.setSMTPPort(465);
        // then – the last call wins
        assertEquals(465, appender.getSmtpPort(), "The last setter invocation should determine the value returned by getSmtpPort()");
    }
}