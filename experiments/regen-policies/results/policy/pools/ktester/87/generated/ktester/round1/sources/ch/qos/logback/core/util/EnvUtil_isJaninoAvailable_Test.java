package ch.qos.logback.core.util;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;

@ExtendWith(MockitoExtension.class)
class EnvUtil_isJaninoAvailable_AdditionalTest {

    /**
     * Helper that loads {@link EnvUtil} with the supplied {@link ClassLoader}
     * and invokes {@code isJaninoAvailable()} via reflection.
     */
    private static boolean invokeIsJaninoAvailable(ClassLoader loader) throws Exception {
        Class<?> envUtilClass = Class.forName("ch.qos.logback.core.util.EnvUtil", true, loader);
        Method method = envUtilClass.getMethod("isJaninoAvailable");
        return (Boolean) method.invoke(null);
    }

    /**
     * When the custom class loader throws a {@link SecurityException} while
     * trying to load {@code org.codehaus.janino.ScriptEvaluator},
     * the exception must propagate out of {@code isJaninoAvailable()}.
     */
    @Test
    void shouldPropagateSecurityException() throws Exception {
        // Locate the directory that contains the compiled EnvUtil class.
        URL envUtilLocation = EnvUtil.class.getProtectionDomain().getCodeSource().getLocation();
        // Custom loader that delegates everything to its parent except the
        // Janino class, for which it throws SecurityException.
        ClassLoader securityThrowingLoader = new URLClassLoader(new URL[] { envUtilLocation }, null) {

            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                if ("org.codehaus.janino.ScriptEvaluator".equals(name)) {
                    throw new SecurityException("Simulated security restriction");
                }
                return super.loadClass(name);
            }
        };
        Assertions.assertThrows(SecurityException.class, () -> invokeIsJaninoAvailable(securityThrowingLoader), "SecurityException should propagate from isJaninoAvailable()");
    }

    /**
     * When the custom class loader throws a {@link LinkageError} (e.g.
     * {@code NoClassDefFoundError}) while loading the Janino class,
     * the error must propagate out of {@code isJaninoAvailable()}.
     */
    @Test
    void shouldPropagateLinkageError() throws Exception {
        URL envUtilLocation = EnvUtil.class.getProtectionDomain().getCodeSource().getLocation();
        ClassLoader linkageErrorLoader = new URLClassLoader(new URL[] { envUtilLocation }, null) {

            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                if ("org.codehaus.janino.ScriptEvaluator".equals(name)) {
                    throw new NoClassDefFoundError("Simulated linkage error");
                }
                return super.loadClass(name);
            }
        };
        Assertions.assertThrows(NoClassDefFoundError.class, () -> invokeIsJaninoAvailable(linkageErrorLoader), "LinkageError should propagate from isJaninoAvailable()");
    }

    /**
     * Simulates the situation where {@code EnvUtil.class.getClassLoader()}
     * returns {@code null} (as would happen if {@code EnvUtil} were loaded by
     * the bootstrap class loader). In that case the method attempts to call
     * {@code loadClass} on a {@code null} reference and a {@link NullPointerException}
     * is thrown.
     *
     * <p>
     * The test temporarily sets the internal {@code classLoader} field of the
     * {@link Class} object representing {@code EnvUtil} to {@code null} via
     * reflection, invokes the method, and finally restores the original value
     * to avoid side‑effects on other tests.
     * </p>
     */
    @Test
    void shouldThrowNullPointerExceptionWhenClassLoaderIsNull() throws Exception {
        // Load EnvUtil with an isolated loader so that we can safely manipulate its Class object.
        URL envUtilLocation = EnvUtil.class.getProtectionDomain().getCodeSource().getLocation();
        try (URLClassLoader isolatedLoader = new URLClassLoader(new URL[] { envUtilLocation }, null)) {
            Class<?> isolatedEnvUtil = Class.forName("ch.qos.logback.core.util.EnvUtil", true, isolatedLoader);
            // Access the private "classLoader" field inside java.lang.Class.
            Field classLoaderField = Class.class.getDeclaredField("classLoader");
            classLoaderField.setAccessible(true);
            Object originalLoader = classLoaderField.get(isolatedEnvUtil);
            try {
                // Set the field to null to simulate bootstrap loading.
                classLoaderField.set(isolatedEnvUtil, null);
                Method method = isolatedEnvUtil.getMethod("isJaninoAvailable");
                Assertions.assertThrows(NullPointerException.class, () -> method.invoke(null), "NullPointerException should be thrown when EnvUtil's ClassLoader is null");
            } finally {
                // Restore the original loader to keep the JVM state consistent.
                classLoaderField.set(isolatedEnvUtil, originalLoader);
            }
        }
    }
}
