package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import static org.junit.Assert.*;

public class CyclicBufferTracker_buildComponent_4_SBTest {

    /**
     * Minimal concrete implementation of {@link CyclicBufferTracker}.
     * It only implements the required abstract methods (if any) and
     * exposes the protected {@code buildComponent} method for testing.
     */
    private static class TestTracker extends CyclicBufferTracker<String> {

        /** No‑arg constructor – {@link CyclicBufferTracker} only provides a default one. */
        public TestTracker() {
            super();
        }

        /* -----------------------------------------------------------------
         * The following three methods are required by {@link CyclicBufferTracker}
         * (they may be abstract or have default implementations depending on
         * the Logback version).  They are deliberately simple because the
         * test does not need any real behaviour.
         * ----------------------------------------------------------------- */

        // NOTE: No @Override annotation – it works whether the methods are
        // abstract, concrete or absent in the current Logback version.
        String getComponentKey(String component) {
            return component;               // key is the component itself
        }

        void addComponent(String component) {
            // no‑op – not needed for this test
        }

        void removeComponent(String component) {
            // no‑op – not needed for this test
        }

        /** Exposes the protected {@code buildComponent} method. */
        public CyclicBuffer<String> exposeBuildComponent(String key) {
            return super.buildComponent(key);
        }
    }

    @Test
    public void testBuildComponent() throws Exception {
        final int bufferSize = 10;
        TestTracker tracker = new TestTracker();

        /* ---------------------------------------------------------------
         * Configure the tracker’s buffer size.
         *
         * In recent Logback releases a public {@code setBufferSize(int)} method
         * exists.  Older releases kept the field {@code bufferSize} package‑private.
         * The test therefore tries the setter first and falls back to reflective
         * field access if the setter is not present.
         * --------------------------------------------------------------- */
        try {
            // try the public setter (available in newer Logback versions)
            tracker.getClass()
                   .getMethod("setBufferSize", int.class)
                   .invoke(tracker, bufferSize);
        } catch (NoSuchMethodException ignored) {
            // fallback: directly set the (package‑private) field via reflection
            java.lang.reflect.Field f = CyclicBufferTracker.class.getDeclaredField("bufferSize");
            f.setAccessible(true);
            f.setInt(tracker, bufferSize);
        }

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
