package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.Compressor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_stop_3_STest {

    @Test
    public void testStop() throws Exception {
        // Create the policy instance (generic type is irrelevant for this test)
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();

        // Mock collaborators that the stop() method should delegate to
        ArchiveRemover mockRemover = Mockito.mock(ArchiveRemover.class);
        Compressor mockCompressor = Mockito.mock(Compressor.class);

        // Inject the mocks into the private fields of the policy
        setField(policy, "archiveRemover", mockRemover);
        setField(policy, "compressor", mockCompressor);

        // Simulate that the policy has been started
        setField(policy, "started", true);

        // Invoke the method under test
        policy.stop();

        // Verify that the collaborators were stopped exactly once
        Mockito.verify(mockRemover, Mockito.times(1)).stop();
        Mockito.verify(mockCompressor, Mockito.times(1)).stop();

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
