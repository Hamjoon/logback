package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SiftingAppenderBase_stop_9_SBTest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} that
     * returns a pre‑created mock {@link Appender} from {@link #buildAppender(Object)}.
     * It also exposes a helper method to trigger the creation of the internal
     * appender tracker (the original {@code getOrCreateAppender} method is
     * protected in {@code SiftingAppenderBase} and therefore not directly
     * accessible from the test class).
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        private final Appender<Object> mockAppender;

        TestSiftingAppender(Appender<Object> mockAppender) {
            this.mockAppender = mockAppender;
        }

        @Override
        protected Appender<Object> buildAppender(Object discriminatingValue) {
            // The framework expects a fresh appender each time, but for the test a
            // single mock instance is sufficient.
            return mockAppender;
        }

        @Override
        public Discriminator<Object> getDiscriminator() {
            // Simple discriminator that always returns the same key.
            return new Discriminator<Object>() {
                @Override
                public String getDiscriminatingValue(Object event) {
                    return "CONST_KEY";
                }

                @Override
                public void start() { }

                @Override
                public void stop() { }

                @Override
                public boolean isStarted() {
                    return true;
                }

                @Override
                public void setKey(String key) { }

                @Override
                public String getKey() {
                    return "CONST_KEY";
                }
            };
        }

        /**
         * {@link SiftingAppenderBase} introduced the abstract method
         * {@code eventMarksEndOfLife(Object)}. For the purpose of this test the
         * method can simply return {@code false}.
         */
        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            return false;
        }

        /**
         * Helper that forwards to the protected {@code getOrCreateAppender}
         * method of {@link SiftingAppenderBase}. This allows the test to force
         * creation of the tracked (mock) appender.
         */
        public void createTrackedAppender(Object discriminatingValue) {
            // The protected method returns the appender, but we do not need the
            // return value here – we only care about the side‑effect of populating
            // the internal map.
            getOrCreateAppender(discriminatingValue);
        }
    }

    @Test
    public void testStop() {
        // --------------------------------------------------------------------
        // 1. Verify that stop() does nothing when the appender has not been started.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        AppenderBase<Object> mockAppender = (AppenderBase<Object>) Mockito.mock(AppenderBase.class);
        TestSiftingAppender sut = new TestSiftingAppender(mockAppender);
        sut.setContext(new ContextBase()); // required by AppenderBase
        // The appender is *not* started here.
        sut.stop(); // should return early and never touch the mock appender
        verify(mockAppender, never()).stop();

        // --------------------------------------------------------------------
        // 2. Start the appender, force creation of a tracked appender, then stop.
        // --------------------------------------------------------------------
        reset(mockAppender); // clear any previous interactions
        sut.start();                     // starts the discriminator and the appender itself
        assertTrue("SiftingAppenderBase should be started", sut.isStarted());

        // Force creation of the tracked appender (the mock) by requesting it.
        // The key value does not matter because the discriminator always returns
        // the same constant.
        sut.createTrackedAppender("anyKey");

        // Now invoke stop() – it should iterate over the tracker and stop the mock.
        sut.stop();

        // Verify that the mock appender's stop() method was called exactly once.
        verify(mockAppender, times(1)).stop();
    }
}
