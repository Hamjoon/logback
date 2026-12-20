package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import java.io.File;
import java.util.zip.ZipEntry;

import static org.junit.Assert.*;

public class Compressor_computeZipEntry_2_SBTest {

    @Test
    public void testComputeZipEntry() {
        // Arrange: create a File instance whose name differs from its absolute path
        File dummyFile = new File("some/dir/structure/logfile-2023-12-13.log.gz");

        // Act: invoke the method under test
        // Compressor requires a CompressionMode argument; use GZIP for this test
        Compressor compressor = new Compressor(CompressionMode.GZIP);
        ZipEntry zipEntry = compressor.computeZipEntry(dummyFile);

        // Assert: the returned ZipEntry must not be null and its name must be exactly the file name
        assertNotNull("computeZipEntry should return a non‑null ZipEntry", zipEntry);
        assertEquals("ZipEntry name must be the file's name, not the full path",
                dummyFile.getName(), zipEntry.getName());
    }
}
