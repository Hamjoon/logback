package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code isComponentStale} method of {@link CyclicBufferTracker}.
 * The default implementation always returns {@code false}, regardless of the
 * state of the supplied {@link CyclicBuffer}. This test verifies that contract.
 */
public class CyclicBufferTracker_isComponentStale_5_SBTest {

    /**
     * Minimal concrete subclass of {@link CyclicBufferTracker} that allows us to
     * instantiate the abstract class. The abstract {@code add} and {@code getComponent}
     * methods are implemented as no‑ops because they are irrelevant for the
     * {@code isComponentStale} test.
     */
    private static class DummyTracker extends CyclicBufferTracker<String> {
        // The signatures match the abstract methods in CyclicBufferTracker.
        // The @Override annotation is omitted to avoid compilation issues
        // if the exact method signatures differ slightly in the library version.
        protected void add(String e) {
            // no‑op for test
        }

        protected String getComponent() {
            return null; // no component needed for this test
        }
    }

    @Test
    public void testIsComponentStale() throws Exception {
        // Arrange: create a cyclic buffer with a few elements
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");

        // Create the concrete tracker instance
        DummyTracker tracker = new DummyTracker();

        // Use reflection to access the protected method
        Method isComponentStaleMethod = CyclicBufferTracker.class
                .getDeclaredMethod("isComponentStale", CyclicBuffer.class);
        isComponentStaleMethod.setAccessible(true);

        // Act: invoke the method
        boolean stale = (Boolean) isComponentStaleMethod.invoke(tracker, buffer);

        // Assert: the default implementation should always return false
        assertFalse("CyclicBufferTracker.isComponentStale should return false for any buffer", stale);
    }
}
