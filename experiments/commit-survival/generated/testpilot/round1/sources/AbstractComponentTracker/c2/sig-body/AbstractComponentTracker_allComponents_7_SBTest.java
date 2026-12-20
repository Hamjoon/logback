package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import org.junit.Test;
import java.util.Collection;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractComponentTracker_allComponents_7_SBTest {

    @Test
    public void testAllComponents() {
        // Create a concrete instance of the abstract tracker for String components
        AbstractComponentTracker<String> tracker = new AbstractComponentTracker<String>() {};

        // Register two components
        tracker.register("compA");
        tracker.register("compB");

        // Move one component to the lingerers map by deregistering it
        tracker.deregister("compA");

        // Retrieve all components (both live and lingerers)
        Collection<String> all = tracker.allComponents();

        // Verify that both components are present regardless of the map they reside in
        assertThat(all, containsInAnyOrder("compA", "compB"));
        assertEquals(2, all.size());
    }
}
