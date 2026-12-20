package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.Future;

/**
 * Tests the {@code stop()} method of {@link TimeBasedRollingPolicy}.
 *
 * The test verifies that:
 * <ul>
 *   <li>If the policy is started, {@code stop()} invokes the internal
 *       {@code waitForAsynchronousJobToStop} logic for both the compression
 *       and clean‑up futures (the effect of this call is that the futures are
 *       cleared).</li>
 *   <li>After {@code stop()} completes, the policy is no longer marked as
 *       started (i.e. {@code super.stop()} was executed).</li>
 * </ul>
 */
public class TimeBasedRollingPolicy_stop_3_SBTest {

    @Test
    public void testStop() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a real instance of the policy.
        // -----------------------------------------------------------------
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // -----------------------------------------------------------------
        // 2. Mark the policy as started. The flag lives in ContextAwareBase,
        //    two levels up the hierarchy, so we set it via reflection.
        // -----------------------------------------------------------------
        Class<?> contextAwareBase = policy.getClass()
                                          .getSuperclass()   // RollingPolicyBase
                                          .getSuperclass();  // ContextAwareBase
        Field startedField = contextAwareBase.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.setBoolean(policy, true);

        // -----------------------------------------------------------------
        // 3. Prepare mock futures for the asynchronous jobs and inject them
        //    into the policy (the fields are protected in TimeBasedRollingPolicy).
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Future<Object> compressionFuture = (Future<Object>) Mockito.mock(Future.class);
        @SuppressWarnings("unchecked")
        Future<Object> cleanUpFuture = (Future<Object>) Mockito.mock(Future.class);

        Field compField = TimeBasedRollingPolicy.class.getDeclaredField("compressionFuture");
        compField.setAccessible(true);
        compField.set(policy, compressionFuture);

        Field cleanField = TimeBasedRollingPolicy.class.getDeclaredField("cleanUpFuture");
        cleanField.setAccessible(true);
        cleanField.set(policy, cleanUpFuture);

        // -----------------------------------------------------------------
        // 4. Invoke the method under test.
        // -----------------------------------------------------------------
        policy.stop();

        // -----------------------------------------------------------------
        // 5. Verify that the futures have been cleared – this is the observable
        //    effect of the private {@code waitForAsynchronousJobToStop}
        //    method being executed.
        // -----------------------------------------------------------------
        assertNull("compressionFuture should be cleared after stop()", compField.get(policy));
        assertNull("cleanUpFuture should be cleared after stop()", cleanField.get(policy));

        // -----------------------------------------------------------------
        // 6. Finally, ensure that the policy is no longer started – this proves
        //    that {@code super.stop()} was executed.
        // -----------------------------------------------------------------
        assertFalse("Policy should be stopped after stop()", policy.isStarted());
    }
}
