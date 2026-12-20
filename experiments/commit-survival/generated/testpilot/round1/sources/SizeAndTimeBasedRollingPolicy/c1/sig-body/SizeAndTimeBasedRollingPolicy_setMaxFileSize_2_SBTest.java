package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SizeAndTimeBasedRollingPolicy#setMaxFileSize(FileSize)}.
 * The test verifies that the internal {@code maxFileSize} field is updated
 * correctly when the method is invoked, including overwriting a previous value.
 */
public class SizeAndTimeBasedRollingPolicy_setMaxFileSize_2_SBTest {

    @Test
    public void testSetMaxFileSize() throws Exception {
        // Create the rolling policy instance (raw type is sufficient for the test)
        SizeAndTimeBasedRollingPolicy<?> policy = new SizeAndTimeBasedRollingPolicy<>();

        // First size assignment
        FileSize firstSize = FileSize.valueOf("10MB");
        policy.setMaxFileSize(firstSize);

        // Verify that the private field holds the first value
        Field maxFileSizeField = SizeAndTimeBasedRollingPolicy.class.getDeclaredField("maxFileSize");
        maxFileSizeField.setAccessible(true);
        Object storedFirst = maxFileSizeField.get(policy);
        assertEquals("maxFileSize should be set to the first value", firstSize, storedFirst);

        // Second size assignment – should overwrite the previous value
        FileSize secondSize = FileSize.valueOf("20MB");
        policy.setMaxFileSize(secondSize);

        // Verify that the field now holds the second value
        Object storedSecond = maxFileSizeField.get(policy);
        assertEquals("maxFileSize should be overwritten with the second value", secondSize, storedSecond);
    }
}
