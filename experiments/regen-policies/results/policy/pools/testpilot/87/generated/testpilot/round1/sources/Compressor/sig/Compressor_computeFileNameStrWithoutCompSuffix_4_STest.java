package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.Compressor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Compressor_computeFileNameStrWithoutCompSuffix_4_STest {

    @Test
    public void testComputeFileNameStrWithoutCompSuffix() {
        // GZ compression – suffix should be stripped
        assertEquals("logfile",
                Compressor.computeFileNameStrWithoutCompSuffix("logfile.gz", Compressor.CompressionMode.GZ));

        // GZ compression – pattern without .gz should stay unchanged
        assertEquals("logfile.txt",
                Compressor.computeFileNameStrWithoutCompSuffix("logfile.txt", Compressor.CompressionMode.GZ));

        // ZIP compression – suffix should be stripped
        assertEquals("archive",
                Compressor.computeFileNameStrWithoutCompSuffix("archive.zip", Compressor.CompressionMode.ZIP));

        // ZIP compression – pattern without .zip should stay unchanged
        assertEquals("archive.tar",
                Compressor.computeFileNameStrWithoutCompSuffix("archive.tar", Compressor.CompressionMode.ZIP));

        // NONE compression – pattern should be returned unchanged even if it contains a compression suffix
        assertEquals("data.gz",
                Compressor.computeFileNameStrWithoutCompSuffix("data.gz", Compressor.CompressionMode.NONE));

        // NONE compression – pattern without any suffix stays unchanged
        assertEquals("plain.log",
                Compressor.computeFileNameStrWithoutCompSuffix("plain.log", Compressor.CompressionMode.NONE));
    }
}
