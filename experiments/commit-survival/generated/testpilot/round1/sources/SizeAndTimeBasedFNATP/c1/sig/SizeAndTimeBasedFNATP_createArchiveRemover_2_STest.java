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

        // set a realistic file name pattern
        String pattern = "logs/app-%d{yyyy-MM-dd}.%i.log.gz";
        fnatp.setFileNamePattern(pattern);

        // configure additional properties that the remover should inherit
        int expectedMaxHistory = 5;
        fnatp.setMaxHistory(expectedMaxHistory);

        FileSize expectedTotalSizeCap = FileSize.valueOf("10MB");
        fnatp.setTotalSizeCap(expectedTotalSizeCap);

        CompressionMode expectedCompressionMode = CompressionMode.GZ;
        fnatp.setCompressionMode(expectedCompressionMode);

        // Act – create the ArchiveRemover via the protected method
        ArchiveRemover remover = fnatp.exposeCreateArchiveRemover();

        // Assert – the remover is of the correct concrete type
        assertTrue("ArchiveRemover should be a SizeAndTimeBasedArchiveRemover",
                remover instanceof SizeAndTimeBasedArchiveRemover);
        SizeAndTimeBasedArchiveRemover stRemover = (SizeAndTimeBasedArchiveRemover) remover;

        // Use reflection to verify that the internal state was transferred correctly
        Field maxHistoryField = SizeAndTimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);
        int actualMaxHistory = (int) maxHistoryField.get(stRemover);
        assertEquals("maxHistory should be propagated", expectedMaxHistory, actualMaxHistory);

        Field totalSizeCapField = SizeAndTimeBasedArchiveRemover.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        FileSize actualTotalSizeCap = (FileSize) totalSizeCapField.get(stRemover);
        assertEquals("totalSizeCap should be propagated", expectedTotalSizeCap, actualTotalSizeCap);

        Field compressionModeField = SizeAndTimeBasedArchiveRemover.class.getDeclaredField("compressionMode");
        compressionModeField.setAccessible(true);
        CompressionMode actualCompressionMode = (CompressionMode) compressionModeField.get(stRemover);
        assertEquals("compressionMode should be propagated", expectedCompressionMode, actualCompressionMode);

        Field fileNamePatternField = SizeAndTimeBasedArchiveRemover.class.getDeclaredField("fileNamePattern");
        fileNamePatternField.setAccessible(true);
        String actualPattern = (String) fileNamePatternField.get(stRemover);
        assertEquals("fileNamePattern should be propagated", pattern, actualPattern);
    }
}
