package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getArchiveRemover()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getArchiveRemover_11_SBTest {

    @Test
    public void testGetArchiveRemover() {
        // Create a concrete instance of the abstract base class using an anonymous subclass.
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy = new TimeBasedFileNamingAndTriggeringPolicyBase<Object>() {
            // No additional behaviour needed for this test.
        };

        // Initially the archive remover should be null.
        assertNull("ArchiveRemover should be null before it is set", policy.getArchiveRemover());

        // Create a mock ArchiveRemover and set it on the policy.
        ArchiveRemover mockRemover = Mockito.mock(ArchiveRemover.class);
        policy.setArchiveRemover(mockRemover);

        // The getter must return the same instance that was set.
        assertSame("getArchiveRemover should return the ArchiveRemover that was set", mockRemover, policy.getArchiveRemover());
    }
}
