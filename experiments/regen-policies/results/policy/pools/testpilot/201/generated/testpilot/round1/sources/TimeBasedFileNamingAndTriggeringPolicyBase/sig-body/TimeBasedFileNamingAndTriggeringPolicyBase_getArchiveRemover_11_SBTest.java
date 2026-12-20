package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests the {@link TimeBasedFileNamingAndTriggeringPolicyBase#getArchiveRemover()} method.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getArchiveRemover_11_SBTest {

    @Test
    public void testGetArchiveRemover() throws Exception {
        // Create a mock ArchiveRemover that we will inject into the policy instance.
        ArchiveRemover mockRemover = Mockito.mock(ArchiveRemover.class);

        // Create a mock of the abstract base class that calls real methods.
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy =
                (TimeBasedFileNamingAndTriggeringPolicyBase<Object>) Mockito.mock(
                        TimeBasedFileNamingAndTriggeringPolicyBase.class,
                        Mockito.CALLS_REAL_METHODS);

        // Use reflection to set the protected 'archiveRemover' field.
        Field archiveRemoverField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("archiveRemover");
        archiveRemoverField.setAccessible(true);
        archiveRemoverField.set(policy, mockRemover);

        // Verify that the getter returns the same instance that was injected.
        ArchiveRemover returned = policy.getArchiveRemover();
        assertSame("The getter should return the ArchiveRemover that was set via reflection",
                mockRemover, returned);
    }
}
