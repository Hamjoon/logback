package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SiftingAppenderBase_start_8_SBTest {

    @Test
    public void testStart() throws Exception {
        /* -------------------------------------------------
         *  1️⃣  Error path – missing discriminator
         * ------------------------------------------------- */
        TestSiftingAppender errorAppender = Mockito.spy(new TestSiftingAppender());
        errorAppender.setContext(new ContextBase());

        // provide a dummy factory so that only the “missing discriminator” error is triggered
        @SuppressWarnings("unchecked")
        AppenderFactory<Object> dummyFactory = Mockito.mock(AppenderFactory.class);
        errorAppender.setAppenderFactory(dummyFactory);
        errorAppender.setMaxAppenderCount(3);
        errorAppender.setTimeout(Duration.buildByMilliseconds(500));

        // discriminator is left null on purpose
        errorAppender.start();

        // the appender must NOT be started and the proper error must have been logged
        assertFalse(errorAppender.isStarted());
        Mockito.verify(errorAppender).addError("Missing discriminator. Aborting");

        /* -------------------------------------------------
         *  2️⃣  Happy path – everything correctly configured
         * ------------------------------------------------- */
        TestSiftingAppender okAppender = Mockito.spy(new TestSiftingAppender());
        okAppender.setContext(new ContextBase());

        @SuppressWarnings("unchecked")
        AppenderFactory<Object> factory = Mockito.mock(AppenderFactory.class);
        okAppender.setAppenderFactory(factory);
        okAppender.setMaxAppenderCount(7);
        okAppender.setTimeout(Duration.buildByMilliseconds(2000));

        @SuppressWarnings("unchecked")
        Discriminator<Object> disc = Mockito.mock(Discriminator.class);
        Mockito.when(disc.isStarted()).thenReturn(true);
        okAppender.setDiscriminator(disc);

        okAppender.start();

        // now the appender must be started and the tracker must have been created
        assertTrue(okAppender.isStarted());
        assertNotNull(okAppender.appenderTracker);

        // verify that the tracker received the configuration values
        // (use reflection because the getters are not part of the public API)
        java.lang.reflect.Field maxField = okAppender.appenderTracker.getClass()
                .getDeclaredField("maxComponents");
        maxField.setAccessible(true);
        int maxValue = (int) maxField.get(okAppender.appenderTracker);
        assertEquals(7, maxValue);

        java.lang.reflect.Field timeoutField = okAppender.appenderTracker.getClass()
                .getDeclaredField("timeout");
        timeoutField.setAccessible(true);
        long timeoutValue = (long) timeoutField.get(okAppender.appenderTracker);
        assertEquals(2000L, timeoutValue);
    }

    /**
     * Minimal concrete subclass of {@link SiftingAppenderBase} required for testing.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        protected Appender<Object> buildAppender(String discriminatingValue) {
            return new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op – we never actually log anything in this test
                }
            };
        }

        /**
         * Indicates whether the given event marks the end of its life‑cycle.
         * For the purpose of this test we simply return {@code false}.
         */
        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }
    }
}
