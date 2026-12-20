package ch.qos.logback.core.rolling;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_stop_3_SBTest {

    @Test
    public void testStop() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a spy of the policy so we can verify interactions with the
        //    mocked futures.
        // --------------------------------------------------------------------
        TimeBasedRollingPolicy<Object> policy = Mockito.spy(new TimeBasedRollingPolicy<>());

        // --------------------------------------------------------------------
        // 2. Mark the policy as started. The 'started' flag lives in a superclass
        //    (LifeCycleBase) that we cannot reference directly, so we locate it
        //    via reflection up the class hierarchy.
        // --------------------------------------------------------------------
        Field startedField = null;
        Class<?> c = policy.getClass();
        while (c != null) {
            try {
                startedField = c.getDeclaredField("started");
                break;
            } catch (NoSuchFieldException ignored) {
                c = c.getSuperclass();
            }
        }
        assertNotNull("Could not locate 'started' field in the class hierarchy", startedField);
        startedField.setAccessible(true);
        startedField.setBoolean(policy, true);

        // --------------------------------------------------------------------
        // 3. Prepare mock futures that the stop() method should wait for.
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
        // 4. Invoke the method under test.
        // --------------------------------------------------------------------
        policy.stop();

        // --------------------------------------------------------------------
        // 5. Verify that the policy waited for each asynchronous job.
        //    The private helper method calls Future#get(long, TimeUnit), so we
        //    verify that interaction.
        // --------------------------------------------------------------------
        Mockito.verify(compressionFuture).get(Mockito.anyLong(), Mockito.any(TimeUnit.class));
        Mockito.verify(cleanUpFuture).get(Mockito.anyLong(), Mockito.any(TimeUnit.class));

        // --------------------------------------------------------------------
        // 6. Verify that the policy is no longer marked as started.
        // --------------------------------------------------------------------
        boolean startedAfter = startedField.getBoolean(policy);
        assertFalse("Policy should be stopped after stop()", startedAfter);
    }
}
