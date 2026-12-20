package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@code setMaxFileSize(FileSize)} method of {@link SizeAndTimeBasedRollingPolicy}.
 * The test verifies that the internal {@code maxFileSize} field is updated and that the
 * associated {@link SizeAndTimeBasedFNATP} receives the same value.
 */
public class SizeAndTimeBasedRollingPolicy_setMaxFileSize_2_SBTest {

    @Test
    public void testSetMaxFileSize() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create the rolling policy instance (raw type to avoid generic noise)
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        // Mock the triggering policy that the rolling policy delegates to
        @SuppressWarnings("unchecked")
        SizeAndTimeBasedFNATP<Object> mockFnatp = (SizeAndTimeBasedFNATP<Object>) Mockito.mock(SizeAndTimeBasedFNATP.class);
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockFnatp);

        // Define the file size we will set
        FileSize expectedSize = FileSize.valueOf("10MB");

        // ----- Act -----------------------------------------------------------
        policy.setMaxFileSize(expectedSize);

        // ----- Assert --------------------------------------------------------
        // 1. Verify the rolling policy's internal maxFileSize field via reflection
        Field maxFileSizeField = SizeAndTimeBasedRollingPolicy.class.getDeclaredField("maxFileSize");
        maxFileSizeField.setAccessible(true);
        FileSize actualSize = (FileSize) maxFileSizeField.get(policy);
        assertThat(actualSize, is(expectedSize));

        // 2. Verify the mocked triggering policy received the same value
        Mockito.verify(mockFnatp, Mockito.times(1)).setMaxFileSize(expectedSize);
    }
}
