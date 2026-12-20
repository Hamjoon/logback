package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.*;
import java.nio.file.Files;
import java.util.zip.*;

import static org.junit.Assert.*;

public class Compressor_compress_1_SBTest {

    @Test
    public void testCompress() throws Exception {
        // ---------- GZ compression ----------
        // create a temporary source file
        File srcGz = File.createTempFile("srcGz", ".txt");
        srcGz.deleteOnExit();
        String gzContent = "Hello GZ World!";
        Files.write(srcGz.toPath(), gzContent.getBytes("UTF-8"));

        // destination .gz file
        File destGz = File.createTempFile("destGz", ".gz");
        destGz.deleteOnExit();

        // configure compressor for GZ mode
        Compressor gzCompressor = new Compressor();
        gzCompressor.setCompressionMode(Compressor.CompressionMode.GZ);
        gzCompressor.setContext(new ContextAwareBase());

        // perform compression
        gzCompressor.compress(srcGz.getAbsolutePath(),
                              destGz.getAbsolutePath(),
                              null);

        // verify the .gz file exists
        assertTrue("GZ file should exist after compression", destGz.exists());

        // decompress and verify content
        try (InputStream fis = new FileInputStream(destGz);
             GZIPInputStream gis = new GZIPInputStream(fis);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int len;
            while ((len = gis.read(buffer)) != -1) {
                baos.write(buffer, 0, len);
            }
            String decompressed = new String(baos.toByteArray(), "UTF-8");
            assertEquals("Decompressed GZ content must match original", gzContent, decompressed);
        }

        // ---------- ZIP compression ----------
        File srcZip = File.createTempFile("srcZip", ".txt");
        srcZip.deleteOnExit();
        String zipContent = "Hello ZIP World!";
        Files.write(srcZip.toPath(), zipContent.getBytes("UTF-8"));

        File destZip = File.createTempFile("destZip", ".zip");
        destZip.deleteOnExit();

        Compressor zipCompressor = new Compressor();
        zipCompressor.setCompressionMode(Compressor.CompressionMode.ZIP);
        zipCompressor.setContext(new ContextAwareBase());

        String innerEntryName = "inner.txt";
        zipCompressor.compress(srcZip.getAbsolutePath(),
                               destZip.getAbsolutePath(),
                               innerEntryName);

        assertTrue("ZIP file should exist after compression", destZip.exists());

        // read the zip entry and verify its content
        try (ZipFile zipFile = new ZipFile(destZip)) {
            ZipEntry entry = zipFile.getEntry(innerEntryName);
            assertNotNull("ZIP entry should be present", entry);
            try (InputStream is = zipFile.getInputStream(entry);
                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

                byte[] buffer = new byte[1024];
                int len;
                while ((len = is.read(buffer)) != -1) {
                    baos.write(buffer, 0, len);
                }
                String extracted = new String(baos.toByteArray(), "UTF-8");
                assertEquals("Extracted ZIP content must match original", zipContent, extracted);
            }
        }

        // ---------- NONE compression (should throw) ----------
        Compressor noneCompressor = new Compressor();
        noneCompressor.setCompressionMode(Compressor.CompressionMode.NONE);
        noneCompressor.setContext(new ContextAwareBase());

        try {
            noneCompressor.compress(srcGz.getAbsolutePath(),
                                    destGz.getAbsolutePath(),
                                    null);
            fail("compress should throw UnsupportedOperationException when mode is NONE");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }
}
