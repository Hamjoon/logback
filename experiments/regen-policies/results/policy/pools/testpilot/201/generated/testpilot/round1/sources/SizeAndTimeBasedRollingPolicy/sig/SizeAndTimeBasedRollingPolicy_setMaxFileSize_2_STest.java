package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.SizeAndTimeBasedFileNamingAndTriggeringPolicy;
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

        // Inject the mock into the private 'triggeringPolicy' field
        Field triggerField = SizeAndTimeBasedRollingPolicy.class.getDeclaredField("triggeringPolicy");
        triggerField.setAccessible(true);
        triggerField.set(policy, mockTrigger);

        // Act: set a max file size
        FileSize size = FileSize.valueOf("10MB");
        policy.setMaxFileSize(size);

        // Assert: the triggering policy received the same size
        Mockito.verify(mockTrigger).setMaxFileSize(size);

        // Also verify that the rolling policy stored the size in its private field
        Field maxSizeField = SizeAndTimeBasedRollingPolicy.class.getDeclaredField("maxFileSize");
        maxSizeField.setAccessible(true);
        FileSize storedSize = (FileSize) maxSizeField.get(policy);
        assertEquals("The maxFileSize field should be updated", size, storedSize);
    }
}
