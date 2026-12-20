package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.Compressor;
import org.junit.Test;

import java.io.File;
import java.util.zip.ZipEntry;

import static org.junit.Assert.*;

public class Compressor_computeZipEntry_2_STest {

    @Test
    public void testComputeZipEntry() throws Exception {
        // Arrange: create a temporary file and set a known last‑modified timestamp
        File tempFile = File.createTempFile("compressor-test", ".txt");
        try {
            long expectedTime = 1_600_000_000_000L; // an arbitrary epoch millis value
            assertTrue("Unable to set lastModified on temp file", tempFile.setLastModified(expectedTime));

            // Act: invoke the package‑private computeZipEntry method
            Compressor compressor = new Compressor();
            ZipEntry zipEntry = compressor.computeZipEntry(tempFile);

            // Assert: the ZipEntry name should be the file name and the time should match lastModified
            assertEquals("ZipEntry name should match the file name", tempFile.getName(), zipEntry.getName());
            assertEquals("ZipEntry time should reflect the file's lastModified timestamp",
                    expectedTime, zipEntry.getTime());
        } finally {
            // Cleanup
            tempFile.delete();
        }
    }
}
