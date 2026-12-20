package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.conditional.PropertyWrapperForScripts;
import org.junit.Test;

import static org.junit.Assert.*;

public class PropertyWrapperForScripts_isNull_2_SBTest {

    @Test
    public void testIsNull() {
        // create the wrapper and give it a proper PropertyContainer (a Context)
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        ContextBase context = new ContextBase();          // implements PropertyContainer
        wrapper.setContext(context);                     // initialise internal pc1

        // case 1: property is not defined anywhere → should be null
        String unknownKey = "non.existent.key." + System.nanoTime();
        assertTrue("isNull should return true for an unknown key", wrapper.isNull(unknownKey));

        // case 2: property is defined as a system property → should not be null
        String knownKey = "propertywrapperforscripts.testkey";
        String knownValue = "someValue";
        System.setProperty(knownKey, knownValue);
        try {
            assertFalse("isNull should return false for a known system property", wrapper.isNull(knownKey));
        } finally {
            // clean up the system property to avoid side‑effects on other tests
            System.clearProperty(knownKey);
        }
    }
}
