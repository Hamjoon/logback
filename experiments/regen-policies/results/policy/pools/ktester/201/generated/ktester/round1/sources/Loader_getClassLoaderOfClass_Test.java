package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.URL;
import java.security.Permission;
import java.util.stream.Stream;

class Loader_getClassLoaderOfClass_Test {

    /**
     * Simple user‑defined class – will be loaded by the application class loader.
     */
    static class TestHelper {
    }

    /**
     * Class used to verify SecurityManager restrictions.
     */
    static class RestrictedClass {
    }

    /**
     * SecurityManager that denies any RuntimePermission "getClassLoader".
     */
    static class DenyGetClassLoaderSecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            if (perm instanceof RuntimePermission && "getClassLoader".equals(perm.getName())) {
                throw new SecurityException("Access to class loader denied by test SecurityManager");
            }
            // allow all other permissions
        }
    }

    /**
     * Simple holder for parameterized test arguments.
     */
    private static class ArgumentsHolder {

        final Class<?> clazz;

        final ClassLoader expected;

        final String description;

        ArgumentsHolder(Class<?> clazz, ClassLoader expected, String description) {
            this.clazz = clazz;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure any custom SecurityManager is cleared after each test
        if (System.getSecurityManager() != null) {
            try {
                System.setSecurityManager(null);
            } catch (UnsupportedOperationException ignored) {
                // In modern JDKs the SecurityManager cannot be cleared; ignore.
            }
        }
    }

    private static Stream<ArgumentsHolder> normalCasesProvider() {
        return Stream.of(new ArgumentsHolder(String.class, ClassLoader.getSystemClassLoader(), "Bootstrap class (String) – expect system class loader"), new ArgumentsHolder(TestHelper.class, TestHelper.class.getClassLoader(), "User‑defined class – expect its own class loader"));
    }

    /**
     * Verify that when the supplied class has a non‑null class loader,
     * the method returns exactly that class loader.
     */
    @Test
    void getClassLoaderOfClass_returnsClassLoaderWhenNotNull() {
        // given
        // Loader is loaded by the system/application class loader
        Class<?> clazz = Loader.class;
        // when
        ClassLoader result = Loader.getClassLoaderOfClass(clazz);
        // then
        assertNotNull(result, "Class loader should not be null for Loader.class");
        assertEquals(clazz.getClassLoader(), result, "Returned class loader must be the same as the class's own loader");
    }

    /**
     * Verify that when the supplied class is loaded by the bootstrap class loader
     * (i.e., {@code clazz.getClassLoader()} returns {@code null}),
     * the method falls back to the system class loader.
     */
    @Test
    void getClassLoaderOfClass_returnsSystemClassLoaderWhenNull() {
        // given
        // Loaded by bootstrap class loader → null
        Class<?> clazz = String.class;
        // when
        ClassLoader result = Loader.getClassLoaderOfClass(clazz);
        // then
        assertNotNull(result, "Result should never be null – should fall back to system class loader");
        assertEquals(ClassLoader.getSystemClassLoader(), result, "When the class loader is null, the method must return the system class loader");
    }

    /**
     * Primitive types have a {@code null} class loader, therefore the method
     * should also fall back to the system class loader.
     */
    @Test
    void getClassLoaderOfClass_primitiveTypeFallsBackToSystemClassLoader() {
        // given
        // primitive type → null class loader
        Class<?> clazz = int.class;
        // when
        ClassLoader result = Loader.getClassLoaderOfClass(clazz);
        // then
        assertNotNull(result, "Result should never be null for primitive types");
        assertEquals(ClassLoader.getSystemClassLoader(), result, "Primitive types should resolve to the system class loader");
    }

    /**
     * Passing a {@code null} reference should result in a {@link NullPointerException}
     * because the implementation invokes {@code clazz.getClassLoader()}.
     */
    @Test
    void getClassLoaderOfClass_nullArgumentThrowsNPE() {
        // given
        Class<?> clazz = null;
        // when / then
        assertThrows(NullPointerException.class, () -> Loader.getClassLoaderOfClass(clazz), "Calling with a null argument must throw NullPointerException");
    }

    /**
     * When a SecurityManager denies access to a class's loader, the
     * {@code getClassLoaderOfClass} method should propagate the {@link SecurityException}.
     */
    @Test
    void getClassLoaderOfClass_securityManagerDeniesClassLoaderAccess() {
        // Install a SecurityManager that blocks RuntimePermission "getClassLoader"
        try {
            System.setSecurityManager(new DenyGetClassLoaderSecurityManager());
        } catch (UnsupportedOperationException e) {
            // Modern JVMs do not allow installing a SecurityManager; skip the test.
            Assumptions.assumeTrue(false, "SecurityManager not supported in this JVM");
            return;
        }
        // given
        Class<?> clazz = RestrictedClass.class;
        // when / then
        assertThrows(SecurityException.class, () -> Loader.getClassLoaderOfClass(clazz), "SecurityManager should prevent access to the class loader and cause a SecurityException");
    }

    /**
     * When the input class is a bootstrap class (loader {@code null}) the method
     * falls back to the system class loader. If the SecurityManager blocks access
     * to the system class loader, a {@link SecurityException} must be thrown.
     */
    @Test
    void getClassLoaderOfClass_securityManagerDeniesSystemClassLoader() {
        // Install a SecurityManager that blocks RuntimePermission "getClassLoader"
        try {
            System.setSecurityManager(new DenyGetClassLoaderSecurityManager());
        } catch (UnsupportedOperationException e) {
            // Modern JVMs do not allow installing a SecurityManager; skip the test.
            Assumptions.assumeTrue(false, "SecurityManager not supported in this JVM");
            return;
        }
        // given
        // bootstrap class → null loader → fallback
        Class<?> clazz = String.class;
        // when / then
        assertThrows(SecurityException.class, () -> Loader.getClassLoaderOfClass(clazz), "SecurityManager should block the fallback to the system class loader");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("normalCasesProvider")
    void getClassLoaderOfClass_parameterizedNormalCases(ArgumentsHolder holder) {
        ClassLoader result = Loader.getClassLoaderOfClass(holder.clazz);
        assertEquals(holder.expected, result, "Unexpected class loader for " + holder.clazz.getName());
    }
}
