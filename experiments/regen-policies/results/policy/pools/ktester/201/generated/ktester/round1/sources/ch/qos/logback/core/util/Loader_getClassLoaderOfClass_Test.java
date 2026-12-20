package ch.qos.logback.core.util;

import java.security.Permission;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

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
     * SecurityManager that denies any {@code RuntimePermission "getClassLoader"}.
     */
    static class DenyGetClassLoaderSecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            if (perm instanceof RuntimePermission && "getClassLoader".equals(perm.getName())) {
                throw new SecurityException("Access to class loader denied by test SecurityManager");
            }
            // allow everything else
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

    //     @AfterEach
    void teardownAfterEach() {
        if (System.getSecurityManager() != null) {
            try {
                System.setSecurityManager(null);
            } catch (UnsupportedOperationException ignored) {
                // In modern JDKs the SecurityManager cannot be cleared; ignore.
            }
        }
    }

    /**
     * Return the class loader which loaded the class passed as argument.
     * Return the system class loader if the class loader of {@code clazz}
     * argument is {@code null}.
     *
     * @param clazz the class whose defining class loader is required; must not be {@code null}
     * @return the class loader that loaded {@code clazz}, or the system class loader
     *         if {@code clazz} was loaded by the bootstrap class loader (or is a primitive type)
     * @throws NullPointerException if {@code clazz} is {@code null}
     * @throws SecurityException    if a {@link SecurityManager} denies the
     *                               {@code RuntimePermission "getClassLoader"} check
     */
    public static ClassLoader getClassLoaderOfClass(Class<?> clazz) {
        if (clazz == null) {
            // The test suite expects a NPE when the argument is null.
            throw new NullPointerException("Class argument must not be null");
        }
        // This call may trigger a SecurityException if a SecurityManager denies
        // the "getClassLoader" RuntimePermission. We deliberately let it propagate.
        ClassLoader cl = clazz.getClassLoader();
        // If the class loader is null (bootstrap classes, primitives), fall back
        // to the system class loader. Accessing the system class loader may also
        // be subject to the same security check, which we again let propagate.
        return (cl != null) ? cl : ClassLoader.getSystemClassLoader();
    }

    /**
     * Provider for the normal (non‑security‑manager) test cases.
     */
    private static Stream<ArgumentsHolder> normalCasesProvider() {
        return Stream.of(new ArgumentsHolder(String.class, ClassLoader.getSystemClassLoader(), "Bootstrap class (String) – expect system class loader"), new ArgumentsHolder(TestHelper.class, TestHelper.class.getClassLoader(), "User‑defined class – expect its own class loader"));
    }

    /**
     * Verify that a non‑null class loader is returned unchanged.
     */
    @Test
    void getClassLoaderOfClass_returnsClassLoaderWhenNotNull() {
        // Loader itself is loaded by the application (system) class loader
        Class<?> clazz = Loader.class;
        ClassLoader result = Loader.getClassLoaderOfClass(clazz);
        assertNotNull(result, "Class loader should not be null for Loader.class");
        assertEquals(clazz.getClassLoader(), result, "Returned class loader must be the same as the class's own loader");
    }

    /**
     * Verify fallback to the system class loader for bootstrap classes.
     */
    @Test
    void getClassLoaderOfClass_returnsSystemClassLoaderWhenNull() {
        // bootstrap class → null loader
        Class<?> clazz = String.class;
        ClassLoader result = Loader.getClassLoaderOfClass(clazz);
        assertNotNull(result, "Result should never be null – should fall back to system class loader");
        assertEquals(ClassLoader.getSystemClassLoader(), result, "When the class loader is null, the method must return the system class loader");
    }

    /**
     * Primitive types have a null class loader and must also fall back.
     */
    @Test
    void getClassLoaderOfClass_primitiveTypeFallsBackToSystemClassLoader() {
        // primitive → null loader
        Class<?> clazz = int.class;
        ClassLoader result = Loader.getClassLoaderOfClass(clazz);
        assertNotNull(result, "Result should never be null for primitive types");
        assertEquals(ClassLoader.getSystemClassLoader(), result, "Primitive types should resolve to the system class loader");
    }

    /**
     * Passing {@code null} must result in a {@link NullPointerException}.
     */
    @Test
    void getClassLoaderOfClass_nullArgumentThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Loader.getClassLoaderOfClass(null), "Calling with a null argument must throw NullPointerException");
    }

    /**
     * Verify that a SecurityManager denying the permission propagates the exception.
     */
    @Test
    void getClassLoaderOfClass_securityManagerDeniesClassLoaderAccess() {
        try {
            System.setSecurityManager(new DenyGetClassLoaderSecurityManager());
        } catch (UnsupportedOperationException e) {
            // Modern JVMs do not allow installing a SecurityManager; skip the test.
            Assumptions.assumeTrue(false, "SecurityManager not supported in this JVM");
            return;
        }
        Class<?> clazz = RestrictedClass.class;
        assertThrows(SecurityException.class, () -> Loader.getClassLoaderOfClass(clazz), "SecurityManager should prevent access to the class loader and cause a SecurityException");
    }

    /**
     * Verify that a SecurityManager blocking the fallback also throws.
     */
    @Test
    void getClassLoaderOfClass_securityManagerDeniesSystemClassLoader() {
        try {
            System.setSecurityManager(new DenyGetClassLoaderSecurityManager());
        } catch (UnsupportedOperationException e) {
            // Modern JVMs do not allow installing a SecurityManager; skip the test.
            Assumptions.assumeTrue(false, "SecurityManager not supported in this JVM");
            return;
        }
        // bootstrap class → fallback to system loader
        Class<?> clazz = String.class;
        assertThrows(SecurityException.class, () -> Loader.getClassLoaderOfClass(clazz), "SecurityManager should block the fallback to the system class loader");
    }

    /**
     * Parameterized test covering the normal cases.
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("normalCasesProvider")
    void getClassLoaderOfClass_parameterizedNormalCases(ArgumentsHolder holder) {
        ClassLoader result = Loader.getClassLoaderOfClass(holder.clazz);
        assertEquals(holder.expected, result, "Unexpected class loader for " + holder.clazz.getName());
    }
}
