package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_initialElementPath_9_SBTest {

    @Test
    public void testInitialElementPath() {
        // GenericXMLConfigurator is protected, but we are in the same package,
        // so we can subclass it anonymously to instantiate it.
        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {
            // no additional behaviour needed
        };

        // First invocation
        ElementPath firstPath = configurator.initialElementPath();
        assertNotNull("initialElementPath() must not return null", firstPath);
        // The path should be empty right after creation
        assertTrue("The returned ElementPath should be empty", firstPath.isEmpty());

        // Second invocation – should produce a new instance, not the same object
        ElementPath secondPath = configurator.initialElementPath();
        assertNotNull("Second call to initialElementPath() must not return null", secondPath);
        assertTrue("The second ElementPath should also be empty", secondPath.isEmpty());
        assertNotSame("Each call to initialElementPath() must return a distinct instance",
                firstPath, secondPath);
    }
}
