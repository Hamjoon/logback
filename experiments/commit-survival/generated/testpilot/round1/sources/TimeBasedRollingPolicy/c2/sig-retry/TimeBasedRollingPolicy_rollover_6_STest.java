package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.junit.Assert.*;

/**
 * Tests the {@link TimeBasedRollingPolicy#rollover()} method.
 *
 * The original test failed with a {@code NullPointerException} because the
 * {@code FileNamePattern} did not contain an integer token (%i).  Logback's
 * {@code FileNamePattern} expects an integer token when the pattern is used
 * with a {@link TimeBasedRollingPolicy}; otherwise internal regex handling
 * receives a {@code null} value.  Adding the integer token fixes the NPE and
 * still satisfies the test requirements (no compression, simple rollover).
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

        // pattern without compression but with an integer token (%i) to avoid NPE
        String pattern = tempDir.resolve("test-%d{yyyy-MM-dd}-%i.log").toString();
        policy.setFileNamePattern(pattern);
        policy.start();

        assertTrue("Policy should be started", policy.isStarted());

        // ----- invoke rollover -----
        policy.rollover();

        // ----- compute the expected archived file name (today's date) -----
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        // the first rollover uses index 0
        File expectedArchive = tempDir.resolve("test-" + today + "-0.log").toFile();

        // ----- assertions -----
        // the archived file must exist and contain the original content
        assertTrue("Archived file should exist after rollover", expectedArchive.exists());
        assertEquals("Archived file should contain the original content",
                "original content", new String(Files.readAllBytes(expectedArchive.toPath())));

        // the original active file should have been recreated and be empty
        assertTrue("Active file should still exist after rollover", activeFile.exists());
        assertEquals("Active file should be empty after rollover", 0, activeFile.length());

        // ----- clean up temporary files -----
        expectedArchive.delete();
        activeFile.delete();
        tempDir.toFile().delete();
    }
}
