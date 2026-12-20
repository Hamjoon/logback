package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import java.util.zip.ZipEntry;
import static org.junit.Assert.*;

public class Compressor_computeZipEntry_3_STest {

    @Test
    public void testComputeZipEntry() {
        // Compressor requires a CompressionMode; GZIP is a sensible default for the test
        Compressor compressor = new Compressor(CompressionMode.GZIP);

        // Unix style absolute path
        ZipEntry unixEntry = compressor.computeZipEntry("/var/log/app.log");
        assertNotNull("ZipEntry should not be null for Unix path", unixEntry);
        assertEquals("app.log", unixEntry.getName());

        // Windows style absolute path
        ZipEntry windowsEntry = compressor.computeZipEntry("C:\\temp\\myfile.log.gz");
        assertNotNull("ZipEntry should not be null for Windows path", windowsEntry);
        assertEquals("myfile.log.gz", windowsEntry.getName());

        // Relative path with mixed separators
        ZipEntry mixedEntry = compressor.computeZipEntry("logs\\subdir/app.txt");
        assertNotNull("ZipEntry should not be null for mixed path", mixedEntry);
        assertEquals("app.txt", mixedEntry.getName());

        // Simple filename (no separators)
        ZipEntry simpleEntry = compressor.computeZipEntry("plain.txt");
        assertNotNull("ZipEntry should not be null for simple filename", simpleEntry);
        assertEquals("plain.txt", simpleEntry.getName());

        // Path ending with a separator (should result in empty name)
        ZipEntry trailingSepEntry = compressor.computeZipEntry("/tmp/");
        assertNotNull("ZipEntry should not be null for trailing separator", trailingSepEntry);
        assertEquals("", trailingSepEntry.getName());
    }
}
