package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_getArchiveRemover_11_STest {

    @Test
    public void testGetArchiveRemover() throws Exception {
        // Create a mock of the abstract class that calls real methods
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy =
                (TimeBasedFileNamingAndTriggeringPolicyBase<Object>) Mockito.mock(
                        TimeBasedFileNamingAndTriggeringPolicyBase.class,
                        Mockito.CALLS_REAL_METHODS);

        // Initially the archive remover should be null
        assertNull("ArchiveRemover should be null before it is set", policy.getArchiveRemover());

        // Prepare a mock ArchiveRemover and inject it via reflection
        ArchiveRemover mockRemover = Mockito.mock(ArchiveRemover.class);
        Field archiveRemoverField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("archiveRemover");
        archiveRemoverField.setAccessible(true);
        archiveRemoverField.set(policy, mockRemover);

        // Verify that the getter returns the same instance that was injected
        assertSame("getArchiveRemover should return the instance that was set",
                mockRemover, policy.getArchiveRemover());
    }
}
