package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.time.Instant;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_capTotalSize_5_STest {

    @Test
    public void testCapTotalSize() throws Exception {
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
            FileNamePattern pattern = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", mockContext);
            RollingCalendar rc = new RollingCalendar();               // uses default settings
            TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(pattern, rc);
            remover.setContext(mockContext);

            // The current Logback API does not expose setters for parentFile,
            // maxTotalSize, etc.  We therefore set the required private fields via reflection.
            setField(remover, "parentFile", tempDir);
            setField(remover, "maxTotalSize", new FileSize(400));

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
            File[] children = f.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        f.delete();
    }

    /** Utility to set a (possibly private) field via reflection. */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
