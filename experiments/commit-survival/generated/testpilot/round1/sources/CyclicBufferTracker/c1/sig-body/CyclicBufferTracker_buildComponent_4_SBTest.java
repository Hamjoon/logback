package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_buildComponent_4_SBTest {

    /**
     * Minimal concrete implementation of {@link CyclicBufferTracker} that
     * simply forwards to the protected {@code buildComponent} method.
     */
    private static class TestTracker extends CyclicBufferTracker<String> {

        public TestTracker(int bufferSize) {
            super(bufferSize);
        }

        @Override
        protected String getComponentKey(String component) {
            // For the purpose of this test the key is irrelevant.
            return component;
        }

        @Override
        protected void addComponent(String component) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void removeComponent(String component) {
            // No‑op – not needed for this test.
        }

        /**
         * Exposes the protected {@code buildComponent} method so it can be
         * exercised from the test.
         */
        public CyclicBuffer<String> exposeBuildComponent(String key) {
            return super.buildComponent(key);
        }
    }

    @Test
    public void testBuildComponent() {
        final int bufferSize = 10;
        TestTracker tracker = new TestTracker(bufferSize);

        // Invoke the method under test.
        CyclicBuffer<String> buffer = tracker.exposeBuildComponent("anyKey");

        // Verify that a non‑null buffer is returned.
        assertNotNull("CyclicBuffer should not be null", buffer);

        // Verify that the buffer's configured maximum size matches the tracker’s bufferSize.
        assertEquals("CyclicBuffer max size should match tracker bufferSize",
                bufferSize, buffer.getMaxSize());

        // The newly created buffer should be empty.
        assertEquals("CyclicBuffer should be empty initially", 0, buffer.length());
    }
}
