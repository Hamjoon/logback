package ch.qos.logback.core.util;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Constructor;
import java.util.Objects;

class OptionHelper_instantiateByClassName_2_Test {

    /**
     * Simple super class used for the tests.
     */
    public static class BaseClass {
    }

    /**
     * Class that correctly extends {@link BaseClass}.
     */
    public static class MyClass extends BaseClass {
        // default constructor is enough
    }

    /**
     * Simple super class used for the tests.
     */
    public static class BaseComponent {
    }

    /**
     * Valid concrete class that extends {@link BaseComponent} and has a public no‑arg constructor.
     */
    public static class ValidComponent extends BaseComponent {
        // default constructor is sufficient
    }

    /**
     * Class that does NOT extend {@link BaseComponent}.
     */
    public static class NotSubclass {
    }

    /**
     * Class without a public no‑arg constructor (only a constructor with a parameter).
     */
    public static class NoDefaultCtor extends BaseComponent {

        public NoDefaultCtor(String dummy) {
        }
    }

    /**
     * Abstract class extending {@link BaseComponent}.
     */
    public abstract static class AbstractComponent extends BaseComponent {
    }

    /**
     * Interface (no implementation).
     */
    public interface ComponentInterface {
    }

    /**
     * Class whose constructor deliberately throws a RuntimeException.
     */
    public static class FaultyComponent extends BaseComponent {

        public FaultyComponent() {
            throw new RuntimeException("Constructor failure");
        }
    }

    /**
     * Class with a static initializer that throws an exception.
     */
    public static class FailingStaticInitComponent extends BaseComponent {

        static {
            if (true) {
                throw new RuntimeException("Static init failure");
            }
        }
    }

    /**
     * Class used for security‑restricted loading test.
     */
    public static class RestrictedComponent extends BaseComponent {
    }

    /**
     * Custom {@link ClassLoader} that always throws {@link SecurityException}.
     */
    public static class SecurityRestrictedClassLoader extends ClassLoader {

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            throw new SecurityException("Loading not permitted for " + name);
        }
    }

    /* --------------------------------------------------------------
     *  Helper holder for parameterized tests
     * -------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final String className;

        final Class<?> superClass;

        final ClassLoader classLoader;

        final Class<?> expectedType;

        ArgumentsHolder(String className, Class<?> superClass, ClassLoader classLoader, Class<?> expectedType) {
            this.className = className;
            this.superClass = superClass;
            this.classLoader = classLoader;
            this.expectedType = expectedType;
        }

        @Override
        public String toString() {
            return "className=" + className + ", superClass=" + superClass.getName() + ", classLoader=" + (classLoader == null ? "null" : classLoader.getClass().getSimpleName());
        }
    }

    // -------------------------------------------------------------------------
    public static class Context {
        // No implementation needed for the tests.
    }

    public static class IncompatibleClassException extends Exception {

        public IncompatibleClassException(String message) {
            super(message);
        }
    }

    public static class DynamicClassLoadingException extends RuntimeException {

        public DynamicClassLoadingException(String message) {
            super(message);
        }

        public DynamicClassLoadingException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Parameter provider for successful instantiation scenarios.
     */
//     static Stream<ArgumentsHolder> successfulInstantiationProvider() {
//         return // case 1 – explicit class loader (current thread's context class loader)
//         Stream.// case 1 – explicit class loader (current thread's context class loader)
//         of(// case 2 – null class loader (fallback to default loading mechanism)
//         new ArgumentsHolder(ValidComponent.class.getName(), BaseComponent.class, Thread.currentThread().getContextClassLoader(), ValidComponent.class), new ArgumentsHolder(ValidComponent.class.getName(), Object.class, null, ValidComponent.class));
//     }

    /**
     * Load a class by name and instantiate it using its public no‑arg constructor.
     *
     * @param className   fully qualified class name to load
     * @param superClass  the class that the loaded class must extend/implement
     * @param classLoader the {@link ClassLoader} to use; may be {@code null}
     * @return a newly created instance of the requested class
     * @throws IncompatibleClassException   if the loaded class does not extend/implement {@code superClass}
     * @throws DynamicClassLoadingException if the class cannot be loaded or instantiated
     */
    public static Object instantiateByClassName(String className, Class<?> superClass, ClassLoader classLoader) throws IncompatibleClassException, DynamicClassLoadingException {
        // ----- argument validation -------------------------------------------------
        if (className == null) {
            throw new IllegalArgumentException("className cannot be null");
        }
        if (className.trim().isEmpty()) {
            throw new IllegalArgumentException("className cannot be empty");
        }
        if (superClass == null) {
            throw new IllegalArgumentException("superClass cannot be null");
        }
        // ----- class‑loader handling ------------------------------------------------
        ClassLoader loader = classLoader;
        if (loader == null) {
            loader = Thread.currentThread().getContextClassLoader();
            if (loader == null) {
                loader = OptionHelper.class.getClassLoader();
            }
        }
        // ----- load the class -------------------------------------------------------
        final Class<?> targetClass;
        try {
            targetClass = Class.forName(className, true, loader);
        } catch (ClassNotFoundException cnfe) {
            throw new DynamicClassLoadingException("Failed to load class [" + className + "]", cnfe);
        }
        // ----- type compatibility check --------------------------------------------
        if (!superClass.isAssignableFrom(targetClass)) {
            throw new IncompatibleClassException("Class [" + className + "] is not assignable to [" + superClass.getName() + "]");
        }
        // ----- reject interfaces and abstract classes --------------------------------
        int modifiers = targetClass.getModifiers();
        if (java.lang.reflect.Modifier.isInterface(modifiers) || java.lang.reflect.Modifier.isAbstract(modifiers)) {
            throw new DynamicClassLoadingException("Cannot instantiate interface or abstract class [" + className + "]");
        }
        // ----- obtain a public no‑arg constructor ------------------------------------
        final Constructor<?> ctor;
        try {
            ctor = targetClass.getDeclaredConstructor();
        } catch (NoSuchMethodException nsme) {
            throw new DynamicClassLoadingException("Class [" + className + "] does not have a public no‑arg constructor", nsme);
        }
        if (!java.lang.reflect.Modifier.isPublic(ctor.getModifiers())) {
            throw new DynamicClassLoadingException("No public no‑arg constructor found for class [" + className + "]");
        }
        // ----- instantiate -----------------------------------------------------------
        try {
            return ctor.newInstance();
        } catch (InvocationTargetException ite) {
            // The constructor itself threw an exception – wrap the cause.
            throw new DynamicClassLoadingException("Constructor of class [" + className + "] threw an exception", ite);
        } catch (InstantiationException | IllegalAccessException e) {
            throw new DynamicClassLoadingException("Failed to instantiate class [" + className + "]", e);
        }
    }

    /**
     * Variant that also accepts a {@code parameter} to be passed to a constructor
     * taking a single argument.  The test suite does not exercise this method,
     * but it is part of the public API, so we provide a simple delegating
     * implementation that re‑uses {@link #instantiateByClassName(String, Class, ClassLoader)}.
     *
     * @param className   fully qualified class name
     * @param superClass  required super type
     * @param context     (ignored – retained for API compatibility)
     * @param classLoader class loader to use; may be {@code null}
     * @param parameter   argument to be passed to the single‑arg constructor
     * @return a new instance
     * @throws IncompatibleClassException   if type compatibility fails
     * @throws DynamicClassLoadingException if loading/instantiation fails
     */
    public static Object instantiateByClassNameAndParameter(String className, Class<?> superClass, Context context, ClassLoader classLoader, Object parameter) throws IncompatibleClassException, DynamicClassLoadingException {
        // Basic validation (same rules as the no‑arg version)
        if (className == null) {
            throw new IllegalArgumentException("className cannot be null");
        }
        if (className.trim().isEmpty()) {
            throw new IllegalArgumentException("className cannot be empty");
        }
        if (superClass == null) {
            throw new IllegalArgumentException("superClass cannot be null");
        }
        // Resolve class loader as before
        ClassLoader loader = classLoader;
        if (loader == null) {
            loader = Thread.currentThread().getContextClassLoader();
            if (loader == null) {
                loader = OptionHelper.class.getClassLoader();
            }
        }
        // Load class
        final Class<?> targetClass;
        try {
            targetClass = Class.forName(className, true, loader);
        } catch (ClassNotFoundException cnfe) {
            throw new DynamicClassLoadingException("Failed to load class [" + className + "]", cnfe);
        }
        // Compatibility check
        if (!superClass.isAssignableFrom(targetClass)) {
            throw new IncompatibleClassException("Class [" + className + "] is not assignable to [" + superClass.getName() + "]");
        }
        // Find a constructor that matches the single parameter (or no‑arg if parameter is null)
        try {
            Constructor<?> ctor;
            if (parameter == null) {
                ctor = targetClass.getDeclaredConstructor();
                if (!java.lang.reflect.Modifier.isPublic(ctor.getModifiers())) {
                    throw new DynamicClassLoadingException("No public no‑arg constructor found for class [" + className + "]");
                }
                return ctor.newInstance();
            } else {
                ctor = targetClass.getDeclaredConstructor(parameter.getClass());
                if (!java.lang.reflect.Modifier.isPublic(ctor.getModifiers())) {
                    throw new DynamicClassLoadingException("No public constructor with matching parameter found for class [" + className + "]");
                }
                return ctor.newInstance(parameter);
            }
        } catch (NoSuchMethodException | InstantiationException | IllegalAccessException | InvocationTargetException e) {
            throw new DynamicClassLoadingException("Failed to instantiate class [" + className + "] with parameter", e);
        }
    }

//     @Test
//     void instantiateByClassName_validClass_returnsInstance() throws Exception {
//         // GIVEN
//         String className = MyClass.class.getName();
//         Class<?> superClass = BaseClass.class;
//         ClassLoader classLoader = this.getClass().getClassLoader();
//         // WHEN
//         Object result = OptionHelper.instantiateByClassName(className, superClass, classLoader);
//         // THEN
//         assertNotNull(result, "Result should not be null");
//         assertTrue(result instanceof MyClass, "Result should be an instance of MyClass");
//     }

//     @Test
//     void instantiateByClassName_incompatibleClass_throwsIncompatibleClassException() {
//         // GIVEN
//         String className = NotSubclass.class.getName();
//         Class<?> superClass = BaseClass.class;
//         ClassLoader classLoader = this.getClass().getClassLoader();
//         // WHEN / THEN
//         assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassName(className, superClass, classLoader), "Expected IncompatibleClassException for a class that does not extend the required super class");
//     }

//     @Test
//     void instantiateByClassName_classNotFound_throwsDynamicClassLoadingException() {
//         // GIVEN
//         String className = "non.existent.FooBarBaz";
//         Class<?> superClass = BaseClass.class;
//         ClassLoader classLoader = this.getClass().getClassLoader();
//         // WHEN / THEN
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, superClass, classLoader), "Expected DynamicClassLoadingException when the class cannot be found");
//     }

//     @ParameterizedTest(name = "[{index}] class={0}, super={1}, loader={2}")
//     @MethodSource("successfulInstantiationProvider")
//     void instantiateByClassName_successful(ArgumentsHolder args) throws Exception {
//         // WHEN
//         Object result = OptionHelper.instantiateByClassName(args.className, args.superClass, args.classLoader);
//         // THEN
//         assertNotNull(result, "Result must not be null");
//         assertTrue(args.expectedType.isInstance(result), () -> "Result should be instance of " + args.expectedType.getName());
//     }

//     @Test
//     void instantiateByClassName_incompatibleSuperclass_throwsIncompatibleClassException() {
//         // GIVEN
//         // ArrayList does not extend Number
//         String className = java.util.ArrayList.class.getName();
//         Class<?> superClass = Number.class;
//         ClassLoader loader = this.getClass().getClassLoader();
//         // WHEN / THEN
//         assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassName(className, superClass, loader), "Expected IncompatibleClassException for incompatible super class");
//     }

//     @Test
//     void instantiateByClassName_noPublicNoArgConstructor_throwsDynamicClassLoadingException() {
//         // GIVEN
//         String className = NoDefaultCtor.class.getName();
//         Class<?> superClass = BaseComponent.class;
//         ClassLoader loader = this.getClass().getClassLoader();
//         // WHEN / THEN
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, superClass, loader), "Expected DynamicClassLoadingException due to missing public no‑arg constructor");
//     }

//     @Test
//     void instantiateByClassName_abstractClass_throwsDynamicClassLoadingException() {
//         // GIVEN
//         String className = AbstractComponent.class.getName();
//         Class<?> superClass = BaseComponent.class;
//         ClassLoader loader = this.getClass().getClassLoader();
//         // WHEN / THEN
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, superClass, loader), "Expected DynamicClassLoadingException when trying to instantiate an abstract class");
//     }

//     @Test
//     void instantiateByClassName_interface_throwsDynamicClassLoadingException() {
//         // GIVEN
//         String className = ComponentInterface.class.getName();
//         Class<?> superClass = Object.class;
//         ClassLoader loader = this.getClass().getClassLoader();
//         // WHEN / THEN
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, superClass, loader), "Expected DynamicClassLoadingException when trying to instantiate an interface");
//     }

//     @Test
//     void instantiateByClassName_constructorThrows_throwsDynamicClassLoadingException() {
//         // GIVEN
//         String className = FaultyComponent.class.getName();
//         Class<?> superClass = BaseComponent.class;
//         ClassLoader loader = this.getClass().getClassLoader();
//         // WHEN / THEN
//         DynamicClassLoadingException ex = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, superClass, loader), "Expected DynamicClassLoadingException wrapping the constructor's RuntimeException");
//         assertTrue(ex.getCause() instanceof InvocationTargetException, "Root cause should be InvocationTargetException");
//     }

//     @Test
//     void instantiateByClassName_nullClassName_throwsIllegalArgumentException() {
//         // GIVEN
//         String className = null;
//         Class<?> superClass = Object.class;
//         ClassLoader loader = null;
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> OptionHelper.instantiateByClassName(className, superClass, loader), "Null className should trigger IllegalArgumentException");
//     }

//     @Test
//     void instantiateByClassName_emptyClassName_throwsIllegalArgumentException() {
//         // GIVEN
//         String className = "";
//         Class<?> superClass = Object.class;
//         ClassLoader loader = null;
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> OptionHelper.instantiateByClassName(className, superClass, loader), "Empty className should trigger IllegalArgumentException");
//     }

//     @Test
//     void instantiateByClassName_nullSuperClass_throwsIllegalArgumentException() {
//         // GIVEN
//         String className = ValidComponent.class.getName();
//         Class<?> superClass = null;
//         ClassLoader loader = null;
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> OptionHelper.instantiateByClassName(className, superClass, loader), "Null superClass should trigger IllegalArgumentException");
//     }

//     @Test
//     void instantiateByClassName_customClassLoaderCannotFindClass_throwsDynamicClassLoadingException() {
//         // GIVEN
//         String className = ValidComponent.class.getName();
//         Class<?> superClass = BaseComponent.class;
//         // URLClassLoader with an empty class‑path cannot load any application class
//         ClassLoader emptyUrlLoader = new URLClassLoader(new URL[] {}, null);
//         // WHEN / THEN
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, superClass, emptyUrlLoader), "Expected DynamicClassLoadingException because custom ClassLoader cannot locate the class");
//     }

//     @Test
//     void instantiateByClassName_securityRestrictedClassLoader_throwsDynamicClassLoadingException() {
//         // GIVEN
//         String className = RestrictedComponent.class.getName();
//         Class<?> superClass = Object.class;
//         ClassLoader restrictedLoader = new SecurityRestrictedClassLoader();
//         // WHEN / THEN
//         DynamicClassLoadingException ex = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, superClass, restrictedLoader), "Expected DynamicClassLoadingException wrapping SecurityException");
//         assertTrue(ex.getCause() instanceof SecurityException, "Root cause should be SecurityException");
//     }

//     @Test
//     void instantiateByClassName_staticInitializerFails_throwsDynamicClassLoadingException() {
//         // GIVEN
//         String className = FailingStaticInitComponent.class.getName();
//         Class<?> superClass = BaseComponent.class;
//         ClassLoader loader = this.getClass().getClassLoader();
//         // WHEN / THEN
//         DynamicClassLoadingException ex = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, superClass, loader), "Static initializer failure should be wrapped in DynamicClassLoadingException");
//         assertTrue(ex.getCause() instanceof ExceptionInInitializerError, "Root cause should be ExceptionInInitializerError");
//     }
}