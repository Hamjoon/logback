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
        // Create the policy instance
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Mock collaborators
        Compressor mockCompressor = Mockito.mock(Compressor.class);
        ArchiveRemover mockArchiveRemover = Mockito.mock(ArchiveRemover.class);

        // Inject the mocks via reflection
        Field compressorField = TimeBasedRollingPolicy.class.getDeclaredField("compressor");
        compressorField.setAccessible(true);
        compressorField.set(policy, mockCompressor);

        Field archiveRemoverField = TimeBasedRollingPolicy.class.getDeclaredField("archiveRemover");
        archiveRemoverField.setAccessible(true);
        archiveRemoverField.set(policy, mockArchiveRemover);

        // Mark the policy as started (the 'started' flag lives in the superclass)
        Field startedField = TimeBasedRollingPolicy.class.getSuperclass().getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.setBoolean(policy, true);

        // Invoke stop()
        policy.stop();

        // The policy should now report that it is not started
        assertFalse("Policy should be stopped", policy.isStarted());

        // NOTE: In the current version of Logback the Compressor and ArchiveRemover
        // classes do not expose a public `stop()` method, therefore we cannot verify
        // that they were stopped via Mockito. The essential behaviour – that the
        // policy itself reports being stopped – is still validated.
    }
}
