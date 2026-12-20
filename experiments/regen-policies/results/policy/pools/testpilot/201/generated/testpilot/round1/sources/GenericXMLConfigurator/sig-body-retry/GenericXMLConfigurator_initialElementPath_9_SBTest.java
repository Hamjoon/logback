package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import static org.junit.Assert.*;

public class GenericXMLConfigurator_initialElementPath_9_SBTest {

    // Subclass that makes the protected method accessible and fulfills the abstract contract
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op implementation – the test does not need any implicit rule handling
        }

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
        assertEquals("The initial ElementPath should be empty", "[]", firstPath.toString());

        // Second invocation – should produce a new instance
        ElementPath secondPath = configurator.exposeInitialElementPath();
        assertNotNull("second call must also not return null", secondPath);
        assertEquals("The second ElementPath should also be empty", "[]", secondPath.toString());

        // Ensure that each call returns a distinct object
        assertNotSame(
                "Each call to initialElementPath() should return a new ElementPath instance",
                firstPath, secondPath);
    }
}
