package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link SizeAndTimeBasedRollingPolicy#setMaxFileSize(FileSize)}.
 */
public class SizeAndTimeBasedRollingPolicy_setMaxFileSize_2_STest {

    @Test
    public void testSetMaxFileSize() throws Exception {
        // Arrange: create the rolling policy and a mock triggering policy
        SizeAndTimeBasedRollingPolicy policy = new SizeAndTimeBasedRollingPolicy();
        SizeAndTimeBasedFileNamingAndTriggeringPolicy mockTrigger =
                Mockito.mock(SizeAndTimeBasedFileNamingAndTriggeringPolicy.class);

        // Inject the mock into the private 'triggeringPolicy' field (declared in a superclass)
        Field triggerField = findFieldInHierarchy(SizeAndTimeBasedRollingPolicy.class, "triggeringPolicy");
        triggerField.setAccessible(true);
        triggerField.set(policy, mockTrigger);

        // Act: set a max file size
        FileSize size = FileSize.valueOf("10MB");
        policy.setMaxFileSize(size);

        // Assert: the triggering policy received the same size
        Mockito.verify(mockTrigger).setMaxFileSize(size);

        // Also verify that the rolling policy stored the size in its private field
        Field maxSizeField = findFieldInHierarchy(SizeAndTimeBasedRollingPolicy.class, "maxFileSize");
        maxSizeField.setAccessible(true);
        FileSize storedSize = (FileSize) maxSizeField.get(policy);
        assertEquals("The maxFileSize field should be updated", size, storedSize);
    }

    /**
     * Walks the class hierarchy to locate a declared field.
     *
     * @param clazz the class to start the search from
     * @param fieldName the name of the field to find
     * @return the {@link Field} object representing the requested field
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field findFieldInHierarchy(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(
                "Field '" + fieldName + "' not found in class hierarchy of " + clazz.getName());
    }
}
