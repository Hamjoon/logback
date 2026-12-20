package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class GenericXMLConfigurator_initialElementPath_9_STest {

    // Subclass to expose the protected method
    private static class TestConfigurator extends GenericXMLConfigurator {
        ElementPath exposeInitialElementPath() {
            return super.initialElementPath();
        }
    }

    @Test
    public void testInitialElementPath() {
        TestConfigurator configurator = new TestConfigurator();

        // Invoke the protected method via the subclass helper
        ElementPath elementPath = configurator.exposeInitialElementPath();

        // Verify that the returned ElementPath is not null
        assertNotNull("initialElementPath() should not return null", elementPath);

        // Verify that the path contains exactly one element
        assertEquals("initialElementPath() should contain exactly one element",
                1, elementPath.getElementPath().size());

        // Verify that the sole element is the expected root element name
        assertEquals("The root element should be the configuration element",
                CoreConstants.CONFIGURATION,
                elementPath.getElementPath().get(0));
    }
}
