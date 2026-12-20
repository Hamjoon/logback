package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeBasedRollingPolicy#setTimeBasedFileNamingAndTriggeringPolicy(
 * TimeBasedFileNamingAndTriggeringPolicy)}.
 *
 * The test verifies that the supplied {@code TimeBasedFileNamingAndTriggeringPolicy}
 * instance is stored inside the {@code TimeBasedRollingPolicy} and can be retrieved
 * via the corresponding getter.
 */
public class TimeBasedRollingPolicy_setTimeBasedFileNamingAndTriggeringPolicy_4_SBTest {

    @Test
    public void testSetTimeBasedFileNamingAndTriggeringPolicy() {
        // Arrange: create a fresh TimeBasedRollingPolicy and a mock policy
        TimeBasedRollingPolicy<Object> rollingPolicy = new TimeBasedRollingPolicy<>();
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockTrigger =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);

        // Act: set the mock policy
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockTrigger);

        // Assert: the internal reference must be the same mock instance
        TimeBasedFileNamingAndTriggeringPolicy<Object> retrieved =
                rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();

        assertSame("The retrieved policy should be the same instance that was set",
                mockTrigger, retrieved);

        // Additional sanity check: the getter should not return null after setting
        assertNotNull("Getter should not return null after a policy has been set", retrieved);
    }
}
