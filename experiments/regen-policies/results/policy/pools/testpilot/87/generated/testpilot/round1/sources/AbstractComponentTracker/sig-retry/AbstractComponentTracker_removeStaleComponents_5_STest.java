package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class AbstractComponentTracker_removeStaleComponents_5_STest {

    /**
     * Helper that tries to obtain a declared field by a list of possible names.
     * If none of the names match, a {@link NoSuchFieldException} is thrown.
     */
    private static Field getField(Class<?> clazz, String... possibleNames) throws NoSuchFieldException {
        for (String name : possibleNames) {
            try {
                Field f = clazz.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                // try next name
            }
        }
        throw new NoSuchFieldException("None of the field names " + String.join(", ", possibleNames) + " exist in " + clazz);
    }

    @Test
    public void testRemoveStaleComponents() throws Exception {
        // --------------------------------------------------------------------
        // Create a real‑method mock of the abstract class so we can invoke the
        // concrete method under test.
        // --------------------------------------------------------------------
        AbstractComponentTracker tracker = Mockito.mock(AbstractComponentTracker.class,
                Mockito.CALLS_REAL_METHODS);

        // --------------------------------------------------------------------
        // Prepare internal state (the two maps used by AbstractComponentTracker)
        // --------------------------------------------------------------------
        // The field names have changed across Logback versions; we try both
        // the historic names and the newer ones.
        Field componentsField = getField(AbstractComponentTracker.class,
                "components", "componentMap", "componentMap", "componentMap_");
        @SuppressWarnings("unchecked")
        Map<String, Object> components = new ConcurrentHashMap<>();
        components.put("stale", new Object());
        components.put("fresh", new Object());
        componentsField.set(tracker, components);

        Field lastUsedField = getField(AbstractComponentTracker.class,
                "componentLastUsed", "componentLastUsedMap", "lastUsed");
        @SuppressWarnings("unchecked")
        Map<String, Long> componentLastUsed = new ConcurrentHashMap<>();
        long now = System.currentTimeMillis();

        // stale component: last used more than an hour ago
        componentLastUsed.put("stale", now - CoreConstants.MILLIS_IN_ONE_HOUR - 1);
        // fresh component: last used just now
        componentLastUsed.put("fresh", now);
        lastUsedField.set(tracker, componentLastUsed);

        // --------------------------------------------------------------------
        // Invoke the method under test
        // --------------------------------------------------------------------
        tracker.removeStaleComponents(now);

        // --------------------------------------------------------------------
        // Verify that only the fresh component remains in both maps
        // --------------------------------------------------------------------
        assertEquals("Only one component should remain after cleanup", 1, components.size());
        assertTrue("The remaining component should be 'fresh'", components.containsKey("fresh"));
        assertFalse("The stale component should have been removed", components.containsKey("stale"));

        assertEquals("Only one timestamp should remain after cleanup", 1, componentLastUsed.size());
        assertTrue("The remaining timestamp should be for 'fresh'", componentLastUsed.containsKey("fresh"));
        assertFalse("The stale timestamp should have been removed", componentLastUsed.containsKey("stale"));
    }
}
