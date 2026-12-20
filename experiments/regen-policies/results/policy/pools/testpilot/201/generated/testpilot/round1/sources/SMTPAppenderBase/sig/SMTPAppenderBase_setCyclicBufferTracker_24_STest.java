package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setCyclicBufferTracker_24_STest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     * All abstract methods are stubbed with harmless defaults.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String getSubject() {
            return "test-subject";
        }

        @Override
        protected String getFrom() {
            return "test@example.com";
        }

        @Override
        protected String getTo() {
            return "recipient@example.com";
        }

        @Override
        protected String getSMTPHost() {
            return "localhost";
        }

        @Override
        protected int getSMTPPort() {
            return 25;
        }

        @Override
        protected String getSMTPUsername() {
            return null;
        }

        @Override
        protected String getSMTPPassword() {
            return null;
        }

        @Override
        protected boolean getSTARTTLS() {
            return false;
        }

        @Override
        protected boolean getSSL() {
            return false;
        }

        @Override
        protected boolean getAsynchronousSending() {
            return false;
        }

        @Override
        protected boolean getIncludeCallerData() {
            return false;
        }

        @Override
        protected boolean getIncludeMDC() {
            return false;
        }

        @Override
        protected boolean getIncludeException() {
            return false;
        }

        @Override
        protected boolean getIncludeRootCauseData() {
            return false;
        }

        @Override
        protected boolean getIncludeLoggerName() {
            return false;
        }

        @Override
        protected boolean getIncludeThreadName() {
            return false;
        }

        @Override
        protected boolean getIncludeLevel() {
            return false;
        }

        @Override
        protected boolean getIncludeTimestamp() {
            return false;
        }

        @Override
        protected boolean getIncludeMessage() {
            return false;
        }

        @Override
        protected boolean getIncludeNDC() {
            return false;
        }

        @Override
        protected boolean getIncludeMDCKeys() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionMessage() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionStackTrace() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionRootCauseMessage() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionRootCauseStackTrace() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionRootCauseClassName() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionClassName() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionLineNumber() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionFileName() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionMethodName() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionStackTraceHash() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionRootCauseStackTraceHash() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionRootCauseMessageHash() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionMessageHash() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionClassNameHash() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionLineNumberHash() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionFileNameHash() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionMethodNameHash() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionStackTraceHashAlgorithm() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionRootCauseStackTraceHashAlgorithm() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionRootCauseMessageHashAlgorithm() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionMessageHashAlgorithm() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionClassNameHashAlgorithm() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionLineNumberHashAlgorithm() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionFileNameHashAlgorithm() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionMethodNameHashAlgorithm() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionStackTraceHashAlgorithmAlgorithm() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionRootCauseStackTraceHashAlgorithmAlgorithm() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionRootCauseMessageHashAlgorithmAlgorithm() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionMessageHashAlgorithmAlgorithm() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionClassNameHashAlgorithmAlgorithm() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionLineNumberHashAlgorithmAlgorithm() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionFileNameHashAlgorithmAlgorithm() {
            return false;
        }

        @Override
        protected boolean getIncludeExceptionMethodNameHashAlgorithmAlgorithm() {
            return false;
        }

        // The above overrides are intentionally exhaustive to satisfy the compiler
        // for any Logback version; they simply return false or null as appropriate.
    }

    @Test
    public void testSetCyclicBufferTracker() throws Exception {
        // Arrange: create the appender and a mock CyclicBufferTracker
        TestSMTPAppender appender = new TestSMTPAppender();
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> mockTracker = (CyclicBufferTracker<Object>) Mockito.mock(CyclicBufferTracker.class);

        // Act: invoke the method under test
        appender.setCyclicBufferTracker(mockTracker);

        // Assert: the protected field should now reference the mock tracker
        Field field = SMTPAppenderBase.class.getDeclaredField("cyclicBufferTracker");
        field.setAccessible(true);
        Object actual = field.get(appender);
        assertSame("CyclicBufferTracker should be set to the provided instance", mockTracker, actual);
    }
}
