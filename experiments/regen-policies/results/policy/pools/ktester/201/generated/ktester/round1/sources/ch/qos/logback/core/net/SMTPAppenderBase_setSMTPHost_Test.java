package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setSMTPHost_Test{

    // Concrete subclass to allow instantiation of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No‑op for testing
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            return null; // Not needed for this test
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            return null; // Not needed for this test
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No‑op for testing
        }
    }

    private TestSMTPAppender appender;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources required for this test class
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the instance reference
        appender = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required
    }

    @Test
    void setSMTPHost_assignsValue_correctly() {
        // Given
        String expectedHost = "smtp.example.com";

        // When
        appender.setSMTPHost(expectedHost);

        // Then
        // The public getter getSMTPHost() should return the same value
        assertEquals(expectedHost, appender.getSMTPHost(),
                "getSMTPHost() should return the value set via setSMTPHost()");
        // The protected getter getSmtpHost() is also exposed publicly, verify it matches
        assertEquals(expectedHost, appender.getSmtpHost(),
                "getSmtpHost() should return the value set via setSMTPHost()");
    }

    @Test
    void setSMTPHost_acceptsNullValue() {
        // When
        appender.setSMTPHost(null);

        // Then
        assertNull(appender.getSMTPHost(),
                "getSMTPHost() should be null after setting null via setSMTPHost()");
        assertNull(appender.getSmtpHost(),
                "getSmtpHost() should be null after setting null via setSMTPHost()");
    }
}