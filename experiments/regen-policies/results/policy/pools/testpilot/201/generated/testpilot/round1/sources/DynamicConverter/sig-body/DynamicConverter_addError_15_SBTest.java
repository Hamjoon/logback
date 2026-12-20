package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DynamicConverter_addError_15_SBTest {

    @Test
    public void testAddError() throws Exception {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not used in this test
            }
        };

        // Mock the internal ContextAwareBase (cab) that DynamicConverter delegates to
        ContextAwareBase mockCab = Mockito.mock(ContextAwareBase.class);

        // Replace the real cab with our mock via reflection
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);

        // Prepare test data
        String errorMessage = "test error message";
        RuntimeException exception = new RuntimeException("test exception");

        // Invoke the method under test
        converter.addError(errorMessage, exception);

        // Verify that the call was delegated to the mocked ContextAwareBase
        Mockito.verify(mockCab).addError(errorMessage, exception);
    }
}
