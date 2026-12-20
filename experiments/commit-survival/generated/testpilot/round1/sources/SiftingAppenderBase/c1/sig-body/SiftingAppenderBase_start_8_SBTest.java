package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;

/**
 * Tests the {@link SiftingAppenderBase#start()} method.
 */
public class SiftingAppenderBase_start_8_SBTest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} that
     * exposes the protected {@code appenderTracker} field for verification.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {
        @Override
        protected Appender<ILoggingEvent> buildAppender(String discriminatingValue) {
            // Not needed for the start() test – return a dummy mock.
            return Mockito.mock(Appender.class);
        }

        /** Expose the tracker for assertions. */
        AppenderTracker<String> getAppenderTracker() {
            return this.appenderTracker;
        }
    }

    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // 1. Prepare the SiftingAppenderBase instance with all required deps.
        // -----------------------------------------------------------------
        TestSiftingAppender appender = new TestSiftingAppender();
        appender.setContext(new ContextBase());

        // Mock a started discriminator.
        @SuppressWarnings("unchecked")
        Discriminator<String> discriminator = (Discriminator<String>) Mockito.mock(Discriminator.class);
        Mockito.when(discriminator.isStarted()).thenReturn(true);
        appender.setDiscriminator(discriminator);

        // Mock an AppenderFactory that returns a dummy appender.
        @SuppressWarnings("unchecked")
        AppenderFactory<String> factory = (AppenderFactory<String>) Mockito.mock(AppenderFactory.class);
        @SuppressWarnings("unchecked")
        Appender<ILoggingEvent> dummyAppender = (Appender<ILoggingEvent>) Mockito.mock(Appender.class);
        Mockito.when(factory.buildAppender(Mockito.anyString())).thenReturn(dummyAppender);
        appender.setAppenderFactory(factory);

        // Configure limits and timeout.
        int maxAppenderCount = 7;
        appender.setMaxAppenderCount(maxAppenderCount);
        Duration timeout = Duration.buildByMilliseconds(1500L);
        appender.setTimeout(timeout);

        // -----------------------------------------------------------------
        // 2. Invoke start().
        // -----------------------------------------------------------------
        appender.start();

        // -----------------------------------------------------------------
        // 3. Verify that the appender is started and no errors were recorded.
        // -----------------------------------------------------------------
        assertTrue("Appender should be started when all prerequisites are satisfied", appender.isStarted());
        assertThat("No error status should have been added", appender.getStatusManager().getCopyOfStatusList(), empty());

        // -----------------------------------------------------------------
        // 4. Verify that the internal AppenderTracker was created with the
        //    correct configuration.
        // -----------------------------------------------------------------
        AppenderTracker<String> tracker = appender.getAppenderTracker();
        assertNotNull("AppenderTracker must be instantiated", tracker);

        // The AppenderTracker API provides getters for the configured values.
        // If they are not present, reflection is used as a fallback.
        try {
            // maxComponents
            java.lang.reflect.Field maxCompField = AppenderTracker.class.getDeclaredField("maxComponents");
            maxCompField.setAccessible(true);
            int actualMax = (int) maxCompField.get(tracker);
            assertEquals("maxAppenderCount should be propagated to the tracker", maxAppenderCount, actualMax);

            // timeout
            java.lang.reflect.Field timeoutField = AppenderTracker.class.getDeclaredField("timeout");
            timeoutField.setAccessible(true);
            long actualTimeout = (long) timeoutField.get(tracker);
            assertEquals("timeout should be propagated to the tracker (ms)", timeout.getMilliseconds(), actualTimeout);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to reflect into AppenderTracker: " + e.getMessage());
        }
    }
}
