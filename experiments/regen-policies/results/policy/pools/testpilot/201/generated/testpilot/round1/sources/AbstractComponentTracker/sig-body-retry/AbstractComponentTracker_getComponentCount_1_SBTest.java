package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link AbstractComponentTracker#getComponentCount()}.
 */
public class AbstractComponentTracker_getComponentCount_1_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractComponentTracker}
     * that does nothing in the lifecycle callbacks and never treats a component
     * as stale.
     */
    private static class DummyTracker extends AbstractComponentTracker<Object> {

        @Override
        protected void startComponent(Object component) {
            // no‑op for testing
        }

        @Override
        protected void stopComponent(Object component) {
            // no‑op for testing
        }

        @Override
        protected boolean isComponentStale(Object component) {
            // for the purpose of this test a component is never stale
            return false;
        }
    }

    @Test
    public void testGetComponentCount() {
        DummyTracker tracker = new DummyTracker();

        // initially both maps are empty
        assertThat(tracker.getComponentCount(), is(0));

        // add a component to the live map
        tracker.liveMap.put("live-1", new AbstractComponentTracker.Entry<>(new Object()));
        assertThat(tracker.getComponentCount(), is(1));

        // add a component to the lingerers map
        tracker.lingerersMap.put("linger-1", new AbstractComponentTracker.Entry<>(new Object()));
        assertThat(tracker.getComponentCount(), is(2));

        // add another live component
        tracker.liveMap.put("live-2", new AbstractComponentTracker.Entry<>(new Object()));
        assertThat(tracker.getComponentCount(), is(3));

        // remove one live component
        tracker.liveMap.remove("live-1");
        assertThat(tracker.getComponentCount(), is(2));

        // clear both maps
        tracker.liveMap.clear();
        tracker.lingerersMap.clear();
        assertThat(tracker.getComponentCount(), is(0));
    }
}
