package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import static org.junit.Assert.*;

public class GenericXMLConfigurator_initialElementPath_9_SBTest {

    /**
     * Concrete subclass that implements the abstract method of {@link GenericXMLConfigurator}
     * and exposes the protected {@code initialElementPath()} method for testing.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op implementation – the test does not need any implicit rule handling.
        }

        public ElementPath exposeInitialElementPath() {
            return super.initialElementPath();
        }
    }

    /**
     * Tests that {@code GenericXMLConfigurator#initialElementPath()} returns a fresh,
     * non‑null {@link ElementPath} instance whose depth is zero.
     */
    @Test
    public void testInitialElementPath() {
        TestConfigurator configurator = new TestConfigurator();

        // First invocation
        ElementPath path1 = configurator.exposeInitialElementPath();
        assertNotNull("initialElementPath() must not return null", path1);
        assertEquals("The returned ElementPath should be empty (depth 0)", 0, path1.getDepth());

        // Second invocation – should be a different instance
        ElementPath path2 = configurator.exposeInitialElementPath();
        assertNotNull("Second call must also not return null", path2);
        assertEquals("The second ElementPath should also be empty (depth 0)", 0, path2.getDepth());
        assertNotSame("Each call should return a new ElementPath instance", path1, path2);
    }
}
