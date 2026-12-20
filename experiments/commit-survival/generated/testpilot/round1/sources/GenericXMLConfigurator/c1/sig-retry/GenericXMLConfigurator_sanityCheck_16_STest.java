package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.Model;
import ch.qos.logback.core.joran.spi.ModelElement;
import ch.qos.logback.core.joran.spi.ImplicitRuleSupplier;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link GenericXMLConfigurator#sanityCheck(Model)}.
 */
public class GenericXMLConfigurator_sanityCheck_16_STest {

    /**
     * Subclass that exposes the protected {@code sanityCheck} method and
     * provides a no‑op implementation of the abstract {@code setImplicitRuleSupplier}
     * method required by {@link GenericXMLConfigurator}.
     */
    private static class TestableConfigurator extends GenericXMLConfigurator {
        void callSanityCheck(Model model) throws JoranException {
            // protected method can be called from subclass
            sanityCheck(model);
        }

        @Override
        public void setImplicitRuleSupplier(ImplicitRuleSupplier supplier) {
            // No‑op implementation – not needed for this test
        }
    }

    @Test
    public void testSanityCheck() {
        // ------------------------------------------------------------
        // Arrange – a configurator with a mocked Context (required by
        // ContextAwareBase) and two Model instances (valid / invalid).
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        TestableConfigurator configurator = new TestableConfigurator();
        configurator.setContext(mockContext);

        // ----- valid model – root element name is "configuration" -----
        Model validModel = Mockito.mock(Model.class);
        ModelElement validRoot = Mockito.mock(ModelElement.class);
        Mockito.when(validRoot.getName()).thenReturn(CoreConstants.CONFIGURATION);
        Mockito.when(validModel.getRootElement()).thenReturn(validRoot);

        // ----- invalid model – root element name is something else -----
        Model invalidModel = Mockito.mock(Model.class);
        ModelElement invalidRoot = Mockito.mock(ModelElement.class);
        Mockito.when(invalidRoot.getName()).thenReturn("invalidRoot");
        Mockito.when(invalidModel.getRootElement()).thenReturn(invalidRoot);

        // ------------------------------------------------------------
        // Act & Assert – valid model must NOT throw, invalid must throw.
        // ------------------------------------------------------------
        try {
            configurator.callSanityCheck(validModel);
        } catch (JoranException e) {
            fail("sanityCheck threw an exception for a valid model: " + e.getMessage());
        }

        try {
            configurator.callSanityCheck(invalidModel);
            fail("sanityCheck did not throw JoranException for an invalid model");
        } catch (JoranException e) {
            // Expected path – verify that the message mentions the expected root.
            assertThat(e.getMessage(), Matchers.containsString(CoreConstants.CONFIGURATION));
        }
    }
}
