package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.zip.ZipEntry;

import static org.junit.Assert.*;

public class Compressor_computeZipEntry_3_STest {

    // Minimal concrete subclass that exposes the protected computeZipEntry method
    private static class TestCompressor extends Compressor {

        // Compressor requires a CompressionMode argument; any mode works for the test
        TestCompressor() {
            super(CompressionMode.GZIP);
        }

        @Override
        public void compress(String src, String target) throws IOException {
            // no‑op for testing
        }

        @Override
        public void uncompress(String src, String target) throws IOException {
            // no‑op for testing
        }

        public ZipEntry exposeComputeZipEntry(String filename) {
            return computeZipEntry(filename);
        }
    }

    @Test
    public void testComputeZipEntry() throws Exception {
        // ----- scenario 1 : real file with a known last‑modified time -----
        Path tempFile = Files.createTempFile("compressor-test-", ".log");
        try {
            // set a deterministic last‑modified timestamp
            long expectedTime = 123_456_789L;
            Files.setLastModifiedTime(tempFile, FileTime.fromMillis(expectedTime));

            TestCompressor compressor = new TestCompressor();

            // absolute path supplied to the method
            String absolutePath = tempFile.toAbsolutePath().toString();
            ZipEntry zipEntry = compressor.exposeComputeZipEntry(absolutePath);

            // the entry name must be the plain file name (no directory components)
            assertEquals("Entry name should be the base file name",
                    tempFile.getFileName().toString(),
                    zipEntry.getName());

            // the entry time must reflect the file's last‑modified time
            assertEquals("Entry time should match file's last modified time",
                    expectedTime,
                    zipEntry.getTime());
        } finally {
            Files.deleteIfExists(tempFile);
        }

        // ----- scenario 2 : Windows‑style path string (no actual file) -----
        // This checks that back‑slashes are correctly stripped to obtain the base name.
        String windowsPath = "C:\\some\\nested\\directory\\my-archive.txt";
        TestCompressor compressor = new TestCompressor();
        ZipEntry zipEntry = compressor.exposeComputeZipEntry(windowsPath);

        // Expected base name
        String expectedBaseName = "my-archive.txt";
        assertEquals("Base name should be extracted from Windows‑style path",
                expectedBaseName,
                zipEntry.getName());

        // Since the file does not exist, the time is expected to be 0 (FileUtil returns 0L on failure)
        assertEquals("Time should be 0 for non‑existent file",
                0L,
                zipEntry.getTime());
    }
}
