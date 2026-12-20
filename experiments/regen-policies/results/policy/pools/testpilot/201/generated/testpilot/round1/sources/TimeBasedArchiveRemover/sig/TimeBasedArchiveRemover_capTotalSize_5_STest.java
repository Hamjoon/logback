package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Instant;
import java.util.Comparator;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_capTotalSize_5_STest {

    @Test
    public void testCapTotalSize() throws IOException {
        // ----- set‑up a temporary directory with three archive files -----
        File tempDir = Files.createTempDirectory("tbar_test").toFile();
        try {
            // file 1 – oldest, 100 bytes
            File f1 = new File(tempDir, "log-2023-01-01.txt");
            writeBytes(f1, 100);
            f1.setLastModified(Instant.parse("2023-01-01T00:00:00Z").toEpochMilli());

            // file 2 – middle, 200 bytes
            File f2 = new File(tempDir, "log-2023-01-02.txt");
            writeBytes(f2, 200);
            f2.setLastModified(Instant.parse("2023-01-02T00:00:00Z").toEpochMilli());

            // file 3 – newest, 300 bytes
            File f3 = new File(tempDir, "log-2023-01-03.txt");
            writeBytes(f3, 300);
            f3.setLastModified(Instant.parse("2023-01-03T00:00:00Z").toEpochMilli());

            // ----- configure the remover -----
            Context mockContext = Mockito.mock(Context.class);
            TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();
            remover.setContext(mockContext);
            remover.setParentFile(tempDir);
            // pattern that matches the three files above
            remover.setFileNamePattern(new FileNamePattern("log-%d{yyyy-MM-dd}.txt", mockContext));
            // total size limit = 400 bytes (total is 600 bytes → need to delete oldest files)
            remover.setMaxTotalSize(new FileSize(400));

            // ----- invoke the method under test -----
            remover.capTotalSize(Instant.now());

            // ----- verify that only the newest file remains -----
            assertTrue("Newest file should still exist", f3.exists());
            assertFalse("Oldest file should have been deleted", f1.exists());
            assertFalse("Middle file should have been deleted", f2.exists());

            // also verify that the remaining total size is within the limit
            long remainingSize = f3.length();
            assertTrue("Remaining size must be <= maxTotalSize", remainingSize <= 400);
        } finally {
            // clean up the temporary directory
            deleteRecursively(tempDir);
        }
    }

    /** Helper that writes exactly {@code size} zero bytes to {@code file}. */
    private static void writeBytes(File file, int size) throws IOException {
        byte[] data = new byte[size];
        Files.write(file.toPath(), data);
    }

    /** Recursively delete a file/directory. */
    private static void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }
}
