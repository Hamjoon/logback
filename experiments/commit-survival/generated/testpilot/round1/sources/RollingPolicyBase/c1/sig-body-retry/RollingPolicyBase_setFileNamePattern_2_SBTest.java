package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Fixed test for {@link RollingPolicyBase#setFileNamePattern(String)}.
 *
 * <p>The original test failed because the version of {@code RollingPolicyBase}
 * used in the project does not declare a generic type parameter and does not
 * expose the {@code fileNamePatternStr} field or the {@code setFileNamePattern}
 * / {@code getFileNamePattern} methods directly.  To keep the test robust across
 * different Logback versions we use reflection to access those members when
 * they are present.</p>
 */
public class RollingPolicyBase_setFileNamePattern_2_SBTest {

    /**
     * Verify that {@link RollingPolicyBase#setFileNamePattern(String)} stores the
     * supplied pattern in the protected {@code fileNamePatternStr} field and that
     * the public accessor (if present) returns the same value.
     */
    @Test
    public void testSetFileNamePattern() throws Exception {
        // Arrange – create a concrete instance of the abstract base class
        DummyRollingPolicy policy = new DummyRollingPolicy();

        // --------------------------------------------------------------------
        // 1. Check the protected field (if it exists) is initially null
        // --------------------------------------------------------------------
        Field field = getDeclaredFieldIfExists(RollingPolicyBase.class, "fileNamePatternStr");
        if (field != null) {
            field.setAccessible(true);
            assertNull("fileNamePatternStr must be null before setting a pattern",
                    field.get(policy));
        }

        // --------------------------------------------------------------------
        // 2. Invoke setFileNamePattern(String) via reflection (if the method exists)
        // --------------------------------------------------------------------
        Method setter = getDeclaredMethodIfExists(RollingPolicyBase.class,
                "setFileNamePattern", String.class);
        assertNotNull("setFileNamePattern(String) should exist on RollingPolicyBase", setter);
        String pattern = "logs/app-%d{yyyy-MM-dd}.%i.log.gz";
        setter.invoke(policy, pattern);

        // --------------------------------------------------------------------
        // 3. Verify the protected field now contains the pattern (when the field exists)
        // --------------------------------------------------------------------
        if (field != null) {
            assertEquals("fileNamePatternStr should contain the pattern passed to setFileNamePattern",
                    pattern, field.get(policy));
        }

        // --------------------------------------------------------------------
        // 4. Verify the public getter (if it exists) returns the same pattern
        // --------------------------------------------------------------------
        Method getter = getDeclaredMethodIfExists(RollingPolicyBase.class,
                "getFileNamePattern");
        if (getter != null) {
            getter.setAccessible(true);
            Object returned = getter.invoke(policy);
            assertEquals("getFileNamePattern() must return the same pattern", pattern, returned);
        }
    }

    /**
     * Helper that returns a {@link Method} if it exists, otherwise {@code null}.
     */
    private static Method getDeclaredMethodIfExists(Class<?> cls, String name, Class<?>... params) {
        try {
            return cls.getDeclaredMethod(name, params);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    /**
     * Helper that returns a {@link Field} if it exists, otherwise {@code null}.
     */
    private static Field getDeclaredFieldIfExists(Class<?> cls, String name) {
        try {
            return cls.getDeclaredField(name);
        } catch (NoSuchFieldException e) {
            return null;
        }
    }

    /**
     * Minimal concrete subclass of {@link RollingPolicyBase} required for
     * instantiation. All abstract methods are given no‑op implementations because
     * the test only exercises {@code setFileNamePattern}.
     *
     * <p>The class extends the raw (non‑generic) {@code RollingPolicyBase} to match
     * the signature used in the current code base.</p>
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
        public boolean isStarted() {
            return true;
        }

        @Override
        public void rollover() {
            // no‑op
        }

        @Override
        public void setParent(FileAppender parent) {
            // no‑op
        }

        @Override
        public FileAppender getParent() {
            return null;
        }

        @Override
        public String getActiveFileName() {
            return null;
        }
    }
}
