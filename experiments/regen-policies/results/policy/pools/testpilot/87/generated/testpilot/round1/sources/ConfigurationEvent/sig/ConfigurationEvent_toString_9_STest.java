package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConfigurationEvent_toString_9_STest {

    @Test
    public void testToString() {
        // Create a ConfigurationEvent with known values
        ConfigurationEvent event = new ConfigurationEvent(
                ConfigurationEvent.Action.ADD,
                "testOrigin",
                "myKey",
                "myValue");

        // Obtain its string representation
        String result = event.toString();

        // Basic sanity check
        assertNotNull("toString() must not return null", result);

        // Verify that the representation contains the supplied data
        assertThat(result, Matchers.allOf(
                Matchers.containsString("ADD"),
                Matchers.containsString("testOrigin"),
                Matchers.containsString("myKey"),
                Matchers.containsString("myValue")
        ));
    }
}
