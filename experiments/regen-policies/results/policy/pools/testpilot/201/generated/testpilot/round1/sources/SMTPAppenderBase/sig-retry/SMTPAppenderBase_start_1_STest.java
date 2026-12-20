package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link SMTPAppenderBase#start()} method.
 */
public class SMTPAppenderBase_start_1_STest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} that
     * supplies dummy values for the abstract methods.  The implementation
     * does not perform any real networking – it only exists so that the
     * {@code start()} logic can be exercised.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // -----------------------------------------------------------------
        // Required abstract methods – public visibility matches the
        // declarations in the current Logback version.
        // -----------------------------------------------------------------
        @Override
        public String getSubject() {
            return "test-subject";
        }

        @Override
        public String getFrom() {
            return "from@example.com";
        }

        @Override
        public String getTo() {
            return "to@example.com";
        }

        @Override
        public String getCc() {
            return null;
        }

        @Override
        public String getBcc() {
            return null;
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
        public boolean getSSL() {
            return false;
        }

        @Override
        public boolean getSTARTTLS() {
            return false;
        }

        @Override
        public int getBufferSize() {
            return CoreConstants.DEFAULT_BUFFER_SIZE;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return this.evaluator;
        }

        @Override
        public Layout<Object> getLayout() {
            return this.layout;
        }

        /**
         * The {@code makeNewToPatternLayout} method is required by the
         * {@link SMTPAppenderBase} contract.  For the purpose of this test we
         * simply create a {@link PatternLayout} with the supplied pattern.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout pl = new PatternLayout();
            pl.setPattern(pattern);
            return pl;
        }

        // -----------------------------------------------------------------
        // Helper for the test – expose the protected tracker.
        // -----------------------------------------------------------------
        CyclicBufferTracker<Object> getCyclicBufferTracker() {
            return this.cyclicBufferTracker;
        }
    }

    @Test
    public void testStart() {
        // Arrange – create mocks for the layout and the evaluator.
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);

        // The mocks need to have a start() method; Mockito will handle the void call.
        // No additional stubbing is required.

        // Create the concrete appender and inject the mocks.
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setLayout(mockLayout);
        appender.setEvaluator(mockEvaluator);

        // Act – invoke the method under test.
        appender.start();

        // Assert – verify that the layout and evaluator were started.
        Mockito.verify(mockLayout).start();
        Mockito.verify(mockEvaluator).start();

        // The appender itself should now be marked as started.
        assertTrue("Appender should be started", appender.isStarted());

        // A cyclic buffer tracker must have been created.
        CyclicBufferTracker<Object> tracker = appender.getCyclicBufferTracker();
        assertNotNull("CyclicBufferTracker should be instantiated", tracker);
        assertEquals("CyclicBufferTracker should use the configured buffer size",
                CoreConstants.DEFAULT_BUFFER_SIZE, tracker.getMaxSize());
    }
}
