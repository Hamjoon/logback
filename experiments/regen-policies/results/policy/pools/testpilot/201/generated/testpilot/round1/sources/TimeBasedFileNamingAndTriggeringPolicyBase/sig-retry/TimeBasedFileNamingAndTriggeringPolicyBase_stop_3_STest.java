package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_stop_3_STest {

    @Test
    public void testStop() throws Exception {
        // Mock the ArchiveRemover that the policy should stop.
        ArchiveRemover mockRemover = Mockito.mock(ArchiveRemover.class);

        // Create a real‑method mock of the abstract base class.
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        // Inject the mock ArchiveRemover via reflection (the field is protected).
        java.lang.reflect.Field arField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("archiveRemover");
        arField.setAccessible(true);
        arField.set(policy, mockRemover);

        // Force the policy into the "started" state (the field lives in ContextAwareBase).
        java.lang.reflect.Field startedField = ContextAwareBase.class
                .getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(policy, true);

        // Verify the policy reports it is started before stop().
        assertTrue("Policy should be started before stop()", policy.isStarted());

        // Call the method under test.
        policy.stop();

        // The ArchiveRemover does not define a stop() method in this version,
        // so we only verify that the policy itself is no longer started.
        // (If ArchiveRemover were a LifeCycle, the verification could be added here.)

        // After stop() the policy must report it is no longer started.
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }
}
