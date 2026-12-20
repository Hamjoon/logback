package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Arrange – create a policy with a valid file name pattern that includes compression
        ContextBase context = new ContextBase();
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(context);
        // pattern contains date (%d), index (%i) and gzip compression (.gz)
        String pattern = "logs/app-%d{yyyy-MM-dd}.%i.log.gz";
        policy.setFileNamePattern(pattern);
        policy.setMaxHistory(5);
        policy.setTotalSizeCap(FileSize.valueOf("20MB"));

        // Act – start the policy
        policy.start();

        // Assert – the policy should be started and internal state correctly initialised
        assertTrue("Policy should be started", policy.isStarted());

        // Compression mode must be detected from the pattern (.gz → GZ)
        assertEquals("Compression mode should be GZ for .gz pattern",
                CompressionMode.GZ, policy.getCompressionMode());

        // ArchiveRemover must be created – access the private field via reflection
        Field archiveRemoverField = TimeBasedRollingPolicy.class.getDeclaredField("archiveRemover");
        archiveRemoverField.setAccessible(true);
        ArchiveRemover remover = (ArchiveRemover) archiveRemoverField.get(policy);
        assertNotNull("ArchiveRemover should be instantiated", remover);
        assertTrue("ArchiveRemover should be an instance of ArchiveRemover",
                remover instanceof ArchiveRemover);

        // The FileNamePattern stored inside the policy should match the supplied pattern
        Field fnpField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
        fnpField.setAccessible(true);
        FileNamePattern fnp = (FileNamePattern) fnpField.get(policy);
        assertNotNull("FileNamePattern should be set", fnp);
        assertEquals("Stored file name pattern should equal the supplied pattern",
                pattern, fnp.getPattern());

        // Clean up
        policy.stop();
        assertFalse("Policy should be stopped after stop()", policy.isStarted());
    }
}
