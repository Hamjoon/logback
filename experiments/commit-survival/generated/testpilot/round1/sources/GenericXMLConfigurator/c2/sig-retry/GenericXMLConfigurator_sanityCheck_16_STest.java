package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.Model;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link GenericXMLConfigurator#sanityCheck(Model)}.
 */
public class GenericXMLConfigurator_sanityCheck_16_STest {

    /**
     * Exposes the protected {@code sanityCheck} method for testing and provides a concrete
     * implementation of the abstract {@code setImplicitRuleSupplier} method.
     */
    public static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
        @Override
        public void setImplicitRuleSupplier(SaxEventInterpreter supplier) {
            // No‑op implementation – not needed for this test.
        }

        public void callSanityCheck(Model model) {
            super.sanityCheck(model);
        }
    }

    @Test
    public void testSanityCheck() {
        // Arrange: create a context and a configurator instance
        Context context = new ContextBase();
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();
        configurator.setContext(context);

        // Mock a Model whose root element name is NOT "configuration"
        Model model = Mockito.mock(Model.class);
        ElementPath elementPath = Mockito.mock(ElementPath.class);
        Mockito.when(model.getElementPath()).thenReturn(elementPath);
        // Return a wrong element name (anything other than CoreConstants.CONFIGURATION_TAG)
        Mockito.when(elementPath.getElementName()).thenReturn("notConfiguration");

        // Act: invoke the sanity check
        configurator.callSanityCheck(model);

        // Assert: an error status should have been added to the context's status manager
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        boolean hasError = statusList.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR);
        assertTrue("Expected an error status after sanityCheck with an invalid root element", hasError);
    }
}
