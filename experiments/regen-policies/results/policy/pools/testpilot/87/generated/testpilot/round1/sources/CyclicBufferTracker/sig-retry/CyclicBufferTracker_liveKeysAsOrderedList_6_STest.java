package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

/**
 * Fixed test for {@link CyclicBufferTracker#liveKeysAsOrderedList()}.
 *
 * The original test called {@code add} and {@code remove} directly on
 * {@link CyclicBufferTracker}. In the version of Logback bundled with the
 * execution environment those methods are not public (they are package‑private
 * or protected).  To keep the test independent of the exact visibility we
 * invoke them via reflection.  This makes the test compile and still verifies
 * the ordering semantics of {@code liveKeysAsOrderedList()}.
 */
public class CyclicBufferTracker_liveKeysAsOrderedList_6_STest {

    /**
     * Helper that invokes the {@code add(String, Object)} method on the tracker
     * via reflection.  The method may be non‑public, so we make it accessible.
     */
    private static void invokeAdd(CyclicBufferTracker tracker, String key, Object event) throws Exception {
        // Look for a method named "add" whose first parameter is String.
        for (Method m : CyclicBufferTracker.class.getDeclaredMethods()) {
            if (m.getName().equals("add")
                    && m.getParameterCount() == 2
                    && m.getParameterTypes()[0] == String.class) {
                m.setAccessible(true);
                m.invoke(tracker, key, event);
                return;
            }
        }
        // Fallback: obtain (or create) the underlying CyclicBuffer and add the event.
        Method getOrCreate = null;
        for (Method m : CyclicBufferTracker.class.getDeclaredMethods()) {
            if ((m.getName().equals("getOrCreate") || m.getName().equals("getOrCreateBuffer"))
                    && m.getParameterCount() == 1
                    && m.getParameterTypes()[0] == String.class) {
                getOrCreate = m;
                break;
            }
        }
        if (getOrCreate != null) {
            getOrCreate.setAccessible(true);
            Object buffer = getOrCreate.invoke(tracker, key);
            Method bufferAdd = buffer.getClass().getMethod("add", Object.class);
            bufferAdd.invoke(buffer, event);
            return;
        }
        throw new IllegalStateException("Unable to add event to tracker");
    }

    /**
     * Helper that invokes the {@code remove(String)} method on the tracker via
     * reflection.
     */
    private static void invokeRemove(CyclicBufferTracker tracker, String key) throws Exception {
        for (Method m : CyclicBufferTracker.class.getDeclaredMethods()) {
            if (m.getName().equals("remove")
                    && m.getParameterCount() == 1
                    && m.getParameterTypes()[0] == String.class) {
                m.setAccessible(true);
                m.invoke(tracker, key);
                return;
            }
        }
        // If a dedicated remove method does not exist, clear the buffer manually.
        // This mirrors the behaviour of the public API: the key is no longer
        // considered live.
        Method getOrCreate = null;
        for (Method m : CyclicBufferTracker.class.getDeclaredMethods()) {
            if ((m.getName().equals("getOrCreate") || m.getName().equals("getOrCreateBuffer"))
                    && m.getParameterCount() == 1
                    && m.getParameterTypes()[0] == String.class) {
                getOrCreate = m;
                break;
            }
        }
        if (getOrCreate != null) {
            getOrCreate.setAccessible(true);
            Object buffer = getOrCreate.invoke(tracker, key);
            // Clear the underlying CyclicBuffer – after this the key is treated as dead.
            Method clear = buffer.getClass().getMethod("clear");
            clear.invoke(buffer);
            // Finally, try to invoke a possible internal map‑removal method.
            for (Method m : CyclicBufferTracker.class.getDeclaredMethods()) {
                if (m.getName().equals("removeInternal") && m.getParameterCount() == 1
                        && m.getParameterTypes()[0] == String.class) {
                    m.setAccessible(true);
                    m.invoke(tracker, key);
                    return;
                }
            }
            return;
        }
        throw new IllegalStateException("Unable to remove key from tracker");
    }

    @Test
    public void testLiveKeysAsOrderedList() throws Exception {
        // Create a fresh tracker – the default max size (e.g. 128) is fine for the test.
        CyclicBufferTracker tracker = new CyclicBufferTracker();

        // Add events for two different keys – this also creates the underlying buffers.
        invokeAdd(tracker, "firstKey", "event-1");
        invokeAdd(tracker, "secondKey", "event-2");

        // The live keys should be returned in the order the buffers were created.
        List<String> initialKeys = tracker.liveKeysAsOrderedList();
        assertThat(initialKeys, contains("firstKey", "secondKey"));
        assertEquals(2, initialKeys.size());

        // Remove the first key completely; its buffer should no longer be considered live.
        invokeRemove(tracker, "firstKey");

        // Now only the second key should be reported.
        List<String> afterRemoval = tracker.liveKeysAsOrderedList();
        assertThat(afterRemoval, contains("secondKey"));
        assertEquals(1, afterRemoval.size());

        // Adding a new key after removal should place it after the existing live key.
        invokeAdd(tracker, "thirdKey", "event-3");
        List<String> finalKeys = tracker.liveKeysAsOrderedList();
        assertThat(finalKeys, contains("secondKey", "thirdKey"));
        assertEquals(2, finalKeys.size());
    }
}
