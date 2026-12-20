package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.junit.Before;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class CyclicBufferTrackerTest {

    private CyclicBufferTracker<String> tracker;

    @Before
    public void setUp() {
        tracker = new CyclicBufferTracker<>();
    }

    /*** 1. Constructor & default buffer size ***/
    @Test
    public void defaultBufferSizeIsCorrect() {
        assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, tracker.getBufferSize());
    }

    /*** 2. setBufferSize influences newly built components ***/
    @Test
    public void setBufferSizeChangesFutureBuffers() {
        int newSize = 100;
        tracker.setBufferSize(newSize);
        assertEquals(newSize, tracker.getBufferSize());

        CyclicBuffer<String> buffer = tracker.getOrCreate("key1", System.currentTimeMillis());
        assertEquals(newSize, buffer.getMaxSize());
    }

    /*** 3. buildComponent creates a CyclicBuffer of the configured size ***/
    @Test
    public void buildComponentCreatesBufferWithConfiguredSize() {
        tracker.setBufferSize(50);
        // use reflection to call the protected buildComponent method
        try {
            Method buildMethod = CyclicBufferTracker.class.getDeclaredMethod("buildComponent", String.class);
            buildMethod.setAccessible(true);
            @SuppressWarnings("unchecked")
            CyclicBuffer<String> buf = (CyclicBuffer<String>) buildMethod.invoke(tracker, "anyKey");
            assertNotNull(buf);
            assertEquals(50, buf.getMaxSize());
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /*** 4. processPriorToRemoval clears the underlying CyclicBuffer ***/
    @Test
    public void processPriorToRemovalClearsBuffer() throws Exception {
        CyclicBuffer<String> buffer = tracker.getOrCreate("clearMe", System.currentTimeMillis());
        buffer.add("first");
        buffer.add("second");
        assertEquals(2, buffer.length());

        // invoke the protected method via reflection
        Method clearMethod = CyclicBufferTracker.class.getDeclaredMethod("processPriorToRemoval", CyclicBuffer.class);
        clearMethod.setAccessible(true);
        clearMethod.invoke(tracker, buffer);

        assertEquals(0, buffer.length());
    }

    /*** 5. liveKeysAsOrderedList reflects insertion order of live components ***/
    @Test
    public void liveKeysOrderIsPreserved() {
        tracker.getOrCreate("first", System.currentTimeMillis());
        tracker.getOrCreate("second", System.currentTimeMillis());
        tracker.getOrCreate("third", System.currentTimeMillis());

        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertEquals(3, liveKeys.size());
        assertEquals("first", liveKeys.get(0));
        assertEquals("second", liveKeys.get(1));
        assertEquals("third", liveKeys.get(2));
    }

    /*** 6. lingererKeysAsOrderedList after endOfLife ***/
    @Test
    public void lingererKeysAfterEndOfLife() {
        tracker.getOrCreate("alive", System.currentTimeMillis());
        tracker.getOrCreate("toDie", System.currentTimeMillis());

        // move "toDie" to lingerers
        tracker.endOfLife("toDie");

        List<String> lingererKeys = tracker.lingererKeysAsOrderedList();
        assertEquals(1, lingererKeys.size());
        assertEquals("toDie", lingererKeys.get(0));

        // ensure the live list no longer contains the ended key
        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertFalse(liveKeys.contains("toDie"));
        assertTrue(liveKeys.contains("alive"));
    }

    /*** 7. removeStaleComponents clears lingerers after timeout ***/
    @Test
    public void removeStaleComponentsClearsAndRemovesLingerers() {
        // set timeout to zero so removal happens immediately
        tracker.setTimeout(0L);

        CyclicBuffer<String> buf = tracker.getOrCreate("temp", System.currentTimeMillis());
        buf.add("something");
        assertEquals(1, buf.length());

        // move to lingerers
        tracker.endOfLife("temp");

        // trigger removal
        tracker.removeStaleComponents(System.currentTimeMillis());

        // lingerers map should be empty
        assertTrue(tracker.lingererKeysAsOrderedList().isEmpty());

        // the buffer should have been cleared by processPriorToRemoval
        assertEquals(0, buf.length());

        // find should now return null
        assertNull(tracker.find("temp"));
    }

    /*** 8. getOrCreate returns the same instance for the same key ***/
    @Test
    public void getOrCreateReturnsSameInstanceForSameKey() {
        CyclicBuffer<String> first = tracker.getOrCreate("dupKey", System.currentTimeMillis());
        CyclicBuffer<String> second = tracker.getOrCreate("dupKey", System.currentTimeMillis());

        assertSame(first, second);
    }

    /*** 9. Setting an illegal buffer size leads to IllegalArgumentException on component creation ***/
    @Test(expected = IllegalArgumentException.class)
    public void illegalBufferSizeThrowsException() {
        tracker.setBufferSize(-5);
        // this call should trigger the exception from CyclicBuffer constructor
        tracker.getOrCreate("bad", System.currentTimeMillis());
    }

    /*** 10. Component count reflects live + lingerers ***/
    @Test
    public void componentCountReflectsAllTrackedComponents() {
        tracker.getOrCreate("live1", System.currentTimeMillis());
        tracker.getOrCreate("live2", System.currentTimeMillis());
        tracker.getOrCreate("live3", System.currentTimeMillis());

        tracker.endOfLife("live2");

        // three components were created, regardless of their state
        assertEquals(3, tracker.getComponentCount());
    }

    /*** 11. Max components limit is respected (default 64) ***/
    @Test
    public void maxComponentsLimitIsEnforced() {
        int max = tracker.getMaxComponents(); // default is 64
        for (int i = 0; i < max + 10; i++) {
            tracker.getOrCreate("key" + i, System.currentTimeMillis());
        }
        // the tracker must never exceed the configured max
        assertTrue(tracker.getComponentCount() <= max);
    }
}
