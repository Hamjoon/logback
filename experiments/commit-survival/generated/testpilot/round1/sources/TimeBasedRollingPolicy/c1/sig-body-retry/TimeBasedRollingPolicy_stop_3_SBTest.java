package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_stop_3_SBTest {

    @Test
    public void testStop() throws Exception {
        // Create a real policy instance and spy on it so we can verify protected calls
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        TimeBasedRollingPolicy<Object> spyPolicy = Mockito.spy(policy);

        // Mock the asynchronous jobs that the policy may be waiting for
        @SuppressWarnings("unchecked")
        Future<Object> compressionFuture = (Future<Object>) Mockito.mock(Future.class);
        @SuppressWarnings("unchecked")
        Future<Object> cleanUpFuture = (Future<Object>) Mockito.mock(Future.class);

        // Inject the mocked futures into the policy via reflection
        java.lang.reflect.Field compField = TimeBasedRollingPolicy.class.getDeclaredField("compressionFuture");
        compField.setAccessible(true);
        compField.set(spyPolicy, compressionFuture);

        java.lang.reflect.Field cleanField = TimeBasedRollingPolicy.class.getDeclaredField("cleanUpFuture");
        cleanField.setAccessible(true);
        cleanField.set(spyPolicy, cleanUpFuture);

        // Mark the policy as started (the private 'started' flag lives in RollingPolicyBase)
        java.lang.reflect.Field startedField = RollingPolicyBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(spyPolicy, true);

        // Invoke the method under test
        spyPolicy.stop();

        // Verify that the policy attempted to wait for both asynchronous jobs by calling Future#get with a timeout
        Mockito.verify(compressionFuture).get(Mockito.anyLong(), Mockito.eq(TimeUnit.SECONDS));
        Mockito.verify(cleanUpFuture).get(Mockito.anyLong(), Mockito.eq(TimeUnit.SECONDS));

        // After stop() the policy must no longer be started
        assertFalse(spyPolicy.isStarted());
    }
}
