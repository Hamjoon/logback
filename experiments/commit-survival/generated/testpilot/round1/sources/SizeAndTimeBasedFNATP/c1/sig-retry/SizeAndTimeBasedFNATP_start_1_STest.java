package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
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
        // --------------------------------------------------------------------
        // 1. Mock a Logback Context – the real implementation is not needed for
        //    this test.
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getName()).thenReturn("testContext");

        // --------------------------------------------------------------------
        // 2. Create and configure a TimeBasedRollingPolicy.  The FNATP obtains
        //    most of its configuration (file name pattern, maxHistory,
        //    totalSizeCap, compression mode) from this policy.
        // --------------------------------------------------------------------
        TimeBasedRollingPolicy<Object> tbp = new TimeBasedRollingPolicy<>();
        tbp.setContext(mockContext);
        tbp.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.%i.log");
        tbp.setMaxHistory(3);
        tbp.setTotalSizeCap(new FileSize(100L * 1024L)); // 100 KB
        tbp.setCompressionMode(CompressionMode.GZ);
        tbp.start(); // start the policy so that it is ready for the FNATP

        // --------------------------------------------------------------------
        // 3. Create the FNATP instance and wire it to the rolling policy.
        // --------------------------------------------------------------------
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        fnatp.setContext(mockContext);
        fnatp.setTimeBasedRollingPolicy(tbp);
        fnatp.setMaxFileSize(new FileSize(10L * 1024L)); // 10 KB

        // --------------------------------------------------------------------
        // 4. Invoke the method under test.
        // --------------------------------------------------------------------
        fnatp.start();

        // --------------------------------------------------------------------
        // 5. Assertions.
        // --------------------------------------------------------------------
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
