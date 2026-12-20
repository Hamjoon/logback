package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;

/**
 * Tests for {@link AbstractComponentTracker#allComponents()}.
 */
public class AbstractComponentTracker_allComponents_7_SBTest {

    /**
     * Concrete tracker used for the test. It simply tracks {@link String}
     * components.
     */
    private static class StringTracker extends AbstractComponentTracker<String> {
        // expose the protected addOrReplace and remove methods for the test
        @Override
        public void addOrReplace(String component) {
            super.addOrReplace(component);
        }

        @Override
        public void remove(String component) {
            super.remove(component);
        }
    }

    @Test
    public void testAllComponents() {
        // arrange
        StringTracker tracker = new StringTracker();
        String compLive = "liveComponent";
        String compLinger = "lingerComponent";

        // add two components – both will be in the live map initially
        tracker.addOrReplace(compLive);
        tracker.addOrReplace(compLinger);

        // move one component to the lingerers map by removing it
        tracker.remove(compLinger);

        // act
        Collection<String> all = tracker.allComponents();

        // assert
        assertEquals("There should be exactly two components reported", 2, all.size());
        assertTrue("Live component must be present", all.contains(compLive));
        assertTrue("Linger component must be present", all.contains(compLinger));
    }
}
