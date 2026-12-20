package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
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

import java.lang.reflect.Field;

/**
 * Test for {@link SizeAndTimeBasedFNATP#createArchiveRemover()}.
 */
public class SizeAndTimeBasedFNATP_createArchiveRemover_2_STest {

    /**
     * Subclass that exposes the protected {@code createArchiveRemover()} method.
     */
    private static class TestableSizeAndTimeBasedFNATP extends SizeAndTimeBasedFNATP<Object> {
        public ArchiveRemover exposeCreateArchiveRemover() {
            return super.createArchiveRemover();
        }
    }

    @Test
    public void testCreateArchiveRemover() throws Exception {
        // Arrange – configure the FNATP instance
        TestableSizeAndTimeBasedFNATP fnatp = new TestableSizeAndTimeBasedFNATP();
        fnatp.setContext(new ContextBase());

        // set a realistic file name pattern (the FNATP expects a FileNamePattern object)
        String pattern = "logs/app-%d{yyyy-MM-dd}.%i.log.gz";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, fnatp.getContext());

        // configure additional properties that the remover should inherit – via reflection
        int expectedMaxHistory = 5;
        FileSize expectedTotalSizeCap = FileSize.valueOf("10MB");
        CompressionMode expectedCompressionMode = CompressionMode.GZ;

        // maxHistory
        Field maxHistoryField = SizeAndTimeBasedFNATP.class.getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);
        maxHistoryField.setInt(fnatp, expectedMaxHistory);

        // totalSizeCap
        Field totalSizeCapField = SizeAndTimeBasedFNATP.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        totalSizeCapField.set(fnatp, expectedTotalSizeCap);

        // compressionMode
        Field compressionModeField = SizeAndTimeBasedFNATP.class.getDeclaredField("compressionMode");
        compressionModeField.setAccessible(true);
        compressionModeField.set(fnatp, expectedCompressionMode);

        // fileNamePattern
        Field fileNamePatternField = SizeAndTimeBasedFNATP.class.getDeclaredField("fileNamePattern");
        fileNamePatternField.setAccessible(true);
        fileNamePatternField.set(fnatp, fileNamePattern);

        // Act – create the ArchiveRemover via the protected method
        ArchiveRemover remover = fnatp.exposeCreateArchiveRemover();

        // Assert – the remover is of the correct concrete type
        assertTrue("ArchiveRemover should be a SizeAndTimeBasedArchiveRemover",
                remover instanceof SizeAndTimeBasedArchiveRemover);
        SizeAndTimeBasedArchiveRemover stRemover = (SizeAndTimeBasedArchiveRemover) remover;

        // Use reflection to verify that the internal state was transferred correctly
        Field maxHistoryRemoverField = SizeAndTimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
        maxHistoryRemoverField.setAccessible(true);
        int actualMaxHistory = (int) maxHistoryRemoverField.get(stRemover);
        assertEquals("maxHistory should be propagated", expectedMaxHistory, actualMaxHistory);

        Field totalSizeCapRemoverField = SizeAndTimeBasedArchiveRemover.class.getDeclaredField("totalSizeCap");
        totalSizeCapRemoverField.setAccessible(true);
        FileSize actualTotalSizeCap = (FileSize) totalSizeCapRemoverField.get(stRemover);
        assertEquals("totalSizeCap should be propagated", expectedTotalSizeCap, actualTotalSizeCap);

        Field compressionModeRemoverField = SizeAndTimeBasedArchiveRemover.class.getDeclaredField("compressionMode");
        compressionModeRemoverField.setAccessible(true);
        CompressionMode actualCompressionMode = (CompressionMode) compressionModeRemoverField.get(stRemover);
        assertEquals("compressionMode should be propagated", expectedCompressionMode, actualCompressionMode);

        Field fileNamePatternRemoverField = SizeAndTimeBasedArchiveRemover.class.getDeclaredField("fileNamePattern");
        fileNamePatternRemoverField.setAccessible(true);
        String actualPattern = (String) fileNamePatternRemoverField.get(stRemover);
        assertEquals("fileNamePattern should be propagated", pattern, actualPattern);
    }
}
