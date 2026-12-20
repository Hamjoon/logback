package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Create the rolling policy instance
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Set a minimal context required by the policy
        policy.setContext(new ContextBase());

        // Create a dummy RollingFileAppender and attach it to the policy.
        // The parent is required for the policy to initialise correctly.
        RollingFileAppender<Object> dummyAppender = new RollingFileAppender<>();
        dummyAppender.setContext(policy.getContext());
        dummyAppender.setFile("target/test-logs/app.log");
        policy.setParent(dummyAppender);

        // Define a valid file name pattern that includes a compression suffix.
        // The pattern also contains a date token so the policy can compute the period.
        String pattern = "target/test-logs/app-%d{yyyy-MM-dd}.%i.gz";
        policy.setFileNamePattern(pattern);

        // Start the policy – this should initialise internal components
        policy.start();

        // The policy must report that it has started successfully
        assertTrue("Policy should be started", policy.isStarted());

        // The compression mode should be detected as GZ (gzip) from the pattern suffix
        assertEquals("Compression mode should be GZ", CompressionMode.GZ, policy.getCompressionMode());

        // Verify that the archive remover has been created (it is a private field)
        Field archiveRemoverField = TimeBasedRollingPolicy.class.getDeclaredField("archiveRemover");
        archiveRemoverField.setAccessible(true);
        Object archiveRemover = archiveRemoverField.get(policy);
        assertNotNull("ArchiveRemover should be initialised", archiveRemover);
    }
}
