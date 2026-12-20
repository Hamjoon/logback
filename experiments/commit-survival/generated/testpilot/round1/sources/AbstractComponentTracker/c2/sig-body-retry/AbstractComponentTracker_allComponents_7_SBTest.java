package ch.qos.logback.core.spi;

import org.junit.Test;
import java.util.Collection;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractComponentTracker_allComponents_7_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker} that never
     * treats a component as stale. It also exposes the {@code register} and
     * {@code deregister} methods as {@code public} so the test can use them.
     */
    private static class StringTracker extends AbstractComponentTracker<String> {

        @Override
        protected boolean isComponentStale(String component) {
            // For the purpose of this test we never consider a component stale.
            return false;
        }

        /** expose the protected register method */
        @Override
        public void register(String component) {
            super.register(component);
        }

        /** expose the protected deregister method */
        @Override
        public void deregister(String component) {
            super.deregister(component);
        }
    }

    @Test
    public void testAllComponents() {
        // Create a concrete instance of the tracker for String components
        AbstractComponentTracker<String> tracker = new StringTracker();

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
