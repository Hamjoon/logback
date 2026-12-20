package ch.qos.logback.core.joran;

import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_getModelInterpretationContext_1_SBTest {

    @Test
    public void testGetModelInterpretationContext() throws Exception {
        // Create a configurator instance
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();

        // The default instance should be non‑null (it is created in the constructor)
        ModelInterpretationContext defaultCtx = configurator.getModelInterpretationContext();
        assertNotNull("Default ModelInterpretationContext should not be null", defaultCtx);

        // Prepare a mock ModelInterpretationContext
        ModelInterpretationContext mockCtx = Mockito.mock(ModelInterpretationContext.class);

        // Replace the private field with the mock via reflection
        Field field = GenericXMLConfigurator.class.getDeclaredField("modelInterpretationContext");
        field.setAccessible(true);
        field.set(configurator, mockCtx);

        // Verify that the getter returns the mock we injected
        ModelInterpretationContext returnedCtx = configurator.getModelInterpretationContext();
        assertSame("Getter must return the instance that was set via reflection", mockCtx, returnedCtx);
    }
}
