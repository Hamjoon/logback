package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_getArchiveRemover_11_STest {

    @Test
    public void testGetArchiveRemover() throws Exception {
        // Create a minimal concrete subclass of the abstract base class
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy =
                new TimeBasedFileNamingAndTriggeringPolicyBase<Object>() {
                    @Override
                    public void start() { /* no‑op */ }

                    @Override
                    public void stop() { /* no‑op */ }

                    @Override
                    public boolean isStarted() { return true; }

                    // Correct signature for TriggeringPolicy
                    @Override
                    public boolean isTriggeringEvent(File activeFile, Object event) {
                        return false;
                    }

                    @Override
                    public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
                        return null;
                    }

                    @Override
                    public void rollover() { /* no‑op */ }
                };

        // Initially the archive remover should be null
        assertNull("ArchiveRemover should be null before being set", policy.getArchiveRemover());

        // Create a mock ArchiveRemover and inject it via reflection
        ArchiveRemover mockRemover = Mockito.mock(ArchiveRemover.class);
        Field archiveRemoverField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("archiveRemover");
        archiveRemoverField.setAccessible(true);
        archiveRemoverField.set(policy, mockRemover);

        // Verify that getArchiveRemover returns the injected mock
        assertSame("getArchiveRemover should return the instance that was set",
                mockRemover, policy.getArchiveRemover());
    }
}
