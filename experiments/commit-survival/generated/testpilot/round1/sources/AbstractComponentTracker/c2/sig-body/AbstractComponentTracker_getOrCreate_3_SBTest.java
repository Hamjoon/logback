package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getOrCreate_3_SBTest {

    /**
     * Tests the {@link AbstractComponentTracker#getOrCreate(String, long)} method.
     *
     * <p>The test verifies two behaviours in a single test method:
     * <ol>
     *   <li>When the key is absent, a new component is created via {@code buildComponent},
     *       stored in the live map and returned.</li>
     *   <li>When the same key is supplied again, the existing component is returned and
     *       its timestamp is updated.</li>
     * </ol>
     */
    @Test
    public void testGetOrCreate() {
        // Arrange – create a concrete tracker that builds simple String components.
        TestTracker tracker = new TestTracker();

        // Act – first call: key does not exist, component should be created.
        String comp1 = tracker.getOrCreate("alpha", 100L);

        // Assert – component is created correctly and stored.
        assertEquals("alpha-comp", comp1);
        assertTrue(tracker.liveMap.containsKey("alpha"));
        AbstractComponentTracker.Entry<String> entry1 = tracker.liveMap.get("alpha");
        assertSame(comp1, entry1.component);
        assertEquals(100L, entry1.timestamp);

        // Act – second call with the same key: component must be reused and timestamp updated.
        String comp2 = tracker.getOrCreate("alpha", 200L);

        // Assert – same instance is returned and timestamp is refreshed.
        assertSame(comp1, comp2);
        AbstractComponentTracker.Entry<String> entry2 = tracker.liveMap.get("alpha");
        assertSame(entry1, entry2); // the map entry itself should be the same object
        assertEquals(200L, entry2.timestamp);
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
    }
}
