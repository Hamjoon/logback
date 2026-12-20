package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a minimal, correctly‑configured FNATP instance
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();

        // SizeAndTimeBasedFNATP is generic; we use Object as the event type.
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();

        fnatp.setContext(context);

        // A pattern that includes a date, an index and a gzip suffix.
        // The pattern is parsed by FileNamePattern which also determines the compression mode.
        FileNamePattern pattern = new FileNamePattern("test-%d{yyyy-MM-dd}.%i.gz", context);
        fnatp.setFileNamePattern(pattern);

        // Set a reasonable max file size – required for the policy to start.
        fnatp.setMaxFileSize(new FileSize(10L));

        // ------------------------------------------------------------
        // Act – start the policy
        // ------------------------------------------------------------
        fnatp.start();

        // ------------------------------------------------------------
        // Assert – the policy should be started and its internal remover
        //          must be correctly initialised with GZIP compression.
        // ------------------------------------------------------------
        assertTrue("Policy should be marked as started", fnatp.isStarted());

        // Use reflection to obtain the private 'archiveRemover' field.
        Field removerField = SizeAndTimeBasedFNATP.class.getDeclaredField("archiveRemover");
        removerField.setAccessible(true);
        Object remover = removerField.get(fnatp);
        assertNotNull("archiveRemover must be created after start()", remover);
        assertTrue("archiveRemover should be a SizeAndTimeBasedArchiveRemover",
                remover instanceof SizeAndTimeBasedArchiveRemover);

        // Verify that the compression mode detected from the pattern is GZIP.
        Field compressionField = SizeAndTimeBasedArchiveRemover.class.getDeclaredField("compressionMode");
        compressionField.setAccessible(true);
        CompressionMode mode = (CompressionMode) compressionField.get(remover);
        assertEquals("Compression mode should be GZIP for .gz suffix",
                CompressionMode.GZ, mode);
    }
}
