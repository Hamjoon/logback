package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class DynamicConverter_getContext_8_STest {

    @Test
    public void testGetContext() {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return "";
            }
        };

        // Initially the context should be null
        assertNull("Context should be null before being set", converter.getContext());

        // Mock a Context and set it on the converter
        Context mockContext = Mockito.mock(Context.class);
        converter.setContext(mockContext);

        // After setting, getContext should return the same instance
        assertSame("getContext should return the Context that was set", mockContext, converter.getContext());
    }
}
