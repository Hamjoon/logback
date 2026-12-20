package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.spi.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link GenericXMLConfigurator#initialElementPath()}.
 */
public class GenericXMLConfigurator_initialElementPath_9_STest {

    /**
     * Subclass that makes the protected {@code initialElementPath()} method visible for testing.
     */
    private static class TestableConfigurator extends GenericXMLConfigurator {
        ElementPath exposeInitialElementPath() {
            return super.initialElementPath();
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
        assertEquals("The sole element should be the configuration tag",
                CoreConstants.CONFIGURATION_TAG, path.getElementName(0));
    }
}
