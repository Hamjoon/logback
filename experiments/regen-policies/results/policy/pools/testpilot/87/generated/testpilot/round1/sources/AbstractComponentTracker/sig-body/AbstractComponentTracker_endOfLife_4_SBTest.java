package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link AbstractComponentTracker#endOfLife(String)}.
 */
public class AbstractComponentTracker_endOfLife_4_SBTest {

    /**
     * Concrete subclass that exposes the protected maps for verification.
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {

        @Override
        protected String getComponentName(Object component) {
            // simple name for testing purposes
            return component.toString();
        }

        Map<String, Entry<Object>> getLiveMap() {
            return liveMap;
        }

        Map<String, Entry<Object>> getLingerersMap() {
            return lingerersMap;
        }
    }

    @Test
    public void testEndOfLife() {
        // Arrange
        TestTracker tracker = new TestTracker();
        String key = "testKey";
        Object component = new Object();

        // startOfLife puts an entry into liveMap
        tracker.startOfLife(key, component);
        assertTrue("liveMap should contain the key after startOfLife", tracker.getLiveMap().containsKey(key));
        assertFalse("lingerersMap should be empty before endOfLife", tracker.getLingerersMap().containsKey(key));

        // Act
        tracker.endOfLife(key);

        // Assert
        // The entry must have been removed from liveMap
        assertFalse("liveMap should no longer contain the key after endOfLife", tracker.getLiveMap().containsKey(key));

        // The entry must now be present in lingerersMap
        assertTrue("lingerersMap should contain the key after endOfLife", tracker.getLingerersMap().containsKey(key));

        // Verify that the stored entry still references the original component
        AbstractComponentTracker.Entry<Object> lingerEntry = tracker.getLingerersMap().get(key);
        assertNotNull("Lingerer entry should not be null", lingerEntry);
        assertSame("Component stored in lingerer entry should be the original component", component, lingerEntry.component);
    }
}
