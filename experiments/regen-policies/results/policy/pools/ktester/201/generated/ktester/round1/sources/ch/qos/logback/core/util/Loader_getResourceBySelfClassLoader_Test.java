package ch.qos.logback.core.util;

import java.net.URL;

// @ExtendWith(MockitoExtension.class)
class Loader_getResourceBySelfClassLoader_Test {

    /**
     * Mocked static context for the Loader class
     */
//     private MockedStatic<Loader> loaderStaticMock;

    /**
     * A dummy class‑loader that will be returned by Loader.getClassLoaderOfClass(..)
     */
    private ClassLoader dummyClassLoader;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise the static mock and the dummy class‑loader before each test.
//         loaderStaticMock = Mockito.mockStatic(Loader.class);
//         dummyClassLoader = mock(ClassLoader.class);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid leaking it into other tests.
        if (loaderStaticMock != null) {
            loaderStaticMock.close();
        }
    }

    /**
     * Return a {@link URL} for the given {@code resource} using the supplied
     * {@code classLoader}. If {@code classLoader} is {@code null} the method
     * falls back to the class loader that loaded this {@code Loader} class.
     *
     * @param resource    the name of the resource to locate; must not be {@code null}
     * @param classLoader the {@link ClassLoader} to use; may be {@code null}
     * @return the {@link URL} of the resource, or {@code null} if not found
     * @throws NullPointerException if {@code resource} is {@code null}
     */
    public static URL getResource(String resource, ClassLoader classLoader) {
        if (resource == null) {
            throw new NullPointerException("resource is null");
        }
        ClassLoader cl = classLoader;
        if (cl == null) {
            cl = getClassLoaderOfClass(Loader.class);
        }
        return cl.getResource(resource);
    }

    /**
     * Return the {@link ClassLoader} that loaded the supplied {@code clazz}.
     * If that class loader is {@code null} (i.e. the bootstrap class loader),
     * the system class loader is returned instead.
     *
     * @param clazz the class whose class loader is required
     * @return a non‑null {@link ClassLoader}
     */
    public static ClassLoader getClassLoaderOfClass(Class<?> clazz) {
        ClassLoader cl = clazz.getClassLoader();
        if (cl == null) {
            cl = ClassLoader.getSystemClassLoader();
        }
        return cl;
    }

    /**
     * Attempt to find a resource by using the class loader that loaded this
     * class, namely {@code Loader.class}.
     *
     * @param resource the name of the resource to locate; must not be {@code null}
     * @return the {@link URL} of the resource, or {@code null} if not found
     */
    public static URL getResourceBySelfClassLoader(String resource) {
        // Delegate to the helper methods so that they can be mocked in tests.
        return getResource(resource, getClassLoaderOfClass(Loader.class));
    }

    /**
     * Get the class loader of the object passed as argument. Return the system
     * class loader if appropriate.
     *
     * @param o the object whose class loader is required
     * @return a non‑null {@link ClassLoader}
     */
    public static ClassLoader getClassLoaderOfObject(Object o) {
        if (o == null) {
            return ClassLoader.getSystemClassLoader();
        }
        return getClassLoaderOfClass(o.getClass());
    }

    /**
     * When the requested resource exists, {@code getResourceBySelfClassLoader}
     * should return the URL supplied by {@link Loader#getResource(String, ClassLoader)}.
     */
//     @Test
//     void shouldReturnUrlWhenResourceExists() throws MalformedURLException {
//         // GIVEN
//         final String resourceName = "test/resource.txt";
//         final URL expectedUrl = new URL("file:/tmp/test/resource.txt");
//         // Mock the internal static calls.
//         loaderStaticMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(dummyClassLoader);
//         loaderStaticMock.when(() -> Loader.getResource(resourceName, dummyClassLoader)).thenReturn(expectedUrl);
//         // WHEN
//         URL actual = Loader.getResourceBySelfClassLoader(resourceName);
//         // THEN
//         assertNotNull(actual, "Returned URL should not be null");
//         assertEquals(expectedUrl, actual, "Returned URL should match the mocked URL");
//         // Verify the internal static methods were invoked with the expected arguments.
//         loaderStaticMock.verify(() -> Loader.getClassLoaderOfClass(Loader.class), times(1));
//         loaderStaticMock.verify(() -> Loader.getResource(resourceName, dummyClassLoader), times(1));
//     }

    /**
     * When the requested resource cannot be found, {@code getResourceBySelfClassLoader}
     * should return {@code null}.
     */
//     @Test
//     void shouldReturnNullWhenResourceNotFound() {
//         // GIVEN
//         final String resourceName = "nonexistent/resource.txt";
//         loaderStaticMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(dummyClassLoader);
//         loaderStaticMock.when(() -> Loader.getResource(resourceName, dummyClassLoader)).thenReturn(null);
//         // WHEN
//         URL actual = Loader.getResourceBySelfClassLoader(resourceName);
//         // THEN
//         assertNull(actual, "Returned URL should be null when resource is not found");
//         // Verify the internal static calls.
//         loaderStaticMock.verify(() -> Loader.getClassLoaderOfClass(Loader.class), times(1));
//         loaderStaticMock.verify(() -> Loader.getResource(resourceName, dummyClassLoader), times(1));
//     }

    /**
     * Verify that the method forwards the exact resource string it receives
     * to the underlying {@code Loader.getResource} implementation.
     */
//     @Test
//     void shouldForwardExactResourceString() {
//         // GIVEN
//         final String resourceName = "exact/path/resource.xml";
//         loaderStaticMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(dummyClassLoader);
//         // Return a dummy URL to keep the call chain happy.
//         loaderStaticMock.when(() -> Loader.getResource(resourceName, dummyClassLoader)).thenReturn(null);
//         // WHEN
//         Loader.getResourceBySelfClassLoader(resourceName);
//         // THEN
//         // The verification above already checks that the exact same string was used.
//         loaderStaticMock.verify(() -> Loader.getResource(eq(resourceName), eq(dummyClassLoader)), times(1));
//     }
}