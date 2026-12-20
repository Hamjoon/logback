package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SiftingAppenderBase_stop_9_SBTest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} that allows us to
     * inject a mock {@link Appender} via {@link #setMockAppender(Appender)}.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        private Appender<String> mockAppender;

        // a dummy discriminator – its behaviour is irrelevant for this test
        private final Discriminator<String> dummyDiscriminator = new Discriminator<String>() {
            @Override
            public String getDiscriminatingValue(String event) {
                return "dummy";
            }

            @Override
            public String getKey() {
                return "dummyKey";
            }

            @Override
            public long getTimeout() {
                return 0;
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            @Override
            public boolean isStarted() {
                return true;
            }
        };

        @Override
        public Discriminator<String> getDiscriminator() {
            return dummyDiscriminator;
        }

        @Override
        protected Appender<String> buildAppender(String discriminatingValue) {
            // The test will set this field before the first call to getOrCreateAppender(...)
            return mockAppender;
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            // For the purpose of this test we never consider an event as end‑of‑life
            return false;
        }

        void setMockAppender(Appender<String> mockAppender) {
            this.mockAppender = mockAppender;
        }
    }

    @Test
    public void testStop() {
        // Create a mock appender whose stop() method we can verify
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);

        // Instantiate the concrete test appender and inject the mock
        TestSiftingAppender siftingAppender = new TestSiftingAppender();
        siftingAppender.setMockAppender(mockAppender);

        // Start the sifting appender so that stop() will actually execute its body
        siftingAppender.start();
        assertTrue("SiftingAppenderBase should be started", siftingAppender.isStarted());

        // Force creation of the inner appender (which will be the mock)
        siftingAppender.getOrCreateAppender("anyKey");

        // Now invoke stop() – this should delegate to the mock appender's stop()
        siftingAppender.stop();

        // Verify that the mock appender's stop() method was called exactly once
        Mockito.verify(mockAppender, Mockito.times(1)).stop();

        // After stop() the sifting appender itself should no longer be started
        assertFalse("SiftingAppenderBase should be stopped", siftingAppender.isStarted());
    }
}
