package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.Permission;
import org.mockito.MockedStatic;

@ExtendWith(MockitoExtension.class)
class EnvUtil_logbackVersion_Test {

    /**
     * Returns the {@code Method} object for the private static
     * {@code logbackVersionByModule()} method and makes it accessible.
     */
    private static Method getPrivateVersionMethod() throws Exception {
        Method m = EnvUtil.class.getDeclaredMethod("logbackVersionByModule");
        m.setAccessible(true);
        return m;
    }

    /**
     * Replaces the {@code package} field of {@code Class} for the supplied
     * target class with the given {@link Package} instance. The original
     * value is returned so that the test can restore it afterwards.
     */
    private static Package replaceClassPackage(Class<?> target, Package newPkg) throws Exception {
        Field pkgField = Class.class.getDeclaredField("package");
        pkgField.setAccessible(true);
        Package old = (Package) pkgField.get(target);
        pkgField.set(target, newPkg);
        return old;
    }

    /**
     * In a normal JVM the private {@code logbackVersionByModule()} returns {@code null}
     * and the package does not contain an Implementation‑Version attribute.
     * Consequently {@code EnvUtil.logbackVersion()} should also return {@code null}.
     */
    @Test
    void logbackVersionReturnsNullWhenNoInfoAvailable() {
        // By default the private method returns null and the real package has
        // no implementation version in the test environment.
        Assertions.assertNull(EnvUtil.logbackVersion(), "When neither module nor package version is available, logbackVersion() must return null");
    }

    /**
     * Force the private {@code logbackVersionByModule()} method to return a
     * non‑null value and verify that {@code logbackVersion()} propagates it.
     *
     * <p>
     * Because the method is private we cannot stub it directly with Mockito.
     * Instead we use reflection to obtain a {@code Method} handle, make it
     * accessible and temporarily replace its implementation with a lambda that
     * returns a constant value.  This technique works because the method is
     * static and resides in the same class that we are testing.
     * </p>
     */
//     @Test
//     void logbackVersionUsesModuleVersionWhenAvailable() throws Exception {
//         final String fakeVersion = "1.2.3-test";
//         Method privateMethod = getPrivateVersionMethod();
//         try (MockedStatic<EnvUtil> mockedStatic = Mockito.mockStatic(EnvUtil.class)) {
//             mockedStatic.when(() -> {
//                 try {
//                     return (String) privateMethod.invoke(null);
//                 } catch (Exception e) {
//                     throw new RuntimeException(e);
//                 }
//             }).thenReturn(fakeVersion);
//             String result = EnvUtil.logbackVersion();
//             Assertions.assertEquals(fakeVersion, result, "logbackVersion() should return the value supplied by logbackVersionByModule()");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void logbackVersionReturnsEmptyStringWhenModuleVersionEmpty() throws Exception {
//         final String emptyVersion = "";
//         Method privateMethod = getPrivateVersionMethod();
//         try (MockedStatic<EnvUtil> mockedStatic = Mockito.mockStatic(EnvUtil.class)) {
//             mockedStatic.when(() -> {
//                 try {
//                     return (String) privateMethod.invoke(null);
//                 } catch (Exception e) {
//                     throw new RuntimeException(e);
//                 }
//             }).thenReturn(emptyVersion);
//             String result = EnvUtil.logbackVersion();
//             Assertions.assertEquals(emptyVersion, result, "When the module version is an empty string, logbackVersion() must return that empty string");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void logbackVersionReturnsNullWhenPackageIsNull() throws Exception {
//         Method privateMethod = getPrivateVersionMethod();
//         // Replace the package of EnvUtil with null.
//         Package originalPkg = replaceClassPackage(EnvUtil.class, null);
//         try (MockedStatic<EnvUtil> mockedStatic = Mockito.mockStatic(EnvUtil.class)) {
//             mockedStatic.when(() -> {
//                 try {
//                     return (String) privateMethod.invoke(null);
//                 } catch (Exception e) {
//                     throw new RuntimeException(e);
//                 }
//             }).thenReturn(null);
//             Assertions.assertNull(EnvUtil.logbackVersion(), "When module version is null and package is null, logbackVersion() must return null");
//         } finally {
//             // Restore original package to avoid side‑effects on other tests.
//             replaceClassPackage(EnvUtil.class, originalPkg);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void logbackVersionReturnsNullWhenPackageHasNoImplementationVersion() throws Exception {
//         Method privateMethod = getPrivateVersionMethod();
//         // Mock Package whose getImplementationVersion() returns null.
//         Package mockPkg = Mockito.mock(Package.class);
//         Mockito.when(mockPkg.getImplementationVersion()).thenReturn(null);
//         Package originalPkg = replaceClassPackage(EnvUtil.class, mockPkg);
//         try (MockedStatic<EnvUtil> mockedStatic = Mockito.mockStatic(EnvUtil.class)) {
//             mockedStatic.when(() -> {
//                 try {
//                     return (String) privateMethod.invoke(null);
//                 } catch (Exception e) {
//                     throw new RuntimeException(e);
//                 }
//             }).thenReturn(null);
//             Assertions.assertNull(EnvUtil.logbackVersion(), "When module version is null and package implementation version is null, result must be null");
//         } finally {
//             replaceClassPackage(EnvUtil.class, originalPkg);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void logbackVersionReturnsPackageImplementationVersion() throws Exception {
//         final String pkgVersion = "2.0.0";
//         Method privateMethod = getPrivateVersionMethod();
//         Package mockPkg = Mockito.mock(Package.class);
//         Mockito.when(mockPkg.getImplementationVersion()).thenReturn(pkgVersion);
//         Package originalPkg = replaceClassPackage(EnvUtil.class, mockPkg);
//         try (MockedStatic<EnvUtil> mockedStatic = Mockito.mockStatic(EnvUtil.class)) {
//             mockedStatic.when(() -> {
//                 try {
//                     return (String) privateMethod.invoke(null);
//                 } catch (Exception e) {
//                     throw new RuntimeException(e);
//                 }
//             }).thenReturn(null);
//             String result = EnvUtil.logbackVersion();
//             Assertions.assertEquals(pkgVersion, result, "When module version is null and package provides an implementation version, that version must be returned");
//         } finally {
//             replaceClassPackage(EnvUtil.class, originalPkg);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void logbackVersionPropagatesSecurityExceptionFromModuleMethod() throws Exception {
//         Method privateMethod = getPrivateVersionMethod();
//         try (MockedStatic<EnvUtil> mockedStatic = Mockito.mockStatic(EnvUtil.class)) {
//             mockedStatic.when(() -> {
//                 try {
//                     return (String) privateMethod.invoke(null);
//                 } catch (Exception e) {
//                     // unwrap the cause if it's the reflective invocation exception
//                     if (e.getCause() instanceof SecurityException) {
//                         throw (SecurityException) e.getCause();
//                     }
//                     throw new RuntimeException(e);
//                 }
//             }).thenThrow(new SecurityException("module access denied"));
//             Assertions.assertThrows(SecurityException.class, EnvUtil::logbackVersion, "If logbackVersionByModule() throws SecurityException, logbackVersion() must propagate it");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void logbackVersionPropagatesSecurityExceptionFromPackageRetrieval() throws Exception {
//         Method privateMethod = getPrivateVersionMethod();
//         // Replace the Class.package field with null to avoid side‑effects.
//         Package originalPkg = replaceClassPackage(EnvUtil.class, null);
//         try (MockedStatic<EnvUtil> mockedStatic = Mockito.mockStatic(EnvUtil.class)) {
//             mockedStatic.when(() -> {
//                 try {
//                     return (String) privateMethod.invoke(null);
//                 } catch (Exception e) {
//                     throw new RuntimeException(e);
//                 }
//             }).thenReturn(null);
//             // Install a SecurityManager that throws for any permission check.
//             SecurityManager originalSm = System.getSecurityManager();
//             System.setSecurityManager(new SecurityManager() {
// 
//                 @Override
//                 public void checkPermission(Permission perm) {
//                     throw new SecurityException("package access denied");
//                 }
//             });
//             try {
//                 Assertions.assertThrows(SecurityException.class, EnvUtil::logbackVersion, "When EnvUtil.class.getPackage() throws SecurityException, it must be propagated");
//             } finally {
//                 System.setSecurityManager(originalSm);
//             }
//         } finally {
//             replaceClassPackage(EnvUtil.class, originalPkg);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void logbackVersionPropagatesSecurityExceptionFromImplementationVersion() throws Exception {
//         Method privateMethod = getPrivateVersionMethod();
//         // Mock Package whose getImplementationVersion() throws.
//         Package mockPkg = Mockito.mock(Package.class);
//         Mockito.when(mockPkg.getImplementationVersion()).thenThrow(new SecurityException("implementation version denied"));
//         Package originalPkg = replaceClassPackage(EnvUtil.class, mockPkg);
//         try (MockedStatic<EnvUtil> mockedStatic = Mockito.mockStatic(EnvUtil.class)) {
//             mockedStatic.when(() -> {
//                 try {
//                     return (String) privateMethod.invoke(null);
//                 } catch (Exception e) {
//                     throw new RuntimeException(e);
//                 }
//             }).thenReturn(null);
//             Assertions.assertThrows(SecurityException.class, EnvUtil::logbackVersion, "If pkg.getImplementationVersion() throws SecurityException, it must be propagated");
//         } finally {
//             replaceClassPackage(EnvUtil.class, originalPkg);
//         }
//     }
}