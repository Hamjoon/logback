package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link AbstractComponentTracker#endOfLife(String)}.
 */
public class AbstractComponentTracker_endOfLife_4_SBTest {

    @Test
    public void testEndOfLife() throws Exception {
        // Create a concrete instance of the (possibly abstract) tracker.
        AbstractComponentTracker<String> tracker = new AbstractComponentTracker<String>() {};

        // --------------------------------------------------------------------
        // 1. Populate the live map via the public add(...) method (if present).
        //    The AbstractComponentTracker API provides an add(String, C) method
        //    that stores the component in the liveMap.
        // --------------------------------------------------------------------
        tracker.add("testKey", "testComponent");

        // --------------------------------------------------------------------
        // 2. Obtain references to the internal maps using reflection.
        // --------------------------------------------------------------------
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> liveMap = (Map<String, Object>) liveMapField.get(tracker);

        Field lingerersMapField = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        lingerersMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> lingerersMap = (Map<String, Object>) lingerersMapField.get(tracker);

        // --------------------------------------------------------------------
        // 3. Verify that the component is initially in the live map.
        // --------------------------------------------------------------------
        assertTrue("Component should be in liveMap before endOfLife", liveMap.containsKey("testKey"));
        assertFalse("Component should not be in lingerersMap before endOfLife", lingerersMap.containsKey("testKey"));

        // --------------------------------------------------------------------
        // 4. Invoke endOfLife – the entry must be removed from liveMap and
        //    placed into lingerersMap.
        // --------------------------------------------------------------------
        tracker.endOfLife("testKey");

        // --------------------------------------------------------------------
        // 5. Assertions after endOfLife.
        // --------------------------------------------------------------------
        assertFalse("Component must be removed from liveMap after endOfLife", liveMap.containsKey("testKey"));
        assertTrue("Component must be present in lingerersMap after endOfLife", lingerersMap.containsKey("testKey"));

        // Verify that the stored entry still holds the original component.
        Object lingerEntry = lingerersMap.get("testKey");
        Field componentField = lingerEntry.getClass().getDeclaredField("component");
        componentField.setAccessible(true);
        Object storedComponent = componentField.get(lingerEntry);
        assertEquals("Stored component must be the original one", "testComponent", storedComponent);

        // --------------------------------------------------------------------
        // 6. Calling endOfLife with a non‑existent key must be a no‑op and
        //    must not throw any exception.
        // --------------------------------------------------------------------
        tracker.endOfLife("nonExistingKey"); // should simply return
        // No further assertions needed – the absence of an exception is the
        // verification for this part of the test.
    }
}
