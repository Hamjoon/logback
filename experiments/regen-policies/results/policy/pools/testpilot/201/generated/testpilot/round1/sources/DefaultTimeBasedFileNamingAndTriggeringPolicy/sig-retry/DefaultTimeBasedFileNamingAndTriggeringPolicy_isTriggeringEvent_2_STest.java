package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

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

        // The public API of the version used in the kata does not expose a
        // setFileNamePattern(String) method.  Instead we have to build a
        // {@link FileNamePattern} instance and pass it to the protected
        // setFileNamePattern(FileNamePattern) method that is inherited from
        // {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
        FileNamePattern fnp = new FileNamePattern("test-%d{yyyy-MM-dd}.log", policy.getContext());
        // The method is declared in the superclass, so we invoke it via reflection.
        // This keeps the test independent of the exact Logback version.
        Method setPatternMethod = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredMethod("setFileNamePattern", FileNamePattern.class);
        setPatternMethod.setAccessible(true);
        setPatternMethod.invoke(policy, fnp);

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
     * defined in {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
     */
    private static void setNextCheck(DefaultTimeBasedFileNamingAndTriggeringPolicy<?> policy, long value)
            throws Exception {
        // The field lives in the superclass (TimeBasedFileNamingAndTriggeringPolicyBase)
        Field nextCheckField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("nextCheck");
        nextCheckField.setAccessible(true);
        nextCheckField.setLong(policy, value);
    }
}
