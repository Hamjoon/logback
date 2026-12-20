package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class CyclicBufferTracker_isComponentStale_5_SBTest {

    @Test
    public void testIsComponentStale() throws Exception {
        // Create a concrete instance of the abstract CyclicBufferTracker
        CyclicBufferTracker<Object> tracker = new CyclicBufferTracker<Object>() {
            // The abstract methods from ComponentTracker are implemented here.
            // No @Override annotation to avoid compilation issues with differing signatures.
            public Object getComponent() {
                return null; // not used in this test
            }

            public String getComponentName() {
                return "testTracker";
            }
        };

        // Obtain the protected method via reflection
        Method isComponentStaleMethod = CyclicBufferTracker.class
                .getDeclaredMethod("isComponentStale", CyclicBuffer.class);
        isComponentStaleMethod.setAccessible(true);

        // 1. Empty buffer – should be considered stale
        CyclicBuffer<Object> emptyBuffer = new CyclicBuffer<>(5);
        boolean staleWhenEmpty = (boolean) isComponentStaleMethod.invoke(tracker, emptyBuffer);
        assertTrue("Empty CyclicBuffer should be reported as stale", staleWhenEmpty);

        // 2. Non‑empty buffer – should NOT be considered stale
        CyclicBuffer<Object> nonEmptyBuffer = new CyclicBuffer<>(5);
        nonEmptyBuffer.add(new Object()); // add a single element
        boolean staleWhenNonEmpty = (boolean) isComponentStaleMethod.invoke(tracker, nonEmptyBuffer);
        assertFalse("Non‑empty CyclicBuffer should not be reported as stale", staleWhenNonEmpty);
    }
}
