package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Constructor;

/**
 * Fixed test for {@link ConfigurationEvent#toString()}.
 *
 * The original test failed because the nested enum {@code Action} could not be
 * resolved (its location varies between Logback versions).  This version uses
 * reflection to locate the enum (whether it is nested inside {@code ConfigurationEvent}
 * or defined as a top‑level type) and to instantiate the {@code ConfigurationEvent}
 * instance.  The rest of the test remains unchanged.
 */
public class ConfigurationEvent_toString_9_STest {

    @Test
    public void testToString() throws Exception {
        // --------------------------------------------------------------------
        // Locate the enum that represents the action (ADD, REMOVE, …)
        // --------------------------------------------------------------------
        Class<?> actionEnumClass;
        Object addAction;

        try {
            // Most recent Logback versions: nested enum
            actionEnumClass = Class.forName("ch.qos.logback.core.spi.ConfigurationEvent$Action");
        } catch (ClassNotFoundException e) {
            // Older versions may have a top‑level enum named Action
            actionEnumClass = Class.forName("ch.qos.logback.core.spi.Action");
        }

        // Obtain the enum constant "ADD"
        @SuppressWarnings("unchecked")
        Class<? extends Enum<?>> enumType = (Class<? extends Enum<?>>) actionEnumClass;
        addAction = Enum.valueOf(enumType, "ADD");

        // --------------------------------------------------------------------
        // Construct the ConfigurationEvent instance via reflection
        // --------------------------------------------------------------------
        Constructor<ConfigurationEvent> ctor = ConfigurationEvent.class.getConstructor(
                actionEnumClass, String.class, String.class, String.class);
        ConfigurationEvent event = ctor.newInstance(
                addAction,
                "testOrigin",
                "myKey",
                "myValue");

        // --------------------------------------------------------------------
        // Verify the toString() output
        // --------------------------------------------------------------------
        String result = event.toString();

        assertNotNull("toString() must not return null", result);
        assertThat(result, Matchers.allOf(
                Matchers.containsString("ADD"),
                Matchers.containsString("testOrigin"),
                Matchers.containsString("myKey"),
                Matchers.containsString("myValue")
        ));
    }
}
