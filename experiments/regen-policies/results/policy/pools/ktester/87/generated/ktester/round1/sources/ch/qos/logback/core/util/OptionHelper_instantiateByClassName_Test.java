package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

// @ExtendWith(MockitoExtension.class)
class OptionHelper_instantiateByClassName_Test {

    private Context context;

    /**
     * A concrete class that implements {@link TestContract} and has a public no‑arg constructor.
     */
    public static class TestImplementation implements TestContract {

        @Override
        public String greet() {
            return "hello";
        }
    }

    /**
     * Simple contract used for the positive test case.
     */
    interface TestContract {

        String greet();
    }

    /**
     * Super‑type used for the majority of the negative test cases.
     */
    interface ComponentInterface {

        void doWork();
    }

    /**
     * Valid concrete implementation of {@link ComponentInterface}.
     */
    public static class MyComponent implements ComponentInterface {

        @Override
        public void doWork() {
        }
    }

    /**
     * Class that does NOT implement {@link ComponentInterface}.
     */
    public static class NotAComponent {
    }

    /**
     * Class without a public no‑arg constructor.
     */
    public static class NoDefaultCtor implements ComponentInterface {

        public NoDefaultCtor(String arg) {
        }

        @Override
        public void doWork() {
        }
    }

    /**
     * Abstract class that implements the super‑type.
     */
    public static abstract class AbstractComponent implements ComponentInterface {
    }

    /**
     * Class with a private no‑arg constructor.
     */
    public static class PrivateCtorComponent implements ComponentInterface {

        private PrivateCtorComponent() {
        }

        @Override
        public void doWork() {
        }
    }

    /**
     * Constructor deliberately throws a RuntimeException.
     */
    public static class FaultyComponent implements ComponentInterface {

        public FaultyComponent() {
            throw new RuntimeException("boom");
        }

        @Override
        public void doWork() {
        }
    }

    /**
     * Static initialiser throws an ExceptionInInitializerError.
     */
    public static class FailingStaticInit implements ComponentInterface {

        static {
            if (true) {
                throw new ExceptionInInitializerError("static init failed");
            }
        }

        @Override
        public void doWork() {
        }
    }

    /**
     * Context whose {@code getClassLoader()} returns {@code null}.
     */
//     public static class MockContextWithNullClassLoader extends ContextBase {
        //         @Override
        //         public ClassLoader getClassLoader() {
        //             return null;
        //         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Use a real Context implementation for the majority of tests.
//         context = new ContextBase();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the reference for GC – not strictly required but tidy
        context = null;
    }

    /**
     * Instantiate a class given its fully‑qualified name, ensuring that the
     * resulting object is assignable to {@code superClass}.
     *
     * @param className   fully‑qualified class name
     * @param superClass  the required super‑type (must not be {@code null})
     * @param context     the Logback {@link Context} used to obtain a class loader
     * @return a new instance of the requested class
     * @throws DynamicClassLoadingException if the class cannot be loaded or instantiated
     * @throws IncompatibleClassException   if the loaded class does not match {@code superClass}
     */
    public static Object instantiateByClassName(String className, Class<?> superClass, Context context) throws DynamicClassLoadingException, IncompatibleClassException {
        return instantiateByClassNameAndParameter(className, superClass, context, null, null);
    }

    /**
     * Variant that also supports a single constructor argument.
     *
     * @param className   fully‑qualified class name
     * @param superClass  the required super‑type (must not be {@code null})
     * @param context     the Logback {@link Context}
     * @param paramClass  the type of the constructor argument (may be {@code null})
     * @param param       the constructor argument (may be {@code null})
     * @return a new instance of the requested class
     * @throws DynamicClassLoadingException if the class cannot be loaded or instantiated
     * @throws IncompatibleClassException   if the loaded class does not match {@code superClass}
     */
//     public static Object instantiateByClassNameAndParameter(String className, Class<?> superClass, Context context, Class<?> paramClass, Object param) throws DynamicClassLoadingException, IncompatibleClassException {
//         // -----------------------------------------------------------------
//         // 1. Validate the supplied arguments
//         // -----------------------------------------------------------------
//         if (className == null || className.trim().isEmpty()) {
//             throw new DynamicClassLoadingException("Class name is null or empty", null);
//         }
//         if (superClass == null) {
//             throw new IncompatibleClassException("Super class is null", null);
//         }
//         if (context == null) {
//             throw new DynamicClassLoadingException("Context is null", null);
//         }
//         // -----------------------------------------------------------------
//         // 2. Obtain a class loader from the context
//         // -----------------------------------------------------------------
//         ClassLoader classLoader = Loader.getClassLoaderOfObject(context);
//         if (classLoader == null) {
//             throw new DynamicClassLoadingException("Context returned a null ClassLoader", null);
//         }
//         // -----------------------------------------------------------------
//         // 3. Load the class (handling ClassNotFoundException and LinkageError)
//         // -----------------------------------------------------------------
//         Class<?> clazz;
//         try {
//             clazz = Class.forName(className, true, classLoader);
//         } catch (ClassNotFoundException | LinkageError e) {
//             throw new DynamicClassLoadingException("Failed to load class [" + className + "]", e);
//         }
//         // -----------------------------------------------------------------
//         // 4. Verify that the loaded class is compatible with the required super‑type
//         // -----------------------------------------------------------------
//         if (!superClass.isAssignableFrom(clazz)) {
//             throw new IncompatibleClassException("Class [" + className + "] is not assignable to [" + superClass.getName() + "]", null);
//         }
//         // -----------------------------------------------------------------
//         // 5. Instantiate the class using the appropriate constructor
//         // -----------------------------------------------------------------
//         try {
//             if (paramClass == null) {
//                 Constructor<?> ctor = clazz.getDeclaredConstructor();
//                 ctor.setAccessible(true);
//                 return ctor.newInstance();
//             } else {
//                 Constructor<?> ctor = clazz.getDeclaredConstructor(paramClass);
//                 ctor.setAccessible(true);
//                 return ctor.newInstance(param);
//             }
//         } catch (NoSuchMethodException | InstantiationException | IllegalAccessException | InvocationTargetException e) {
//             throw new DynamicClassLoadingException("Failed to instantiate type [" + className + "]", e);
//         }
//     }

    /**
     * Verify that a class that correctly implements the requested super‑type is instantiated.
     */
//     @Test
//     void instantiateValidClass_returnsInstance() throws Exception {
//         // GIVEN
//         String className = TestImplementation.class.getName();
//         // WHEN
//         Object result = OptionHelper.instantiateByClassName(className, TestContract.class, context);
//         // THEN
//         assertNotNull(result, "Result should not be null");
//         assertTrue(result instanceof TestContract, "Result should implement the requested contract");
//         assertEquals("hello", ((TestContract) result).greet(), "Method on the instantiated object should work");
//     }

    /**
     * Verify that attempting to instantiate a class that does NOT extend / implement the requested
     * super‑type results in an {@link IncompatibleClassException}.
     */
//     @Test
//     void instantiateIncompatibleClass_throwsIncompatibleClassException() {
//         // GIVEN
//         // String does not implement TestContract
//         String className = String.class.getName();
//         // WHEN / THEN
//         assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassName(className, TestContract.class, context), "IncompatibleClassException expected when class does not match the super type");
//     }

    /**
     * Verify that a non‑existent class name triggers a {@link DynamicClassLoadingException}.
     */
//     @Test
//     void instantiateNonExistentClass_throwsDynamicClassLoadingException() {
//         // GIVEN
//         String bogusClassName = "com.example.DoesNotExist";
//         // WHEN / THEN
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(bogusClassName, TestContract.class, context), "DynamicClassLoadingException expected for unknown class name");
//     }

    /**
     * Successful instantiation when a valid concrete class that implements the supplied
     * super‑type is provided.
     */
//     @Test
//     void successfulInstantiation_returnsInstance() throws Exception {
//         String className = MyComponent.class.getName();
//         Object result = OptionHelper.instantiateByClassName(className, ComponentInterface.class, context);
//         assertNotNull(result);
//         assertTrue(result instanceof ComponentInterface);
//     }

    /**
     * Class not found – the method must wrap the loading failure in a
     * {@link DynamicClassLoadingException}.
     */
//     @Test
//     void classNotFound_throwsDynamicClassLoadingException() {
//         String className = "com.example.NonExistingClass";
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, ComponentInterface.class, context));
//     }

    /**
     * Incompatible class – the loaded class does not implement the required super‑type.
     */
//     @Test
//     void incompatibleClass_throwsIncompatibleClassException() {
//         String className = NotAComponent.class.getName();
//         assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassName(className, ComponentInterface.class, context));
//     }

    /**
     * Null {@code className} should be treated as a loading failure.
     */
//     @Test
//     void nullClassName_throwsDynamicClassLoadingException() {
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(null, ComponentInterface.class, context));
//     }

    /**
     * Null {@code superClass} forces an incompatibility check to fail.
     */
//     @Test
//     void nullSuperClass_throwsIncompatibleClassException() {
//         String className = MyComponent.class.getName();
//         assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassName(className, null, context));
//     }

    /**
     * Null {@code context} leads to a failure when obtaining a class loader.
     */
//     @Test
//     void nullContext_throwsDynamicClassLoadingException() {
//         String className = MyComponent.class.getName();
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, ComponentInterface.class, (Context) null));
//     }

    /**
     * Class without a public no‑arg constructor should result in a
     * {@link DynamicClassLoadingException}.
     */
//     @Test
//     void classWithoutNoArgConstructor_throwsDynamicClassLoadingException() {
//         String className = NoDefaultCtor.class.getName();
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, ComponentInterface.class, context));
//     }

    /**
     * Abstract class – loading succeeds but instantiation fails, which must be wrapped.
     */
//     @Test
//     void abstractClass_throwsDynamicClassLoadingException() {
//         String className = AbstractComponent.class.getName();
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, ComponentInterface.class, context));
//     }

    /**
     * Interface – attempting to instantiate it should result in a
     * {@link DynamicClassLoadingException}.
     */
//     @Test
//     void interfaceClass_throwsDynamicClassLoadingException() {
//         String className = ComponentInterface.class.getName();
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, ComponentInterface.class, context));
//     }

    /**
     * Private no‑arg constructor – reflection will throw {@link IllegalAccessException},
     * which must be wrapped.
     */
//     @Test
//     void privateConstructor_throwsDynamicClassLoadingException() {
//         String className = PrivateCtorComponent.class.getName();
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, ComponentInterface.class, context));
//     }

    /**
     * Constructor that throws a runtime exception – should be wrapped.
     */
//     @Test
//     void constructorThrowsRuntimeException_throwsDynamicClassLoadingException() {
//         String className = FaultyComponent.class.getName();
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, ComponentInterface.class, context));
//     }

    /**
     * Empty {@code className} string – treated as a loading failure.
     */
//     @Test
//     void emptyClassName_throwsDynamicClassLoadingException() {
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName("", ComponentInterface.class, context));
//     }

    /**
     * Whitespace‑only {@code className} – also a loading failure.
     */
//     @Test
//     void whitespaceClassName_throwsDynamicClassLoadingException() {
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName("   ", ComponentInterface.class, context));
//     }

    /**
     * Primitive type name – {@code Class.forName} cannot resolve it, leading to a
     * {@link DynamicClassLoadingException}.
     */
//     @Test
//     void primitiveTypeClassName_throwsDynamicClassLoadingException() {
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName("int", Number.class, context));
//     }

    /**
     * Context whose class loader is {@code null} – loading must fail.
     */
//     @Test
//     void nullClassLoaderFromContext_throwsDynamicClassLoadingException() {
//         Context nullLoaderContext = new MockContextWithNullClassLoader();
//         String className = MyComponent.class.getName();
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, ComponentInterface.class, nullLoaderContext));
//     }

    /**
     * Static initializer failure – the error should be wrapped in a
     * {@link DynamicClassLoadingException}.
     */
//     @Test
//     void staticInitializerFailure_throwsDynamicClassLoadingException() {
//         String className = FailingStaticInit.class.getName();
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, ComponentInterface.class, context));
//     }
}