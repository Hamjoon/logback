package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_find_2_STest {

    @Test
    public void testFind() {
        // Create a concrete instance of the abstract tracker for String components
        AbstractComponentTracker<String> tracker = new AbstractComponentTracker<String>() {};

        // Define a key/value pair and add it to the tracker
        String key = "testKey";
        String component = "testComponent";
        tracker.add(key, component);

        // Verify that find returns the component that was added
        assertSame("find should return the component associated with the key", component, tracker.find(key));

        // Verify that find returns null for a key that was never added
        assertNull("find should return null for an unknown key", tracker.find("unknownKey"));
    }
}
