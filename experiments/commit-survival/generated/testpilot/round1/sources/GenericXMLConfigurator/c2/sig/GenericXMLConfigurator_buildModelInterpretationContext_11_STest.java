package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultProcessor;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_buildModelInterpretationContext_11_STest {

    @Test
    public void testBuildModelInterpretationContext() throws Exception {
        // Arrange: mock context and create a rule store
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore ruleStore = new SimpleRuleStore();

        // Use a subclass that exposes the protected method
        TestableConfigurator configurator = new TestableConfigurator();
        configurator.setContext(mockContext);
        configurator.setRuleStore(ruleStore);

        // Act: invoke the protected method
        configurator.callBuildModelInterpretationContext();

        // Assert: the ModelInterpretationContext has been created and wired correctly
        Field micField = GenericXMLConfigurator.class.getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        Object mic = micField.get(configurator);
        assertNotNull("ModelInterpretationContext should be created", mic);

        // The ModelInterpretationContext should hold the same RuleStore instance
        Field rsField = mic.getClass().getDeclaredField("ruleStore");
        rsField.setAccessible(true);
        Object rs = rsField.get(mic);
        assertSame("RuleStore should be the same instance", ruleStore, rs);

        // The ModelInterpretationContext should hold the same Context instance
        Field ctxField = mic.getClass().getDeclaredField("context");
        ctxField.setAccessible(true);
        Object ctx = ctxField.get(mic);
        assertSame("Context should be the same instance", mockContext, ctx);

        // The processor should be an instance of DefaultProcessor
        Field procField = mic.getClass().getDeclaredField("processor");
        procField.setAccessible(true);
        Object proc = procField.get(mic);
        assertTrue("Processor should be DefaultProcessor", proc instanceof DefaultProcessor);
    }

    /**
     * Subclass that makes the protected {@code buildModelInterpretationContext}
     * method accessible for testing.
     */
    private static class TestableConfigurator extends GenericXMLConfigurator {
        void callBuildModelInterpretationContext() {
            super.buildModelInterpretationContext();
        }
    }
}
