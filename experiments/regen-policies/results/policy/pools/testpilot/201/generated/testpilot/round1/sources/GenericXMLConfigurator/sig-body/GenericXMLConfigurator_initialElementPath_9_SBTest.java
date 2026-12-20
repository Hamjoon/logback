package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class GenericXMLConfigurator_initialElementPath_9_SBTest {

    // Subclass that makes the protected method accessible
    private static class TestConfigurator extends GenericXMLConfigurator {
        public ElementPath exposeInitialElementPath() {
            return super.initialElementPath();
        }
    }

    @Test
    public void testInitialElementPath() {
        TestConfigurator configurator = new TestConfigurator();

        // First invocation
        ElementPath firstPath = configurator.exposeInitialElementPath();
        assertNotNull("initialElementPath() must not return null", firstPath);
        // The path should be empty (no elements have been pushed yet)
        assertTrue("The initial ElementPath should be empty", firstPath.getElementPath().isEmpty());

        // Second invocation – should produce a new instance
        ElementPath secondPath = configurator.exposeInitialElementPath();
        assertNotNull("second call must also not return null", secondPath);
        assertTrue("The second ElementPath should also be empty", secondPath.getElementPath().isEmpty());

        // Ensure that each call returns a distinct object
        assertNotSame("Each call to initialElementPath() should return a new ElementPath instance",
                firstPath, secondPath);
    }
}
