package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FixedWindowRollingPolicyTest {

    /**
     * Verify that the private method {@code transformFileNamePatternFromInt2Date}
     * correctly converts a pattern containing the integer token (%i) into a pattern
     * that contains a date token (%d{yyyy-MM-dd_HHmm}).
     */
    @Test
    public void testTransformFileNamePatternFromInt2Date() throws Exception {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // Use reflection to obtain the private method.
        java.lang.reflect.Method method = FixedWindowRollingPolicy.class
                .getDeclaredMethod("transformFileNamePatternFromInt2Date", String.class);
        method.setAccessible(true);

        String inputPattern = "logs/app-%i.log";
        String expected = "app-%d{yyyy-MM-dd_HHmm}.log";

        String actual = (String) method.invoke(policy, inputPattern);
        assertEquals("The transformed pattern is not as expected", expected, actual);
    }

    /**
     * Verify the default values of {@code minIndex} and {@code maxIndex}
     * and that the corresponding setters correctly update the fields.
     */
    @Test
    public void testGetSetMinMaxIndex() {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // defaults as defined in the constructor
        assertEquals("Default minIndex should be 1", 1, policy.getMinIndex());
        assertEquals("Default maxIndex should be 7", 7, policy.getMaxIndex());

        // change the values
        policy.setMinIndex(3);
        policy.setMaxIndex(10);

        assertEquals("minIndex after setter", 3, policy.getMinIndex());
        assertEquals("maxIndex after setter", 10, policy.getMaxIndex());
    }

    /**
     * The {@code start()} method must fail with an {@link IllegalStateException}
     * when the mandatory {@code FileNamePattern} has not been set.
     */
    @Test
    public void testStartFailsWhenFileNamePatternNotSet() {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        try {
            policy.start();
            fail("Expected IllegalStateException because FileNamePattern is not set");
        } catch (IllegalStateException e) {
            assertTrue("Exception message should contain the constant FNP_NOT_SET",
                    e.getMessage().contains(FixedWindowRollingPolicy.FNP_NOT_SET));
            assertTrue("Exception message should contain the SEE_FNP_NOT_SET reference",
                    e.getMessage().contains(CoreConstants.SEE_FNP_NOT_SET));
        }
    }

    /**
     * When a valid {@code FileNamePattern} is supplied but the parent appender
     * does not provide a raw file name, {@code start()} must fail with an
     * {@link IllegalStateException} that mentions the missing file property.
     *
     * This test uses reflection to set the private {@code fileNamePatternStr}
     * field to a pattern that contains an integer token, thereby bypassing the
     * earlier validation steps.
     */
    @Test
    public void testStartFailsWhenParentFileNotSet() throws Exception {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // Inject a valid file name pattern containing the %i token.
        Field fnpField = FixedWindowRollingPolicy.class.getDeclaredField("fileNamePatternStr");
        fnpField.setAccessible(true);
        fnpField.set(policy, "log-%i.txt");

        // Ensure the compression mode is NONE (the default in RollingPolicyBase)
        // No further reflection is required because the default is appropriate.

        try {
            policy.start();
            fail("Expected IllegalStateException because the parent raw file property is not set");
        } catch (IllegalStateException e) {
            // The message should contain the text that the \"File\" option must be set.
            assertTrue("Exception message should mention the missing File option",
                    e.getMessage().contains("The \"File\" option must be set."));
            assertTrue("Exception message should contain the SEE_PARENT_FN_NOT_SET URL",
                    e.getMessage().contains(FixedWindowRollingPolicy.SEE_PARENT_FN_NOT_SET));
        }
    }

    /**
     * When {@code maxIndex} is negative, the {@code rollover()} method must
     * perform no file‑system operations and must not throw an exception.
     *
     * This test sets {@code maxIndex} to a negative value, supplies a dummy
     * file‑name pattern (the pattern is never used because the method exits
     * early) and invokes {@code rollover()}.
     */
    @Test
    public void testRolloverDoesNothingWhenMaxIndexNegative() throws Exception {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // Set maxIndex to a negative value.
        policy.setMaxIndex(-5);
        policy.setMinIndex(0); // minIndex is irrelevant for this case.

        // Inject a dummy pattern to avoid NPE in the early checks.
        Field fnpField = FixedWindowRollingPolicy.class.getDeclaredField("fileNamePatternStr");
        fnpField.setAccessible(true);
        fnpField.set(policy, "dummy-%i.log");

        // Directly invoke rollover – it should exit without touching the file system.
        try {
            policy.rollover();
        } catch (Exception e) {
            fail("Rollover should not throw an exception when maxIndex is negative, but got: " + e);
        }
    }

    /**
     * Verify that the {@code getCompressionMode()} method (inherited from
     * {@code RollingPolicyBase}) returns {@link CompressionMode#NONE} by default.
     */
    @Test
    public void testDefaultCompressionMode() {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        assertEquals("Default compression mode should be NONE",
                CompressionMode.NONE, policy.getCompressionMode());
    }
}
