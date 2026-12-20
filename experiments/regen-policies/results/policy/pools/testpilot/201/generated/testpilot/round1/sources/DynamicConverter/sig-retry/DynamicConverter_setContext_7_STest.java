package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DynamicConverter_setContext_7_STest {

    /**
     * A minimal concrete implementation of {@link DynamicConverter} that simply
     * returns {@code null} from {@code convert}. This satisfies the abstract
     * contract required for instantiation in the test.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null; // no conversion needed for this test
        }
    }

    @Test
    public void testSetContext() throws Exception {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new TestDynamicConverter();

        // Mock a delegate Converter (which also implements ContextAware via inheritance)
        @SuppressWarnings("unchecked")
        Converter<Object> mockDelegate = (Converter<Object>) Mockito.mock(Converter.class);

        // Inject the mock delegate into the private 'delegate' field of DynamicConverter
        Field delegateField = DynamicConverter.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(converter, mockDelegate);

        // Mock a Context instance
        Context mockContext = Mockito.mock(Context.class);

        // Invoke the method under test
        converter.setContext(mockContext);

        // Verify that the delegate received the same context
        Mockito.verify(mockDelegate).setContext(mockContext);

        // Verify that the converter itself now holds the context.
        // The context field is defined in ContextAwareBase; we obtain it via reflection.
        Field contextField = ContextAwareBase.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object storedContext = contextField.get(converter);

        assertSame("DynamicConverter should store the provided context",
                mockContext,
                storedContext);
    }
}
