package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import java.lang.reflect.Field;
import java.security.Permission;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnvUtil_logbackVersion_Test {

    /**
     * Simple {@link SecurityManager} that throws a {@link SecurityException}
     * whenever {@code Package.getImplementationVersion()} is invoked.
     */
    private static class ThrowingSecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            // Intercept the call that eventually reaches Package.getImplementationVersion()
            // by throwing a SecurityException when the stack trace shows that method.
            if (isCalledFromPackageImplVersion()) {
                throw new SecurityException("forced for test");
            }
            // otherwise allow everything else
        }

        private boolean isCalledFromPackageImplVersion() {
            StackTraceElement[] stack = Thread.currentThread().getStackTrace();
            for (StackTraceElement e : stack) {
                if ("java.lang.Package".equals(e.getClassName()) && "getImplementationVersion".equals(e.getMethodName())) {
                    return true;
                }
            }
            return false;
        }
    }

    private static final class NormalCase {

        // what the private helper should return
        final String helperReturn;

        // version to be returned by the package (null = package null)
        final String packageImplementationVersion;

        final String description;

        final String expectedResult;

        NormalCase(String helperReturn, String packageImplementationVersion, String description, String expectedResult) {
            this.helperReturn = helperReturn;
            this.packageImplementationVersion = packageImplementationVersion;
            this.description = description;
            this.expectedResult = expectedResult;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    private static final class ExceptionCase {

        final Class<? extends Throwable> exceptionClass;

        final String description;

        ExceptionCase(Class<? extends Throwable> exceptionClass, String description) {
            this.exceptionClass = exceptionClass;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Data for the normal (non‑exceptional) scenarios.
     */
    private static Stream<NormalCase> normalCases() {
        return Stream.of(// 1. Private helper returns a non‑null version → that value is returned.
        new NormalCase("1.2.3", null, "When the private helper returns a non‑null version, logbackVersion() should return that value immediately.", "1.2.3"), // 2. Private helper returns null, package is null → result must be null.
        new NormalCase(null, null, "When both the private helper and the package are null, logbackVersion() should return null.", null), // 3. Private helper returns null, package implementation version null → null.
        new NormalCase(null, null, "When the private helper returns null and the package implementation version is null, logbackVersion() must return null.", null), // 4. Private helper returns null, package implementation version non‑null → that version.
        new NormalCase(null, "4.5.6", "When the private helper returns null and the package has a non‑null implementation version, that version should be returned.", "4.5.6"));
    }

    /**
     * Data for the exceptional scenarios.
     */
    private static Stream<ExceptionCase> exceptionCases() {
        return Stream.of(new ExceptionCase(IllegalStateException.class, "When the private helper throws IllegalStateException, it must propagate."), new ExceptionCase(SecurityException.class, "When Package.getImplementationVersion() throws SecurityException, it must propagate."));
    }

    /**
     * Creates a synthetic {@link Package} instance with the supplied
     * implementation version. This uses the hidden constructor of
     * {@code Package} via reflection.
     */
    private static Package createPackageWithVersion(String implVersion) throws Exception {
        // Package(String name, String specTitle, String specVersion, String specVendor,
        //         String implTitle, String implVersion, String implVendor, URL sealBase)
        java.lang.reflect.Constructor<Package> ctor = Package.class.getDeclaredConstructor(String.class, String.class, String.class, String.class, String.class, String.class, String.class, java.net.URL.class);
        ctor.setAccessible(true);
        return ctor.newInstance(// name
        "ch.qos.logback.core.util", // spec fields
        null, // spec fields
        null, // spec fields
        null, null, implVersion, null, null);
    }

    /**
     * Replaces the cached {@link Package} object that {@code Class.getPackage()}
     * returns for the given class. The {@code Class} implementation keeps the
     * package reference in a private field named {@code pkg}. We modify it via
     * reflection.
     */
    private static void setPackageForClass(Class<?> target, Package pkg) throws Exception {
        Field pkgField;
        try {
            pkgField = Class.class.getDeclaredField("pkg");
        } catch (NoSuchFieldException e) {
            // JDK 9+ uses the name "package"
            pkgField = Class.class.getDeclaredField("package");
        }
        pkgField.setAccessible(true);
        pkgField.set(target, pkg);
    }

    /**
     * Calls the private static method {@code getVersionOfLogbackCoreByModule()}
     * via reflection. This method is used only inside the Mockito lambda
     * expressions; the actual call is intercepted by the static mock.
     */
    @SuppressWarnings("unchecked")
    private static String invokePrivateGetVersion() throws Exception {
        java.lang.reflect.Method m = EnvUtil.class.getDeclaredMethod("getVersionOfLogbackCoreByModule");
        m.setAccessible(true);
        return (String) m.invoke(null);
    }

//     @Test
//     void logbackVersionReturnsCorrectValue() {
//         // Determine the expected version using only public APIs.
//         // First, try the module version (the same source used by the private method).
//         String expectedVersion = null;
//         Module module = EnvUtil.class.getModule();
//         if (module != null && module.getDescriptor() != null) {
//             Optional<ModuleDescriptor.Version> v = module.getDescriptor().version();
//             if (v.isPresent()) {
//                 expectedVersion = v.get().toString();
//             }
//         }
//         if (expectedVersion == null) {
//             // Fallback to the package implementation version.
//             Package pkg = EnvUtil.class.getPackage();
//             expectedVersion = (pkg != null) ? pkg.getImplementationVersion() : null;
//         }
//         // Invoke the method under test.
//         String actualVersion = EnvUtil.logbackVersion();
//         // Verify that the returned value matches the expectation.
//         assertEquals(expectedVersion, actualVersion, "EnvUtil.logbackVersion() should return the module version when present, otherwise the package implementation version (or null).");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("normalCases")
//     void logbackVersion_normalBehaviour(NormalCase tc) throws Exception {
//         // -----------------------------------------------------------------
//         // Mock the (now package‑private) static helper `getVersionOfLogbackCoreByModule`.
//         // -----------------------------------------------------------------
//         try (MockedStatic<EnvUtil> mocked = mockStatic(EnvUtil.class, CALLS_REAL_METHODS)) {
//             mocked.when(() -> EnvUtil.getVersionOfLogbackCoreByModule()).thenReturn(tc.helperReturn);
//             // -----------------------------------------------------------------
//             // If we need to control the package implementation version we replace
//             // the Package object that `EnvUtil.class.getPackage()` returns.
//             // -----------------------------------------------------------------
//             Package originalPkg = EnvUtil.class.getPackage();
//             Package stubPkg = null;
//             if (tc.packageImplementationVersion != null) {
//                 stubPkg = createPackageWithVersion(tc.packageImplementationVersion);
//                 setPackageForClass(EnvUtil.class, stubPkg);
//             } else if (tc.packageImplementationVersion == null && tc.helperReturn == null && tc.description.contains("package is null")) {
//                 // Simulate a null package by clearing the cached package reference.
//                 setPackageForClass(EnvUtil.class, null);
//             }
//             // -------------------------------------------------------------
//             // Call the method under test.
//             // -------------------------------------------------------------
//             String actual = EnvUtil.logbackVersion();
//             // -------------------------------------------------------------
//             // Verify the result matches the expected value.
//             // -------------------------------------------------------------
//             assertEquals(tc.expectedResult, actual, "Unexpected result for case: " + tc.description);
//         } finally {
//             // Restore the original package reference to avoid side‑effects on other tests.
//             setPackageForClass(EnvUtil.class, EnvUtil.class.getPackage());
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("exceptionCases")
//     void logbackVersion_exceptionPropagation(ExceptionCase ec) throws Exception {
//         // -----------------------------------------------------------------
//         // Mock the static helper to throw the required exception.
//         // -----------------------------------------------------------------
//         try (MockedStatic<EnvUtil> mocked = mockStatic(EnvUtil.class, CALLS_REAL_METHODS)) {
//             if (ec.exceptionClass == IllegalStateException.class) {
//                 mocked.when(() -> EnvUtil.getVersionOfLogbackCoreByModule()).thenThrow(new IllegalStateException("simulated"));
//                 assertThrows(IllegalStateException.class, EnvUtil::logbackVersion, ec.description);
//             } else if (ec.exceptionClass == SecurityException.class) {
//                 // Helper returns null so the fallback path is taken.
//                 mocked.when(() -> EnvUtil.getVersionOfLogbackCoreByModule()).thenReturn(null);
//                 // Install a SecurityManager that throws when getImplementationVersion()
//                 // is called.
//                 SecurityManager originalSM = System.getSecurityManager();
//                 System.setSecurityManager(new ThrowingSecurityManager());
//                 try {
//                     assertThrows(SecurityException.class, EnvUtil::logbackVersion, ec.description);
//                 } finally {
//                     // Restore original SecurityManager.
//                     System.setSecurityManager(originalSM);
//                 }
//             }
//         }
//     }
}