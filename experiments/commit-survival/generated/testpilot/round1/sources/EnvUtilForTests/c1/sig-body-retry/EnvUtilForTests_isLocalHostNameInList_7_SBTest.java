package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * Fixed unit tests for {@link EnvUtilForTests#isLocalHostNameInList(String[])}.
 *
 * The original test failed because {@code EnvUtilForTests} caches the result of
 * {@code getLocalHostName()} in a static field. Changing the mock behaviour
 * inside a single {@code MockedStatic} block does not affect subsequent calls
 * that use the cached value. To avoid this, each scenario is isolated in its
 * own {@code MockedStatic} scope (or separate test method) so the cache is
 * re‑initialised for every assertion.
 */
public class EnvUtilForTests_isLocalHostNameInList_7_SBTest {

    @Test
    public void testExactMatch() {
        try (MockedStatic<EnvUtilForTests> mocked = Mockito.mockStatic(EnvUtilForTests.class)) {
            mocked.when(EnvUtilForTests::getLocalHostName).thenReturn("myHost");
            assertTrue("Should return true when the list contains the exact host name",
                    EnvUtilForTests.isLocalHostNameInList(new String[]{"other", "myHost", "another"}));
        }
    }

    @Test
    public void testCaseInsensitiveMatch() {
        try (MockedStatic<EnvUtilForTests> mocked = Mockito.mockStatic(EnvUtilForTests.class)) {
            mocked.when(EnvUtilForTests::getLocalHostName).thenReturn("myHost");
            assertTrue("Should return true for case‑insensitive match",
                    EnvUtilForTests.isLocalHostNameInList(new String[]{"MYHOST"}));
        }
    }

    @Test
    public void testHostNameAbsent() {
        try (MockedStatic<EnvUtilForTests> mocked = Mockito.mockStatic(EnvUtilForTests.class)) {
            mocked.when(EnvUtilForTests::getLocalHostName).thenReturn("myHost");
            assertFalse("Should return false when the host name is absent",
                    EnvUtilForTests.isLocalHostNameInList(new String[]{"other", "another"}));
        }
    }

    @Test
    public void testEmptyList() {
        try (MockedStatic<EnvUtilForTests> mocked = Mockito.mockStatic(EnvUtilForTests.class)) {
            mocked.when(EnvUtilForTests::getLocalHostName).thenReturn("myHost");
            assertFalse("Should return false for an empty host list",
                    EnvUtilForTests.isLocalHostNameInList(new String[]{}));
        }
    }

    @Test
    public void testLocalHostNameIsNull() {
        try (MockedStatic<EnvUtilForTests> mocked = Mockito.mockStatic(EnvUtilForTests.class)) {
            mocked.when(EnvUtilForTests::getLocalHostName).thenReturn(null);
            assertFalse("Should return false when local host name cannot be determined",
                    EnvUtilForTests.isLocalHostNameInList(new String[]{"myHost"}));
        }
    }
}
