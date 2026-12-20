package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;

import java.io.File;
import java.util.zip.ZipEntry;

import static org.junit.Assert.*;

public class Compressor_computeZipEntry_3_STest {

    @Test
    public void testComputeZipEntry() throws Exception {
        // Create a temporary file with a known name and last‑modified timestamp
        File tempFile = File.createTempFile("compressorTest", ".log");
        try {
            // Set a deterministic last‑modified time (milliseconds since epoch)
            long expectedTime = 1_234_567_890L;
            assertTrue("Unable to set last modified time", tempFile.setLastModified(expectedTime));

            // Verify that FileUtil reports the same timestamp (the method used inside Compressor)
            long fileUtilTime = FileUtil.lastModified(tempFile);
            assertEquals("FileUtil should return the timestamp we set", expectedTime, fileUtilTime);

            // Instantiate the class under test with a valid CompressionMode
            Compressor compressor = new Compressor(CompressionMode.GZIP);

            // Invoke the package‑private method (accessible because the test is in the same package)
            ZipEntry zipEntry = compressor.computeZipEntry(tempFile.getAbsolutePath());

            // The ZipEntry name must be the file name only (no path)
            assertEquals("ZipEntry name should be the file name without path",
                    tempFile.getName(), zipEntry.getName());

            // The ZipEntry time must be the file's last‑modified time
            assertEquals("ZipEntry time should match the file's last modified time",
                    expectedTime, zipEntry.getTime());
        } finally {
            // Clean up the temporary file
            tempFile.delete();
        }
    }
}
