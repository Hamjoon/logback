package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link GenericXMLConfigurator#initialElementPath()}.
 * The method is protected, therefore we expose it via a concrete subclass.
 */
public class GenericXMLConfigurator_initialElementPath_9_STest {

    /**
     * Simple concrete subclass that makes {@code initialElementPath()} public
     * and provides a no‑op implementation of the abstract method required by
     * {@link GenericXMLConfigurator}.
     */
    private static class TestableConfigurator extends GenericXMLConfigurator {
        @Override
        public void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rules are needed for this test.
        }

        public ElementPath getInitialElementPath() {
            return super.initialElementPath();
        }
    }

    @Test
    public void testInitialElementPath() {
        TestableConfigurator configurator = new TestableConfigurator();

        // Invoke the protected method via the public wrapper.
        ElementPath path = configurator.getInitialElementPath();

        // The path must not be null.
        assertNotNull("initialElementPath() returned null", path);

        // It should contain exactly one element – the root configuration element.
        assertEquals("Path should contain exactly one element", 1, path.size());

        // Verify that the sole element is the expected root element name.
        String expectedRoot = "configuration"; // CoreConstants.XML_ELEMENT_CONFIGURATION
        assertEquals("Root element name is incorrect", expectedRoot, path.getFirst());

        // Additionally, use Hamcrest for a more expressive assertion.
        assertThat("Path should start with the configuration element",
                path.getFirst(), Matchers.equalTo(expectedRoot));
    }
}
