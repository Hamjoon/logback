package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_setMaxFileSize_8_STest {

    /**
     * Helper that walks the class hierarchy to find a declared field.
     */
    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    @Test
    public void testSetMaxFileSize() throws Exception {
        // Create the policy instance (raw type is sufficient for the test)
        SizeAndTimeBasedFNATP<Object> policy = new SizeAndTimeBasedFNATP<>();

        // Mock the internal SizeBasedTriggeringPolicy and inject it via reflection
        @SuppressWarnings("unchecked")
        SizeBasedTriggeringPolicy<Object> mockSizePolicy = Mockito.mock(SizeBasedTriggeringPolicy.class);
        Field sizePolicyField = findField(SizeAndTimeBasedFNATP.class, "sizeBasedTriggeringPolicy");
        sizePolicyField.set(policy, mockSizePolicy);

        // Prepare a FileSize instance (10 MB)
        FileSize tenMb = new FileSize(10L * 1024L * 1024L);

        // Invoke the method under test
        policy.setMaxFileSize(tenMb);

        // Verify that the internal SizeBasedTriggeringPolicy received the same FileSize
        Mockito.verify(mockSizePolicy, Mockito.times(1)).setMaxFileSize(tenMb);

        // Verify that the private field 'maxFileSize' was updated accordingly
        Field maxFileSizeField = findField(SizeAndTimeBasedFNATP.class, "maxFileSize");
        Object fieldValue = maxFileSizeField.get(policy);
        assertNotNull("maxFileSize field should not be null after setting", fieldValue);
        assertEquals("maxFileSize field should contain the value passed to setMaxFileSize",
                tenMb, fieldValue);
    }
}
