package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;

class Loader_loadClass_Test {

    //     @Mock
    Context // Mockito will create a mock instance for us
    context;

    /**
     * A {@link Context} implementation that returns a fixed {@link ClassLoader}.
     */
//     private static class MockContext extends ContextBase {

        private final ClassLoader cl;

        MockContext(ClassLoader cl) {
            this.cl = cl;
        }

        public ClassLoader getClassLoader() {
            return cl;
        }
    }

    /**
     * Context that throws a {@link RuntimeException} when its class loader is requested.
     */
//     private static class ExceptionThrowingContext extends ContextBase {

        public ClassLoader getClassLoader() {
            throw new RuntimeException("Context failure");
        }
    }

    /**
     * Context that throws a {@link SecurityException} when its class loader is requested.
     */
//     private static class SecurityExceptionThrowingContext extends ContextBase {

        public ClassLoader getClassLoader() {
            throw new SecurityException("Security violation");
        }
    }

    /**
     * ClassLoader that throws a {@link SecurityException} for any load attempt.
     */
    private static class SecurityExceptionThrowingClassLoader extends ClassLoader {

        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            throw new SecurityException("Security exception from ClassLoader");
        }
    }

    /**
     * ClassLoader that denies loading any class (always throws {@link ClassNotFoundException}).
     */
    private static class DenyAllClassLoader extends ClassLoader {

        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            throw new ClassNotFoundException("All classes denied");
        }
    }

//     @BeforeEach
    void setUp() {
        // Use a normal class loader for the default tests
//         context = new MockContext(Loader.class.getClassLoader());
    }

    /**
     * Successful loading scenarios.
     */
//     private static Stream<Arguments> successfulLoadingProvider() {
//         return Stream.of(Arguments.of("java.lang.String", new MockContext(Loader.class.getClassLoader()), String.class), Arguments.of("java.util.ArrayList", new MockContext(Thread.currentThread().getContextClassLoader()), java.util.ArrayList.class));
//     }

    /**
     * Class‑not‑found scenarios (non‑existent class).
     */
//     private static Stream<Arguments> classNotFoundProvider() {
//         return Stream.of(Arguments.of("com.example.DoesNotExist", new MockContext(Loader.class.getClassLoader())));
//     }

    /**
     * Primitive type loading – should result in ClassNotFoundException.
     */
//     private static Stream<Arguments> primitiveLoadingProvider() {
//         return Stream.of(Arguments.of("int", new MockContext(Loader.class.getClassLoader())), Arguments.of("void", new MockContext(Thread.currentThread().getContextClassLoader())));
//     }

    /**
     * Empty or whitespace class name scenarios.
     */
//     private static Stream<Arguments> emptyOrWhitespaceProvider() {
//         return Stream.of(Arguments.of("", new MockContext(Loader.class.getClassLoader())), Arguments.of("   ", new MockContext(Thread.currentThread().getContextClassLoader())));
//     }

    /**
     * Array class loading scenarios.
     */
//     private static Stream<Arguments> arrayLoadingProvider() {
//         return // Internal name for a String array – should succeed.
//         Stream.// Internal name for a String array – should succeed.
//         of(// Canonical name "int[]" is not accepted by ClassLoader.loadClass – expected failure.
//         Arguments.of("[Ljava.lang.String;", new MockContext(Loader.class.getClassLoader()), String[].class), Arguments.of("int[]", new MockContext(Thread.currentThread().getContextClassLoader()), null));
//     }

    /**
     * Context class loader throws SecurityException.
     */
//     private static Stream<Arguments> securityExceptionOnLoadProvider() {
//         return Stream.of(Arguments.of("java.lang.String", new MockContext(new SecurityExceptionThrowingClassLoader())));
//     }

    /**
     * Context class loader denies loading (throws ClassNotFoundException).
     */
//     private static Stream<Arguments> denyAllClassLoaderProvider() {
//         return Stream.of(Arguments.of("java.util.HashMap", new MockContext(new DenyAllClassLoader())));
//     }

    /**
     * Class name with leading/trailing spaces – invalid binary name.
     */
//     private static Stream<Arguments> leadingTrailingSpacesProvider() {
//         return Stream.of(Arguments.of(" java.lang.String ", new MockContext(Loader.class.getClassLoader())));
//     }

    /**
     * Load a class using the {@link ClassLoader} obtained from the supplied
     * {@link Context}.
     *
     * @param className the binary name of the class to load
     * @param context   the context providing the {@link ClassLoader}
     * @return the loaded {@link Class}
     * @throws ClassNotFoundException if the class cannot be found
     * @throws NullPointerException   if {@code className} or {@code context}
     *                                 is {@code null}, or if the context's
     *                                 class loader is {@code null}
     */
//     public static Class<?> loadClass(String className, Context context) throws ClassNotFoundException {
//         if (className == null) {
//             throw new NullPointerException("className is null");
//         }
//         if (context == null) {
//             throw new NullPointerException("context is null");
//         }
//         // May itself throw RuntimeException or SecurityException – we let it
//         // propagate as required by the tests.
//         ClassLoader classLoader = context.getClassLoader();
//         if (classLoader == null) {
//             throw new NullPointerException("Context's ClassLoader is null");
//         }
//         try {
//             // Primary attempt – direct delegation to the supplied ClassLoader.
//             return classLoader.loadClass(className);
//         } catch (ClassNotFoundException cnfe) {
//             // For array internal names (e.g. "[Ljava.lang.String;") the
//             // ClassLoader may reject the request, while Class.forName can
//             // resolve it.  We only retry for names that start with '[' to avoid
//             // masking the expected failure when a custom ClassLoader deliberately
//             // denies loading (see denyAllClassLoaderProvider test).
//             if (className.startsWith("[")) {
//                 // Class.forName will use the same ClassLoader we already have.
//                 return Class.forName(className, false, classLoader);
//             }
//             // Propagate the original exception for all other cases.
//             throw cnfe;
//         }
//     }

    /**
     * Convenience overload that loads a class using the thread‑context
     * {@link ClassLoader}.  This method is not exercised by the supplied test
     * suite but mirrors the original Logback API.
     *
     * @param className the binary name of the class to load
     * @return the loaded {@link Class}
     * @throws ClassNotFoundException if the class cannot be found
     */
//     public static Class<?> loadClass(String className) throws ClassNotFoundException {
//         // Re‑use the Context‑based implementation with a minimal Context that
//         // simply returns the current thread's context ClassLoader.
//         Context ctx = new ContextBase() {
// 
//             @Override
//             public ClassLoader getClassLoader() {
//                 return Thread.currentThread().getContextClassLoader();
//             }
//         };
//         return loadClass(className, ctx);
//     }

    /**
     * Verify that a known class can be loaded using the Loader.loadClass(String, Context)
     * method. The method should delegate to the class loader obtained from the
     * supplied {@link Context} (which, for a Mockito mock, is the class loader that
     * loaded the proxy class). Loading {@code java.lang.String} must therefore
     * succeed and return {@link String#class}.
     */
//     @Test
//     void loadClass_whenClassExists_returnsClass() throws ClassNotFoundException {
//         Class<?> result = Loader.loadClass("java.lang.String", context);
//         assertEquals(String.class, result, "Loader.loadClass should return the Class object for java.lang.String");
//     }

    /**
     * Verify that attempting to load a non‑existent class results in a
     * {@link ClassNotFoundException}. This checks the error‑propagation behaviour
     * of the method.
     */
//     @Test
//     void loadClass_whenClassDoesNotExist_throwsClassNotFoundException() {
//         String bogusClassName = "com.example.DoesNotExist";
//         assertThrows(ClassNotFoundException.class, () -> Loader.loadClass(bogusClassName, context), "Loader.loadClass should throw ClassNotFoundException for unknown classes");
//     }

//     @ParameterizedTest(name = "[{index}] loadClass(''{0}'') with provided Context should succeed")
//     @MethodSource("successfulLoadingProvider")
//     void loadClass_successful(String className, Context ctx, Class<?> expected) throws Exception {
//         Class<?> actual = Loader.loadClass(className, ctx);
//         assertEquals(expected, actual, () -> "Expected class " + expected.getName() + " but got " + actual);
//     }

//     @ParameterizedTest(name = "[{index}] loadClass(''{0}'') should throw ClassNotFoundException")
//     @MethodSource("classNotFoundProvider")
//     void loadClass_classNotFound(String className, Context ctx) {
//         assertThrows(ClassNotFoundException.class, () -> Loader.loadClass(className, ctx), "Expected ClassNotFoundException for unknown class '" + className + "'");
//     }

//     @Test
//     void loadClass_nullContext_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> Loader.loadClass("java.lang.Integer", null), "When Context is null, a NullPointerException should be thrown");
//     }

//     @Test
//     void loadClass_nullClassName_throwsNullPointerException() {
//         Context ctx = new MockContext(Loader.class.getClassLoader());
//         assertThrows(NullPointerException.class, () -> Loader.loadClass(null, ctx), "Passing null as class name should cause NullPointerException");
//     }

//     @Test
//     void loadClass_contextWithNullClassLoader_throwsNullPointerException() {
//         Context ctx = new MockContext(null);
//         assertThrows(NullPointerException.class, () -> Loader.loadClass("java.lang.String", ctx), "When the Context's class loader is null, a NullPointerException should be thrown");
//     }

//     @ParameterizedTest(name = "[{index}] primitive type ''{0}'' loading should fail")
//     @MethodSource("primitiveLoadingProvider")
//     void loadClass_primitiveTypes(String className, Context ctx) {
//         assertThrows(ClassNotFoundException.class, () -> Loader.loadClass(className, ctx), "Primitive type '" + className + "' should not be loadable via ClassLoader");
//     }

//     @ParameterizedTest(name = "[{index}] empty/whitespace class name ''{0}'' should fail")
//     @MethodSource("emptyOrWhitespaceProvider")
//     void loadClass_emptyOrWhitespace(String className, Context ctx) {
//         assertThrows(ClassNotFoundException.class, () -> Loader.loadClass(className, ctx), "Empty or whitespace‑only class name should result in ClassNotFoundException");
//     }

//     @ParameterizedTest(name = "[{index}] array class loading ''{0}''")
//     @MethodSource("arrayLoadingProvider")
//     void loadClass_arrayClasses(String className, Context ctx, Class<?> expected) {
//         if (expected != null) {
//             assertDoesNotThrow(() -> {
//                 Class<?> actual = Loader.loadClass(className, ctx);
//                 assertEquals(expected, actual, "Expected array class " + expected.getName() + " but got " + actual);
//             });
//         } else {
//             assertThrows(ClassNotFoundException.class, () -> Loader.loadClass(className, ctx), "Canonical array name '" + className + "' should not be loadable");
//         }
//     }

//     @ParameterizedTest(name = "[{index}] ClassLoader throws SecurityException")
//     @MethodSource("securityExceptionOnLoadProvider")
//     void loadClass_classLoaderThrowsSecurityException(String className, Context ctx) {
//         assertThrows(SecurityException.class, () -> Loader.loadClass(className, ctx), "SecurityException from the underlying ClassLoader should propagate");
//     }

//     @ParameterizedTest(name = "[{index}] ClassLoader denies loading (ClassNotFoundException)")
//     @MethodSource("denyAllClassLoaderProvider")
//     void loadClass_classLoaderDeniesLoading(String className, Context ctx) {
//         assertThrows(ClassNotFoundException.class, () -> Loader.loadClass(className, ctx), "Even though the class exists, a denying ClassLoader should cause ClassNotFoundException");
//     }

//     @Test
//     void loadClass_contextThrowsRuntimeExceptionOnGetClassLoader() {
//         Context ctx = new ExceptionThrowingContext();
//         assertThrows(RuntimeException.class, () -> Loader.loadClass("java.lang.String", ctx), "RuntimeException from Context#getClassLoader should propagate");
//     }

//     @ParameterizedTest(name = "[{index}] Class name with leading/trailing spaces ''{0}''")
//     @MethodSource("leadingTrailingSpacesProvider")
//     void loadClass_classNameWithSpaces(String className, Context ctx) {
//         assertThrows(ClassNotFoundException.class, () -> Loader.loadClass(className, ctx), "Class name containing leading/trailing spaces should be rejected");
//     }

//     @Test
//     void loadClass_securityExceptionWhileObtainingClassLoader() {
//         Context ctx = new SecurityExceptionThrowingContext();
//         assertThrows(SecurityException.class, () -> Loader.loadClass("java.lang.String", ctx), "SecurityException while obtaining the ClassLoader should propagate");
//     }
}