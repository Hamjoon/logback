package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_isComponentStale_5_SBTest {

    /**
     * A concrete subclass that simply exposes the protected {@code isComponentStale}
     * method so it can be invoked from the test.
     */
    private static class ExposedTracker extends CyclicBufferTracker<Object> {
        @Override
        protected boolean isComponentStale(CyclicBuffer<Object> eCyclicBuffer) {
            // delegate to the superclass implementation (the one we are testing)
            return super.isComponentStale(eCyclicBuffer);
        }

        public boolean callIsComponentStale(CyclicBuffer<Object> buffer) {
            return isComponentStale(buffer);
        }
    }

    @Test
    public void testIsComponentStale() {
        // Create a cyclic buffer with a small capacity and populate it with a few elements.
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(3);
        buffer.add("first");
        buffer.add("second");
        buffer.add("third"); // buffer is now full

        // Instantiate the tracker and invoke the protected method via the public wrapper.
        ExposedTracker tracker = new ExposedTracker();
        boolean stale = tracker.callIsComponentStale(buffer);

        // The default implementation in CyclicBufferTracker always returns false.
        assertFalse("CyclicBufferTracker.isComponentStale should return false for any buffer", stale);
    }
}
