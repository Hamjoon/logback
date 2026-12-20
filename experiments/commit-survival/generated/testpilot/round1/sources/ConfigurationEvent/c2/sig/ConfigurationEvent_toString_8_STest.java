package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.Action;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigurationEvent#toString()}.
 */
public class ConfigurationEvent_toString_8_STest {

    @Test
    public void testToString() {
        // Arrange – create a ConfigurationEvent with known values
        ConfigurationEvent event = new ConfigurationEvent(
                Action.ADD,               // action
                "myOrigin",               // origin
                "myKey",                  // key / property name
                "myValue"                 // value / property value
        );

        // Act – obtain the string representation
        String result = event.toString();

        // Assert – the string should contain all supplied parts and follow the expected format
        assertNotNull("toString() must not return null", result);
        assertThat("toString() should contain the action",
                result, Matchers.containsString(Action.ADD.name()));
        assertThat("toString() should contain the origin",
                result, Matchers.containsString("myOrigin"));
        assertThat("toString() should contain the key",
                result, Matchers.containsString("myKey"));
        assertThat("toString() should contain the value",
                result, Matchers.containsString("myValue"));
        assertThat("toString() should start with the class name",
                result, Matchers.startsWith(ConfigurationEvent.class.getSimpleName()));
    }
}
