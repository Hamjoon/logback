package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.Date;
import java.util.zip.GZIPInputStream;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_rollover_6_STest {

    @Test
    public void testRollover() throws Exception {
        // ---------- set up a temporary directory and a dummy log file ----------
        Path tempDir = Files.createTempDirectory("logback-test-");
        try {
            Path activeLog = tempDir.resolve("app.log");
            Files.write(activeLog, "log‑line‑1\nlog‑line‑2".getBytes());

            // ---------- create a mock RollingFileAppender ----------
            @SuppressWarnings("unchecked")
            RollingFileAppender<Object> mockAppender = Mockito.mock(RollingFileAppender.class);
            Mockito.when(mockAppender.getFile()).thenReturn(activeLog.toString());

            // ---------- create a Logback context ----------
            ContextBase context = new ContextBase();

            // ---------- configure the TimeBasedRollingPolicy ----------
            TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
            policy.setContext(context);
            policy.setParent(mockAppender);

            // pattern: <tempDir>/app-%d{yyyy-MM-dd}.log.gz
            String pattern = tempDir.resolve("app-%d{yyyy-MM-dd}.log.gz").toString();
            policy.setFileNamePattern(pattern);
            // we do not need any maxHistory for this test
            policy.setMaxHistory(0);
            // start the policy (initialises internal helpers)
            policy.start();

            // ---------- invoke rollover ----------
            policy.rollover(); // may throw RolloverFailure, let the test fail if it does

            // ---------- compute expected rolled file name ----------
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String datePart = sdf.format(new Date());
            Path expectedRolled = tempDir.resolve("app-" + datePart + ".log.gz");

            // ---------- assertions ----------
            // original file should have been renamed (i.e., no longer exists)
            assertFalse("Active log file should be renamed/removed after rollover", Files.exists(activeLog));

            // a gzipped file with the expected name must exist
            assertTrue("Compressed rolled file should exist", Files.exists(expectedRolled));

            // verify that the compressed file actually contains the original content
            try (InputStream fis = Files.newInputStream(expectedRolled);
                 GZIPInputStream gis = new GZIPInputStream(fis);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(gis))) {

                String line1 = reader.readLine();
                String line2 = reader.readLine();
                assertEquals("log‑line‑1", line1);
                assertEquals("log‑line‑2", line2);
                assertNull("No extra lines expected", reader.readLine());
            }

            // The policy should have created an ArchiveRemover (even if maxHistory=0)
            // We can verify that it was started (its started flag is true) via reflection.
            // This is a lightweight sanity‑check that the internal helper was wired.
            java.lang.reflect.Field removerField = TimeBasedRollingPolicy.class.getDeclaredField("archiveRemover");
            removerField.setAccessible(true);
            ArchiveRemover remover = (ArchiveRemover) removerField.get(policy);
            assertNotNull("ArchiveRemover should be instantiated", remover);
            // The remover is started during policy.start()
            java.lang.reflect.Method isStarted = remover.getClass().getMethod("isStarted");
            boolean started = (boolean) isStarted.invoke(remover);
            assertTrue("ArchiveRemover should be started", started);

        } finally {
            // clean up the temporary directory recursively
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder())
                 .forEach(p -> {
                     try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                 });
        }
    }
}
