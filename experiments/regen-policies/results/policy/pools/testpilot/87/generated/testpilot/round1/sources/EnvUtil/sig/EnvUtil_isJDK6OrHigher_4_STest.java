package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EnvUtil#isJDK6OrHigher()}.
 *
 * The method returns a cached static boolean that is initialised when the class is loaded.
 * This test temporarily flips the cached value via reflection to verify both true and false
 * outcomes, then restores the original value.
 */
public class EnvUtil_isJDK6OrHigher_4_STest {

    @Test
    public void testIsJDK6OrHigher() throws Exception {
        // Obtain the private static cache field that backs isJDK6OrHigher()
        Field cacheField = EnvUtil.class.getDeclaredField("JDK6_OR_HIGHER");
        cacheField.setAccessible(true);

        // Remember the original value so we can restore it at the end of the test
        boolean originalValue = cacheField.getBoolean(null);

        try {
            // Force the cached value to false and verify the method reflects that
            cacheField.setBoolean(null, false);
            assertThat("EnvUtil.isJDK6OrHigher() should report false when cache is forced false",
                    EnvUtil.isJDK6OrHigher(), is(false));

            // Force the cached value to true and verify the method reflects that
            cacheField.setBoolean(null, true);
            assertThat("EnvUtil.isJDK6OrHigher() should report true when cache is forced true",
                    EnvUtil.isJDK6OrHigher(), is(true));
        } finally {
            // Restore the original cached value to avoid side‑effects for other tests
            cacheField.setBoolean(null, originalValue);
        }

        // Finally, assert that the method returns the original (real) value after restoration
        assertThat("EnvUtil.isJDK6OrHigher() should return the original runtime value after restoration",
                EnvUtil.isJDK6OrHigher(), is(originalValue));
    }
}
