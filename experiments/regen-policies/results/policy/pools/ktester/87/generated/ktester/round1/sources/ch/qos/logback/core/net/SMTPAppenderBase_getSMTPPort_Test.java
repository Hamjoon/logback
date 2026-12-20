package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Properties;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import java.util.Map;
import java.util.HashMap;
import jakarta.mail.Session;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getSMTPPort_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass used only for testing the non‑abstract behaviour.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        TestSMTPAppender() {
            // The base class expects a Session; a simple dummy session is sufficient.
            // The protected setSession method expects a javax.mail.Session, but for the
            // purpose of these tests we can omit calling it – the SMTP port logic does
            // not depend on the session being initialised.
        }

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // Return a minimal stub; the concrete type is not used in these tests.
            return new PatternLayoutBase<Object>() {

                @Override
                public String doLayout(Object event) {
                    return toPattern;
                }

                // PatternLayoutBase has an abstract method getDefaultConverterMap()
                @Override
                public Map<String, String> getDefaultConverterMap() {
                    // Return an empty map – sufficient for the tests.
                    return new HashMap<>();
                }
            };
        }

//         @Override
//         protected Layout<Object> makeSubjectLayout(String subjectStr) {
//             return new Layout<Object>() {
// 
//                 @Override
//                 public String doLayout(Object event) {
//                     return subjectStr;
//                 }
// 
//                 @Override
//                 public void start() {
//                 }
// 
//                 @Override
//                 public void stop() {
//                 }
// 
//                 @Override
//                 public boolean isStarted() {
//                     return true;
//                 }
// 
//                 // Layout has an abstract method getContentType()
//                 @Override
//                 public String getContentType() {
//                     // Simple text/plain content type is adequate for testing.
//                     return "text/plain";
//                 }
// 
//                 // Layout also requires file header/footer methods
//                 @Override
//                 public String getFileHeader() {
//                     return null;
//                 }
// 
//                 @Override
//                 public String getFileFooter() {
//                     return null;
//                 }
// 
//                 // Additional abstract methods introduced in newer Logback versions
//                 @Override
//                 public String getPresentationHeader() {
//                     return null;
//                 }
// 
//                 @Override
//                 public String getPresentationFooter() {
//                     return null;
//                 }
//             };
//         }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for test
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

    private static Stream<Arguments> provideSinglePortValues() {
        return Stream.of(Arguments.of(0), Arguments.of(25), Arguments.of(587), Arguments.of(65535), Arguments.of(-1), Arguments.of(Integer.MAX_VALUE));
    }

    private static Stream<Arguments> provideOverridePairs() {
        return Stream.of(Arguments.of(25, 465), Arguments.of(-10, 2525));
    }

    @Test
    void getSMTPPort_returnsDefaultZeroWhenNotSet() {
        // By default, the port is not configured, so the getter should return 0.
        assertEquals(0, appender.getSMTPPort(), "Default SMTP port should be 0 when not configured");
    }

    @Test
    void getSMTPPort_returnsValueSetViaSetSMTPPort() {
        int expectedPort = 2525;
        appender.setSMTPPort(expectedPort);
        assertEquals(expectedPort, appender.getSMTPPort(), "getSMTPPort should return the value supplied to setSMTPPort");
    }

    @Test
    void getSMTPPort_returnsValueSetViaSetSmtpPort() {
        int expectedPort = 587;
        // The base class provides both setters; they delegate to the same field.
        appender.setSmtpPort(expectedPort);
        assertEquals(expectedPort, appender.getSMTPPort(), "getSMTPPort should reflect the value supplied to setSmtpPort");
    }

    @Test
    void getSMTPPort_reflectsLatestChangeWhenPortIsUpdated() {
        appender.setSMTPPort(1025);
        assertEquals(1025, appender.getSMTPPort(), "Initial setSMTPPort value should be returned");
        appender.setSmtpPort(2025);
        assertEquals(2025, appender.getSMTPPort(), "Subsequent call to setSmtpPort should overwrite the previous value");
    }

    @Test
    void getSMTPPort_overrideOrder_SmtpAfterSMTP() {
        // setSMTPPort first, then setSmtpPort – the latter should win.
        appender.setSMTPPort(25);
        appender.setSmtpPort(465);
        assertEquals(465, appender.getSMTPPort(), "Later call to setSmtpPort should override earlier setSMTPPort");
    }

    @Test
    void getSMTPPort_overrideOrder_SMTPAfterSmtp() {
        // setSmtpPort first, then setSMTPPort – the latter should win.
        appender.setSmtpPort(465);
        appender.setSMTPPort(25);
        assertEquals(25, appender.getSMTPPort(), "Later call to setSMTPPort should override earlier setSmtpPort");
    }

    @Test
    void getSMTPPort_multipleOverridesSequence() {
        // setSMTPPort -> setSmtpPort -> setSMTPPort; last call wins.
        appender.setSMTPPort(25);
        appender.setSmtpPort(587);
        appender.setSMTPPort(465);
        assertEquals(465, appender.getSMTPPort(), "The last setter call should determine the returned port");
    }

    @Test
    void getSMTPPort_negativePort() {
        appender.setSMTPPort(-1);
        assertEquals(-1, appender.getSMTPPort(), "Negative ports are accepted and returned as‑is");
    }

    @Test
    void getSMTPPort_zeroPort() {
        appender.setSMTPPort(0);
        assertEquals(0, appender.getSMTPPort(), "Port 0 (any available port) should be reflected");
    }

    @Test
    void getSMTPPort_largePortValue() {
        int largePort = 65535;
        appender.setSMTPPort(largePort);
        assertEquals(largePort, appender.getSMTPPort(), "Maximum TCP/UDP port number should be handled correctly");
    }

    @Test
    void getSMTPPort_maxIntPort() {
        int maxInt = Integer.MAX_VALUE;
        appender.setSMTPPort(maxInt);
        assertEquals(maxInt, appender.getSMTPPort(), "Integer.MAX_VALUE should be stored and returned without overflow");
    }

    @Test
    void getSMTPPort_repeatedSamePort() {
        appender.setSMTPPort(25);
        appender.setSMTPPort(25);
        assertEquals(25, appender.getSMTPPort(), "Repeated setting of the same value should leave it unchanged");
    }

    @Test
    void getSMTPPort_resetToZeroAfterNonZero() {
        appender.setSMTPPort(25);
        appender.setSMTPPort(0);
        assertEquals(0, appender.getSMTPPort(), "A later set to 0 should reset the stored port");
    }

    @Test
    void getSMTPPort_positiveAfterNegative() {
        appender.setSMTPPort(-10);
        appender.setSMTPPort(2525);
        assertEquals(2525, appender.getSMTPPort(), "A positive value set after a negative one should be the final result");
    }

    @Test
    void getSMTPPort_defaultAfterStartStop() {
        // start and stop without configuring a port; default (0) must be returned.
        appender.start();
        appender.stop();
        assertEquals(0, appender.getSMTPPort(), "Default port should be 0 after start/stop cycle when not configured");
    }

    @Test
    void getSMTPPort_setSmtpPortAfterStart() {
        appender.start();
        appender.setSmtpPort(2525);
        assertEquals(2525, appender.getSMTPPort(), "Port set after start() should be reflected by getSMTPPort");
    }

    @ParameterizedTest(name = "[{index}] setSMTPPort({0}) → getSMTPPort() = {0}")
    @MethodSource("provideSinglePortValues")
    void getSMTPPort_parameterizedSinglePort(int port) {
        appender.setSMTPPort(port);
        assertEquals(port, appender.getSMTPPort(), "Parameterized test: getter must return the value set via setSMTPPort");
    }

    @ParameterizedTest(name = "[{index}] setSMTPPort({0}) then setSmtpPort({1}) → getSMTPPort() = {1}")
    @MethodSource("provideOverridePairs")
    void getSMTPPort_parameterizedOverrideOrder(int firstPort, int secondPort) {
        appender.setSMTPPort(firstPort);
        appender.setSmtpPort(secondPort);
        assertEquals(secondPort, appender.getSMTPPort(), "Later setter (setSmtpPort) should override earlier setSMTPPort");
    }
}