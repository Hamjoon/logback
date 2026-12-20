package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DynamicConverter_setContext_7_STest {

    @Test
    public void testSetContext() throws Exception {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {};

        // Mock a delegate Converter (which also implements ContextAware)
        @SuppressWarnings("unchecked")
        Converter<Object> mockDelegate = (Converter<Object>) Mockito.mock(Converter.class);
        // Ensure the mock also implements ContextAware so we can verify setContext calls
        ContextAware mockContextAware = (ContextAware) mockDelegate;

        // Inject the mock delegate into the private 'delegate' field of DynamicConverter
        Field delegateField = DynamicConverter.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(converter, mockDelegate);

        // Mock a Context instance
        Context mockContext = Mockito.mock(Context.class);

        // Invoke the method under test
        converter.setContext(mockContext);

        // Verify that the delegate received the same context
        Mockito.verify(mockContextAware).setContext(mockContext);

        // Verify that the converter itself now holds the context
        assertSame("DynamicConverter should store the provided context",
                mockContext,
                ((ContextAwareBase) converter).getContext());
    }
}
