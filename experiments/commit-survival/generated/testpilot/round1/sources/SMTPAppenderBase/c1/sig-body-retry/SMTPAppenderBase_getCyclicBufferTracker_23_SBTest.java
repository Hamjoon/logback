package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Test for {@link SMTPAppenderBase#getCyclicBufferTracker()}.
 */
public class SMTPAppenderBase_getCyclicBufferTracker_23_SBTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} that supplies
     * the required abstract methods with dummy values.
     */
    private static class DummySMTPAppender<E> extends SMTPAppenderBase<E> {

        private final Layout<E> layout;
        private final EventEvaluator<E> evaluator;

        DummySMTPAppender(Layout<E> layout, EventEvaluator<E> evaluator) {
            this.layout = layout;
            this.evaluator = evaluator;
        }

        @Override
        public String getSubject() {
            return "dummy-subject";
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
        public EventEvaluator<E> getEvaluator() {
            return evaluator;
        }

        @Override
        public Layout<E> getLayout() {
            return layout;
        }

        /**
         * The base class requires a concrete implementation of this method.
         * For the purpose of the test we simply return the supplied layout,
         * ignoring the pattern argument.
         */
        @Override
        protected Layout<E> makeNewToPatternLayout(String pattern) {
            return layout;
        }
    }

    @Test
    public void testGetCyclicBufferTracker() {
        // Arrange: create mocks for the required collaborators
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = Mockito.mock(EventEvaluator.class);

        // Create the dummy appender and configure the minimal required properties
        DummySMTPAppender<Object> appender = new DummySMTPAppender<>(mockLayout, mockEvaluator);
        appender.setName("TEST");
        // The buffer size defaults to 256; we rely on the default value.

        // Start the appender – this will initialise the internal CyclicBufferTracker
        appender.start();

        // Act: retrieve the tracker twice
        CyclicBufferTracker<Object> tracker1 = appender.getCyclicBufferTracker();
        CyclicBufferTracker<Object> tracker2 = appender.getCyclicBufferTracker();

        // Assert: the tracker should be non‑null and the same instance on repeated calls
        assertNotNull("CyclicBufferTracker should not be null after start()", tracker1);
        assertThat(tracker1, instanceOf(CyclicBufferTracker.class));
        assertSame("Subsequent calls should return the same CyclicBufferTracker instance",
                tracker1, tracker2);
    }
}
