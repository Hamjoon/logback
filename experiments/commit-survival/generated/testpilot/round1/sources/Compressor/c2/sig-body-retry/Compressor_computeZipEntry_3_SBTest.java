package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.File;
import java.util.zip.ZipEntry;

import static org.junit.Assert.assertEquals;

// Import the inner enum directly – it may not be accessible via
// Compressor.CompressionMode in the compiled version of the library.
import ch.qos.logback.core.rolling.helper.Compressor.CompressionMode;

/**
 * Tests for {@link Compressor#computeZipEntry(String)}.
 *
 * The method should strip the compression suffix that corresponds to the
 * {@link CompressionMode} used by the {@link Compressor} instance.
 */
public class Compressor_computeZipEntry_3_SBTest {

    @Test
    public void testComputeZipEntry() throws Exception {
        // --------------------------------------------------------------------
        // GZIP mode – the ".gz" suffix must be removed
        // --------------------------------------------------------------------
        File srcFile = File.createTempFile("src", ".log");
        File tgtFileGzip = File.createTempFile("tgt", ".gz");
        Compressor gzipCompressor = new Compressor(
                srcFile,
                tgtFileGzip,
                CompressionMode.GZIP,
                new ContextAwareBase()
        );

        ZipEntry gzipEntry = gzipCompressor.computeZipEntry("myapp.log.gz");
        assertEquals("myapp.log", gzipEntry.getName());

        // --------------------------------------------------------------------
        // ZIP mode – the ".zip" suffix must be removed
        // --------------------------------------------------------------------
        File tgtFileZip = File.createTempFile("tgt", ".zip");
        Compressor zipCompressor = new Compressor(
                srcFile,
                tgtFileZip,
                CompressionMode.ZIP,
                new ContextAwareBase()
        );

        ZipEntry zipEntry = zipCompressor.computeZipEntry("archive.log.zip");
        assertEquals("archive.log", zipEntry.getName());

        // --------------------------------------------------------------------
        // NONE mode – no suffix removal should happen
        // --------------------------------------------------------------------
        Compressor noneCompressor = new Compressor(
                srcFile,
                tgtFileGzip,
                CompressionMode.NONE,
                new ContextAwareBase()
        );

        ZipEntry noneEntry = noneCompressor.computeZipEntry("plain.log");
        assertEquals("plain.log", noneEntry.getName());

        // Clean up temporary files
        srcFile.delete();
        tgtFileGzip.delete();
        tgtFileZip.delete();
    }
}
