package ch.qos.logback.core.util;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;

/**
 * Tests for {@link EnvUtil#isJDK6OrHigher()}.
 *
 * <p>The implementation of {@code EnvUtil.isJDK6OrHigher()} caches its result in a
 * static boolean field.  The name of that field has changed across Logback versions,
 * and it may be declared {@code final}.  This test therefore discovers the cache
 * field reflectively (by looking for a static {@code boolean} field whose current
 * value matches the method result) and, if necessary, removes the {@code final}
 * modifier so that the value can be altered.  The test then forces the cached value
 * to {@code false} and {@code true} and verifies that the public method reflects the
 * forced values.  Finally it restores the original value to avoid side‑effects for
 * other tests.</p>
 */
public class EnvUtil_isJDK6OrHigher_4_STest {

    @Test
    public void testIsJDK6OrHigher() throws Exception {
        // --------------------------------------------------------------------
        // 1. Locate the static boolean field that backs EnvUtil.isJDK6OrHigher()
        // --------------------------------------------------------------------
        Field cacheField = null;
        for (Field f : EnvUtil.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())
                    && f.getType() == boolean.class) {
                f.setAccessible(true);
                // The field that backs the method will have the same value as the method at this point
                if (f.getBoolean(null) == EnvUtil.isJDK6OrHigher()) {
                    cacheField = f;
                    break;
                }
            }
        }
        assertNotNull("Could not locate the cached JDK‑6‑or‑higher field in EnvUtil", cacheField);

        // --------------------------------------------------------------------
        // 2. If the field is final, strip the final modifier so we can change it
        // --------------------------------------------------------------------
        if (Modifier.isFinal(cacheField.getModifiers())) {
            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(cacheField, cacheField.getModifiers() & ~Modifier.FINAL);
        }

        // --------------------------------------------------------------------
        // 3. Remember the original cached value so we can restore it later
        // --------------------------------------------------------------------
        boolean originalValue = cacheField.getBoolean(null);

        try {
            // --------------------------------------------------------------
            // 4. Force the cached value to false and verify the public method
            // --------------------------------------------------------------
            cacheField.setBoolean(null, false);
            assertThat(
                    "EnvUtil.isJDK6OrHigher() should report false when the cache is forced to false",
                    EnvUtil.isJDK6OrHigher(),
                    is(false));

            // --------------------------------------------------------------
            // 5. Force the cached value to true and verify the public method
            // --------------------------------------------------------------
            cacheField.setBoolean(null, true);
            assertThat(
                    "EnvUtil.isJDK6OrHigher() should report true when the cache is forced to true",
                    EnvUtil.isJDK6OrHigher(),
                    is(true));
        } finally {
            // --------------------------------------------------------------
            // 6. Restore the original cached value to avoid side‑effects
            // --------------------------------------------------------------
            cacheField.setBoolean(null, originalValue);
        }

        // --------------------------------------------------------------
        // 7. Verify that after restoration the method returns the original value
        // --------------------------------------------------------------
        assertThat(
                "EnvUtil.isJDK6OrHigher() should return the original runtime value after restoration",
                EnvUtil.isJDK6OrHigher(),
                is(originalValue));
    }
}
