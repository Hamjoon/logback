package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link TimeBasedRollingPolicy#stop()}.
 */
public class TimeBasedRollingPolicy_stop_3_STest {

    @Test
    public void testStop() throws Exception {
        // Create the policy instance (generic type is irrelevant for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Mock collaborators that the policy should stop
        ArchiveRemover mockArchiveRemover = mock(ArchiveRemover.class);
        Compressor mockCompressor = mock(Compressor.class);

        // Inject the mocks via reflection (fields are private)
        setPrivateField(policy, "archiveRemover", mockArchiveRemover);
        setPrivateField(policy, "compressor", mockCompressor);

        // Force the policy into a "started" state (the real start() method needs a lot of setup)
        setStartedFlag(policy, true);
        assertTrue("Policy should be reported as started before stop()", policy.isStarted());

        // Invoke the method under test
        policy.stop();

        // Verify that the collaborators were asked to stop (via the LifeCycle interface)
        verify((LifeCycle) mockArchiveRemover, times(1)).stop();
        verify((LifeCycle) mockCompressor, times(1)).stop();

        // The policy must now report that it is not started
        assertFalse("Policy should report not started after stop()", policy.isStarted());

        // Additionally, the internal started flag should be false (defensive check)
        assertFalse("Internal started flag must be false after stop()", (boolean) getPrivateField(policy, "started"));
    }

    /**
     * Utility to set a private field on an object via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Utility to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Walks the class hierarchy to locate a field with the given name.
     */
    private static Field findField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + clazz);
    }

    /**
     * Sets the protected 'started' flag defined in {@link ch.qos.logback.core.spi.LifeCycleBase}
     * (a superclass of {@link TimeBasedRollingPolicy}).
     */
    private static void setStartedFlag(Object target, boolean value) throws Exception {
        Field startedField = findField(target.getClass(), "started");
        startedField.setAccessible(true);
        startedField.setBoolean(target, value);
    }
}
