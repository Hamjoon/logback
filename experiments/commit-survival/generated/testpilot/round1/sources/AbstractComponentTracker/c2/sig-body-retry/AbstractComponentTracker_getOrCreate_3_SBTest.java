package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link AbstractComponentTracker#getOrCreate(String, long)}.
 *
 * <p>The test verifies two behaviours:
 * <ol>
 *   <li>When the key is absent, a new component is created via {@code buildComponent},
 *       stored in the live map and returned.</li>
 *   <li>When the same key is supplied again, the existing component is returned and
 *       its timestamp is updated.</li>
 * </ol>
 */
public class AbstractComponentTracker_getOrCreate_3_SBTest {

    @Test
    public void testGetOrCreate() throws Exception {
        // Arrange – create a concrete tracker that builds simple String components.
        TestTracker tracker = new TestTracker();

        // Act – first call: key does not exist, component should be created.
        String comp1 = tracker.getOrCreate("alpha", 100L);

        // Assert – component is created correctly and stored.
        assertEquals("alpha-comp", comp1);
        assertTrue(tracker.liveMap.containsKey("alpha"));

        Object entry1 = tracker.liveMap.get("alpha");
        assertNotNull(entry1);
        // use reflection to inspect the private Entry fields
        Field componentField = entry1.getClass().getDeclaredField("component");
        componentField.setAccessible(true);
        Field timestampField = entry1.getClass().getDeclaredField("timestamp");
        timestampField.setAccessible(true);

        assertSame(comp1, componentField.get(entry1));
        assertEquals(100L, timestampField.getLong(entry1));

        // Act – second call with the same key: component must be reused and timestamp updated.
        String comp2 = tracker.getOrCreate("alpha", 200L);

        // Assert – same instance is returned and timestamp is refreshed.
        assertSame(comp1, comp2);
        Object entry2 = tracker.liveMap.get("alpha");
        assertSame(entry1, entry2); // the map entry itself should be the same object
        assertEquals(200L, timestampField.getLong(entry2));
    }

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker} for testing.
     * It builds a String component that is simply the key suffixed with "-comp".
     */
    private static class TestTracker extends AbstractComponentTracker<String> {
        @Override
        protected String buildComponent(String key) {
            return key + "-comp";
        }

        @Override
        protected boolean isComponentStale(String key) {
            // For this test we never consider a component stale.
            return false;
        }
    }
}
