package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@link RollingPolicyBase#stop()} method.
 * The test verifies that the internal {@code started} flag is cleared
 * after {@code stop()} is invoked.
 */
public class RollingPolicyBase_stop_8_SBTest {

    @Test
    public void testStop() throws Exception {
        // Create a real‑method mock of the abstract class.
        RollingPolicyBase<?> policy = Mockito.mock(RollingPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        // Start the policy so that the internal flag is true.
        policy.start();
        assertTrue("Policy should be started after start()", getStartedFlag(policy));

        // Invoke stop() – the method under test.
        policy.stop();

        // Verify that the internal started flag is now false.
        assertFalse("Policy should not be started after stop()", getStartedFlag(policy));
    }

    /**
     * Uses reflection to read the protected {@code started} field from
     * {@link RollingPolicyBase}. This avoids relying on any public accessor
     * that might not exist in older Logback versions.
     */
    private static boolean getStartedFlag(RollingPolicyBase<?> policy) throws Exception {
        Field startedField = RollingPolicyBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        return startedField.getBoolean(policy);
    }
}
