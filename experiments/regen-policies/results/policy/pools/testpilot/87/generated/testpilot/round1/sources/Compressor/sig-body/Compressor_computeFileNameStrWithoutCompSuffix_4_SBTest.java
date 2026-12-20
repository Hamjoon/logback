package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.Compressor.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;

public class Compressor_computeFileNameStrWithoutCompSuffix_4_SBTest {

    @Test
    public void testComputeFileNameStrWithoutCompSuffix() {
        // GZ mode – suffix present
        String gzWithSuffix = "logfile-%d{yyyy-MM-dd}.gz";
        String gzResult = Compressor.computeFileNameStrWithoutCompSuffix(gzWithSuffix, CompressionMode.GZ);
        assertEquals("logfile-%d{yyyy-MM-dd}", gzResult);

        // GZ mode – suffix absent
        String gzWithoutSuffix = "logfile-%d{yyyy-MM-dd}";
        String gzResultNoChange = Compressor.computeFileNameStrWithoutCompSuffix(gzWithoutSuffix, CompressionMode.GZ);
        assertEquals(gzWithoutSuffix, gzResultNoChange);

        // ZIP mode – suffix present
        String zipWithSuffix = "archive-%i.zip";
        String zipResult = Compressor.computeFileNameStrWithoutCompSuffix(zipWithSuffix, CompressionMode.ZIP);
        assertEquals("archive-%i", zipResult);

        // ZIP mode – suffix absent
        String zipWithoutSuffix = "archive-%i";
        String zipResultNoChange = Compressor.computeFileNameStrWithoutCompSuffix(zipWithoutSuffix, CompressionMode.ZIP);
        assertEquals(zipWithoutSuffix, zipResultNoChange);

        // NONE mode – should never strip anything
        String nonePattern = "plainfile.log.gz";
        String noneResult = Compressor.computeFileNameStrWithoutCompSuffix(nonePattern, CompressionMode.NONE);
        assertEquals(nonePattern, noneResult);
    }
}
