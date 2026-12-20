package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.util.zip.ZipEntry;
import org.junit.Test;
import static org.junit.Assert.*;

public class Compressor_computeZipEntry_2_SBTest {

    @Test
    public void testComputeZipEntry() {
        // Capture the argument passed to the String‑based overload
        final String[] capturedName = new String[1];

        // Create a Compressor that overrides the String overload so we can observe the call.
        // The Compressor constructor requires a CompressionMode; we use GZIP (any valid mode works).
        Compressor compressor = new Compressor(Compressor.CompressionMode.GZIP) {
            @Override
            protected ZipEntry computeZipEntry(String name) {
                capturedName[0] = name;                 // remember the argument
                return new ZipEntry("zip-" + name);     // return a recognisable ZipEntry
            }
        };

        // The file whose name will be forwarded to the String overload
        File testFile = new File("sample.log.gz");

        // Invoke the method under test
        ZipEntry result = compressor.computeZipEntry(testFile);

        // Verify that the overload was called with the file's name
        assertEquals("sample.log.gz", capturedName[0]);

        // Verify that the returned ZipEntry is the one produced by our overridden method
        assertEquals("zip-sample.log.gz", result.getName());
    }
}
