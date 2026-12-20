package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link GenericXMLConfigurator#initialElementPath()}.
 */
public class GenericXMLConfigurator_initialElementPath_9_STest {

    /**
     * Subclass that makes the protected {@code initialElementPath()} method visible for testing
     * and provides a no‑op implementation of the abstract method introduced in newer Logback
     * versions.
     */
    private static class TestableConfigurator extends GenericXMLConfigurator {

        /** Expose the protected method for the test. */
        ElementPath exposeInitialElementPath() {
            return super.initialElementPath();
        }

        /**
         * Newer Logback releases make {@code setImplicitRuleSupplier} abstract.
         * For the purpose of this test a no‑op implementation is sufficient.
         */
        @Override
        public void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op – the configurator does not need any implicit rules for this test
        }
    }

    @Test
    public void testInitialElementPath() {
        // Arrange – create a configurator and give it a mock Context (required by the base class)
        TestableConfigurator configurator = new TestableConfigurator();
        Context mockContext = Mockito.mock(Context.class);
        configurator.setContext(mockContext);

        // Act – obtain the initial element path
        ElementPath path = configurator.exposeInitialElementPath();

        // Assert – the path should contain exactly one element: the configuration tag
        assertNotNull("initialElementPath() must not return null", path);
        assertEquals("initialElementPath() should contain exactly one element", 1, path.size());

        // The constant may not be present in some Logback versions; fall back to the literal.
        String expectedTag = (CoreConstants.CONFIGURATION_TAG != null)
                ? CoreConstants.CONFIGURATION_TAG
                : "configuration";

        // ElementPath in recent Logback versions still provides getElementName(int)
        // If the method name changes, adjust accordingly.
        assertEquals("The sole element should be the configuration tag",
                expectedTag, path.getElementName(0));
    }
}
