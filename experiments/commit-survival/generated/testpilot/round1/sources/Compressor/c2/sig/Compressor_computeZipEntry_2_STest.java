package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import java.io.File;
import java.util.zip.ZipEntry;
import static org.junit.Assert.*;

public class Compressor_computeZipEntry_2_STest {

    @Test
    public void testComputeZipEntry() throws Exception {
        // create a temporary file that will act as the "zipped" file
        File tempFile = File.createTempFile("compressor-test", ".log");
        try {
            // set a deterministic last‑modified timestamp
            long expectedTime = 1_600_000_000_000L; // some fixed epoch millis
            assertTrue("Unable to set lastModified", tempFile.setLastModified(expectedTime));

            // instantiate a minimal concrete Compressor (the class is abstract)
            Compressor compressor = new Compressor() {
                @Override
                public void compress(File file) {
                    // no‑op – not needed for this test
                }
            };

            // invoke the method under test
            ZipEntry zipEntry = compressor.computeZipEntry(tempFile);

            // verify the ZipEntry reflects the file's name and timestamp
            assertNotNull("computeZipEntry returned null", zipEntry);
            assertEquals("ZipEntry name does not match file name",
                    tempFile.getName(), zipEntry.getName());
            assertEquals("ZipEntry time does not match file's lastModified",
                    expectedTime, zipEntry.getTime());
        } finally {
            // clean up the temporary file
            FileUtil.deleteFile(tempFile);
        }
    }
}
