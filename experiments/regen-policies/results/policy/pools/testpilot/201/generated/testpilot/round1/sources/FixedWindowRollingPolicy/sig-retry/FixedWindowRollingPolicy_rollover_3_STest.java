package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests the {@link FixedWindowRollingPolicy#rollover()} method.
 * The test creates a temporary log file, configures a FixedWindowRollingPolicy
 * with a simple file name pattern (app.%i.log) and a max index of 3, then
 * invokes {@code rollover()} and verifies that the active file is renamed
 * to the first index file and that the original active file is recreated
 * (empty) for subsequent logging.
 */
public class FixedWindowRollingPolicy_rollover_3_STest {

    @Test
    public void testRollover() throws Exception {
        // ----- set‑up a temporary directory and an active log file -----
        Path tempDir = Files.createTempDirectory("ffrp-test-");
        File activeFile = tempDir.resolve("app.log").toFile();
        // write some content so we can verify the rename later
        Files.write(activeFile.toPath(), "original content".getBytes());

        // ----- configure a dummy FileAppender (required as the policy's parent) -----
        ContextBase context = new ContextBase();
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setFile(activeFile.getAbsolutePath());
        appender.start();

        // ----- configure the FixedWindowRollingPolicy -----
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(context);
        // the appender is the parent required by FixedWindowRollingPolicy
        policy.setParent(appender);
        // pattern using the %i token (index)
        policy.setFileNamePattern("app.%i.log");
        // we only need a small window for the test
        policy.setMaxIndex(3);
        // start the component (initialises internal helpers)
        policy.start();

        // ----- invoke rollover -----
        policy.rollover();

        // ----- verify that the active file has been renamed to index 1 -----
        File rolledFile = tempDir.resolve("app.1.log").toFile();
        assertTrue("Rolled file app.1.log should exist after rollover", rolledFile.exists());

        // the rolled file must contain the original content
        String rolledContent = new String(Files.readAllBytes(rolledFile.toPath()));
        assertEquals("Rolled file must contain the original log content",
                "original content", rolledContent);

        // ----- verify that a new (empty) active file has been created -----
        assertTrue("Active file app.log should still exist after rollover", activeFile.exists());
        assertEquals("Active file should be truncated (size 0) after rollover",
                0L, activeFile.length());

        // ----- clean‑up -----
        // stop the appender before deleting files
        appender.stop();
        rolledFile.delete();
        activeFile.delete();
        tempDir.toFile().delete();
    }
}
