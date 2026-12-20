package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_initialElementPath_9_STest {

    /**
     * Subclass that makes the protected {@code initialElementPath()} method
     * visible for testing and provides a no‑op implementation of the abstract
     * {@code setImplicitRuleSupplier} method required by {@link GenericXMLConfigurator}.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier needed for this test.
        }

        ElementPath exposeInitialElementPath() {
            return super.initialElementPath();
        }
    }

    @Test
    public void testInitialElementPath() {
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();

        // First invocation – should return a non‑null, empty ElementPath
        ElementPath path1 = configurator.exposeInitialElementPath();
        assertNotNull("initialElementPath() must not return null", path1);
        assertEquals("The initial ElementPath should be empty", 0, path1.size());

        // The path should be independent – a second call must give a new instance
        ElementPath path2 = configurator.exposeInitialElementPath();
        assertNotNull(path2);
        assertEquals("A fresh call must also return an empty ElementPath", 0, path2.size());
        assertNotSame("Each call must return a distinct ElementPath instance", path1, path2);
    }
}
