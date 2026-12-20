package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class SiftingAppenderBase_stop_9_STest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} that returns a
     * pre‑created mock {@link AppenderBase} from {@code buildAppender}. It also
     * implements the abstract methods introduced in newer Logback versions.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        private final AppenderBase<Object> mockAppender;

        TestSiftingAppender(AppenderBase<Object> mockAppender) {
            this.mockAppender = mockAppender;
        }

        @Override
        public Discriminator<Object> getDiscriminator() {
            // A trivial discriminator that always returns the same key/value.
            return new Discriminator<Object>() {
                @Override
                public String getDiscriminatingValue(Object event) {
                    return "test-key";
                }

                @Override
                public String getKey() {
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

        @Override
        protected Appender<Object> buildAppender(String discriminatingValue) {
            // The same mock is returned for every discriminating value.
            return mockAppender;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // For the purpose of this test we never consider an event as marking end‑of‑life.
            return false;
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

        // Force creation of a child appender (populates the internal map) via reflection,
        // because getOrCreateAppender is protected in the current API.
        Method getOrCreateAppender = SiftingAppenderBase.class
                .getDeclaredMethod("getOrCreateAppender", String.class);
        getOrCreateAppender.setAccessible(true);
        getOrCreateAppender.invoke(siftingAppender, "any-value");

        // Verify that the internal map now contains exactly one entry.
        Field mapField = SiftingAppenderBase.class.getDeclaredField("appenderMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> appenderMap =
                (Map<String, Appender<Object>>) mapField.get(siftingAppender);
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
