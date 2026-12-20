package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

/**
 * Test for {@link TimeBasedRollingPolicy#stop()}.
 *
 * The original test tried to access private members directly, which is not
 * allowed. This version uses reflection to set the {@code started} flag and
 * to inject mock {@link Future} instances. After invoking {@code stop()} we
 * verify that the asynchronous jobs were waited for (by checking that
 * {@code Future#get(...)} was called) and that the policy is no longer
 * started.
 */
public class TimeBasedRollingPolicy_stop_3_SBTest {

    @Test
    public void testStop() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a policy that pretends to be started and give it
        // mock futures for the asynchronous jobs.
        // ------------------------------------------------------------
        TimeBasedRollingPolicy policy = new TimeBasedRollingPolicy();

        // set the private 'started' flag to true via reflection
        java.lang.reflect.Field startedField = TimeBasedRollingPolicy.class
                .getSuperclass()               // LifeCycleBase
                .getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(policy, true);

        // mock the futures used by the policy
        @SuppressWarnings("unchecked")
        Future<Object> compressionFuture = (Future<Object>) Mockito.mock(Future.class);
        @SuppressWarnings("unchecked")
        Future<Object> cleanUpFuture = (Future<Object>) Mockito.mock(Future.class);

        // inject the mock futures into the private fields of the policy
        java.lang.reflect.Field compField = TimeBasedRollingPolicy.class
                .getDeclaredField("compressionFuture");
        compField.setAccessible(true);
        compField.set(policy, compressionFuture);

        java.lang.reflect.Field cleanField = TimeBasedRollingPolicy.class
                .getDeclaredField("cleanUpFuture");
        cleanField.setAccessible(true);
        cleanField.set(policy, cleanUpFuture);

        // ------------------------------------------------------------
        // Act – invoke the method under test.
        // ------------------------------------------------------------
        policy.stop();

        // ------------------------------------------------------------
        // Assert – verify that the asynchronous‑job‑waiting helper was
        // invoked (by checking that Future#get was called) and that the
        // policy is no longer started.
        // ------------------------------------------------------------
        // the private helper ultimately calls Future#get(long, TimeUnit)
        Mockito.verify(compressionFuture).get(Mockito.anyLong(),
                Mockito.any(TimeUnit.class));
        Mockito.verify(cleanUpFuture).get(Mockito.anyLong(),
                Mockito.any(TimeUnit.class));

        // after stop the futures should be cleared
        assertNull(compField.get(policy));
        assertNull(cleanField.get(policy));

        // and the started flag must be false
        boolean startedAfter = (boolean) startedField.get(policy);
        assertFalse("Policy should be stopped after stop()", startedAfter);
    }
}
