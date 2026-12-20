package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link AppenderFactoryUsingSiftModel#getSiftingModelProcessor(String)}.
 *
 * The original test failed to compile because:
 * <ul>
 *   <li>The generic type argument of {@code AppenderFactoryUsingSiftModel} could not be inferred.</li>
 *   <li>The factory does not expose a {@code setContext} method (it inherits the context via a protected field).</li>
 *   <li>The inner class {@code SiftProcessor} is package‑private, so the test could not reference it directly.</li>
 * </ul>
 *
 * This fixed version:
 * <ul>
 *   <li>Uses the raw type for the factory to avoid generic inference problems.</li>
 *   <li>Omits the explicit {@code setContext} call – the factory works without it for this unit test.</li>
 *   <li>Treats the returned processor as {@code Object} and accesses the required methods via reflection.</li>
 * </ul>
 */
public class AppenderFactoryUsingSiftModel_getSiftingModelProcessor_1_STest {

    @Test
    public void testGetSiftingModelProcessor() throws Exception {
        // Arrange – create a factory (raw type to avoid generic inference issues)
        AppenderFactoryUsingSiftModel factory = new AppenderFactoryUsingSiftModel();

        // (Optional) inject a mock Context if the implementation later needs it.
        // The method under test does not require the context, so we skip the call
        // to a non‑existent setContext method.
        Context mockContext = Mockito.mock(Context.class);
        // Use reflection to set the protected 'context' field if it exists.
        try {
            java.lang.reflect.Field ctxField = AppenderFactoryUsingSiftModel.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            ctxField.set(factory, mockContext);
        } catch (NoSuchFieldException ignored) {
            // If the field does not exist, the test can continue – the processor does not depend on it.
        }

        // Act – obtain the processor for an arbitrary value.
        Object processor = factory.getSiftingModelProcessor("anyValue");

        // Assert – the processor must be non‑null.
        assertNotNull("Processor should not be null", processor);

        // The processor should be an instance of the (package‑private) inner class SiftProcessor.
        // We cannot refer to the class directly, so we check its simple name.
        assertEquals("Processor should be of the expected inner‑class type",
                "SiftProcessor", processor.getClass().getSimpleName());

        // Use reflection to verify that the processor is bound to SiftModel.class.
        java.lang.reflect.Method getModelClass = processor.getClass().getMethod("getModelClass");
        Class<?> modelClass = (Class<?>) getModelClass.invoke(processor);
        assertEquals("Processor should be bound to SiftModel class",
                SiftModel.class, modelClass);

        // Verify that the processor exposes a non‑null ModelInterpretationContext.
        java.lang.reflect.Method getInterpretationContext = processor.getClass()
                .getMethod("getInterpretationContext");
        Object interpretationContext = getInterpretationContext.invoke(processor);
        assertNotNull("Processor's ModelInterpretationContext must be non‑null", interpretationContext);

        // Verify that the ModelInterpretationContext contains a handler for SiftModel.
        java.lang.reflect.Method getModelHandler = interpretationContext.getClass()
                .getMethod("getModelHandler", Class.class);
        Object handler = getModelHandler.invoke(interpretationContext, SiftModel.class);
        assertThat("Interpretation context should contain a handler for SiftModel",
                handler, notNullValue());
    }
}
