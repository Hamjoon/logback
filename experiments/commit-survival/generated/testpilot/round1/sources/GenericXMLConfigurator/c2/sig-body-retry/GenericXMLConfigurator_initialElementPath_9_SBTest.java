package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import static org.junit.Assert.*;

public class GenericXMLConfigurator_initialElementPath_9_SBTest {

    // Subclass that exposes the protected method for testing
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op implementation – the test does not need any implicit rule handling
        }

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

        // The two instances are independent; mutation tests are omitted because
        // ElementPath does not expose a mutating method in this version of Logback.
    }
}
