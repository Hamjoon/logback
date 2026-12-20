// Use this package and copy the imports your test needs.
package ch.qos.logback.core.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.spi.AbstractComponentTracker;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.spi.AbstractComponentTracker
// public int getComponentCount()
public class AbstractComponentTracker_getComponentCount_1_STest {

    @Test
    public void testGetComponentCount() {
        // Create a concrete instance of the abstract class
        AbstractComponentTracker tracker = new AbstractComponentTracker() {};

        // Initially the count should be zero
        assertEquals("Initial component count should be zero", 0, tracker.getComponentCount());

        // Add first component and verify count
        Object comp1 = new Object();
        tracker.addComponent(comp1);
        assertEquals("Component count after adding one component", 1, tracker.getComponentCount());

        // Add second component and verify count
        Object comp2 = new Object();
        tracker.addComponent(comp2);
        assertEquals("Component count after adding second component", 2, tracker.getComponentCount());

        // Remove first component and verify count
        tracker.removeComponent(comp1);
        assertEquals("Component count after removing one component", 1, tracker.getComponentCount());

        // Remove second component and verify count returns to zero
        tracker.removeComponent(comp2);
        assertEquals("Component count after removing all components", 0, tracker.getComponentCount());
    }
}
