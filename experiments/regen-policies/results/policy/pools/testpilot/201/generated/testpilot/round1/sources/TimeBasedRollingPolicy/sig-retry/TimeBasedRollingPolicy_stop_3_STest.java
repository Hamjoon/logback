package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_stop_3_STest {

    @Test
    public void testStop() throws Exception {
        // Create the policy instance (generic type is irrelevant for this test)
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();

        // Create mocks that also implement LifeCycle, because TimeBasedRollingPolicy
        // stops collaborators via the LifeCycle interface.
        ArchiveRemover mockRemover = Mockito.mock(ArchiveRemover.class,
                Mockito.withSettings().extraInterfaces(LifeCycle.class));
        Compressor mockCompressor = Mockito.mock(Compressor.class,
                Mockito.withSettings().extraInterfaces(LifeCycle.class));

        // Inject the mocks into the private fields of the policy
        setField(policy, "archiveRemover", mockRemover);
        setField(policy, "compressor", mockCompressor);

        // Simulate that the policy has been started
        setField(policy, "started", true);

        // Invoke the method under test
        policy.stop();

        // Verify that the collaborators were stopped exactly once via the LifeCycle interface
        Mockito.verify((LifeCycle) mockRemover, Mockito.times(1)).stop();
        Mockito.verify((LifeCycle) mockCompressor, Mockito.times(1)).stop();

        // The policy should now report that it is not started
        assertFalse(policy.isStarted());
    }

    /**
     * Utility method to set a private (or otherwise inaccessible) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
