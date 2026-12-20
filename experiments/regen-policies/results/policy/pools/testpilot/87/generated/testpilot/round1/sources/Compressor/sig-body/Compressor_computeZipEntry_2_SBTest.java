package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.Compressor;
import org.junit.Test;

import java.io.File;
import java.util.zip.ZipEntry;

import static org.junit.Assert.*;

public class Compressor_computeZipEntry_2_SBTest {

    @Test
    public void testComputeZipEntry() {
        // Arrange: create a Compressor instance and a File with a known name.
        Compressor compressor = new Compressor();
        File testFile = new File("sample-log-file.log");

        // Act: compute the ZipEntry from the File.
        ZipEntry zipEntry = compressor.computeZipEntry(testFile);

        // Assert: the ZipEntry should not be null and its name must match the file name.
        assertNotNull("ZipEntry should not be null", zipEntry);
        assertEquals("ZipEntry name should be the same as the file name",
                testFile.getName(), zipEntry.getName());
    }
}
