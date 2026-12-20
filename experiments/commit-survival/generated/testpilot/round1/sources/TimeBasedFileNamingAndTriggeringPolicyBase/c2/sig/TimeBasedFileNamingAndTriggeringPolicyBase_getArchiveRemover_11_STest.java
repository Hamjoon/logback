package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getArchiveRemover()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getArchiveRemover_11_STest {

    @Test
    public void testGetArchiveRemover() {
        // Create a mock ArchiveRemover
        ArchiveRemover mockRemover = Mockito.mock(ArchiveRemover.class);

        // Obtain a real‑method instance of the abstract class.
        // CALLS_REAL_METHODS makes concrete methods (like setArchiveRemover / getArchiveRemover)
        // execute their real code while abstract methods are left as stubs.
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the archive remover should be null
        assertNull("ArchiveRemover should be null before being set", policy.getArchiveRemover());

        // Set the mock remover
        policy.setArchiveRemover(mockRemover);

        // The getter must return the exact instance that was set
        assertSame("getArchiveRemover should return the instance set via setArchiveRemover",
                mockRemover, policy.getArchiveRemover());
    }
}
