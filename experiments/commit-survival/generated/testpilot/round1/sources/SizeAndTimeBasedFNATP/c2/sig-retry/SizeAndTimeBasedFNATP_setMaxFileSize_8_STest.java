package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_setMaxFileSize_8_STest {

    /**
     * Helper that walks the class hierarchy looking for a declared field with the given name.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object, never {@code null}
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                // try the superclass
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }

    @Test
    public void testSetMaxFileSize() throws Exception {
        // Arrange: create the policy instance and a FileSize value
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        FileSize size = FileSize.valueOf("10MB"); // 10 * 1024 * 1024 bytes

        // Act: invoke the method under test
        fnatp.setMaxFileSize(size);

        // Assert: verify the private fields were updated correctly

        // 1. Verify the maxFileSize field holds the same FileSize instance (or an equal one)
        Field maxFileSizeField = findField(SizeAndTimeBasedFNATP.class, "maxFileSize");
        Object maxFileSizeValue = maxFileSizeField.get(fnatp);
        assertNotNull("maxFileSize should not be null after setMaxFileSize", maxFileSizeValue);
        assertTrue("maxFileSize should be of type FileSize", maxFileSizeValue instanceof FileSize);
        assertEquals("maxFileSize should match the value passed to setMaxFileSize",
                size.getSize(), ((FileSize) maxFileSizeValue).getSize());

        // 2. Verify the derived maxFileSizeInBytes field reflects the same size in bytes
        Field maxFileSizeInBytesField = findField(SizeAndTimeBasedFNATP.class, "maxFileSizeInBytes");
        long maxFileSizeInBytes = (Long) maxFileSizeInBytesField.get(fnatp);
        assertEquals("maxFileSizeInBytes should equal the size in bytes of the FileSize argument",
                size.getSize(), maxFileSizeInBytes);
    }
}
