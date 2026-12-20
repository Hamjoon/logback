package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.RollingFileAppender;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_rollover_6_STest {

    @Test
    public void testRollover() throws Exception {
        // ----- set up a temporary directory and an active log file -----
        Path tempDir = Files.createTempDirectory("tbrpTest");
        tempDir.toFile().deleteOnExit();

        Path activeFile = tempDir.resolve("active.log");
        Files.write(activeFile, "log line".getBytes());
        activeFile.toFile().deleteOnExit();

        // ----- mock a RollingFileAppender that returns the active file name -----
        @SuppressWarnings("unchecked")
        RollingFileAppender<Object> parent = Mockito.mock(RollingFileAppender.class);
        Mockito.when(parent.getFile()).thenReturn(activeFile.toString());

        // ----- configure the TimeBasedRollingPolicy -----
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        policy.setParent(parent);

        // pattern includes seconds so the generated name is predictable within the test run
        String pattern = tempDir.resolve("test-%d{yyyy-MM-dd-HH-mm-ss}.log").toString();
        policy.setFileNamePattern(pattern);
        policy.start();

        assertTrue("Policy should have started", policy.isStarted());

        // ----- invoke rollover -----
        // capture the instant just before rollover to help with debugging (not used for strict matching)
        Instant beforeRollover = Instant.now();

        policy.rollover();

        // ----- verify that the active file has been renamed according to the pattern -----
        // The rolled‑over file name must match: test-YYYY-MM-DD-HH-mm-ss.log
        String rolledFileRegex = "test-\\d{4}-\\d{2}-\\d{2}-\\d{2}-\\d{2}-\\d{2}\\.log";

        try (Stream<Path> stream = Files.list(tempDir)) {
            List<Path> rolledFiles = stream
                    .filter(p -> p.getFileName().toString().matches(rolledFileRegex))
                    .collect(Collectors.toList());

            assertEquals("Exactly one rolled file should be present", 1, rolledFiles.size());

            Path rolledFile = rolledFiles.get(0);
            assertTrue("Rolled file must exist", Files.exists(rolledFile));

            // The rolled file's last‑modified time should be after the moment we captured
            // (allowing a small tolerance)
            long rolledTime = Files.getLastModifiedTime(rolledFile).toMillis();
            long beforeTime = beforeRollover.toEpochMilli();
            assertTrue("Rolled file timestamp should be after the test started",
                    rolledTime >= beforeTime);
        }

        // The original active file should no longer exist (it has been renamed)
        assertFalse("Original active file should have been renamed", Files.exists(activeFile));

        // Clean up (in case the test fails before deleteOnExit takes effect)
        Files.walk(tempDir)
                .sorted(Comparator.reverseOrder())
                .map(Path::toFile)
                .forEach(java.io.File::delete);
    }
}
