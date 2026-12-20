package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#start()}.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicy_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Arrange: create a real Context and a properly configured policy
        Context context = new ContextBase();
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy =
                new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();

        // The policy needs a FileNamePattern; use a simple daily pattern.
        FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        policy.setFileNamePattern(fileNamePattern);
        policy.setContext(context);

        // Act: start the policy
        policy.start();

        // Assert: the policy should be started
        assertTrue("Policy should be started after a valid configuration", policy.isStarted());

        // Assert: an archive remover should have been created and attached
        // The field is private; use reflection to obtain it.
        java.lang.reflect.Field removerField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getDeclaredField("archiveRemover");
        removerField.setAccessible(true);
        Object removerObj = removerField.get(policy);
        assertNotNull("ArchiveRemover should be instantiated during start()", removerObj);
        assertTrue("ArchiveRemover should be of type TimeBasedArchiveRemover",
                removerObj instanceof TimeBasedArchiveRemover);

        // The default maxHistory is 0 (meaning no limit). Verify via the public getter if present,
        // otherwise fall back to reflection.
        TimeBasedArchiveRemover remover = (TimeBasedArchiveRemover) removerObj;
        int maxHistory = remover.getMaxHistory();
        assertThat("Default maxHistory should be 0 (no limit)", maxHistory, Matchers.is(0));
    }
}
