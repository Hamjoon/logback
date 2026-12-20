package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_stop_3_STest {

    /**
     * Verifies that {@link TimeBasedRollingPolicy#stop()}:
     * <ul>
     *   <li>invokes {@code stop()} on the {@link Compressor} when compression is enabled,</li>
     *   <li>invokes {@code stop()} on the {@link ArchiveRemover},</li>
     *   <li>clears the started flag (i.e. {@code isStarted()} returns {@code false}).</li>
     * </ul>
     */
    @Test
    public void testStop() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create the policy and inject mocks for its collaborators.
        // -----------------------------------------------------------------
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Mock compressor – should be stopped when compression mode is not NONE.
        Compressor mockCompressor = Mockito.mock(Compressor.class);
        // Mock archive remover – should always be stopped.
        ArchiveRemover mockRemover = Mockito.mock(ArchiveRemover.class);

        // Use reflection to set the private/protected fields inside the policy.
        setField(policy, "compressor", mockCompressor);
        setField(policy, "archiveRemover", mockRemover);
        // Enable compression (any mode other than NONE).
        setField(policy, "compressionMode", CompressionMode.GZ);

        // -----------------------------------------------------------------
        // 2. Mark the policy as started (normally done by start()).
        // -----------------------------------------------------------------
        // LifeCycleBase (a superclass) holds a private boolean 'started'.
        setStartedFlag(policy, true);
        assertTrue("Policy should be reported as started before stop()", policy.isStarted());

        // -----------------------------------------------------------------
        // 3. Invoke stop() and verify interactions.
        // -----------------------------------------------------------------
        policy.stop();

        // Verify that the compressor and archive remover were each asked to stop.
        // The stop() method is defined in the LifeCycle interface, which both
        // Compressor and ArchiveRemover implement via inheritance.
        Mockito.verify((LifeCycle) mockCompressor, Mockito.times(1)).stop();
        Mockito.verify((LifeCycle) mockRemover, Mockito.times(1)).stop();

        // After stop() the policy must report not started.
        assertFalse("Policy should report not started after stop()", policy.isStarted());
    }

    // -----------------------------------------------------------------
    // Helper: set a field (even if private) via reflection.
    // -----------------------------------------------------------------
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Class<?> cls = target.getClass();
        Field f = null;
        while (cls != null) {
            try {
                f = cls.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        if (f == null) {
            throw new NoSuchFieldException("Field '" + fieldName + "' not found in hierarchy of " + target.getClass());
        }
        f.setAccessible(true);
        f.set(target, value);
    }

    // -----------------------------------------------------------------
    // Helper: set the private 'started' flag defined in LifeCycleBase.
    // -----------------------------------------------------------------
    private static void setStartedFlag(Object target, boolean started) throws Exception {
        Class<?> cls = target.getClass();
        Field startedField = null;
        while (cls != null) {
            try {
                startedField = cls.getDeclaredField("started");
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        if (startedField == null) {
            throw new NoSuchFieldException("Field 'started' not found in hierarchy of " + target.getClass());
        }
        startedField.setAccessible(true);
        startedField.setBoolean(target, started);
    }
}
