package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.CompressionMode;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Future;
import java.util.zip.GZIPInputStream;

import static org.junit.Assert.*;

public class Compressor_asyncCompress_7_STest {

    @Test
    public void testAsyncCompress() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory
        Path tempDir = Files.createTempDirectory("compressorTest");
        tempDir.toFile().deleteOnExit();

        // source file to be compressed
        Path sourceFile = tempDir.resolve("source.txt");
        String originalContent = "Hello Logback Compressor!";
        Files.write(sourceFile, originalContent.getBytes("UTF-8"));
        sourceFile.toFile().deleteOnExit();

        // target compressed file (gzip)
        Path compressedFile = tempDir.resolve("source.txt.gz");
        compressedFile.toFile().deleteOnExit();

        // instantiate the class under test with the proper CompressionMode
        Compressor compressor = new Compressor(CompressionMode.GZIP);

        // ----- act -----------------------------------------------------------
        Future<?> future = compressor.asyncCompress(
                sourceFile.toAbsolutePath().toString(),
                compressedFile.toAbsolutePath().toString(),
                null); // innerEntryName is ignored for gzip

        // wait for the asynchronous task to finish
        future.get();

        // ----- assert --------------------------------------------------------
        // the compressed file must exist
        assertTrue("Compressed file should exist", Files.exists(compressedFile));

        // decompress the file and verify its content matches the original
        try (InputStream fis = new FileInputStream(compressedFile.toFile());
             GZIPInputStream gis = new GZIPInputStream(fis);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int len;
            while ((len = gis.read(buffer)) != -1) {
                baos.write(buffer, 0, len);
            }
            String decompressed = baos.toString("UTF-8");
            assertEquals("Decompressed content must match original", originalContent, decompressed);
        } finally {
            // clean up (in case the JVM does not delete on exit)
            Files.deleteIfExists(compressedFile);
            Files.deleteIfExists(sourceFile);
            // delete the temporary directory if it is empty
            try {
                Files.deleteIfExists(tempDir);
            } catch (IOException ignored) {
                // directory may not be empty; ignore
            }
        }
    }
}
