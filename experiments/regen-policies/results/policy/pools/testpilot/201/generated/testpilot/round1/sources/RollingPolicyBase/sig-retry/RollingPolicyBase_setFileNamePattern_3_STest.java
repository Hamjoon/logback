package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

/**
 * Tests for {@link RollingPolicyBase#setFileNamePattern(String)}.
 */
public class RollingPolicyBase_setFileNamePattern_3_STest {

    /**
     * Verifies that the supplied pattern string is stored, that a {@link FileNamePattern}
     * instance is created and that the correct {@link CompressionMode} is derived from the
     * pattern.
     */
    @Test
    public void testSetFileNamePattern() throws Exception {
        // ----- arrange -------------------------------------------------------
        DummyRollingPolicy policy = new DummyRollingPolicy();

        // In the current Logback version the context is not required for the
        // behaviour under test, so we omit the call to setContext().
        String pattern = "logs/app-%d{yyyy-MM-dd}.%i.gz";

        // ----- act -----------------------------------------------------------
        policy.setFileNamePattern(pattern);

        // ----- assert --------------------------------------------------------
        // 1. The raw pattern string is stored in the private field `fileNamePatternStr`.
        Field patternStrField = RollingPolicyBase.class.getDeclaredField("fileNamePatternStr");
        patternStrField.setAccessible(true);
        String storedPattern = (String) patternStrField.get(policy);
        assertEquals("The stored pattern string should match the supplied value",
                pattern, storedPattern);

        // 2. A FileNamePattern instance is created and its pattern matches the input.
        FileNamePattern fnp = policy.getFileNamePattern();
        assertNotNull("FileNamePattern should have been created", fnp);
        assertThat("FileNamePattern's pattern should equal the supplied pattern",
                fnp.getPattern(), equalTo(pattern));

        // 3. The compression mode derived from the pattern is GZ.
        Field compressionField = RollingPolicyBase.class.getDeclaredField("compressionMode");
        compressionField.setAccessible(true);
        CompressionMode mode = (CompressionMode) compressionField.get(policy);
        assertEquals("Compression mode should be GZ for a .gz suffix",
                CompressionMode.GZ, mode);
    }

    /**
     * Minimal concrete implementation of {@link RollingPolicyBase} required for testing.
     * The class is deliberately non‑generic to match the signature of {@code RollingPolicyBase}
     * in the version of Logback used for the kata.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase {
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public void rollover() throws RolloverFailure {
            // no‑op
        }

        @Override
        public String getActiveFileName() {
            return null;
        }
    }
}
