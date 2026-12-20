package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getTopModel()}.
 */
public class ModelInterpretationContext_getTopModel_3_SBTest {

    @Test
    public void testGetTopModel() throws Exception {
        // Arrange: create a ModelInterpretationContext with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        JoranConfiguratorBase mockConfigurator = Mockito.mock(JoranConfiguratorBase.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockConfigurator);

        // Create a mock Model that will be used as the top model
        Model expectedTopModel = Mockito.mock(Model.class);

        // Try to set the top model via a public setter; if it does not exist, fall back to reflection
        try {
            // Most recent Logback versions expose a public setter
            java.lang.reflect.Method setter = ModelInterpretationContext.class
                    .getMethod("setTopModel", Model.class);
            setter.invoke(mic, expectedTopModel);
        } catch (NoSuchMethodException nsme) {
            // No public setter – set the private field directly
            java.lang.reflect.Field field = ModelInterpretationContext.class
                    .getDeclaredField("topModel");
            field.setAccessible(true);
            field.set(mic, expectedTopModel);
        }

        // Act: retrieve the top model
        Model actualTopModel = mic.getTopModel();

        // Assert: the retrieved model is the same instance that was set
        assertSame("getTopModel should return the model that was set as topModel",
                expectedTopModel, actualTopModel);
    }
}
