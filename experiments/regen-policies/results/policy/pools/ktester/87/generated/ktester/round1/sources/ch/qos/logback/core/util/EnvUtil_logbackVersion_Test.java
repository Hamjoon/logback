package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

class EnvUtil_logbackVersion_Test {

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        setPackageImplementationVersion(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset any modifications made to the package metadata.
        setPackageImplementationVersion(null);
    }

    /**
     * Replaces the private static method {@code logbackVersionByModule()}
     * with a stub that returns the supplied value.
     *
     * @param returnValue the value the private method should return
     * @return a {@link MockedStatic} that must be closed by the caller
     */
//     private static MockedStatic<EnvUtil> mockLogbackVersionByModule(String returnValue) {
//         // Create a static mock that calls real methods by default.
//         MockedStatic<EnvUtil> mocked = Mockito.mockStatic(EnvUtil.class, Mockito.CALLS_REAL_METHODS);
//         try {
//             // Obtain the private method via reflection.
//             Method privateMethod = EnvUtil.class.getDeclaredMethod("logbackVersionByModule");
//             privateMethod.setAccessible(true);
//             // Stub the private method – the lambda must return a String because
//             // the original method returns a String.
//             mocked.when(() -> {
//                 try {
//                     return (String) privateMethod.invoke(null);
//                 } catch (Exception e) {
//                     throw new RuntimeException(e);
//                 }
//             }).thenReturn(returnValue);
//         } catch (Exception e) {
//             throw new RuntimeException("Failed to mock private method", e);
//         }
//         return mocked;
//     }

    /**
     * Sets (or clears) the {@code Implementation-Version} attribute of the
     * package that contains {@link EnvUtil}.  The attribute is stored in the
     * {@code Package} object’s private {@code implVersion} field.
     *
     * @param version the version string to set, or {@code null} to clear it
     */
    private static void setPackageImplementationVersion(String version) {
        Package pkg = EnvUtil.class.getPackage();
        try {
            Field implVersionField = Package.class.getDeclaredField("implVersion");
            implVersionField.setAccessible(true);
            implVersionField.set(pkg, version);
        } catch (NoSuchFieldException nsfe) {
            // Some JDKs may use a different field name; ignore in that case.
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Supplies the arguments for {@link #fallbackScenarios(String, String, String)}.
     *
     * @return a stream of arguments representing the three fallback cases
     */
//     private static Stream<Arguments> fallbackScenarios() {
//         // Arrange – ensure the private method returns null (its natural behaviour)
//         // Simulate the package version (or lack thereof)
//         if (packageVersion != null) {
//             setPackageImplementationVersion(packageVersion);
//         } else {
//             // Clear any previously set version
//             setPackageImplementationVersion(null);
//         }
//         // Act
//         String result = EnvUtil.logbackVersion();
//         // Assert
//         assertEquals(expected, result, description);
//     }

    /**
     * Verify that {@code logbackVersion()} returns {@code null} when both the
     * module version and the package implementation version are unavailable.
     *
     * <p>This mirrors the default behaviour on the class‑path (i.e. when the
     * library is not packaged as a named module and no manifest entries are
     * present).
     */
    @Test
    void returnsNullWhenNoVersionAvailable() {
        // Act
        String version = EnvUtil.logbackVersion();
        // Assert – the method should safely return {@code null}
        assertNull(version, "Expected logbackVersion() to return null when no version information is available");
    }

    /**
     * Verify that the method never throws an exception and returns either
     * {@code null} or a non‑empty string. This defensive test protects against
     * future changes that might introduce unexpected behaviour.
     */
    @Test
    void neverThrowsAndReturnsStringOrNull() {
        // Act & Assert – the call must not throw
        assertDoesNotThrow(() -> {
            String version = EnvUtil.logbackVersion();
            // The result may be null (common case) or a non‑empty string.
            if (version != null) {
                assertFalse(version.isEmpty(), "Non‑null version string should not be empty");
            }
        });
    }

    /**
     * Scenario 1 – the private method returns a non‑null version string.
     * The method should return that value and ignore any package version.
     */
//     @Test
//     void returnsVersionFromPrivateMethodWhenAvailable() {
//         // Arrange – stub the private method to return "7.0.0"
//         try (MockedStatic<EnvUtil> mocked = mockLogbackVersionByModule("7.0.0")) {
//             // (also set a different package version to prove it is ignored)
//             setPackageImplementationVersion("1.2.3");
//             // Act
//             String result = EnvUtil.logbackVersion();
//             // Assert
//             assertEquals("7.0.0", result, "logbackVersion() should return the value supplied by logbackVersionByModule()");
//         }
//     }

    /**
     * Parameterized test covering the three fallback scenarios (cases 2‑4).
     *
     * @param packageVersion the value returned by {@code Package.getImplementationVersion()}
     * @param expected       the expected result of {@code logbackVersion()}
     * @param description    a short description of the scenario
     */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("fallbackScenarios")
//     void fallbackScenarios(String packageVersion, String expected, String description) {
//         // Arrange – make the private method return null
//         try (MockedStatic<EnvUtil> mocked = mockLogbackVersionByModule(null)) {
//             // Simulate the package version (or lack thereof)
//             if (packageVersion != null) {
//                 setPackageImplementationVersion(packageVersion);
//             } else {
//                 // Simulate a null package by clearing the package reference via reflection
//                 try {
//                     Field pkgField = Class.class.getDeclaredField("package");
//                     pkgField.setAccessible(true);
//                     pkgField.set(EnvUtil.class, null);
//                 } catch (Exception e) {
//                     // If we cannot clear the package (unlikely on modern JDKs), the test
//                     // will fall back to the normal behaviour.
//                 }
//             }
//             // Act
//             String result = EnvUtil.logbackVersion();
//             // Assert
//             assertEquals(expected, result, description);
//         }
//     }
}