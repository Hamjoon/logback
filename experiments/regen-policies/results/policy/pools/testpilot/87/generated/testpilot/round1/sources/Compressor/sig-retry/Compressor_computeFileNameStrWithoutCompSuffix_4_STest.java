package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.rolling.helper.CompressionMode; // import the enum directly

public class Compressor_computeFileNameStrWithoutCompSuffix_4_STest {

    @Test
    public void testComputeFileNameStrWithoutCompSuffix() {
        // GZ compression – suffix should be stripped
        assertEquals("logfile",
                Compressor.computeFileNameStrWithoutCompSuffix("logfile.gz", CompressionMode.GZ));

        // GZ compression – pattern without .gz should stay unchanged
        assertEquals("logfile.txt",
                Compressor.computeFileNameStrWithoutCompSuffix("logfile.txt", CompressionMode.GZ));

        // ZIP compression – suffix should be stripped
        assertEquals("archive",
                Compressor.computeFileNameStrWithoutCompSuffix("archive.zip", CompressionMode.ZIP));

        // ZIP compression – pattern without .zip should stay unchanged
        assertEquals("archive.tar",
                Compressor.computeFileNameStrWithoutCompSuffix("archive.tar", CompressionMode.ZIP));

        // NONE compression – pattern should be returned unchanged even if it contains a compression suffix
        assertEquals("data.gz",
                Compressor.computeFileNameStrWithoutCompSuffix("data.gz", CompressionMode.NONE));

        // NONE compression – pattern without any suffix stays unchanged
        assertEquals("plain.log",
                Compressor.computeFileNameStrWithoutCompSuffix("plain.log", CompressionMode.NONE));
    }
}
