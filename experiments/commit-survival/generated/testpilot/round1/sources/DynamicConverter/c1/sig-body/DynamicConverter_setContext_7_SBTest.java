package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DynamicConverter_setContext_7_SBTest {

    @Test
    public void testSetContext() throws Exception {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not relevant for this test
            }
        };

        // Mock a Context
        Context mockContext = Mockito.mock(Context.class);

        // Invoke the method under test
        converter.setContext(mockContext);

        // Use reflection to obtain the private 'cab' field
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        Object cabObject = cabField.get(converter);

        // Verify that the field is a ContextAware (actually a ContextAwareBase)
        assertTrue("cab should implement ContextAware", cabObject instanceof ContextAware);
        ContextAware cab = (ContextAware) cabObject;

        // The context stored inside 'cab' must be the same as the one we passed
        assertSame("Context set on DynamicConverter should be delegated to cab",
                mockContext, cab.getContext());
    }
}
