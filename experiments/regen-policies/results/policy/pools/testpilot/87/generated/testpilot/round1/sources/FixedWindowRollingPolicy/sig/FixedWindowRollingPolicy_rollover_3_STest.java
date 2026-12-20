package ch.qos.logback.core.rolling;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_rollover_3_STest {

    @Test
    public void testRollover() throws IOException {
        // ----- set up a temporary directory with an active log file -----
        Path tempDir = Files.createTempDirectory("fwrp-test-");
        try {
            Path activeFile = tempDir.resolve("test.log");
            Files.write(activeFile, "log line".getBytes(), StandardOpenOption.CREATE);

            // ----- mock a RollingFileAppenderBase to supply the active file name -----
            @SuppressWarnings("unchecked")
            RollingFileAppenderBase<Object> mockAppender = Mockito.mock(RollingFileAppenderBase.class);
            Mockito.when(mockAppender.getFileName()).thenReturn(activeFile.toString());

            // ----- configure the FixedWindowRollingPolicy -----
            FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
            policy.setContext(new LoggerContext());
            policy.setParent(mockAppender);
            // pattern: <tempDir>/test.%i.log  (no compression)
            String pattern = tempDir.resolve("test.%i.log").toString();
            policy.setFileNamePattern(new FileNamePattern(pattern, policy.getContext()));
            policy.setMinIndex(1);
            policy.setMaxIndex(3);
            policy.start();
            assertTrue("Policy should have started", policy.isStarted());

            // ----- invoke rollover -----
            policy.rollover();

            // ----- verify that the active file has been renamed to the first index -----
            Path rolledFile = tempDir.resolve("test.1.log");
            assertTrue("Rolled file should exist after rollover", Files.exists(rolledFile));
            assertFalse("Original active file should have been renamed", Files.exists(activeFile));

            // ----- verify content was moved correctly -----
            String rolledContent = new String(Files.readAllBytes(rolledFile));
            assertEquals("log line", rolledContent);
        } finally {
            // clean up the temporary directory recursively
            Files.walk(tempDir)
                 .sorted((p1, p2) -> p2.compareTo(p1)) // delete children before parents
                 .forEach(p -> {
                     try {
                         Files.deleteIfExists(p);
                     } catch (IOException ignored) {
                     }
                 });
        }
    }
}
