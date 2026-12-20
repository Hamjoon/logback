package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SizeAndTimeBasedRollingPolicy#setMaxFileSize(FileSize)}.
 */
public class SizeAndTimeBasedRollingPolicy_setMaxFileSize_2_STest {

    @Test
    public void testSetMaxFileSize() throws Exception {
        // Arrange: create a policy instance and inject a mock triggering policy
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        @SuppressWarnings("unchecked")
        SizeAndTimeBasedFNATP<Object> mockFnatp = Mockito.mock(SizeAndTimeBasedFNATP.class);
        // The policy has a protected setter for the FNATP; use it if available,
        // otherwise fall back to reflection.
        try {
            policy.setTimeBasedFileNamingAndTriggeringPolicy(mockFnatp);
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Use reflection to set the private field directly
            Field f = SizeAndTimeBasedRollingPolicy.class
                    .getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
            f.setAccessible(true);
            f.set(policy, mockFnatp);
        }

        // Act: call setMaxFileSize with a concrete FileSize
        FileSize expectedSize = FileSize.valueOf("5MB");
        policy.setMaxFileSize(expectedSize);

        // Assert: the FNATP should have received the same FileSize
        Mockito.verify(mockFnatp, Mockito.times(1)).setMaxFileSize(expectedSize);

        // Additionally, verify that the policy's internal maxFileSize field was updated.
        Field maxFileSizeField = SizeAndTimeBasedRollingPolicy.class
                .getDeclaredField("maxFileSize");
        maxFileSizeField.setAccessible(true);
        FileSize actualSize = (FileSize) maxFileSizeField.get(policy);
        assertThat(actualSize, is(expectedSize));
    }
}
