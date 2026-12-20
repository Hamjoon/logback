package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_computeCurrentPeriodsHighestCounterValue_3_SBTest {

    @Test
    public void testComputeCurrentPeriodsHighestCounterValue() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a temporary directory with a few files that match the
        //    stem regex "testlog\\.(\\d+)\\.txt"
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("logback-test-");
        File dir = tempDir.toFile();

        // create files: testlog.1.txt, testlog.3.txt
        new File(dir, "testlog.1.txt").createNewFile();
        new File(dir, "testlog.3.txt").createNewFile();
        // a non‑matching file – should be ignored
        new File(dir, "other.log").createNewFile();

        // -----------------------------------------------------------------
        // 2. Create a SizeAndTimeBasedFNATP instance that returns a known
        //    “current periods” file name (its parent directory is the temp dir)
        // -----------------------------------------------------------------
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<Object>() {
            @Override
            protected String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
                // the actual file name does not matter – only its parent directory is used
                return new File(dir, "testlog.txt").getAbsolutePath();
            }
        };

        // -----------------------------------------------------------------
        // 3. Mock the TimeBasedRollingPolicy (tbrp) that the FNATP uses.
        //    Initially: no parent raw file property and no compression.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> tbrpMock = Mockito.mock(TimeBasedRollingPolicy.class);
        Mockito.when(tbrpMock.getParentsRawFileProperty()).thenReturn(null);

        // set compressionMode = NONE
        Field compField = TimeBasedRollingPolicy.class.getDeclaredField("compressionMode");
        compField.setAccessible(true);
        compField.set(tbrpMock, CompressionMode.NONE);

        // inject the mock into the FNATP instance
        Field tbrpField = SizeAndTimeBasedFNATP.class.getDeclaredField("tbrp");
        tbrpField.setAccessible(true);
        tbrpField.set(fnatp, tbrpMock);

        // -----------------------------------------------------------------
        // 4. First call – no increment expected (highest counter = 3)
        // -----------------------------------------------------------------
        fnatp.computeCurrentPeriodsHighestCounterValue("testlog\\.(\\d+)\\.txt");

        Field counterField = SizeAndTimeBasedFNATP.class.getDeclaredField("currentPeriodsCounter");
        counterField.setAccessible(true);
        int counter = (int) counterField.get(fnatp);
        assertEquals("Counter should be the highest existing value (3)", 3, counter);

        // -----------------------------------------------------------------
        // 5. Second call – enable compression (or a parent raw file property)
        //    which forces the method to add 1 to the highest counter.
        // -----------------------------------------------------------------
        // change compressionMode to GZ (any value other than NONE)
        compField.set(tbrpMock, CompressionMode.GZ);
        // alternatively we could have stubbed getParentsRawFileProperty() to a non‑null value

        fnatp.computeCurrentPeriodsHighestCounterValue("testlog\\.(\\d+)\\.txt");
        int counterAfterIncrement = (int) counterField.get(fnatp);
        assertEquals("Counter should be incremented because compression is enabled (4)", 4, counterAfterIncrement);

        // -----------------------------------------------------------------
        // 6. Clean up temporary files
        // -----------------------------------------------------------------
        for (File f : dir.listFiles()) {
            f.delete();
        }
        dir.delete();
    }
}
