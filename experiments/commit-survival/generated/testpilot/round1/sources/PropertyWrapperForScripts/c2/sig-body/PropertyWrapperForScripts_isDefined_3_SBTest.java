package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.conditional.PropertyWrapperForScripts;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyWrapperForScripts_isDefined_3_SBTest {

    @Test
    public void testIsDefined() {
        // Arrange: set a system property that the OptionHelper will be able to find
        final String definedKey = "propertywrapperforscripts.test.defined";
        final String definedValue = "someValue";
        System.setProperty(definedKey, definedValue);

        // Create the wrapper under test. No local or context containers are needed for this test,
        // because OptionHelper.propertyLookup will fall back to System.getProperty when both are null.
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();

        try {
            // Act & Assert: the key we set should be reported as defined
            assertTrue("Expected key to be defined", wrapper.isDefined(definedKey));

            // Act & Assert: a key that has not been set should be reported as not defined
            String undefinedKey = "propertywrapperforscripts.test.undefined";
            assertFalse("Expected key to be undefined", wrapper.isDefined(undefinedKey));
        } finally {
            // Cleanup: remove the system property to avoid side‑effects on other tests
            System.clearProperty(definedKey);
        }
    }
}
