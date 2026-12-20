package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModel_getSiftingModelProcessor_1_STest {

    @Test
    public void testGetSiftingModelProcessor() throws Exception {
        // Arrange – create a factory and give it a (mocked) Context.
        Context mockContext = Mockito.mock(Context.class);
        AppenderFactoryUsingSiftModel<Object> factory = new AppenderFactoryUsingSiftModel<>();
        // AppenderFactoryUsingSiftModel extends ContextAwareBase, therefore setContext is available.
        factory.setContext(mockContext);

        // Act – obtain the processor for a given value.
        String expectedValue = "mySiftValue";
        AppenderFactoryUsingSiftModel.SiftProcessor<Object> processor =
                factory.getSiftingModelProcessor(expectedValue);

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
