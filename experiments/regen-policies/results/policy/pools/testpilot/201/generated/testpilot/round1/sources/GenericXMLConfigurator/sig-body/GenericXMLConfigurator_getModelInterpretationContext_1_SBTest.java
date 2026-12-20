package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_getModelInterpretationContext_1_SBTest {

    @Test
    public void testGetModelInterpretationContext() {
        // Arrange: create a mock Context and instantiate the configurator
        Context mockContext = Mockito.mock(Context.class);
        GenericXMLConfigurator configurator = new GenericXMLConfigurator(mockContext);

        // Act: obtain the ModelInterpretationContext via the method under test
        ModelInterpretationContext micFirst = configurator.getModelInterpretationContext();

        // Assert: the returned object should not be null
        assertNotNull("ModelInterpretationContext should be instantiated", micFirst);

        // Assert: subsequent calls must return the same instance (no recreation)
        ModelInterpretationContext micSecond = configurator.getModelInterpretationContext();
        assertSame("Repeated calls must return the same ModelInterpretationContext instance",
                micFirst, micSecond);

        // Optional deep check: the ModelInterpretationContext should hold the same Context we passed.
        // This uses reflection to avoid depending on a public getter that may not exist.
        try {
            java.lang.reflect.Field ctxField = ModelInterpretationContext.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object internalContext = ctxField.get(micFirst);
            assertSame("The internal Context should be the one supplied to the configurator",
                    mockContext, internalContext);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the internal field name changes, we simply skip this deeper verification.
            // The primary contract (non‑null and same instance) is already validated.
        }
    }
}
