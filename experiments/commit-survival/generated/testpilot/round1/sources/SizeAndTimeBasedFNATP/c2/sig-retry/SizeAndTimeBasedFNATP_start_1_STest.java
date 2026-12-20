package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a policy with the minimal required configuration
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();

        // SizeAndTimeBasedFNATP is generic; we can use the raw type for the test
        SizeAndTimeBasedFNATP policy = new SizeAndTimeBasedFNATP();
        policy.setContext(context);

        // a pattern that includes compression (".gz") – this influences the archive remover
        // The API in this Logback version expects a FileNamePattern object.
        FileNamePattern fnPattern = new FileNamePattern("test-%d{yyyy-MM-dd}.%i.gz", context);
        policy.setFileNamePattern(fnPattern);

        // set a tiny max file size just to satisfy the policy requirements
        policy.setMaxFileSize(new FileSize(10L));

        // ------------------------------------------------------------
        // Act – start the policy
        // ------------------------------------------------------------
        policy.start();

        // ------------------------------------------------------------
        // Assert – the policy should be started and internal collaborators
        //          must be correctly initialised.
        // ------------------------------------------------------------
        assertTrue("Policy should be started after start()", policy.isStarted());

        // archiveRemover must be a SizeAndTimeBasedArchiveRemover instance
        Field archiveRemoverField = SizeAndTimeBasedFNATP.class.getDeclaredField("archiveRemover");
        archiveRemoverField.setAccessible(true);
        Object archiveRemover = archiveRemoverField.get(policy);
        assertNotNull("archiveRemover should be initialised", archiveRemover);
        assertTrue("archiveRemover should be a SizeAndTimeBasedArchiveRemover",
                archiveRemover instanceof SizeAndTimeBasedArchiveRemover);

        // The archive remover should have the correct compression mode (GZ)
        Field compressionModeField = SizeAndTimeBasedArchiveRemover.class.getDeclaredField("compressionMode");
        compressionModeField.setAccessible(true);
        CompressionMode compressionMode = (CompressionMode) compressionModeField.get(archiveRemover);
        assertEquals("Compression mode should be GZ as derived from the pattern",
                CompressionMode.GZ, compressionMode);

        // invocationGate must be a SimpleInvocationGate (the default used by start())
        Field invocationGateField = SizeAndTimeBasedFNATP.class.getDeclaredField("invocationGate");
        invocationGateField.setAccessible(true);
        Object invocationGate = invocationGateField.get(policy);
        assertNotNull("invocationGate should be initialised", invocationGate);
        assertTrue("invocationGate should be a SimpleInvocationGate",
                invocationGate instanceof SimpleInvocationGate);
    }
}
