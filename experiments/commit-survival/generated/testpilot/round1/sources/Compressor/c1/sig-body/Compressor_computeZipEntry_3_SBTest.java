package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.Compressor.CompressionMode;
import org.junit.Test;

import java.util.zip.ZipEntry;

import static org.junit.Assert.*;

public class Compressor_computeZipEntry_3_SBTest {

    @Test
    public void testComputeZipEntry() {
        // Arrange: create a Compressor and configure it for GZ compression
        Compressor compressor = new Compressor();
        compressor.setCompressionMode(CompressionMode.GZ);

        // Act: compute the ZipEntry for a file that ends with the GZ suffix
        ZipEntry zipEntry = compressor.computeZipEntry("mylog.log.gz");

        // Assert: the name inside the archive should have the compression suffix stripped
        assertEquals("mylog.log", zipEntry.getName());
    }
}
