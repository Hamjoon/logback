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
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.Future;

/**
 * Test for {@link TimeBasedRollingPolicy#stop()}.
 */
public class TimeBasedRollingPolicy_stop_3_SBTest {

    /**
     * A thin subclass that exposes the protected {@code started} flag so we can
     * force the policy into the “started” state without invoking the full
     * {@code start()} machinery.
     */
    private static class TestPolicy extends TimeBasedRollingPolicy {
        void setStarted(boolean started) {
            this.started = started; // 'started' is defined in LifeCycleBase (protected)
        }
    }

    @Test
    public void testStop() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a policy that pretends to be started and give it
        // mock futures for the asynchronous jobs.
        // ------------------------------------------------------------
        TestPolicy policy = new TestPolicy();
        policy.setStarted(true);

        @SuppressWarnings("unchecked")
        Future<Object> compressionFuture = (Future<Object>) Mockito.mock(Future.class);
        @SuppressWarnings("unchecked")
        Future<Object> cleanUpFuture = (Future<Object>) Mockito.mock(Future.class);

        // inject the mock futures into the private fields of TimeBasedRollingPolicy
        java.lang.reflect.Field compField = TimeBasedRollingPolicy.class
                .getDeclaredField("compressionFuture");
        compField.setAccessible(true);
        compField.set(policy, compressionFuture);

        java.lang.reflect.Field cleanField = TimeBasedRollingPolicy.class
                .getDeclaredField("cleanUpFuture");
        cleanField.setAccessible(true);
        cleanField.set(policy, cleanUpFuture);

        // Spy on the policy so we can verify protected method calls.
        TimeBasedRollingPolicy spyPolicy = Mockito.spy(policy);

        // ------------------------------------------------------------
        // Act – invoke the method under test.
        // ------------------------------------------------------------
        spyPolicy.stop();

        // ------------------------------------------------------------
        // Assert – verify that the asynchronous‑job‑waiting helper was called
        // for both futures and that the policy is no longer started.
        // ------------------------------------------------------------
        Mockito.verify(spyPolicy).waitForAsynchronousJobToStop(compressionFuture, "compression");
        Mockito.verify(spyPolicy).waitForAsynchronousJobToStop(cleanUpFuture, "clean-up");
        assertFalse("Policy should be stopped after stop()", spyPolicy.isStarted());
    }
}
