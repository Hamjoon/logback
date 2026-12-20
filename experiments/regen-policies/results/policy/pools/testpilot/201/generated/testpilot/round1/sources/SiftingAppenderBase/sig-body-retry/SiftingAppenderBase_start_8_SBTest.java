package ch.qos.logback.core.sift;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SiftingAppenderBase_start_8_SBTest {

    /**
     * Concrete subclass that exposes internal state for verification and captures error messages.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        private final List<String> errorMessages = new ArrayList<>();

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
            super.addError(msg);
        }

        List<String> getErrorMessages() {
            return errorMessages;
        }

        // expose the protected tracker for assertions
        @Override
        public AppenderTracker<String> getAppenderTracker() {
            return this.appenderTracker;
        }

        /**
         * Required abstract method from {@link SiftingAppenderBase}.
         * For the purpose of this test we simply return {@code false}
         * indicating that the event does not mark the end of its life.
         */
        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return false;
        }
    }

    @Test
    public void testStart() {
        // common context required by the component hierarchy
        ContextBase context = new ContextBase();

        // -----------------------------------------------------------------
        // 1) Missing discriminator → error, not started
        // -----------------------------------------------------------------
        TestSiftingAppender app1 = new TestSiftingAppender();
        app1.setContext(context);
        app1.start();
        assertTrue("Should have reported missing discriminator", app1.getErrorMessages()
                .stream().anyMatch(m -> m.contains("Missing discriminator")));
        assertFalse("Appender must not be started when discriminator is missing", app1.isStarted());

        // -----------------------------------------------------------------
        // 2) Discriminator present but not started → error, not started
        // -----------------------------------------------------------------
        TestSiftingAppender app2 = new TestSiftingAppender();
        app2.setContext(context);
        @SuppressWarnings("unchecked")
        Discriminator<String> discNotStarted = Mockito.mock(Discriminator.class);
        Mockito.when(discNotStarted.isStarted()).thenReturn(false);
        app2.setDiscriminator(discNotStarted);
        app2.start();
        assertTrue("Should have reported discriminator not started", app2.getErrorMessages()
                .stream().anyMatch(m -> m.contains("Discriminator has not started")));
        assertFalse("Appender must not be started when discriminator is not started", app2.isStarted());

        // -----------------------------------------------------------------
        // 3) Discriminator started but missing appenderFactory → error, not started
        // -----------------------------------------------------------------
        TestSiftingAppender app3 = new TestSiftingAppender();
        app3.setContext(context);
        @SuppressWarnings("unchecked")
        Discriminator<String> discStarted = Mockito.mock(Discriminator.class);
        Mockito.when(discStarted.isStarted()).thenReturn(true);
        app3.setDiscriminator(discStarted);
        // appenderFactory left null
        app3.start();
        assertTrue("Should have reported missing AppenderFactory", app3.getErrorMessages()
                .stream().anyMatch(m -> m.contains("AppenderFactory has not been set")));
        assertFalse("Appender must not be started when factory is missing", app3.isStarted());

        // -----------------------------------------------------------------
        // 4) All required components present → successful start, tracker configured
        // -----------------------------------------------------------------
        TestSiftingAppender app4 = new TestSiftingAppender();
        app4.setContext(context);
        @SuppressWarnings("unchecked")
        Discriminator<String> discOk = Mockito.mock(Discriminator.class);
        Mockito.when(discOk.isStarted()).thenReturn(true);
        @SuppressWarnings("unchecked")
        AppenderFactory<String> factory = Mockito.mock(AppenderFactory.class);
        // The factory is not used during start, so no further stubbing is required
        app4.setDiscriminator(discOk);
        app4.setAppenderFactory(factory);
        app4.setMaxAppenderCount(7);
        app4.setTimeout(new Duration(2500L));

        app4.start();

        // No errors should have been recorded
        assertTrue("No errors should be recorded for a successful start", app4.getErrorMessages().isEmpty());

        // The appender must be marked as started
        assertTrue("Appender should be started when all prerequisites are satisfied", app4.isStarted());

        // The tracker must be created and configured with the supplied limits
        AppenderTracker<String> tracker = app4.getAppenderTracker();
        assertNotNull("AppenderTracker must be instantiated", tracker);
        assertEquals("Tracker max components must match the configured value", 7, tracker.getMaxComponents());
        assertEquals("Tracker timeout must match the configured value", 2500L, tracker.getTimeout());
    }
}
