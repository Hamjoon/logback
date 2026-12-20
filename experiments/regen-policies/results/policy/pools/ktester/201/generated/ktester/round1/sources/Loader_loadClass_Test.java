package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import java.util.Objects;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.net.URL;
import java.util.Set;
import static org.mockito.ArgumentMatchers.*;
import org.mockito.Mock;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class Loader_loadClass_Test {

    /**
     * Mocked static methods of {@link Loader}.
     */
    private MockedStatic<Loader> loaderStaticMock;

    /**
     * Mocked {@link Context} – required as a method argument but not otherwise used.
     */
    @Mock
    private Context mockContext;

    /**
     * Mocked {@link ClassLoader} that will be returned by {@code Loader.getClassLoaderOfObject}.
     */
    private ClassLoader mockClassLoader;

    /**
     * A generic mock {@link Context} used when the concrete value of the context is irrelevant.
     */
    @Mock
    private Context genericMockContext;

    /**
     * Simple {@link Context} implementation that merely holds a {@link ClassLoader}.
     */
    private static class SimpleContext extends ContextBase {

        private final ClassLoader cl;

        SimpleContext(ClassLoader cl) {
            this.cl = cl;
        }

        // No @Override – ContextBase does not declare getClassLoader().
        public ClassLoader getClassLoader() {
            return cl;
        }
    }

    /**
     * Records the name of the class it was asked to load and returns a dummy class.
     */
    private static class TrackingClassLoader extends ClassLoader {

        String loadedClassName;

        // No @Override to avoid possible signature mismatches with different JDK versions.
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            loadedClassName = name;
            // Return a dummy class that we know exists.
            if ("com.example.TestHelper".equals(name)) {
                return DummyTestHelper.class;
            }
            return super.loadClass(name);
        }
    }

    /**
     * Dummy class used by {@link TrackingClassLoader}.
     */
    public static class DummyTestHelper {
    }

    /**
     * Throws {@link ClassNotFoundException} for any class name.
     */
    private static class ThrowingClassLoader extends ClassLoader {

        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            throw new ClassNotFoundException(name);
        }
    }

    /**
     * Throws {@link SecurityException} for any class name.
     */
    private static class SecurityExceptionClassLoader extends ClassLoader {

        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            throw new SecurityException("Access denied for " + name);
        }
    }

    /**
     * Context that, when passed to {@code getClassLoaderOfObject}, triggers a {@link RuntimeException}.
     */
    private static class ExplodingContext extends ContextBase {

        // No @Override – the method in the superclass may be final in some versions.
        public ClassLoader getClassLoader() {
            throw new RuntimeException("Boom!");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the static mock for the Loader class.
        loaderStaticMock = Mockito.mockStatic(Loader.class, CALLS_REAL_METHODS);
        // Create a fresh mock ClassLoader for each test.
        mockClassLoader = mock(ClassLoader.class);
        // Stub the static helper to return our mock ClassLoader when called with any Context.
        loaderStaticMock.when(() -> Loader.getClassLoaderOfObject(any())).thenReturn(mockClassLoader);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid interference between tests.
        if (loaderStaticMock != null) {
            loaderStaticMock.close();
        }
    }

    @Test
    void loadClass_successfulLoad_returnsExpectedClass() throws Exception {
        // GIVEN
        String className = "java.lang.String";
        // The mock ClassLoader should return the real String class when asked to load it.
        doReturn(String.class).when(mockClassLoader).loadClass(className);
        // WHEN
        Class<?> result = Loader.loadClass(className, mockContext);
        // THEN
        assertNotNull(result, "Resulting class should not be null");
        assertEquals(String.class, result, "Loaded class should be java.lang.String");
        // Verify that the static helper was consulted exactly once.
        loaderStaticMock.verify(() -> Loader.getClassLoaderOfObject(mockContext), times(1));
        // Verify that the mock ClassLoader was asked to load the correct class name.
        verify(mockClassLoader, times(1)).loadClass(className);
    }

    @Test
    void loadClass_classNotFound_throwsClassNotFoundException() throws Exception {
        // GIVEN
        String missingClass = "com.example.DoesNotExist";
        // Simulate the ClassLoader throwing ClassNotFoundException.
        when(mockClassLoader.loadClass(missingClass)).thenThrow(new ClassNotFoundException(missingClass));
        // WHEN / THEN
        ClassNotFoundException thrown = assertThrows(ClassNotFoundException.class, () -> Loader.loadClass(missingClass, mockContext), "Expected loadClass to propagate ClassNotFoundException");
        assertEquals(missingClass, thrown.getMessage(), "Exception message should contain the missing class name");
        // Verify interactions.
        loaderStaticMock.verify(() -> Loader.getClassLoaderOfObject(mockContext), times(1));
        verify(mockClassLoader, times(1)).loadClass(missingClass);
    }

    @Test
    void loadClass_nullClassName_throwsNullPointerException() {
        // GIVEN
        String nullClassName = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> Loader.loadClass(nullClassName, mockContext), "Passing a null class name should result in NPE from ClassLoader");
        // The static helper should still have been called to obtain a ClassLoader.
        loaderStaticMock.verify(() -> Loader.getClassLoaderOfObject(mockContext), times(1));
        // No interaction with the mock ClassLoader because the NPE occurs before loadClass is invoked.
        verifyNoInteractions(mockClassLoader);
    }

    @Test
    void loadClass_nullContext_fallsBackToThreadContextLoader() throws Exception {
        // GIVEN: a null Context – we expect Loader to use the thread‑context ClassLoader.
        loaderStaticMock.when(() -> Loader.getClassLoaderOfObject(isNull())).thenReturn(Thread.currentThread().getContextClassLoader());
        // WHEN
        Class<?> result = Loader.loadClass("java.lang.String", null);
        // THEN
        assertEquals(String.class, result);
        loaderStaticMock.verify(() -> Loader.getClassLoaderOfObject(isNull()), times(1));
    }

    @Test
    void loadClass_validClassWithNonNullContext_successful() throws Exception {
        // GIVEN
        Context ctx = new SimpleContext(Thread.currentThread().getContextClassLoader());
        loaderStaticMock.when(() -> Loader.getClassLoaderOfObject(eq(ctx))).thenReturn(Thread.currentThread().getContextClassLoader());
        // WHEN
        Class<?> result = Loader.loadClass("java.util.ArrayList", ctx);
        // THEN
        assertEquals(java.util.ArrayList.class, result);
        loaderStaticMock.verify(() -> Loader.getClassLoaderOfObject(eq(ctx)), times(1));
    }

    @Test
    void loadClass_invalidClassName_propagatesClassNotFoundException() {
        // GIVEN
        String missing = "non.existent.ClassName";
        Context ctx = new SimpleContext(Thread.currentThread().getContextClassLoader());
        loaderStaticMock.when(() -> Loader.getClassLoaderOfObject(eq(ctx))).thenReturn(Thread.currentThread().getContextClassLoader());
        // WHEN / THEN
        ClassNotFoundException ex = assertThrows(ClassNotFoundException.class, () -> Loader.loadClass(missing, ctx));
        assertEquals(missing, ex.getMessage());
        loaderStaticMock.verify(() -> Loader.getClassLoaderOfObject(eq(ctx)), times(1));
    }

    @Test
    void loadClass_nullClassName_propagatesNullPointerException() {
        // GIVEN
        Context ctx = new SimpleContext(Thread.currentThread().getContextClassLoader());
        loaderStaticMock.when(() -> Loader.getClassLoaderOfObject(eq(ctx))).thenReturn(Thread.currentThread().getContextClassLoader());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> Loader.loadClass(null, ctx));
        loaderStaticMock.verify(() -> Loader.getClassLoaderOfObject(eq(ctx)), times(1));
    }

//     @Test
//     void loadClass_classNameWithWhitespace_throwsClassNotFoundException() {
//         // GIVEN
//         String name = "   java.lang.Integer   ";
//         Context ctx = new SimpleContext(mockClassLoader);
//         loaderStaticMock.when(() -> Loader.getClassLoaderOfObject(eq(ctx))).thenReturn(mockClassLoader);
//         when(mockClassLoader.loadClass(name)).thenThrow(new ClassNotFoundException(name));
//         // WHEN / THEN
//         assertThrows(ClassNotFoundException.class, () -> Loader.loadClass(name, ctx));
//         loaderStaticMock.verify(() -> Loader.getClassLoaderOfObject(eq(ctx)), times(1));
//         verify(mockClassLoader, times(1)).loadClass(name);
//     }

    @Test
    void loadClass_usesTrackingClassLoader_recordsRequestedName() throws Exception {
        // GIVEN
        TrackingClassLoader trackingCL = new TrackingClassLoader();
        Context ctx = new SimpleContext(trackingCL);
        loaderStaticMock.when(() -> Loader.getClassLoaderOfObject(eq(ctx))).thenReturn(trackingCL);
        // WHEN
        Class<?> result = Loader.loadClass("com.example.TestHelper", ctx);
        // THEN
        assertEquals(DummyTestHelper.class, result);
        assertEquals("com.example.TestHelper", trackingCL.loadedClassName, "TrackingClassLoader should have recorded the exact class name requested");
        loaderStaticMock.verify(() -> Loader.getClassLoaderOfObject(eq(ctx)), times(1));
    }

    @Test
    void loadClass_throwingClassLoader_propagatesClassNotFoundException() {
        // GIVEN
        ThrowingClassLoader throwingCL = new ThrowingClassLoader();
        Context ctx = new SimpleContext(throwingCL);
        loaderStaticMock.when(() -> Loader.getClassLoaderOfObject(eq(ctx))).thenReturn(throwingCL);
        // WHEN / THEN
        assertThrows(ClassNotFoundException.class, () -> Loader.loadClass("java.lang.String", ctx));
        loaderStaticMock.verify(() -> Loader.getClassLoaderOfObject(eq(ctx)), times(1));
    }

//     @Test
//     void loadClass_emptyClassName_throwsClassNotFoundException() {
//         // GIVEN
//         String empty = "";
//         Context ctx = new SimpleContext(mockClassLoader);
//         loaderStaticMock.when(() -> Loader.getClassLoaderOfObject(eq(ctx))).thenReturn(mockClassLoader);
//         when(mockClassLoader.loadClass(empty)).thenThrow(new ClassNotFoundException(empty));
//         // WHEN / THEN
//         assertThrows(ClassNotFoundException.class, () -> Loader.loadClass(empty, ctx));
//         loaderStaticMock.verify(() -> Loader.getClassLoaderOfObject(eq(ctx)), times(1));
//         verify(mockClassLoader, times(1)).loadClass(empty);
//     }

//     @Test
//     void loadClass_malformedBinaryName_throwsClassNotFoundException() {
//         // GIVEN
//         String malformed = "java..lang.String";
//         Context ctx = new SimpleContext(mockClassLoader);
//         loaderStaticMock.when(() -> Loader.getClassLoaderOfObject(eq(ctx))).thenReturn(mockClassLoader);
//         when(mockClassLoader.loadClass(malformed)).thenThrow(new ClassNotFoundException(malformed));
//         // WHEN / THEN
//         assertThrows(ClassNotFoundException.class, () -> Loader.loadClass(malformed, ctx));
//         loaderStaticMock.verify(() -> Loader.getClassLoaderOfObject(eq(ctx)), times(1));
//         verify(mockClassLoader, times(1)).loadClass(malformed);
//     }

    @Test
    void loadClass_contextProvidesNullClassLoader_throwsNullPointerException() {
        // GIVEN
        Context ctx = new SimpleContext(null);
        loaderStaticMock.when(() -> Loader.getClassLoaderOfObject(eq(ctx))).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> Loader.loadClass("java.lang.String", ctx));
        loaderStaticMock.verify(() -> Loader.getClassLoaderOfObject(eq(ctx)), times(1));
    }

    @Test
    void loadClass_explodingContext_propagatesRuntimeException() {
        // GIVEN
        ExplodingContext explodingCtx = new ExplodingContext();
        loaderStaticMock.when(() -> Loader.getClassLoaderOfObject(eq(explodingCtx))).thenThrow(new RuntimeException("Unexpected failure"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> Loader.loadClass("java.lang.String", explodingCtx));
        assertEquals("Unexpected failure", ex.getMessage());
        loaderStaticMock.verify(() -> Loader.getClassLoaderOfObject(eq(explodingCtx)), times(1));
    }

    @Test
    void loadClass_securityExceptionClassLoader_propagatesSecurityException() {
        // GIVEN
        SecurityExceptionClassLoader secCL = new SecurityExceptionClassLoader();
        Context ctx = new SimpleContext(secCL);
        loaderStaticMock.when(() -> Loader.getClassLoaderOfObject(eq(ctx))).thenReturn(secCL);
        // WHEN / THEN
        SecurityException ex = assertThrows(SecurityException.class, () -> Loader.loadClass("java.lang.String", ctx));
        assertTrue(ex.getMessage().contains("Access denied"));
        loaderStaticMock.verify(() -> Loader.getClassLoaderOfObject(eq(ctx)), times(1));
    }
}