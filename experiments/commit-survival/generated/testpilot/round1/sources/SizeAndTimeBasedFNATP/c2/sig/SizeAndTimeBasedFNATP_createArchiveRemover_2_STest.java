package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_createArchiveRemover_2_STest {

    @Test
    public void testCreateArchiveRemover() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a SizeAndTimeBasedFNATP instance and configure it.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();

        // required configuration for the archive remover
        String pattern = "logs/app-%d{yyyy-MM-dd}.%i.log.gz";
        fnatp.setFileNamePattern(pattern);
        fnatp.setMaxHistory(5);
        fnatp.setTotalSizeCap(FileSize.valueOf("20MB"));
        fnatp.setCompressionMode(CompressionMode.GZ);
        fnatp.setCleanHistoryOnStart(true);
        fnatp.setParentRawFileProperty("parentRawFile");

        // -----------------------------------------------------------------
        // 2. Invoke the protected createArchiveRemover() via reflection.
        // -----------------------------------------------------------------
        Method createArchiveRemover = SizeAndTimeBasedFNATP.class
                .getDeclaredMethod("createArchiveRemover");
        createArchiveRemover.setAccessible(true);
        ArchiveRemover remover = (ArchiveRemover) createArchiveRemover.invoke(fnatp);

        // -----------------------------------------------------------------
        // 3. Verify that the returned remover is of the expected concrete type.
        // -----------------------------------------------------------------
        assertTrue("Expected a SizeAndTimeBasedArchiveRemover",
                remover instanceof SizeAndTimeBasedArchiveRemover);
        SizeAndTimeBasedArchiveRemover sizeRemover = (SizeAndTimeBasedArchiveRemover) remover;

        // -----------------------------------------------------------------
        // 4. Verify that the remover received the same configuration values.
        // -----------------------------------------------------------------
        // The getters used below are public in SizeAndTimeBasedArchiveRemover.
        assertEquals("maxHistory not propagated", 5, sizeRemover.getMaxHistory());
        assertEquals("totalSizeCap not propagated",
                FileSize.valueOf("20MB"), sizeRemover.getTotalSizeCap());
        assertEquals("compressionMode not propagated",
                CompressionMode.GZ, sizeRemover.getCompressionMode());
        assertTrue("cleanHistoryOnStart not propagated",
                sizeRemover.isCleanHistoryOnStart());
        assertEquals("parentRawFileProperty not propagated",
                "parentRawFile", sizeRemover.getParentRawFileProperty());
        assertEquals("fileNamePattern not propagated",
                pattern, sizeRemover.getFileNamePattern());
    }
}
