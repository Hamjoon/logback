package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link EnvUtil#isJDK16OrHigher()}.
 *
 * The implementation caches the result in a private static final field
 * {@code JDK_16_OR_HIGHER}.  This test uses reflection to temporarily
 * overwrite that field so that the behaviour of the public method can be
 * verified independent of the actual JDK version the test is executed on.
 */
public class EnvUtil_isJDK16OrHigher_6_SBTest {

    @Test
    public void testIsJDK16OrHigher() throws Exception {
        // Obtain the private static final field that holds the cached result.
        Field cachedField = EnvUtil.class.getDeclaredField("JDK_16_OR_HIGHER");
        cachedField.setAccessible(true);

        // Remove the 'final' modifier so we can change the value.
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(cachedField, cachedField.getModifiers() & ~Modifier.FINAL);

        // Preserve the original value so we can restore it after the test.
        boolean originalValue = (boolean) cachedField.get(null);

        try {
            // Force the cached value to true and verify the public method returns true.
            cachedField.setBoolean(null, true);
            assertTrue("EnvUtil.isJDK16OrHigher() should return true when the cached field is true",
                    EnvUtil.isJDK16OrHigher());

            // Force the cached value to false and verify the public method returns false.
            cachedField.setBoolean(null, false);
            assertFalse("EnvUtil.isJDK16OrHigher() should return false when the cached field is false",
                    EnvUtil.isJDK16OrHigher());
        } finally {
            // Restore the original cached value to avoid side‑effects for other tests.
            cachedField.setBoolean(null, originalValue);
        }
    }
}
