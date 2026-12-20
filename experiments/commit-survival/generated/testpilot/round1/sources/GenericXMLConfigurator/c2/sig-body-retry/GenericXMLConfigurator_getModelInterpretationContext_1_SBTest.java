package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_getModelInterpretationContext_1_SBTest {

    /**
     * A minimal concrete implementation of {@link GenericXMLConfigurator} so that it can be
     * instantiated in the test.  The only abstract method in the current Logback source is
     * {@code addInstanceRules}, which we implement as a no‑op.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        protected void addInstanceRules(RuleStore ruleStore) {
            // No rules needed for this test.
        }
    }

    @Test
    public void testGetModelInterpretationContext() throws Exception {
        // 1. Verify the default state – the field should be null before any configuration.
        GenericXMLConfigurator configurator = new TestConfigurator();
        assertNull("ModelInterpretationContext should be null before it is set",
                configurator.getModelInterpretationContext());

        // 2. Prepare a mock Context (required by GenericXMLConfigurator's base class) and a mock MIC.
        Context mockContext = Mockito.mock(Context.class);
        configurator.setContext(mockContext);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // 3. Inject the mock ModelInterpretationContext via reflection.
        Field micField = GenericXMLConfigurator.class.getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        micField.set(configurator, mockMic);

        // 4. Retrieve the value through the public getter and verify it is the same instance.
        ModelInterpretationContext returnedMic = configurator.getModelInterpretationContext();
        assertSame("Getter must return the instance that was injected", mockMic, returnedMic);
    }
}
