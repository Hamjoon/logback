package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_buildModelInterpretationContext_12_SBTest {

    /**
     * Subclass that makes the protected {@code buildModelInterpretationContext()}
     * method and the {@code modelInterpretationContext} field visible for the test.
     * It also provides a concrete implementation of the abstract
     * {@code setImplicitRuleSupplier} method required by {@link GenericXMLConfigurator}.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
        // expose the protected method
        public void invokeBuildModelInterpretationContext() {
            super.buildModelInterpretationContext();
        }

        // expose the protected field via a getter
        public ModelInterpretationContext getModelInterpretationContext() {
            return this.modelInterpretationContext;
        }

        // -----------------------------------------------------------------
        // The abstract method from GenericXMLConfigurator must be implemented.
        // For the purpose of this test a no‑op implementation is sufficient.
        // -----------------------------------------------------------------
        @Override
        public void setImplicitRuleSupplier(SaxEventInterpreter supplier) {
            // No implicit rule supplier needed for this unit test.
        }
    }

    @Test
    public void testBuildModelInterpretationContext() throws Exception {
        // Arrange – create a mock Context and the testable configurator
        Context mockContext = Mockito.mock(Context.class);
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();
        configurator.setContext(mockContext);

        // Act – invoke the protected method
        configurator.invokeBuildModelInterpretationContext();

        // Assert – the ModelInterpretationContext must have been created
        ModelInterpretationContext mic = configurator.getModelInterpretationContext();
        assertNotNull("ModelInterpretationContext should not be null after buildModelInterpretationContext()", mic);

        // The DefaultNestedComponentRegistry should also be instantiated and attached
        DefaultNestedComponentRegistry registry = mic.getDefaultNestedComponentRegistry();
        assertNotNull("DefaultNestedComponentRegistry should be non‑null", registry);

        // Verify that the registry contains at least one default rule.
        // The internal map is called 'componentRegistry' – we access it via reflection.
        Field mapField = DefaultNestedComponentRegistry.class.getDeclaredField("componentRegistry");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, ?> componentMap = (Map<String, ?>) mapField.get(registry);
        assertNotNull("Internal component registry map should not be null", componentMap);
        assertTrue("DefaultNestedComponentRegistry should contain at least one rule",
                componentMap.size() > 0);
    }
}
