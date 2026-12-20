package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.util.zip.ZipEntry;

import static org.junit.Assert.*;

public class Compressor_computeZipEntry_2_STest {

    @Test
    public void testComputeZipEntry() throws Exception {
        // Create a temporary file with known content
        File tempFile = File.createTempFile("compressor-test-", ".txt");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            byte[] data = "logback-test-data".getBytes("UTF-8");
            fos.write(data);
        }

        // Set a deterministic last‑modified timestamp
        long fixedTime = 1_600_000_000_000L; // arbitrary epoch millis
        assertTrue("Unable to set lastModified", tempFile.setLastModified(fixedTime));

        // Sanity checks on the file
        assertTrue(tempFile.exists());
        assertEquals("Unexpected file length",
                "logback-test-data".getBytes("UTF-8").length,
                tempFile.length());
        assertEquals("Unexpected lastModified", fixedTime, tempFile.lastModified());

        // Instantiate the Compressor with a valid CompressionMode (any mode works for this test)
        Compressor compressor = new Compressor(CompressionMode.GZIP);

        // Exercise the method under test
        ZipEntry zipEntry = compressor.computeZipEntry(tempFile);

        // Verify the ZipEntry reflects the source file
        assertNotNull("ZipEntry should not be null", zipEntry);
        assertEquals("ZipEntry name should match file name",
                tempFile.getName(), zipEntry.getName());
        assertEquals("ZipEntry time should match file lastModified",
                tempFile.lastModified(), zipEntry.getTime());
        assertEquals("ZipEntry size should match file length",
                tempFile.length(), zipEntry.getSize());
    }
}
