package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Mock a Logback Context – the real implementation is not needed for this test
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getName()).thenReturn("testContext");

        // Create the policy instance and configure the mandatory properties
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        fnatp.setContext(mockContext);
        // a pattern that contains both date (%d) and index (%i) placeholders
        fnatp.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.%i.log");
        fnatp.setMaxFileSize(new FileSize(10L * 1024L)); // 10 KB
        fnatp.setMaxHistory(3);
        fnatp.setTotalSizeCap(new FileSize(100L * 1024L)); // 100 KB
        fnatp.setCompressionMode(CompressionMode.GZ);

        // Invoke the method under test
        fnatp.start();

        // The policy should be started
        assertTrue("Policy should be started after proper configuration", fnatp.isStarted());

        // Verify that the internal ArchiveRemover is of the expected concrete type
        Field removerField = SizeAndTimeBasedFNATP.class.getDeclaredField("archiveRemover");
        removerField.setAccessible(true);
        ArchiveRemover remover = (ArchiveRemover) removerField.get(fnatp);
        assertNotNull("ArchiveRemover should have been created", remover);
        assertTrue("ArchiveRemover should be a SizeAndTimeBasedArchiveRemover",
                remover instanceof SizeAndTimeBasedArchiveRemover);

        // Verify that the remover has been configured with the same compression mode
        Field compressionField = SizeAndTimeBasedArchiveRemover.class.getDeclaredField("compressionMode");
        compressionField.setAccessible(true);
        CompressionMode mode = (CompressionMode) compressionField.get(remover);
        assertEquals("Compression mode should be propagated to the remover",
                CompressionMode.GZ, mode);
    }
}
