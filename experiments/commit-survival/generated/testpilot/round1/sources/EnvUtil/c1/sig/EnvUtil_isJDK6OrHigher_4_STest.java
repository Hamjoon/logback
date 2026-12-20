package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link EnvUtil#isJDK6OrHigher()}.
 *
 * The implementation of {@code EnvUtil} caches the result of the JDK version
 * check in a static final field.  To verify the logic we temporarily replace
 * that cached value with the result of the internal version‑parsing method
 * after setting {@code java.version} to a known value.
 */
public class EnvUtil_isJDK6OrHigher_4_STest {

    @Test
    public void testIsJDK6OrHigher() throws Exception {
        // Preserve original state so we can restore it after the test.
        String originalJavaVersion = System.getProperty("java.version");
        Field cachedField = EnvUtil.class.getDeclaredField("JDK6_OR_HIGHER");
        cachedField.setAccessible(true);
        // Remove the final modifier (required for JDK 8+).
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(cachedField, cachedField.getModifiers() & ~Modifier.FINAL);
        Object originalCachedValue = cachedField.get(null);

        try {
            // Versions to test and the expected outcome.
            String[] versions = {"1.5.0_22", "1.6.0_45", "1.8.0_212"};
            boolean[] expected = {false, true, true};

            // Access the private helper that actually parses the version string.
            Method parser = EnvUtil.class.getDeclaredMethod("isJDK6OrHigher0");
            parser.setAccessible(true);

            for (int i = 0; i < versions.length; i++) {
                System.setProperty("java.version", versions[i]);

                // Compute the result using the private parser.
                boolean computed = (Boolean) parser.invoke(null);
                // Overwrite the cached value with the freshly computed one.
                cachedField.set(null, computed);

                // Verify that the public method returns the same value.
                assertEquals("java.version = " + versions[i],
                             expected[i], EnvUtil.isJDK6OrHigher());
            }
        } finally {
            // Restore original system property and cached field.
            if (originalJavaVersion != null) {
                System.setProperty("java.version", originalJavaVersion);
            } else {
                System.clearProperty("java.version");
            }
            cachedField.set(null, originalCachedValue);
        }
    }
}
