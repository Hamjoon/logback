package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#isTriggeringEvent(File, Object)}.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicy_isTriggeringEvent_2_STest {

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create and start the policy
        // --------------------------------------------------------------------
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy =
                new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setContext(new ContextBase());
        // a simple pattern – the actual pattern does not matter for the test
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        policy.start(); // initializes internal state (started flag, nextCheck, etc.)

        // --------------------------------------------------------------------
        // Arrange – a temporary file that will act as the active log file
        // --------------------------------------------------------------------
        File activeFile = File.createTempFile("logback-test", ".log");
        activeFile.deleteOnExit();

        // --------------------------------------------------------------------
        // Act & Assert – case 1: nextCheck is in the past → should trigger
        // --------------------------------------------------------------------
        setNextCheck(policy, System.currentTimeMillis() - 1_000L);
        assertTrue("Policy should trigger when nextCheck is in the past",
                policy.isTriggeringEvent(activeFile, new Object()));

        // --------------------------------------------------------------------
        // Act & Assert – case 2: nextCheck is in the future → should NOT trigger
        // --------------------------------------------------------------------
        setNextCheck(policy, System.currentTimeMillis() + 100_000L);
        assertFalse("Policy should not trigger when nextCheck is in the future",
                policy.isTriggeringEvent(activeFile, new Object()));
    }

    /**
     * Utility that uses reflection to set the private {@code nextCheck} field
     * defined in {@link ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase}.
     */
    private static void setNextCheck(DefaultTimeBasedFileNamingAndTriggeringPolicy<?> policy, long value)
            throws Exception {
        // The field lives in the superclass (TimeBasedFileNamingAndTriggeringPolicyBase)
        Class<?> superClass = policy.getClass().getSuperclass();
        Field nextCheckField = superClass.getDeclaredField("nextCheck");
        nextCheckField.setAccessible(true);
        nextCheckField.setLong(policy, value);
    }
}
