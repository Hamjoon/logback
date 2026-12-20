package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_getModelInterpretationContext_1_SBTest {

    @Test
    public void testGetModelInterpretationContext() throws Exception {
        // 1. Verify the default state – the field should be null before any configuration.
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        assertNull("ModelInterpretationContext should be null before it is set", configurator.getModelInterpretationContext());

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
