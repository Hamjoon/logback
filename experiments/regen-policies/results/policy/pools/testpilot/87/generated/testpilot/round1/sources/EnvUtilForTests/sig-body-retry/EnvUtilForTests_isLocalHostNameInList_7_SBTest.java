package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class EnvUtilForTests_isLocalHostNameInList_7_SBTest {

    /** Holds the original value of the private static field so we can restore it after the test. */
    private Object originalLocalHostName;

    /**
     * Before each test we obtain the current value of the private static field that stores the
     * cached host name (if such a field exists).  This allows us to restore the original state
     * after the test finishes, keeping the test side‑effect free.
     */
    @Before
    public void captureOriginalState() throws Exception {
        Field f = EnvUtilForTests.class.getDeclaredField("localHostName");
        f.setAccessible(true);
        originalLocalHostName = f.get(null);
    }

    /**
     * After each test we restore the original cached host name value.
     */
    @After
    public void restoreOriginalState() throws Exception {
        Field f = EnvUtilForTests.class.getDeclaredField("localHostName");
        f.setAccessible(true);
        f.set(null, originalLocalHostName);
    }

    /**
     * Helper that forces the cached host name used by {@code EnvUtilForTests.isLocalHostNameInList}
     * to a specific value (or {@code null}).  The implementation of {@code EnvUtilForTests}
     * caches the host name in a private static field named {@code localHostName}; by setting this
     * field directly we can control the behaviour without relying on static‑method mocking,
     * which does not affect the cached value.
     */
    private void setCachedLocalHostName(String value) throws Exception {
        Field f = EnvUtilForTests.class.getDeclaredField("localHostName");
        f.setAccessible(true);
        f.set(null, value);
    }

    @Test
    public void testIsLocalHostNameInList() throws Exception {
        // -----------------------------------------------------------------
        // Scenario 1 – the cached host name is "myHost"
        // -----------------------------------------------------------------
        setCachedLocalHostName("myHost");

        // a) List contains the exact host name
        assertTrue(EnvUtilForTests.isLocalHostNameInList(new String[]{"other", "myHost", "another"}));

        // b) List contains the host name with different case (case‑insensitive match)
        assertTrue(EnvUtilForTests.isLocalHostNameInList(new String[]{"MYHOST"}));

        // c) List does not contain the host name
        assertFalse(EnvUtilForTests.isLocalHostNameInList(new String[]{"other", "another"}));

        // -----------------------------------------------------------------
        // Scenario 2 – the cached host name is null (e.g., hostname could not be resolved)
        // -----------------------------------------------------------------
        setCachedLocalHostName(null);

        // d) With a null local host name the method must always return false
        assertFalse(EnvUtilForTests.isLocalHostNameInList(new String[]{"any", "value"}));
        assertFalse(EnvUtilForTests.isLocalHostNameInList(new String[]{}));
    }
}
