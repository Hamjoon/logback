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
 *   <li>If the policy is started, {@code stop()} invokes {@code waitForAsynchronousJobToStop}
 *       for both the compression and clean‑up futures with the correct job names.</li>
 *   <li>After {@code stop()} completes, the policy is no longer marked as started
 *       (i.e. {@code super.stop()} was executed).</li>
 * </ul>
 */
public class TimeBasedRollingPolicy_stop_3_SBTest {

    @Test
    public void testStop() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a real instance and wrap it with a Mockito spy so we can
        //    verify protected method calls while still executing the real
        //    implementation of {@code stop()}.
        // -----------------------------------------------------------------
        TimeBasedRollingPolicy<Object> realPolicy = new TimeBasedRollingPolicy<>();
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> policy = Mockito.spy(realPolicy);

        // -----------------------------------------------------------------
        // 2. Mark the policy as started.  The {@code isStarted()} flag lives in
        //    ContextAwareBase (two levels up the hierarchy), so we set it via
        //    reflection.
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
        // 4. Stub the protected helper so the test does not block on real
        //    asynchronous work.
        // -----------------------------------------------------------------
        Mockito.doNothing()
               .when(policy)
               .waitForAsynchronousJobToStop(Mockito.any(Future.class), Mockito.anyString());

        // -----------------------------------------------------------------
        // 5. Invoke the method under test.
        // -----------------------------------------------------------------
        policy.stop();

        // -----------------------------------------------------------------
        // 6. Verify that the helper was called for both futures with the
        //    expected job names.
        // -----------------------------------------------------------------
        Mockito.verify(policy).waitForAsynchronousJobToStop(compressionFuture, "compression");
        Mockito.verify(policy).waitForAsynchronousJobToStop(cleanUpFuture, "clean-up");

        // -----------------------------------------------------------------
        // 7. Finally, ensure that the policy is no longer started – this
        //    proves that {@code super.stop()} was executed.
        // -----------------------------------------------------------------
        assertFalse("Policy should be stopped after stop()", policy.isStarted());
    }
}
