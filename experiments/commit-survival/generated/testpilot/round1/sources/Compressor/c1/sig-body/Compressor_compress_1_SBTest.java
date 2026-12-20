package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.nio.file.*;
import java.util.zip.*;

public class Compressor_compress_1_SBTest {

    @Test
    public void testCompress() throws Exception {
        // ----- setup temporary files -----
        Path tempDir = Files.createTempDirectory("compressTest");
        tempDir.toFile().deleteOnExit();

        // source file with known content
        Path srcFile = tempDir.resolve("source.txt");
        String content = "The quick brown fox jumps over the lazy dog.";
        Files.write(srcFile, content.getBytes("UTF-8"));
        srcFile.toFile().deleteOnExit();

        // ----- GZ compression -----
        Compressor gzCompressor = new Compressor();
        gzCompressor.setCompressionMode(Compressor.CompressionMode.GZ);

        Path gzFile = tempDir.resolve("source.txt.gz");
        gzCompressor.compress(srcFile.toString(), gzFile.toString(), null);
        gzFile.toFile().deleteOnExit();

        assertTrue("GZ file should be created", Files.isRegularFile(gzFile));

        // verify GZ content
        try (InputStream fis = Files.newInputStream(gzFile);
             GZIPInputStream gis = new GZIPInputStream(fis);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int len;
            while ((len = gis.read(buffer)) != -1) {
                baos.write(buffer, 0, len);
            }
            String decompressed = baos.toString("UTF-8");
            assertEquals("Decompressed GZ content must match original", content, decompressed);
        }

        // ----- ZIP compression -----
        Compressor zipCompressor = new Compressor();
        zipCompressor.setCompressionMode(Compressor.CompressionMode.ZIP);

        Path zipFile = tempDir.resolve("source.zip");
        String innerEntryName = "inner.txt";
        zipCompressor.compress(srcFile.toString(), zipFile.toString(), innerEntryName);
        zipFile.toFile().deleteOnExit();

        assertTrue("ZIP file should be created", Files.isRegularFile(zipFile));

        // verify ZIP content
        try (ZipFile zf = new ZipFile(zipFile.toFile())) {
            ZipEntry entry = zf.getEntry(innerEntryName);
            assertNotNull("ZIP should contain the inner entry", entry);
            try (InputStream is = zf.getInputStream(entry);
                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

                byte[] buffer = new byte[1024];
                int len;
                while ((len = is.read(buffer)) != -1) {
                    baos.write(buffer, 0, len);
                }
                String zipContent = baos.toString("UTF-8");
                assertEquals("ZIP entry content must match original", content, zipContent);
            }
        }

        // ----- NONE compression (should throw) -----
        Compressor noneCompressor = new Compressor();
        noneCompressor.setCompressionMode(Compressor.CompressionMode.NONE);
        try {
            noneCompressor.compress(srcFile.toString(),
                                    tempDir.resolve("shouldNotExist").toString(),
                                    null);
            fail("compress in NONE mode must throw UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }
}
