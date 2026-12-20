package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.TimeBasedFileNamingAndTriggeringPolicyBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Tests the {@link TimeBasedRollingPolicy#rollover()} method.
 */
public class TimeBasedRollingPolicy_rollover_6_STest {

    @Test
    public void testRollover() throws Exception {
        // ----- 1. Set up a temporary directory with an "active" log file -----
        Path tempDir = Files.createTempDirectory("tbrpTest");
        Path activeFile = tempDir.resolve("active.log");
        Files.write(activeFile, "original content".getBytes(),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE);

        // ----- 2. Create a mock TimeBasedFileNamingAndTriggeringPolicyBase -----
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> mockPolicy =
                (TimeBasedFileNamingAndTriggeringPolicyBase<Object>) Mockito.mock(TimeBasedFileNamingAndTriggeringPolicyBase.class);
        // The file name that the policy says should be used for the rolled file
        Path rolledFile = tempDir.resolve("rolled.log");
        Mockito.when(mockPolicy.getCurrentPeriodsFileName())
               .thenReturn(rolledFile.toAbsolutePath().toString());

        // ----- 3. Configure the TimeBasedRollingPolicy instance -----
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        // The fileNamePattern is not used in this test, but it must be a valid pattern
        policy.setFileNamePattern("ignored-%d{yyyy-MM-dd}.log");
        // Inject the mock naming/triggering policy
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockPolicy);

        // The active file name is a private field; set it via reflection
        java.lang.reflect.Field activeFileField = TimeBasedRollingPolicy.class.getDeclaredField("activeFileName");
        activeFileField.setAccessible(true);
        activeFileField.set(policy, activeFile.toAbsolutePath().toString());

        // Start the policy (required before rollover)
        policy.start();

        // ----- 4. Invoke rollover -----
        policy.rollover();

        // ----- 5. Verify that the active file has been renamed to the rolled file -----
        assertFalse("Active file should have been renamed and thus not exist", Files.exists(activeFile));
        assertTrue("Rolled file should exist after rollover", Files.exists(rolledFile));

        // Verify the content was preserved
        String rolledContent = new String(Files.readAllBytes(rolledFile));
        assertEquals("original content", rolledContent);

        // ----- 6. Clean up -----
        Files.deleteIfExists(rolledFile);
        Files.deleteIfExists(tempDir);
    }
}
