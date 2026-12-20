package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;

/**
 * Test for {@link AbstractComponentTracker#allComponents()}.
 */
public class AbstractComponentTracker_allComponents_7_STest {

    /** Simple component with a name used for tracking. */
    static class DummyComponent {
        private final String name;

        DummyComponent(String name) {
            this.name = name;
        }

        String getName() {
            return name;
        }

        @Override
        public String toString() {
            return "DummyComponent{name='" + name + "'}";
        }
    }

    /** Concrete tracker that knows how to obtain a component's name. */
    static class DummyTracker extends AbstractComponentTracker<DummyComponent> {
        @Override
        protected String getComponentName(DummyComponent component) {
            return component.getName();
        }
    }

    @Test
    public void testAllComponents() {
        DummyTracker tracker = new DummyTracker();

        DummyComponent compA = new DummyComponent("A");
        DummyComponent compB = new DummyComponent("B");
        DummyComponent compC = new DummyComponent("C");

        // add three components
        tracker.addComponent(compA);
        tracker.addComponent(compB);
        tracker.addComponent(compC);

        // verify that allComponents returns exactly the three added components
        Collection<DummyComponent> all = tracker.allComponents();
        assertThat(all, Matchers.containsInAnyOrder(compA, compB, compC));

        // remove one component and verify the collection updates accordingly
        tracker.removeComponent(compB);
        Collection<DummyComponent> afterRemoval = tracker.allComponents();
        assertThat(afterRemoval, Matchers.containsInAnyOrder(compA, compC));
        assertEquals(2, afterRemoval.size());
    }
}
