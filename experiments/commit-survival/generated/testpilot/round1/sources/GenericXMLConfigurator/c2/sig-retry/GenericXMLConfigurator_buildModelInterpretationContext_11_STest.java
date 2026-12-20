package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_buildModelInterpretationContext_11_STest {

    @Test
    public void testBuildModelInterpretationContext() throws Exception {
        // ----- Arrange -------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        // SimpleRuleStore now requires a Context in its constructor
        SimpleRuleStore ruleStore = new SimpleRuleStore(mockContext);

        TestableConfigurator configurator = new TestableConfigurator();
        configurator.setContext(mockContext);

        // The ruleStore field in GenericXMLConfigurator is protected; set it via reflection
        Field ruleStoreField = GenericXMLConfigurator.class.getDeclaredField("ruleStore");
        ruleStoreField.setAccessible(true);
        ruleStoreField.set(configurator, ruleStore);

        // ----- Act -----------------------------------------------------------
        configurator.callBuildModelInterpretationContext();

        // ----- Assert --------------------------------------------------------
        // 1. ModelInterpretationContext should have been created
        Field micField = GenericXMLConfigurator.class.getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        Object mic = micField.get(configurator);
        assertNotNull("ModelInterpretationContext should be created", mic);

        // 2. It must hold the same RuleStore instance we supplied
        Field micRuleStoreField = mic.getClass().getDeclaredField("ruleStore");
        micRuleStoreField.setAccessible(true);
        Object micRuleStore = micRuleStoreField.get(mic);
        assertSame("RuleStore should be the same instance", ruleStore, micRuleStore);

        // 3. It must hold the same Context instance we supplied
        Field micContextField = mic.getClass().getDeclaredField("context");
        micContextField.setAccessible(true);
        Object micContext = micContextField.get(mic);
        assertSame("Context should be the same instance", mockContext, micContext);

        // 4. Its processor must be an instance of the (package‑private) DefaultProcessor
        Field micProcessorField = mic.getClass().getDeclaredField("processor");
        micProcessorField.setAccessible(true);
        Object processor = micProcessorField.get(mic);
        assertNotNull("Processor should not be null", processor);
        Class<?> defaultProcessorClass = Class.forName("ch.qos.logback.core.joran.spi.DefaultProcessor");
        assertTrue("Processor should be DefaultProcessor", defaultProcessorClass.isInstance(processor));
    }

    /**
     * Subclass that exposes the protected {@code buildModelInterpretationContext}
     * method for testing and satisfies the abstract contract of
     * {@link GenericXMLConfigurator}.
     */
    private static class TestableConfigurator extends GenericXMLConfigurator {

        /** expose the protected method */
        void callBuildModelInterpretationContext() {
            super.buildModelInterpretationContext();
        }

        /** the abstract method required by GenericXMLConfigurator – not needed for this test */
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter implicitRuleSupplier) {
            // no‑op
        }
    }
}
