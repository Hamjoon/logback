package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DynamicConverter_addInfo_10_SBTest {

    @Test
    public void testAddInfo() throws Exception {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not relevant for this test
            }
        };

        // Mock the internal ContextAwareBase (cab) that DynamicConverter delegates to
        ContextAwareBase mockCab = Mockito.mock(ContextAwareBase.class);

        // Replace the private/protected 'cab' field with our mock via reflection
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);

        // Invoke the method under test
        String testMessage = "test info message";
        converter.addInfo(testMessage);

        // Verify that the call was delegated to the mocked ContextAwareBase
        Mockito.verify(mockCab).addInfo(testMessage);
    }
}
