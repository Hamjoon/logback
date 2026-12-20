package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.DefaultInvocationGate;
import ch.qos.logback.core.util.InvocationGate;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link SizeAndTimeBasedFNATP#computeCurrentPeriodsHighestCounterValue(String)}.
 */
public class SizeAndTimeBasedFNATP_computeCurrentPeriodsHighestCounterValue_3_SBTest {

    /**
     * Verifies that the method correctly determines the highest counter among files that match the supplied
     * stem regex and that it increments the counter when the rolling policy indicates a parent raw file
     * property or a non‑NONE compression mode.
     */
    @Test
    public void testComputeCurrentPeriodsHighestCounterValue() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a temporary directory with a few files that match the stem
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("logback-test-");
        File dir = tempDir.toFile();
        // files: test.log, test.log.1, test.log.3
        new File(dir, "test.log").createNewFile();
        new File(dir, "test.log.1").createNewFile();
        new File(dir, "test.log.3").createNewFile();

        // -----------------------------------------------------------------
        // 2. Define a concrete SizeAndTimeBasedFNATP that returns the path
        //    of the "current period" file (the file without any counter).
        // -----------------------------------------------------------------
        class TestableSizeAndTimeBasedFNATP extends SizeAndTimeBasedFNATP<Object> {
            private final String currentFilePath;

            TestableSizeAndTimeBasedFNATP(String currentFilePath) {
                this.currentFilePath = currentFilePath;
            }

            @Override
            public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
                return currentFilePath;
            }
        }

        String currentFilePath = new File(dir, "test.log").getAbsolutePath();
        TestableSizeAndTimeBasedFNATP<Object> fnatp = new TestableSizeAndTimeBasedFNATP<>(currentFilePath);

        // -----------------------------------------------------------------
        // 3. Mock a TimeBasedRollingPolicy and wire it into the FNATP.
        // -----------------------------------------------------------------
        TimeBasedRollingPolicy<Object> tbrp = Mockito.mock(TimeBasedRollingPolicy.class);
        // default: no parent raw file property, no compression
        Mockito.when(tbrp.getParentsRawFileProperty()).thenReturn(null);
        Mockito.when(tbrp.getCompressionMode()).thenReturn(CompressionMode.NONE);
        fnatp.setTimeBasedRollingPolicy(tbrp);

        // -----------------------------------------------------------------
        // 4. First call – no compression, no parent raw file property.
        //    Expected counter = highest existing counter (3).
        // -----------------------------------------------------------------
        String stemRegex = "test\\.log(\\.\\d+)?";
        fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex);

        Field counterField = SizeAndTimeBasedFNATP.class.getDeclaredField("currentPeriodsCounter");
        counterField.setAccessible(true);
        int counter = (int) counterField.get(fnatp);
        assertEquals("Counter should be the highest existing value (3)", 3, counter);

        // -----------------------------------------------------------------
        // 5. Second call – enable compression (e.g., GZ). The method should
        //    increment the counter (3 -> 4).
        // -----------------------------------------------------------------
        Mockito.when(tbrp.getCompressionMode()).thenReturn(CompressionMode.GZ);
        fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex);
        int counterAfterCompression = (int) counterField.get(fnatp);
        assertEquals("Counter should be incremented because compression is enabled", 4, counterAfterCompression);

        // -----------------------------------------------------------------
        // 6. Cleanup temporary files.
        // -----------------------------------------------------------------
        for (File f : dir.listFiles()) {
            f.delete();
        }
        dir.delete();
    }
}
