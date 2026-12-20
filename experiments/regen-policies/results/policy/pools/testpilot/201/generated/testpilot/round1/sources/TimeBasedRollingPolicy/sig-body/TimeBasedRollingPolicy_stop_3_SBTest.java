package ch.qos.logback.core.rolling;

import ch.qos.logback.core.spi.LifeCycleBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_stop_3_SBTest {

    @Test
    public void testStop() throws Exception {
        // Create a spy so we can verify protected method calls
        TimeBasedRollingPolicy<Object> policy = Mockito.spy(new TimeBasedRollingPolicy<>());

        // --------------------------------------------------------------------
        // 1. Mark the policy as started (the private 'started' flag lives in
        //    LifeCycleBase).  We set it via reflection instead of calling the
        //    real start() method (which would require a lot of configuration).
        // --------------------------------------------------------------------
        Field startedField = LifeCycleBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.setBoolean(policy, true);

        // --------------------------------------------------------------------
        // 2. Prepare mock futures for the asynchronous jobs that stop() should
        //    wait for.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Future<Object> compressionFuture = (Future<Object>) Mockito.mock(Future.class);
        @SuppressWarnings("unchecked")
        Future<Object> cleanUpFuture = (Future<Object>) Mockito.mock(Future.class);

        // The fields are private in TimeBasedRollingPolicy; set them via reflection.
        Field compField = TimeBasedRollingPolicy.class.getDeclaredField("compressionFuture");
        compField.setAccessible(true);
        compField.set(policy, compressionFuture);

        Field cleanField = TimeBasedRollingPolicy.class.getDeclaredField("cleanUpFuture");
        cleanField.setAccessible(true);
        cleanField.set(policy, cleanUpFuture);

        // --------------------------------------------------------------------
        // 3. Invoke the method under test.
        // --------------------------------------------------------------------
        policy.stop();

        // --------------------------------------------------------------------
        // 4. Verify that the protected helper was called for each future with the
        //    correct job name.
        // --------------------------------------------------------------------
        Mockito.verify(policy).waitForAsynchronousJobToStop(compressionFuture, "compression");
        Mockito.verify(policy).waitForAsynchronousJobToStop(cleanUpFuture, "clean-up");

        // --------------------------------------------------------------------
        // 5. Verify that the policy is no longer marked as started (super.stop()
        //    should have cleared the flag).
        // --------------------------------------------------------------------
        boolean startedAfter = startedField.getBoolean(policy);
        assertFalse("Policy should be stopped after stop()", startedAfter);
    }
}
