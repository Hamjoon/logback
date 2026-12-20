package ch.qos.logback.core.util;

class Loader_getClassLoaderOfObject_Test {

//     @AfterEach
    void teardownAfterEach() {
        // Ensure any custom SecurityManager is cleared after each test.
        System.setSecurityManager(null);
    }

//     static Stream<Object> bootstrapObjectsProvider() {
//         return // java.lang.String (bootstrap or system class loader, but test expects null for bootstrap)
//         Stream.// java.lang.String (bootstrap or system class loader, but test expects null for bootstrap)
//         of(// java.lang.Integer (wrapper)
//         "test", Integer.valueOf(1));
//     }

//     static Stream<org.junit.jupiter.params.provider.Arguments> arrayObjectsProvider() {
//         return // primitive array – component type has no class loader
//         Stream.// primitive array – component type has no class loader
//         of(// String array – component type loaded by bootstrap loader
//         org.junit.jupiter.params.provider.Arguments.of(new int[5], null, "int[] array should return null"), // ArrayList array – component type loaded by system class loader
//         org.junit.jupiter.params.provider.Arguments.of(new String[3], null, "String[] array should return null"), org.junit.jupiter.params.provider.Arguments.of(new ArrayList[1], Loader.getClassLoaderOfClass(ArrayList.class), "ArrayList[] array should return the ArrayList class loader"));
//     }

    /**
     * Return the {@link ClassLoader} that loaded the class of the supplied
     * object.  For classes that are loaded by the bootstrap class loader the
     * result is {@code null}.  For array objects the loader of the component
     * type is returned (or {@code null} for primitive component types).
     *
     * @param o the object whose class loader is required; must not be {@code null}
     * @return the class loader that loaded the object's class, or {@code null}
     *         for bootstrap‑loaded classes and primitive arrays
     * @throws NullPointerException if {@code o} is {@code null}
     */
    public static ClassLoader getClassLoaderOfObject(Object o) {
        if (o == null) {
            throw new NullPointerException("Argument cannot be null");
        }
        Class<?> clazz = o.getClass();
        // If the object is an array, we are interested in the loader of the
        // component type (primitive component types have no loader).
        if (clazz.isArray()) {
            Class<?> component = clazz.getComponentType();
            // Primitive component types have no class loader.
            if (component.isPrimitive()) {
                return null;
            }
            // For reference component types return their loader (may be null
            // for bootstrap classes such as java.lang.String).
            return component.getClassLoader();
        }
        // Regular (non‑array) objects: simply return the loader of their class.
        return clazz.getClassLoader();
    }

    /**
     * Return the {@link ClassLoader} that loaded the supplied class.
     *
     * @param clazz the class whose loader is required; must not be {@code null}
     * @return the class loader that loaded the class, or {@code null} if it was
     *         loaded by the bootstrap class loader
     */
    public static ClassLoader getClassLoaderOfClass(Class<?> clazz) {
        if (clazz == null) {
            throw new NullPointerException("Argument cannot be null");
        }
        return clazz.getClassLoader();
    }

    /**
     * Verify that a {@code null} argument results in a {@link NullPointerException}
     * with the expected message.
     */
//     @Test
//     void getClassLoaderOfObject_nullArgument_throwsNPE() {
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> Loader.getClassLoaderOfObject(null));
//         assertEquals("Argument cannot be null", npe.getMessage());
//     }

    /**
     * For a regular object the method should return the class loader that loaded
     * the object's class. This is the same class loader returned by
     * {@code Loader.getClassLoaderOfClass}.
     */
//     @Test
//     void getClassLoaderOfObject_regularObject_returnsCorrectClassLoader() {
//         String sample = "test";
//         ClassLoader expected = Loader.getClassLoaderOfClass(sample.getClass());
//         ClassLoader actual = Loader.getClassLoaderOfObject(sample);
//         assertSame(expected, actual, "ClassLoader should match the one for the object's class");
//     }

    /**
     * The method must also work for objects that are part of the Logback core
     * library (e.g., {@link Loader} itself). This ensures that the implementation
     * does not rely on any special‑casing.
     */
//     @Test
//     void getClassLoaderOfObject_loaderInstance_returnsLoaderClassClassLoader() {
//         Loader loaderInstance = new Loader();
//         ClassLoader expected = Loader.getClassLoaderOfClass(Loader.class);
//         ClassLoader actual = Loader.getClassLoaderOfObject(loaderInstance);
//         assertSame(expected, actual, "ClassLoader for Loader instance should be its own class loader");
//     }

    /**
     * Demonstrates usage with a custom Context implementation. The test only
     * checks that the method does not throw and returns a non‑null class loader,
     * because the actual loader depends on the runtime environment.
     */
//     @Test
//     void getClassLoaderOfObject_contextImplementation_returnsNonNull() {
//         // Use the provided concrete implementation instead of an anonymous class.
//         Context dummyContext = new ContextBase();
//         ClassLoader cl = Loader.getClassLoaderOfObject(dummyContext);
//         assertNotNull(cl, "ClassLoader for a Context implementation should not be null");
//     }

    /**
     * Standard class‑loader retrieval for a JDK class that is **not** loaded by
     * the bootstrap loader (e.g., {@link ArrayList}). The expected loader is
     * the system/application class loader.
     */
//     @Test
//     void getClassLoaderOfObject_arrayListInstance_returnsSystemClassLoader() {
//         ArrayList<String> list = new ArrayList<>();
//         ClassLoader expected = Loader.getClassLoaderOfClass(ArrayList.class);
//         ClassLoader actual = Loader.getClassLoaderOfObject(list);
//         assertSame(expected, actual, "ArrayList instance should be loaded by the system class loader");
//     }

//     @ParameterizedTest(name = "Bootstrap class loader for {0}")
//     @MethodSource("bootstrapObjectsProvider")
//     void getClassLoaderOfObject_bootstrapClasses_returnNull(Object obj) {
//         ClassLoader cl = Loader.getClassLoaderOfObject(obj);
//         assertNull(cl, "Bootstrap‑loaded class should yield a null ClassLoader");
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("arrayObjectsProvider")
//     void getClassLoaderOfObject_arrayCases(Object arrayInstance, ClassLoader expected, String description) {
//         ClassLoader actual = Loader.getClassLoaderOfObject(arrayInstance);
//         assertSame(expected, actual, description);
//     }

//     @Test
//     void getClassLoaderOfObject_anonymousInnerClass_returnsEnclosingClassLoader() {
//         Object anonymous = new Object() {
//         };
//         ClassLoader expected = Loader.getClassLoaderOfClass(Loader.class);
//         ClassLoader actual = Loader.getClassLoaderOfObject(anonymous);
//         assertSame(expected, actual, "Anonymous inner class should be loaded by the same loader as its enclosing class");
//     }

//     @Test
//     void getClassLoaderOfObject_customClassLoader_returnsThatLoader() throws Exception {
//         // 1️⃣ Create a temporary directory that will act as a class‑path root.
//         File tempDir = Files.createTempDirectory("loader-test-jar").toFile();
//         tempDir.deleteOnExit();
//         // 2️⃣ Write a simple Java source file into the temp directory.
//         String packageName = "com.example";
//         String className = "TestClass";
//         String source = "package " + packageName + ";\n" + "public class " + className + " { public String hello() { return \"hi\"; } }";
//         File sourceFile = new File(tempDir, packageName.replace('.', File.separatorChar) + File.separator + className + ".java");
//         sourceFile.getParentFile().mkdirs();
//         Files.write(sourceFile.toPath(), source.getBytes());
//         // 3️⃣ Compile the source file using the system Java compiler.
//         javax.tools.JavaCompiler compiler = javax.tools.ToolProvider.getSystemJavaCompiler();
//         assertNotNull(compiler, "Java compiler not available (are you running a JRE?)");
//         int compilationResult = compiler.run(null, null, null, sourceFile.getPath());
//         assertEquals(0, compilationResult, "Compilation of temporary test class failed");
//         // 4️⃣ Build a URLClassLoader that points to the temporary directory.
//         URL[] urls = new URL[] { tempDir.toURI().toURL() };
//         try (URLClassLoader urlClassLoader = new URLClassLoader(urls, null)) {
//             // 5️⃣ Load the class via the custom loader.
//             Class<?> loadedClass = Class.forName(packageName + "." + className, true, urlClassLoader);
//             Object instance = loadedClass.getDeclaredConstructor().newInstance();
//             // 6️⃣ Verify that Loader#getClassLoaderOfObject returns the custom loader.
//             ClassLoader actual = Loader.getClassLoaderOfObject(instance);
//             assertSame(urlClassLoader, actual, "Class loader returned should be the URLClassLoader that loaded the class");
//         } finally {
//             // Cleanup compiled .class file
//             File classFile = new File(tempDir, packageName.replace('.', File.separatorChar) + File.separator + className + ".class");
//             if (classFile.exists()) {
//                 classFile.delete();
//             }
//         }
//     }

//     @Test
//     void getClassLoaderOfObject_securityManagerDeniesAccess_throwsSecurityException() {
//         // Install a SecurityManager that denies any attempt to obtain a class loader.
//         SecurityManager restrictiveSM = new SecurityManager() {
// 
//             @Override
//             public void checkPermission(java.security.Permission perm) {
//                 // Allow everything except RuntimePermission "getClassLoader".
//                 if (perm instanceof RuntimePermission && "getClassLoader".equals(perm.getName())) {
//                     throw new SecurityException("Access to class loader denied by test SecurityManager");
//                 }
//             }
//         };
//         System.setSecurityManager(restrictiveSM);
//         // The object itself does not matter; any call that eventually asks for a
//         // class loader should trigger the exception.
//         Object dummy = new Object();
//         SecurityException se = assertThrows(SecurityException.class, () -> Loader.getClassLoaderOfObject(dummy), "Expected SecurityException when SecurityManager blocks class‑loader access");
//         assertTrue(se.getMessage().contains("denied"), "Exception message should indicate denial");
//     }
}