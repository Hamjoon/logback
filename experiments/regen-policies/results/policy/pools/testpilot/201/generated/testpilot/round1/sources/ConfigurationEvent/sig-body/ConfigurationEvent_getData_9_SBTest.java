package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigurationEvent#getData()}.
 */
public class ConfigurationEvent_getData_9_SBTest {

    @Test
    public void testGetData() throws Exception {
        // The value we expect to be returned by getData()
        String expected = "testData";

        ConfigurationEvent event;

        // Try to find a constructor that accepts the data directly.
        try {
            Constructor<ConfigurationEvent> ctor = ConfigurationEvent.class.getDeclaredConstructor(Object.class);
            ctor.setAccessible(true);
            event = ctor.newInstance(expected);
        } catch (NoSuchMethodException nsme) {
            // No such constructor – fall back to a no‑arg constructor (if it exists)
            Constructor<ConfigurationEvent> defaultCtor = ConfigurationEvent.class.getDeclaredConstructor();
            defaultCtor.setAccessible(true);
            event = defaultCtor.newInstance();

            // Inject the expected value into the private 'data' field via reflection.
            Field dataField = ConfigurationEvent.class.getDeclaredField("data");
            dataField.setAccessible(true);
            dataField.set(event, expected);
        }

        // Invoke the method under test.
        Object actual = event.getData();

        // Verify that the returned object is exactly the one we set.
        assertEquals("ConfigurationEvent#getData() should return the data supplied at construction or via the private field",
                     expected, actual);
    }
}
