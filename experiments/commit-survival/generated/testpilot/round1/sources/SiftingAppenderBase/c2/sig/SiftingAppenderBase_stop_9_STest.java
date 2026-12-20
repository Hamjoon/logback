package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class SiftingAppenderBase_stop_9_STest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} that returns a
     * pre‑created mock {@link AppenderBase} from {@code buildAppender}. This allows us
     * to verify that {@code stop()} on the {@link SiftingAppenderBase} delegates to the
     * child appender and clears the internal map.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        private final AppenderBase<Object> mockAppender;

        TestSiftingAppender(AppenderBase<Object> mockAppender) {
            this.mockAppender = mockAppender;
        }

        @Override
        protected Appender<Object> buildAppender(String discriminatingValue) {
            // The same mock is returned for every discriminating value.
            return mockAppender;
        }

        @Override
        protected Discriminator<Object> getDiscriminator() {
            // A trivial discriminator that always returns the same key.
            return new Discriminator<Object>() {
                @Override
                public String getDiscriminatingValue(Object event) {
                    return "test-key";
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
        }
    }

    @Test
    public void testStop() throws Exception {
        // Create a mock child appender.
        @SuppressWarnings("unchecked")
        AppenderBase<Object> mockChild = (AppenderBase<Object>) Mockito.mock(AppenderBase.class);

        // Instantiate the concrete test appender with the mock child.
        TestSiftingAppender siftingAppender = new TestSiftingAppender(mockChild);

        // Start the sifting appender so that it can create child appenders.
        siftingAppender.start();
        assertTrue("SiftingAppenderBase should be started", siftingAppender.isStarted());

        // Force creation of a child appender (populates the internal map).
        siftingAppender.getOrCreateAppender("any-value");
        // Verify that the internal map now contains exactly one entry.
        Field mapField = SiftingAppenderBase.class.getDeclaredField("appenderMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> appenderMap = (Map<String, Appender<Object>>) mapField.get(siftingAppender);
        assertEquals("Appender map should contain one entry before stop()", 1, appenderMap.size());

        // Invoke stop() on the sifting appender.
        siftingAppender.stop();

        // Verify that stop() was delegated to the child appender.
        Mockito.verify(mockChild, Mockito.times(1)).stop();

        // After stop, the internal map must be cleared.
        assertTrue("Appender map should be empty after stop()", appenderMap.isEmpty());

        // The sifting appender itself must report not started.
        assertFalse("SiftingAppenderBase should be stopped", siftingAppender.isStarted());
    }
}
