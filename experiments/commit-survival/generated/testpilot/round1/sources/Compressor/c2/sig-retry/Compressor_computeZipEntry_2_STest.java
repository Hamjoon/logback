package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;

import java.io.File;
import java.util.zip.ZipEntry;

import static org.junit.Assert.*;

public class Compressor_computeZipEntry_2_STest {

    /**
     * Minimal concrete implementation of {@link Compressor} that simply
     * forwards the required constructor argument.
     */
    private static class TestCompressor extends Compressor {
        TestCompressor() {
            // The actual compression mode is irrelevant for this test.
            super(CompressionMode.GZIP);
        }

        @Override
        public void compress(File file) {
            // No‑op – not needed for this test.
        }
    }

    @Test
    public void testComputeZipEntry() throws Exception {
        // create a temporary file that will act as the "zipped" file
        File tempFile = File.createTempFile("compressor-test", ".log");
        try {
            // set a deterministic last‑modified timestamp
            long expectedTime = 1_600_000_000_000L; // some fixed epoch millis
            assertTrue("Unable to set lastModified", tempFile.setLastModified(expectedTime));

            // instantiate the concrete test compressor
            Compressor compressor = new TestCompressor();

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
            FileUtil.deleteFileOrWarn(tempFile);
        }
    }
}
