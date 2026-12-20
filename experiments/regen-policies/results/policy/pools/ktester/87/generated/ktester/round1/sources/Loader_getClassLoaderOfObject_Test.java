import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.Permission;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Loader_getClassLoaderOfObject_Test {

    // No behaviour needed.
    public static class DummyClass {
    }

    /**
     * Get the class loader of the object passed as argument. Return the system
     * class loader if appropriate.
     *
     * @param o
     * 		the object whose class loader is required
     * @return the {@link ClassLoader} that loaded the object's class, or the
     *    system class loader if the class was loaded by the bootstrap
     *    loader
     * @throws NullPointerException
     * 		if {@code o} is {@code null}
     * @throws SecurityException
     * 		if a {@link SecurityManager} denies access
     * 		to the class loader
     */
    public static ClassLoader getClassLoaderOfObject(Object o) {
        if (o == null) {
            throw new NullPointerException("Argument cannot be null");
        }
        return getClassLoaderOfClass(o.getClass());
    }

    /**
     * Get the class loader of the supplied class. If the class was loaded by the
     * bootstrap class loader (i.e. {@code clazz.getClassLoader()} returns
     * {@code null}) the system class loader is returned.
     *
     * @param clazz
     * 		the class whose class loader is required
     * @return the appropriate {@link ClassLoader}
     * @throws SecurityException
     * 		if a {@link SecurityManager} denies access
     */
    public static ClassLoader getClassLoaderOfClass(Class<?> clazz) {
        try {
            ClassLoader cl = clazz.getClassLoader();
            return cl != null ? cl : ClassLoader.getSystemClassLoader();
        } catch (SecurityException se) {
            // Propagate the security exception as required by the contract.
            throw se;
        }
    }

//     @Test
//     @DisplayName("getClassLoaderOfObject(null) should throw NullPointerException")
//     void getClassLoaderOfObject_nullArgument_throwsNPE() {
//         NullPointerException thrown = assertThrows(NullPointerException.class, () -> Loader.getClassLoaderOfObject(null), "Expected getClassLoaderOfObject(null) to throw, but it didn't");
//         assertEquals("Argument cannot be null", thrown.getMessage());
//     }

//     @Test
//     @DisplayName("getClassLoaderOfObject(non‑null) should delegate to getClassLoaderOfClass")
//     void getClassLoaderOfObject_validObject_delegatesAndReturnsClassLoader() {
//         // Arrange: an arbitrary object and a mocked ClassLoader to be returned.
//         Object sampleObject = new String("sample");
//         ClassLoader mockedClassLoader = mock(ClassLoader.class);
//         // Mock the static method Loader.getClassLoaderOfClass(Class) to return the mocked ClassLoader.
//         try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
//             loaderMock.when(() -> Loader.getClassLoaderOfClass(String.class)).thenReturn(mockedClassLoader);
//             // Act: invoke the method under test.
//             ClassLoader result = Loader.getClassLoaderOfObject(sampleObject);
//             // Assert: the result is the mocked ClassLoader and the static method was called exactly once.
//             assertSame(mockedClassLoader, result, "The ClassLoader returned by getClassLoaderOfObject should be the one supplied by getClassLoaderOfClass");
//             loaderMock.verify(() -> Loader.getClassLoaderOfClass(String.class), times(1));
//         }
//     }

//     @Test
//     @DisplayName("Object loaded by a custom URLClassLoader should return that loader")
//     void getClassLoaderOfObject_customClassLoader_returnsSameLoader() throws Exception {
//         // Locate the directory that contains the compiled test classes.
//         URL testClassesRoot = Loader_getClassLoaderOfObject_Test.class.getProtectionDomain().getCodeSource().getLocation();
//         // Create a new URLClassLoader that does NOT delegate to the parent (parent == null).
//         try (URLClassLoader customLoader = new URLClassLoader(new URL[] { testClassesRoot }, null)) {
//             // Load the DummyClass with the custom loader.
//             String dummyClassName = Loader_getClassLoaderOfObject_Test.DummyClass.class.getName();
//             Class<?> reloadedDummyClass = Class.forName(dummyClassName, true, customLoader);
//             // Verify that the class was indeed loaded by our custom loader.
//             assertSame(customLoader, reloadedDummyClass.getClassLoader(), "DummyClass should be loaded by the custom URLClassLoader");
//             // Instantiate the class (it has a public no‑arg constructor).
//             Object dummyInstance = reloadedDummyClass.getDeclaredConstructor().newInstance();
//             // Act: call the method under test.
//             ClassLoader resultLoader = Loader.getClassLoaderOfObject(dummyInstance);
//             // Assert: the returned loader must be the same custom loader.
//             assertSame(customLoader, resultLoader, "getClassLoaderOfObject should return the custom URLClassLoader that loaded the object's class");
//         }
//     }

//     @Test
//     @DisplayName("SecurityException should propagate when SecurityManager denies Class.getClassLoader()")
//     void getClassLoaderOfObject_securityManagerDeniesAccess_throwsSecurityException() {
//         // Preserve the original SecurityManager so we can restore it after the test.
//         SecurityManager originalSm = System.getSecurityManager();
//         // Install a SecurityManager that throws SecurityException for RuntimePermission "getClassLoader".
//         SecurityManager denyingSm = new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // Allow everything else.
//                 if (perm instanceof RuntimePermission && "getClassLoader".equals(perm.getName())) {
//                     throw new SecurityException("Access to getClassLoader denied by test SecurityManager");
//                 }
//             }
//         };
//         try {
//             System.setSecurityManager(denyingSm);
//             Object obj = new Object();
//             // The call should propagate the SecurityException thrown by the SecurityManager.
//             SecurityException thrown = assertThrows(SecurityException.class, () -> Loader.getClassLoaderOfObject(obj), "Expected a SecurityException when SecurityManager denies Class.getClassLoader()");
//             assertTrue(thrown.getMessage().contains("Access to getClassLoader denied"), "Exception message should indicate denial of getClassLoader");
//         } finally {
//             // Restore the original SecurityManager to avoid side‑effects on other tests.
//             System.setSecurityManager(originalSm);
//         }
//     }
}