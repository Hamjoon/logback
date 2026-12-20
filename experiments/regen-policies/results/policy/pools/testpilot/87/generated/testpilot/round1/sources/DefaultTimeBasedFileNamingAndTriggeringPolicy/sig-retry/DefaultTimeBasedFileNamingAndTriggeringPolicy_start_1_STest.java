package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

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
        // The public API expects a String pattern, not a FileNamePattern instance.
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");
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

        // The default maxHistory is 0 (meaning no limit). Verify via reflection,
        // because the getter is not part of the public API in this version.
        TimeBasedArchiveRemover remover = (TimeBasedArchiveRemover) removerObj;
        java.lang.reflect.Field maxHistoryField = TimeBasedArchiveRemover.class
                .getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);
        int maxHistory = (int) maxHistoryField.get(remover);
        assertThat("Default maxHistory should be 0 (no limit)", maxHistory, Matchers.is(0));
    }
}
