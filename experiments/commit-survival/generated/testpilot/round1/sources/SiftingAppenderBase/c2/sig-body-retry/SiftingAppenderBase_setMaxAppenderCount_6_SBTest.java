package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SiftingAppenderBase_setMaxAppenderCount_6_SBTest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} that works with
     * {@link String} events. It delegates discrimination to a supplied {@link Discriminator}
     * and creates a no‑op {@link AppenderBase} for each discriminating value.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        private final Discriminator<String> discriminator;

        TestSiftingAppender(Discriminator<String> discriminator) {
            this.discriminator = discriminator;
        }

        @Override
        protected Appender<String> buildAppender(String discriminatingValue) {
            AppenderBase<String> appender = new AppenderBase<String>() {
                @Override
                protected void append(String eventObject) {
                    // no‑op – we only need the appender to exist
                }
            };
            appender.setName("appender-" + discriminatingValue);
            appender.start();
            return appender;
        }

        @Override
        public Discriminator<String> getDiscriminator() {
            return discriminator;
        }

        /**
         * {@link SiftingAppenderBase} now requires subclasses to indicate whether an
         * event marks the end of life of the associated appender. For the purpose of
         * this test we always return {@code false}.
         */
        @Override
        public boolean eventMarksEndOfLife(String discriminatingValue) {
            return false;
        }

        /** Expose the current number of tracked appenders for assertions. */
        int getTrackedAppenderCount() {
            // In recent Logback versions the method is called getAppenderCount()
            return appenderTracker.getAppenderCount();
        }

        /** Retrieve a tracked appender by its discriminating value (may be {@code null}). */
        Appender<String> getTrackedAppender(String discriminatingValue) {
            // In recent Logback versions the method is called getAppender(...)
            return appenderTracker.getAppender(discriminatingValue);
        }
    }

    @Test
    public void testSetMaxAppenderCount() {
        // --------------------------------------------------------------------
        // Arrange – a discriminator that simply returns the event string itself
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Discriminator<String> discriminator = (Discriminator<String>) Mockito.mock(Discriminator.class);
        Mockito.when(discriminator.getDiscriminatingValue(Mockito.anyString()))
               .thenAnswer(invocation -> invocation.getArgument(0));
        Mockito.when(discriminator.isStarted()).thenReturn(true);

        // --------------------------------------------------------------------
        // Act – create the sifting appender, limit it to a single child appender
        // --------------------------------------------------------------------
        TestSiftingAppender siftingAppender = new TestSiftingAppender(discriminator);
        siftingAppender.setMaxAppenderCount(1);   // the method under test
        siftingAppender.start();

        // First event – should create the first child appender
        siftingAppender.doAppend("first");
        assertEquals("Exactly one appender should be tracked after first event",
                     1, siftingAppender.getTrackedAppenderCount());
        assertNotNull("Appender for 'first' must exist",
                      siftingAppender.getTrackedAppender("first"));

        // Second event – because maxAppenderCount == 1, the previous appender must be evicted
        siftingAppender.doAppend("second");
        assertEquals("Tracked appender count must stay at 1 after eviction",
                     1, siftingAppender.getTrackedAppenderCount());
        assertNull("Appender for 'first' must have been removed",
                   siftingAppender.getTrackedAppender("first"));
        assertNotNull("Appender for 'second' must exist",
                      siftingAppender.getTrackedAppender("second"));
    }
}
