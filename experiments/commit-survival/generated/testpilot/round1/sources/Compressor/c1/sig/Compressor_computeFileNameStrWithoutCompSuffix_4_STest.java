package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.Compressor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Compressor_computeFileNameStrWithoutCompSuffix_4_STest {

    @Test
    public void testComputeFileNameStrWithoutCompSuffix() {
        // GZIP mode – pattern ends with .gz, suffix should be stripped
        String patternGzip = "logs/app-%d{yyyy-MM-dd}.log.gz";
        String resultGzip = Compressor.computeFileNameStrWithoutCompSuffix(
                patternGzip, Compressor.CompressionMode.GZIP);
        assertEquals("logs/app-%d{yyyy-MM-dd}.log", resultGzip);

        // ZIP mode – pattern ends with .zip, suffix should be stripped
        String patternZip = "logs/app-%d{yyyy-MM-dd}.log.zip";
        String resultZip = Compressor.computeFileNameStrWithoutCompSuffix(
                patternZip, Compressor.CompressionMode.ZIP);
        assertEquals("logs/app-%d{yyyy-MM-dd}.log", resultZip);

        // NONE mode – even if pattern ends with a compression suffix, it must stay unchanged
        String patternNone = "logs/app-%d{yyyy-MM-dd}.log.gz";
        String resultNone = Compressor.computeFileNameStrWithoutCompSuffix(
                patternNone, Compressor.CompressionMode.NONE);
        assertEquals(patternNone, resultNone);

        // GZIP mode but pattern does not contain the suffix – should be returned unchanged
        String patternNoSuffix = "logs/app-%d{yyyy-MM-dd}.log";
        String resultNoSuffix = Compressor.computeFileNameStrWithoutCompSuffix(
                patternNoSuffix, Compressor.CompressionMode.GZIP);
        assertEquals(patternNoSuffix, resultNoSuffix);
    }
}
