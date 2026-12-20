package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConfigurationEvent_toString_8_STest {

    @Test
    public void testToString() {
        // Create a SET_PROPERTY event with known values
        ConfigurationEvent event = new ConfigurationEvent(
                ConfigurationEvent.Type.SET_PROPERTY,
                "myOrigin",
                "myProp",
                "myValue");

        String result = event.toString();

        // Basic sanity checks on the format
        assertTrue("toString should start with the class name",
                result.startsWith("ConfigurationEvent"));

        // Verify that all supplied fields appear in the string representation
        assertThat(result, Matchers.allOf(
                Matchers.containsString("SET_PROPERTY"),
                Matchers.containsString("myOrigin"),
                Matchers.containsString("myProp"),
                Matchers.containsString("myValue")
        ));
    }
}
