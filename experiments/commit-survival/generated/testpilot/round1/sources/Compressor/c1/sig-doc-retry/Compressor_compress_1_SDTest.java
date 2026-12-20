package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.nio.file.*;
import java.util.Comparator;
import java.util.zip.*;

public class Compressor_compress_1_SDTest {

    @Test
    public void testCompress() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory for the test files
        Path tempDir = Files.createTempDirectory("compressTest");
        try {
            // source file to be compressed
            Path sourceFile = tempDir.resolve("source.txt");
            String originalContent = "Hello Logback Compressor!";
            Files.write(sourceFile, originalContent.getBytes("UTF-8"));

            // destination compressed file (ZIP)
            Path zipFile = tempDir.resolve("archive.zip");

            // inner entry name that should appear inside the zip
            String innerEntryName = "inner.txt";

            // Compressor needs a CompressionMode; we want ZIP compression
            Compressor compressor = new Compressor(CompressionMode.ZIP);

            // ----- act -----------------------------------------------------------
            compressor.compress(
                    sourceFile.toAbsolutePath().toString(),
                    zipFile.toAbsolutePath().toString(),
                    innerEntryName);

            // ----- assert --------------------------------------------------------
            // the zip file must exist and be non‑empty
            assertTrue("Compressed zip file should exist", Files.exists(zipFile));
            assertTrue("Compressed zip file should be a regular file", Files.isRegularFile(zipFile));
            assertTrue("Compressed zip file should not be empty", Files.size(zipFile) > 0);

            // open the zip and verify the entry and its content
            try (ZipFile zf = new ZipFile(zipFile.toFile())) {
                ZipEntry entry = zf.getEntry(innerEntryName);
                assertNotNull("Zip should contain entry named " + innerEntryName, entry);

                try (InputStream is = zf.getInputStream(entry);
                     ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                    byte[] buffer = new byte[1024];
                    int read;
                    while ((read = is.read(buffer)) != -1) {
                        baos.write(buffer, 0, read);
                    }
                    String extractedContent = baos.toString("UTF-8");
                    assertEquals("Content inside zip entry must match original", originalContent, extractedContent);
                }
            }
        } finally {
            // ----- cleanup -------------------------------------------------------
            // delete the temporary directory recursively
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder())
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
