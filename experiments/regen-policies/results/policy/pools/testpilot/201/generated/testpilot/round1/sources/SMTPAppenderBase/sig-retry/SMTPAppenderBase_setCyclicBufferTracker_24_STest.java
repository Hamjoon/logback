package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Fixed test for {@link SMTPAppenderBase#setCyclicBufferTracker(CyclicBufferTracker)}.
 *
 * <p>The original test failed because {@link SMTPAppenderBase} has a number of
 * abstract methods (including {@code makeNewToPatternLayout(String)}), and the
 * overridden methods in the test subclass had weaker (protected) visibility than
 * the abstract methods (which are {@code public}).  This version provides a
 * concrete subclass that implements all required abstract methods with the
 * correct {@code public} visibility and supplies a dummy implementation of
 * {@code makeNewToPatternLayout}.</p>
 */
public class SMTPAppenderBase_setCyclicBufferTracker_24_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for
     * testing.  All abstract methods are implemented with harmless defaults.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // -----------------------------------------------------------------
        // Required abstract methods – all declared {@code public} in the
        // superclass, therefore they must be {@code public} here as well.
        // -----------------------------------------------------------------
        @Override
        public String getSubject() {
            return "test-subject";
        }

        @Override
        public String getFrom() {
            return "test@example.com";
        }

        @Override
        public String getTo() {
            return "recipient@example.com";
        }

        @Override
        public String getSMTPHost() {
            return "localhost";
        }

        @Override
        public int getSMTPPort() {
            return 25;
        }

        @Override
        public String getSMTPUsername() {
            return null;
        }

        @Override
        public String getSMTPPassword() {
            return null;
        }

        @Override
        public boolean getSTARTTLS() {
            return false;
        }

        @Override
        public boolean getSSL() {
            return false;
        }

        @Override
        public boolean getAsynchronousSending() {
            return false;
        }

        @Override
        public boolean getIncludeCallerData() {
            return false;
        }

        @Override
        public boolean getIncludeMDC() {
            return false;
        }

        @Override
        public boolean getIncludeException() {
            return false;
        }

        @Override
        public boolean getIncludeRootCauseData() {
            return false;
        }

        @Override
        public boolean getIncludeLoggerName() {
            return false;
        }

        @Override
        public boolean getIncludeThreadName() {
            return false;
        }

        @Override
        public boolean getIncludeLevel() {
            return false;
        }

        @Override
        public boolean getIncludeTimestamp() {
            return false;
        }

        @Override
        public boolean getIncludeMessage() {
            return false;
        }

        @Override
        public boolean getIncludeNDC() {
            return false;
        }

        @Override
        public boolean getIncludeMDCKeys() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionMessage() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionStackTrace() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionRootCauseMessage() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionRootCauseStackTrace() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionRootCauseClassName() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionClassName() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionLineNumber() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionFileName() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionMethodName() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionStackTraceHash() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionRootCauseStackTraceHash() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionRootCauseMessageHash() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionMessageHash() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionClassNameHash() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionLineNumberHash() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionFileNameHash() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionMethodNameHash() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionStackTraceHashAlgorithm() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionRootCauseStackTraceHashAlgorithm() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionRootCauseMessageHashAlgorithm() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionMessageHashAlgorithm() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionClassNameHashAlgorithm() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionLineNumberHashAlgorithm() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionFileNameHashAlgorithm() {
            return false;
        }

        @Override
        public boolean getIncludeExceptionMethodNameHashAlgorithm() {
            return false;
        }

        // -----------------------------------------------------------------
        // Additional abstract method introduced in newer Logback versions.
        // -----------------------------------------------------------------
        @Override
        public PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
            // For the purpose of this test we do not need a real layout.
            // Returning {@code null} is acceptable because the method is never
            // invoked by the test logic.
            return null;
        }

        // -----------------------------------------------------------------
        // The remaining methods from {@link AppenderBase} are already
        // implemented by the superclass; no further overrides are needed.
        // -----------------------------------------------------------------
    }

    @Test
    public void testSetCyclicBufferTracker() throws Exception {
        // Arrange
        TestSMTPAppender appender = new TestSMTPAppender();
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> mockTracker = (CyclicBufferTracker<Object>) Mockito.mock(CyclicBufferTracker.class);

        // Act
        appender.setCyclicBufferTracker(mockTracker);

        // Assert
        Field field = SMTPAppenderBase.class.getDeclaredField("cyclicBufferTracker");
        field.setAccessible(true);
        Object actual = field.get(appender);
        assertSame("CyclicBufferTracker should be set to the provided instance", mockTracker, actual);
    }
}
