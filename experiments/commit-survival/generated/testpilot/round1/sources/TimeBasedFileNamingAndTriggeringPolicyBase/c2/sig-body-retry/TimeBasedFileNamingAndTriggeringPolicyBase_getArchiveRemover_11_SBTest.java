package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getArchiveRemover()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getArchiveRemover_11_SBTest {

    /**
     * Minimal concrete implementation of the abstract base class.
     */
    private static class ConcretePolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // For the purpose of this test the triggering logic is irrelevant.
            return false;
        }
    }

    @Test
    public void testGetArchiveRemover() throws Exception {
        // Create a concrete instance of the abstract base class.
        ConcretePolicy policy = new ConcretePolicy();

        // Initially the archive remover should be null.
        assertNull("ArchiveRemover should be null before it is set", policy.getArchiveRemover());

        // Create a mock ArchiveRemover.
        ArchiveRemover mockRemover = Mockito.mock(ArchiveRemover.class);

        // The ArchiveRemover field is protected in the base class, so we set it via reflection.
        Field archiveRemoverField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("archiveRemover");
        archiveRemoverField.setAccessible(true);
        archiveRemoverField.set(policy, mockRemover);

        // The getter must return the same instance that was set.
        assertSame("getArchiveRemover should return the ArchiveRemover that was set",
                mockRemover, policy.getArchiveRemover());
    }
}
