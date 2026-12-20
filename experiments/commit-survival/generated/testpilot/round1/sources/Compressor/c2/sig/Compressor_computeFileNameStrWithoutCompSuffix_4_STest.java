package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.Compressor.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;

public class Compressor_computeFileNameStrWithoutCompSuffix_4_STest {

    @Test
    public void testComputeFileNameStrWithoutCompSuffix() {
        // GZIP mode – pattern ends with .gz, suffix should be stripped
        String gzipPattern = "logs/app-%d{yyyy-MM-dd}.%i.gz";
        String gzipResult = Compressor.computeFileNameStrWithoutCompSuffix(gzipPattern, CompressionMode.GZIP);
        assertEquals("logs/app-%d{yyyy-MM-dd}.%i", gzipResult);

        // ZIP mode – pattern ends with .zip, suffix should be stripped
        String zipPattern = "logs/app-%d{yyyy-MM-dd}.%i.zip";
        String zipResult = Compressor.computeFileNameStrWithoutCompSuffix(zipPattern, CompressionMode.ZIP);
        assertEquals("logs/app-%d{yyyy-MM-dd}.%i", zipResult);

        // GZIP mode – pattern does NOT end with .gz, should be returned unchanged
        String noGzipPattern = "logs/app-%d{yyyy-MM-dd}.%i";
        String noGzipResult = Compressor.computeFileNameStrWithoutCompSuffix(noGzipPattern, CompressionMode.GZIP);
        assertEquals(noGzipPattern, noGzipResult);

        // ZIP mode – pattern does NOT end with .zip, should be returned unchanged
        String noZipPattern = "logs/app-%d{yyyy-MM-dd}.%i";
        String noZipResult = Compressor.computeFileNameStrWithoutCompSuffix(noZipPattern, CompressionMode.ZIP);
        assertEquals(noZipPattern, noZipResult);

        // NONE mode – regardless of suffix, pattern should be returned unchanged
        String anyPattern = "logs/app-%d{yyyy-MM-dd}.%i.gz";
        String noneResult = Compressor.computeFileNameStrWithoutCompSuffix(anyPattern, CompressionMode.NONE);
        assertEquals(anyPattern, noneResult);
    }
}
