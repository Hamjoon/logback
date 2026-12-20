package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import ch.qos.logback.core.spi.Component;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractComponentTracker#find(String)}.
 */
public class AbstractComponentTracker_find_2_SBTest {

    @Test
    public void testFind() {
        // Create a mock component with a known name
        Component mockComponent = Mockito.mock(Component.class);
        Mockito.when(mockComponent.getName()).thenReturn("myComponent");

        // Instantiate a concrete tracker (AbstractComponentTracker is not directly instantiable)
        AbstractComponentTracker<Component> tracker = new AbstractComponentTracker<Component>() {};

        // Register the component
        tracker.add(mockComponent);

        // 1. Verify that a lookup for the registered name returns the component
        Component found = tracker.find("myComponent");
        assertSame("find should return the component that was added", mockComponent, found);

        // 2. Verify that a lookup for an unknown name returns null
        assertNull("find should return null for an unknown key", tracker.find("unknownKey"));
    }
}
