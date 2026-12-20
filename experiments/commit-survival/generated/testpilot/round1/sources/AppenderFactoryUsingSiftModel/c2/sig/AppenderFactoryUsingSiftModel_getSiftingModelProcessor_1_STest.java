package ch.qos.logback.core.sift;

import ch.qos.logback.core.AppenderFactoryUsingSiftModel;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModel_getSiftingModelProcessor_1_STest {

    @Test
    public void testGetSiftingModelProcessor() throws Exception {
        // Arrange – create the factory and a mock Context (the factory expects a Context)
        AppenderFactoryUsingSiftModel<Object> factory = new AppenderFactoryUsingSiftModel<>();
        Context mockContext = Mockito.mock(Context.class);
        factory.setContext(mockContext);

        // Act – obtain the SiftProcessor for a given discriminating value
        String discriminatingValue = "testValue";
        SiftProcessor<Object> processor = factory.getSiftingModelProcessor(discriminatingValue);

        // Assert – the processor is not null and it stores the supplied value internally
        assertNotNull("The SiftProcessor returned by getSiftingModelProcessor must not be null", processor);

        // The SiftProcessor keeps the supplied value in a private field named 'value'.
        // Use reflection to verify that the field contains the expected string.
        java.lang.reflect.Field valueField = processor.getClass().getDeclaredField("value");
        valueField.setAccessible(true);
        Object actualValue = valueField.get(processor);
        assertEquals("The SiftProcessor should retain the discriminating value passed to the factory",
                discriminatingValue, actualValue);
    }
}
