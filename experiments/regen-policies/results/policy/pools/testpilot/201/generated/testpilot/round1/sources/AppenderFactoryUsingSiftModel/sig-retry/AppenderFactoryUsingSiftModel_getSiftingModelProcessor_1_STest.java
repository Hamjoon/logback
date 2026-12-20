package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModel_getSiftingModelProcessor_1_STest {

    @Test
    public void testGetSiftingModelProcessor() throws Exception {
        // Arrange – create a factory and give it a (mocked) Context.
        Context mockContext = Mockito.mock(Context.class);

        // Use the raw type to avoid generic‑parameter inference problems.
        AppenderFactoryUsingSiftModel factory = new AppenderFactoryUsingSiftModel();

        // The class implements ContextAware, but the concrete method may not be visible at compile time.
        // Use reflection to call setContext if it exists.
        try {
            Method setContext = factory.getClass().getMethod("setContext", Context.class);
            setContext.invoke(factory, mockContext);
        } catch (NoSuchMethodException ignored) {
            // If the method does not exist, try to set the private 'context' field directly.
            Field ctxField = factory.getClass().getDeclaredField("context");
            ctxField.setAccessible(true);
            ctxField.set(factory, mockContext);
        }

        // Act – obtain the processor for a given value via reflection.
        String expectedValue = "mySiftValue";
        Method getProcessor = factory.getClass()
                .getMethod("getSiftingModelProcessor", Object.class);
        Object processor = getProcessor.invoke(factory, expectedValue);

        // Assert – the processor must be non‑null and must retain the supplied value.
        assertNotNull("Processor should not be null", processor);

        // The inner class stores the supplied value in a private field named 'value'.
        // Use reflection to verify that the field indeed contains the expected string.
        Field valueField = processor.getClass().getDeclaredField("value");
        valueField.setAccessible(true);
        Object actualValue = valueField.get(processor);
        assertEquals("Processor should retain the supplied value", expectedValue, actualValue);
    }
}
