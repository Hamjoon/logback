package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests that {@link DynamicConverter#addInfo(String)} correctly forwards the
 * message to its internal {@link ContextAwareBase} instance.
 */
public class DynamicConverter_addInfo_10_SBTest {

    /**
     * Verifies that a call to {@code addInfo} on a {@code DynamicConverter}
     * results in a call to {@code addInfo} on the internal {@code ContextAwareBase}
     * with the same message.
     */
    @Test
    public void testAddInfo() throws Exception {
        // Create a concrete instance of the abstract DynamicConverter.
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not needed for this test
            }
        };

        // Mock the internal ContextAwareBase (cab).
        ContextAwareBase mockCab = Mockito.mock(ContextAwareBase.class);

        // Replace the private/protected 'cab' field with the mock.
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);

        // The message we will pass to addInfo.
        String testMessage = "test info message";

        // Invoke the method under test.
        converter.addInfo(testMessage);

        // Verify that the mock's addInfo was called exactly once with the same message.
        verify(mockCab, times(1)).addInfo(testMessage);
    }
}
