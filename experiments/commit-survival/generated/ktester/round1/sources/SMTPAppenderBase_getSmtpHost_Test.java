package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getSmtpHost_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete test implementation of the abstract {@code SMTPAppenderBase}.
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
        // Ensure the appender is stopped after each test (good practice for AppenderBase subclasses).
        if (appender != null) {
            appender.stop();
        }
    }

    private static Stream<Arguments> singleAssignmentProvider() {
        return Stream.of(// regular values
        Arguments.of("setSmtpHost", "mail.example.com"), Arguments.of("setSMTPHost", "smtp.example.org"), // empty string
        Arguments.of("setSmtpHost", ""), // whitespace‑only string
        Arguments.of("setSMTPHost", "   "), // special characters
        Arguments.of("setSmtpHost", "host-with-special-!@#$%^&*()_+=-`~.com"), // Unicode characters
        Arguments.of("setSMTPHost", "unicode-ホスト.example.com"), // very long host (1024 'a's prefixed with "longhost-")
        Arguments.of("setSmtpHost", "longhost-" + "a".repeat(1024)), // host containing newline characters
        Arguments.of("setSmtpHost", "host\nwith\r\nnewlines.com"), // leading and trailing whitespace
        Arguments.of("setSMTPHost", "  leading-and-trailing  "), // explicit null assignment
        Arguments.of("setSmtpHost", null));
    }

    @Test
    void getSmtpHost_ReturnsNull_WhenNeverSet() {
        // Given: a newly created appender with no SMTP host configured
        // When:
        String host = appender.getSmtpHost();
        // Then:
        assertNull(host, "SMTP host should be null when it has not been set");
    }

    @Test
    void getSmtpHost_ReturnsValue_SetViaSetSmtpHost() {
        // Given:
        String expectedHost = "smtp.example.com";
        appender.setSmtpHost(expectedHost);
        // When:
        String actualHost = appender.getSmtpHost();
        // Then:
        assertEquals(expectedHost, actualHost, "SMTP host should match the value set via setSmtpHost");
    }

    @Test
    void getSmtpHost_ReturnsValue_SetViaSetSMTPHost() {
        // Given:
        String expectedHost = "mail.example.org";
        // alternative setter name
        appender.setSMTPHost(expectedHost);
        // When:
        String actualHost = appender.getSmtpHost();
        // Then:
        assertEquals(expectedHost, actualHost, "SMTP host should match the value set via setSMTPHost");
    }

    @ParameterizedTest(name = "[{index}] set via {0} -> expected \"{1}\"")
    @MethodSource("singleAssignmentProvider")
    void getSmtpHost_SingleAssignment(String setterMethod, String value) {
        // Given:
        if ("setSmtpHost".equals(setterMethod)) {
            appender.setSmtpHost(value);
        } else {
            appender.setSMTPHost(value);
        }
        // When:
        String actual = appender.getSmtpHost();
        // Then:
        assertEquals(value, actual, () -> String.format("Getter should return the value set via %s", setterMethod));
    }

    @Test
    void getSmtpHost_LastAssignmentWins_MixedSetters() {
        // Sequence: setSmtpHost -> setSMTPHost -> setSmtpHost
        appender.setSmtpHost("first.host.com");
        appender.setSMTPHost("second.host.com");
        appender.setSmtpHost("final.host.com");
        String actual = appender.getSmtpHost();
        assertEquals("final.host.com", actual, "Getter should reflect the last assignment regardless of which setter was used");
    }

    @Test
    void getSmtpHost_LastAssignmentWins_NullOverrides() {
        // Set a non‑null value first, then null via the alternate setter.
        appender.setSmtpHost("non.null.host");
        appender.setSMTPHost(null);
        assertNull(appender.getSmtpHost(), "Getter should return null after the host has been set to null");
    }

    @Test
    void getSmtpHost_ReturnsSameInstance_WhenSetTwiceWithSameString() {
        // ensure a distinct object
        String host = new String("same.host.com");
        appender.setSmtpHost(host);
        String firstRead = appender.getSmtpHost();
        // Set again with the *same* reference
        appender.setSmtpHost(host);
        String secondRead = appender.getSmtpHost();
        assertSame(firstRead, secondRead, "Getter should return the exact same String instance after setting the same value twice");
    }
}