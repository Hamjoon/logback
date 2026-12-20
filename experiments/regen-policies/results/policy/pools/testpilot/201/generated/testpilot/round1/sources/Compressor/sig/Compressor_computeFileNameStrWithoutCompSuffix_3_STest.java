package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.Compressor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Compressor_computeFileNameStrWithoutCompSuffix_3_STest {

    @Test
    public void testComputeFileNameStrWithoutCompSuffix() {
        // GZIP mode should strip the ".gz" suffix
        String gzipPattern = "mylog-%d{yyyy-MM-dd}.log.gz";
        String gzipResult = Compressor.computeFileNameStrWithoutCompSuffix(
                gzipPattern, Compressor.CompressionMode.GZIP);
        assertEquals("mylog-%d{yyyy-MM-dd}.log", gzipResult);

        // ZIP mode should strip the ".zip" suffix
        String zipPattern = "mylog-%d{yyyy-MM-dd}.log.zip";
        String zipResult = Compressor.computeFileNameStrWithoutCompSuffix(
                zipPattern, Compressor.CompressionMode.ZIP);
        assertEquals("mylog-%d{yyyy-MM-dd}.log", zipResult);

        // NONE mode should leave the pattern unchanged even if it contains a compression suffix
        String nonePatternWithGz = "mylog-%d{yyyy-MM-dd}.log.gz";
        String noneResultWithGz = Compressor.computeFileNameStrWithoutCompSuffix(
                nonePatternWithGz, Compressor.CompressionMode.NONE);
        assertEquals(nonePatternWithGz, noneResultWithGz);

        // NONE mode with a pattern that has no suffix should also remain unchanged
        String plainPattern = "mylog-%d{yyyy-MM-dd}.log";
        String noneResultPlain = Compressor.computeFileNameStrWithoutCompSuffix(
                plainPattern, Compressor.CompressionMode.NONE);
        assertEquals(plainPattern, noneResultPlain);
    }
}
