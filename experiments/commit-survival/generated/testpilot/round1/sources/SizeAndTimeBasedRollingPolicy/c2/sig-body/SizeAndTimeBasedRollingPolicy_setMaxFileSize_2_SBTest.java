package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests the {@code setMaxFileSize(FileSize)} method of {@link SizeAndTimeBasedRollingPolicy}.
 * The test verifies that the internal {@code maxFileSize} field is updated and that the
 * associated {@link SizeAndTimeBasedFNATP} receives the same value.
 */
public class SizeAndTimeBasedRollingPolicy_setMaxFileSize_2_SBTest {

    @Test
    public void testSetMaxFileSize() {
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
        // 1. The rolling policy's own maxFileSize field should now hold the value
        assertThat(policy.getMaxFileSize(), is(expectedSize));

        // 2. The mocked triggering policy must have received the same value
        Mockito.verify(mockFnatp, Mockito.times(1)).setMaxFileSize(expectedSize);
    }
}
