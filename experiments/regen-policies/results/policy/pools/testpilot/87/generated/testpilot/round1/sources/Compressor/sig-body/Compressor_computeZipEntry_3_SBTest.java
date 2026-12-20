package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.File;
import java.util.zip.ZipEntry;

import static org.junit.Assert.*;

public class Compressor_computeZipEntry_3_SBTest {

    @Test
    public void testComputeZipEntry() throws Exception {
        // a minimal ContextAwareBase implementation – the class is abstract only for the
        // setContext method, which we do not need in this test.
        ContextAwareBase dummyContext = new ContextAwareBase() {};

        // ---------- GZIP mode ----------
        Compressor gzipCompressor = new Compressor(
                dummyContext,          // context
                null,                  // fileNamePattern (not used here)
                Compressor.CompressionMode.GZIP, // compression mode
                null,                  // source file (not used)
                null,                  // target file (not used)
                false                  // rename flag (not used)
        );

        // filename ends with the GZIP suffix – the suffix must be stripped
        ZipEntry gzipEntry = gzipCompressor.computeZipEntry("mylog.log.gz");
        assertEquals("mylog.log", gzipEntry.getName());

        // filename without a compression suffix – the name must stay unchanged
        ZipEntry gzipEntryNoSuffix = gzipCompressor.computeZipEntry("mylog.log");
        assertEquals("mylog.log", gzipEntryNoSuffix.getName());

        // ---------- ZIP mode ----------
        Compressor zipCompressor = new Compressor(
                dummyContext,
                null,
                Compressor.CompressionMode.ZIP,
                null,
                null,
                false
        );

        // filename ends with the ZIP suffix – the suffix must be stripped
        ZipEntry zipEntry = zipCompressor.computeZipEntry("archive.log.zip");
        assertEquals("archive.log", zipEntry.getName());

        // filename without a compression suffix – unchanged
        ZipEntry zipEntryNoSuffix = zipCompressor.computeZipEntry("archive.log");
        assertEquals("archive.log", zipEntryNoSuffix.getName());
    }
}
