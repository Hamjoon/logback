package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code buildModelInterpretationContext()} method of
 * {@link GenericXMLConfigurator}. The test verifies that:
 * <ul>
 *   <li>A {@link ModelInterpretationContext} instance is created and stored.</li>
 *   <li>The stored instance holds the same {@link Context} that was set on the configurator.</li>
 *   <li>The {@link DefaultNestedComponentRegistry} inside the model interpretation context is non‑null.</li>
 * </ul>
 */
public class GenericXMLConfigurator_buildModelInterpretationContext_11_SBTest {

    @Test
    public void testBuildModelInterpretationContext() throws Exception {
        // Arrange: create a configurator and inject a mock Context
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        Context mockContext = Mockito.mock(Context.class);
        configurator.setContext(mockContext);

        // Act: invoke the protected method via reflection
        Method buildMethod = GenericXMLConfigurator.class
                .getDeclaredMethod("buildModelInterpretationContext");
        buildMethod.setAccessible(true);
        buildMethod.invoke(configurator);

        // Assert: the private field 'modelInterpretationContext' must be set
        Field micField = GenericXMLConfigurator.class
                .getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        Object micObj = micField.get(configurator);
        assertNotNull("modelInterpretationContext should not be null", micObj);
        assertTrue("modelInterpretationContext should be a ModelInterpretationContext",
                micObj instanceof ModelInterpretationContext);

        ModelInterpretationContext mic = (ModelInterpretationContext) micObj;

        // The ModelInterpretationContext must hold the same Context we supplied
        assertSame("Context inside ModelInterpretationContext must be the one set on configurator",
                mockContext, mic.getContext());

        // The DefaultNestedComponentRegistry inside the MIC must be non‑null
        DefaultNestedComponentRegistry registry = mic.getDefaultNestedComponentRegistry();
        assertNotNull("DefaultNestedComponentRegistry should be initialized", registry);
    }
}
