package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.Map;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class EnvUtil_isClassAvailable_Test {

    /**
     * Mocked static holder for {@link Loader}.
     */
    private MockedStatic<Loader> loaderStaticMock;

    /**
     * Mocked {@link ClassLoader} returned by the static mock.
     */
    private ClassLoader mockedClassLoader;

    /* Helper classes used to associate a custom ClassLoader with a caller class */
    static class SecurityExceptionThrowingClass {
    }

    static class RuntimeExceptionThrowingClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid cross‑test interference.
        mockedClassLoader = mock(ClassLoader.class);
        loaderStaticMock = Mockito.mockStatic(Loader.class);
        // Whenever EnvUtil asks for a class loader, give it our mock.
        loaderStaticMock.when(() -> Loader.getClassLoaderOfClass(any())).thenReturn(mockedClassLoader);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock – mandatory to avoid leaking it into other tests.
        loaderStaticMock.close();
    }

    @Test
    void whenClassExists_thenIsClassAvailableReturnsTrue() throws Exception {
        // GIVEN
        String existingClassName = "java.lang.String";
        // Simulate a successful load: return the actual String class.
        doReturn((Class<?>) String.class).when(mockedClassLoader).loadClass(existingClassName);
        // WHEN
        boolean result = EnvUtil.isClassAvailable(EnvUtil.class, existingClassName);
        // THEN
        assertTrue(result, "Expected true when the class can be loaded");
        // Verify that the mock was exercised exactly once.
        verify(mockedClassLoader, times(1)).loadClass(existingClassName);
    }

    @Test
    void whenClassDoesNotExist_thenIsClassAvailableReturnsFalse() throws Exception {
        // GIVEN
        String missingClassName = "com.example.NonExistent";
        // Simulate a failed load by throwing ClassNotFoundException.
        when(mockedClassLoader.loadClass(missingClassName)).thenThrow(new ClassNotFoundException(missingClassName));
        // WHEN
        boolean result = EnvUtil.isClassAvailable(EnvUtil.class, missingClassName);
        // THEN
        assertFalse(result, "Expected false when the class cannot be loaded");
        verify(mockedClassLoader, times(1)).loadClass(missingClassName);
    }

    @Test
    void whenClassLoaderReturnsNull_thenIsClassAvailableReturnsFalse() throws Exception {
        // GIVEN
        String nullReturningClassName = "java.util.Optional";
        // Although ClassLoader.loadClass never returns null in the JDK, we guard
        // against a hypothetical implementation that might.
        doReturn(null).when(mockedClassLoader).loadClass(nullReturningClassName);
        // WHEN
        boolean result = EnvUtil.isClassAvailable(EnvUtil.class, nullReturningClassName);
        // THEN
        assertFalse(result, "Expected false when loadClass returns null");
        verify(mockedClassLoader, times(1)).loadClass(nullReturningClassName);
    }

    @Test
    void whenCallerClassIsNull_thenPropagateNullPointerException() {
        // GIVEN: make the static mock throw NPE when a null caller is supplied.
        loaderStaticMock.when(() -> Loader.getClassLoaderOfClass(null)).thenThrow(new NullPointerException("callerClass is null"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> EnvUtil.isClassAvailable(null, "java.lang.String"), "Expected NullPointerException when callerClass is null");
    }

    @Test
    void whenClassNameIsNull_thenPropagateNullPointerException() throws Exception {
        // GIVEN: loadClass(null) throws NPE (the real ClassLoader does this).
        when(mockedClassLoader.loadClass(null)).thenThrow(new NullPointerException("className is null"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> EnvUtil.isClassAvailable(EnvUtil.class, null), "Expected NullPointerException when className is null");
        verify(mockedClassLoader, times(1)).loadClass(null);
    }

    @ParameterizedTest(name = "[{index}] className=''{0}'' → expected={1}")
    @CsvSource({ // empty string
    // primitive type name
    // array binary name
    "'', false", "'int', false", "'[Ljava.lang.String;', false" })
    void whenClassNameIsInvalid_thenReturnsFalse(String className, boolean expected) throws Exception {
        // GIVEN: any invalid name triggers ClassNotFoundException.
        when(mockedClassLoader.loadClass(className)).thenThrow(new ClassNotFoundException(className));
        // WHEN
        boolean result = EnvUtil.isClassAvailable(EnvUtil.class, className);
        // THEN
        assertEquals(expected, result, "Expected false for invalid class name '" + className + "'");
        verify(mockedClassLoader, times(1)).loadClass(className);
    }

    @Test
    void whenInnerClassIsLoaded_thenReturnsTrue() throws Exception {
        // GIVEN
        String innerClassName = "java.util.Map$Entry";
        @SuppressWarnings("unchecked")
        Class<Map.Entry> entryClass = (Class<Map.Entry>) Class.forName(innerClassName);
        doReturn((Class<?>) entryClass).when(mockedClassLoader).loadClass(innerClassName);
        // WHEN
        boolean result = EnvUtil.isClassAvailable(EnvUtil.class, innerClassName);
        // THEN
        assertTrue(result, "Expected true for loading a known public inner class");
        verify(mockedClassLoader, times(1)).loadClass(innerClassName);
    }

    @Test
    void whenClassLoaderThrowsSecurityException_thenPropagateIt() throws Exception {
        // GIVEN: a dedicated mock class loader that throws SecurityException.
        ClassLoader securityExceptionLoader = mock(ClassLoader.class);
        when(securityExceptionLoader.loadClass(anyString())).thenThrow(new SecurityException("access denied"));
        // Return this loader only for SecurityExceptionThrowingClass.
        loaderStaticMock.when(() -> Loader.getClassLoaderOfClass(SecurityExceptionThrowingClass.class)).thenReturn(securityExceptionLoader);
        // WHEN / THEN
        assertThrows(SecurityException.class, () -> EnvUtil.isClassAvailable(SecurityExceptionThrowingClass.class, "java.lang.String"), "SecurityException should propagate unchanged");
        verify(securityExceptionLoader, times(1)).loadClass("java.lang.String");
    }

    @Test
    void whenClassLoaderThrowsNoClassDefFoundError_thenPropagateError() throws Exception {
        // GIVEN
        String brokenClassName = "com.example.BrokenClass";
        when(mockedClassLoader.loadClass(brokenClassName)).thenThrow(new NoClassDefFoundError("Missing dependency"));
        // WHEN / THEN
        assertThrows(NoClassDefFoundError.class, () -> EnvUtil.isClassAvailable(EnvUtil.class, brokenClassName), "NoClassDefFoundError should propagate");
        verify(mockedClassLoader, times(1)).loadClass(brokenClassName);
    }

    @Test
    void whenClassLoaderThrowsIllegalStateException_thenPropagateRuntimeException() throws Exception {
        // GIVEN
        ClassLoader illegalStateLoader = mock(ClassLoader.class);
        when(illegalStateLoader.loadClass(anyString())).thenThrow(new IllegalStateException("unexpected state"));
        loaderStaticMock.when(() -> Loader.getClassLoaderOfClass(RuntimeExceptionThrowingClass.class)).thenReturn(illegalStateLoader);
        // WHEN / THEN
        assertThrows(IllegalStateException.class, () -> EnvUtil.isClassAvailable(RuntimeExceptionThrowingClass.class, "java.lang.String"), "IllegalStateException should propagate unchanged");
        verify(illegalStateLoader, times(1)).loadClass("java.lang.String");
    }
}
