package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_cleanAsynchronously_1_STest {

    @Test
    public void testCleanAsynchronously() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory for the test files
        Path tempDir = Files.createTempDirectory("tbar_test");
        tempDir.toFile().deleteOnExit();

        // pattern: <tempDir>/test-%d{yyyy-MM-dd}.log
        String pattern = tempDir.toAbsolutePath().toString() + File.separator + "test-%d{yyyy-MM-dd}.log";

        // create two files that match the pattern (older dates)
        Path file1 = tempDir.resolve("test-2023-01-01.log");
        Path file2 = tempDir.resolve("test-2023-01-02.log");
        Files.createFile(file1);
        Files.createFile(file2);
        // ensure they exist before cleaning
        assertTrue(Files.exists(file1));
        assertTrue(Files.exists(file2));

        // mock a Logback Context (only needed for the base class)
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getName()).thenReturn("mockContext");

        // configure the remover
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();
        remover.setContext(mockContext);
        remover.setFileNamePattern(new FileNamePattern(pattern, null));
        // maxHistory = 0 => no files should be retained
        remover.setMaxHistory(0);
        // we do not want any extra compression handling for this test
        remover.setCompressionMode(null);

        // ----- act -----------------------------------------------------------
        // invoke the asynchronous clean operation
        Instant now = Instant.now();
        Future<?> future = remover.cleanAsynchronously(now);
        // wait for the cleaning task to finish (timeout to avoid hanging)
        future.get(5, TimeUnit.SECONDS);

        // ----- assert --------------------------------------------------------
        // both files should have been deleted
        assertFalse("File 1 should be removed", Files.exists(file1));
        assertFalse("File 2 should be removed", Files.exists(file2));

        // clean up the temporary directory (if any files remain)
        Files.list(tempDir).forEach(p -> {
            try { Files.deleteIfExists(p); } catch (Exception ignored) {}
        });
        Files.deleteIfExists(tempDir);
    }
}
