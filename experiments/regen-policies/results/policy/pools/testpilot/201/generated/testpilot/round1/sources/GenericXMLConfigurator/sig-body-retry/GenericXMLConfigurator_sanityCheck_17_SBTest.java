package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code sanityCheck(Model)} method of {@link GenericXMLConfigurator}.
 * The test uses a concrete subclass that exposes the method and a simple {@link Model}
 * implementation to verify that an invalid top‑level element causes a {@link JoranException}.
 */
public class GenericXMLConfigurator_sanityCheck_17_SBTest {

    /**
     * Simple subclass that makes the protected {@code sanityCheck} method public for testing
     * and provides a no‑op implementation of the abstract {@code setImplicitRuleSupplier}
     * method required by {@link GenericXMLConfigurator}.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rules are needed for this test.
        }

        void callSanityCheck(Model model) throws JoranException {
            super.sanityCheck(model);
        }
    }

    /**
     * Minimal concrete {@link Model} implementation that allows us to control the
     * element name and parent returned by {@code getElementName()} and {@code getParent()}.
     */
    private static class DummyModel extends Model {
        private final String elementName;
        private final Model parent;

        DummyModel(String elementName, Model parent) {
            this.elementName = elementName;
            this.parent = parent;
        }

        @Override
        public String getElementName() {
            return elementName;
        }

        @Override
        public Model getParent() {
            return parent;
        }
    }

    @Test
    public void testSanityCheck() {
        // Arrange: a model whose element name is not the expected "configuration"
        Model invalidRootModel = new DummyModel("invalidRoot", null);

        TestConfigurator configurator = new TestConfigurator();

        // Act & Assert: sanityCheck must throw JoranException for an invalid root element
        try {
            configurator.callSanityCheck(invalidRootModel);
            fail("Expected JoranException because the top model element is not 'configuration'");
        } catch (JoranException e) {
            // Verify that the exception message mentions the required "configuration" element
            assertThat(e.getMessage(), Matchers.containsString("configuration"));
        }
    }
}
