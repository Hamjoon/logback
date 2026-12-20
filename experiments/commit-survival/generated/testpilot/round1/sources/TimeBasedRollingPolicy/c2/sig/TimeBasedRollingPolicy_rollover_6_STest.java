package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Tests the {@link TimeBasedRollingPolicy#rollover()} method.
 */
public class TimeBasedRollingPolicy_rollover_6_STest {

    @Test
    public void testRollover() throws Exception {
        // ----- set up a temporary directory and an active log file -----
        Path tempDir = Files.createTempDirectory("logback-test");
        File activeFile = tempDir.resolve("active.log").toFile();

        // write some identifiable content to the active file
        try (FileWriter fw = new FileWriter(activeFile)) {
            fw.write("original content");
        }

        // ----- mock a RollingFileAppender that reports the active file name -----
        @SuppressWarnings("unchecked")
        RollingFileAppender<Object> parent = (RollingFileAppender<Object>) Mockito.mock(RollingFileAppender.class);
        Mockito.when(parent.getFile()).thenReturn(activeFile.getAbsolutePath());

        // ----- configure the TimeBasedRollingPolicy -----
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        policy.setParent(parent);
        // pattern without compression to keep the test simple
        String pattern = tempDir.resolve("test-%d{yyyy-MM-dd}.log").toString();
        policy.setFileNamePattern(pattern);
        policy.start();

        assertTrue("Policy should be started", policy.isStarted());

        // ----- invoke rollover -----
        policy.rollover();

        // ----- compute the expected archived file name (today's date) -----
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        File expectedArchive = tempDir.resolve("test-" + today + ".log").toFile();

        // ----- assertions -----
        // the archived file must exist and contain the original content
        assertTrue("Archived file should exist after rollover", expectedArchive.exists());
        assertEquals("Archived file should contain the original content",
                "original content", new String(Files.readAllBytes(expectedArchive.toPath())));

        // the original active file should have been recreated and be empty
        assertTrue("Active file should still exist after rollover", activeFile.exists());
        assertEquals("Active file should be empty after rollover", 0, activeFile.length());

        // clean up temporary files
        expectedArchive.delete();
        activeFile.delete();
        tempDir.toFile().delete();
    }
}
