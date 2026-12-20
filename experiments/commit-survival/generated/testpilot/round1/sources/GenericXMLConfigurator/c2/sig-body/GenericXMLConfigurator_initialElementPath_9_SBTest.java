package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class GenericXMLConfigurator_initialElementPath_9_SBTest {

    // Subclass that exposes the protected method for testing
    private static class TestConfigurator extends GenericXMLConfigurator {
        ElementPath getInitialElementPath() {
            return super.initialElementPath();
        }
    }

    @Test
    public void testInitialElementPath() {
        TestConfigurator configurator = new TestConfigurator();

        // First invocation
        ElementPath path1 = configurator.getInitialElementPath();
        assertNotNull("initialElementPath() must not return null", path1);
        // The path should be empty initially
        assertEquals("The initial ElementPath should be empty", 0, path1.size());

        // Second invocation should yield a different instance
        ElementPath path2 = configurator.getInitialElementPath();
        assertNotNull("Second call must also not return null", path2);
        assertNotSame("Each call should return a new ElementPath instance", path1, path2);
        assertEquals("The second ElementPath should also be empty", 0, path2.size());

        // Mutating one instance must not affect the other
        path1.add("root");
        assertEquals("After mutation, path1 should contain one element", 1, path1.size());
        assertEquals("path2 must remain unchanged after path1 mutation", 0, path2.size());
    }
}
