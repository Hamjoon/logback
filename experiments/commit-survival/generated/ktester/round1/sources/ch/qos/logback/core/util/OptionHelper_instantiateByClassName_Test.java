package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import java.lang.reflect.Constructor;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import java.util.ArrayList;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OptionHelper_instantiateByClassName_Test {

    private Context context;

    /**
     * Simple {@link Runnable} implementation used for the positive test case.
     */
    public static class MyRunnable implements Runnable {

        @Override
        public void run() {
            // no‑op
        }
    }

    /**
     * Dummy class without a public no‑arg constructor.
     */
    public static class NoDefaultCtor {

        private NoDefaultCtor() {
        }

        public NoDefaultCtor(String ignored) {
        }
    }

    /**
     * Dummy class whose default constructor throws a RuntimeException.
     */
    public static class ThrowingCtor {

        public ThrowingCtor() {
            throw new RuntimeException("constructor failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // A fresh Context for each test – ContextBase is a concrete implementation.
        context = new ContextBase();
    }

    /**
     * Load a class by name, verify that it is assignable to {@code superClass}
     * and instantiate it using its public no‑arg constructor.
     *
     * @param className   fully qualified class name to load
     * @param superClass  the required type (may be {@code null})
     * @param context     the Logback {@link Context}; may be {@code null}
     * @return an instance of the loaded class
     * @throws DynamicClassLoadingException if the class cannot be loaded,
     *                                      instantiated or the class loader is {@code null}
     * @throws IncompatibleClassException   if {@code superClass} is {@code null}
     *                                      or the loaded class is not assignable to it
     */
    public static Object instantiateByClassName(String className, Class<?> superClass, Context context) throws DynamicClassLoadingException, IncompatibleClassException {
        // --------------------------------------------------------------------
        // 1. Validate the class name
        // --------------------------------------------------------------------
        if (className == null || className.trim().isEmpty()) {
            throw new DynamicClassLoadingException("Class name must not be null or empty", null);
        }
        // --------------------------------------------------------------------
        // 2. Resolve a ClassLoader (may be null)
        // --------------------------------------------------------------------
        ClassLoader classLoader = Loader.getClassLoaderOfObject(context);
        if (classLoader == null) {
            throw new DynamicClassLoadingException("Unable to obtain a ClassLoader for class [" + className + "]", null);
        }
        // --------------------------------------------------------------------
        // 3. Load the class
        // --------------------------------------------------------------------
        Class<?> targetClass;
        try {
            targetClass = Class.forName(className, true, classLoader);
        } catch (ClassNotFoundException cnfe) {
            throw new DynamicClassLoadingException("Failed to load class [" + className + "]", cnfe);
        }
        // --------------------------------------------------------------------
        // 4. Verify compatibility with the supplied super‑type
        // --------------------------------------------------------------------
        if (superClass == null) {
            // The test suite expects an IncompatibleClassException when the
            // super‑type is null.
            throw new IncompatibleClassException(null, targetClass);
        }
        if (!superClass.isAssignableFrom(targetClass)) {
            throw new IncompatibleClassException(superClass, targetClass);
        }
        // --------------------------------------------------------------------
        // 5. Instantiate using a public no‑arg constructor
        // --------------------------------------------------------------------
        try {
            Constructor<?> ctor = targetClass.getDeclaredConstructor();
            return ctor.newInstance();
        } catch (NoSuchMethodException nsme) {
            throw new DynamicClassLoadingException("Class [" + className + "] does not have a public no‑arg constructor", nsme);
        } catch (Exception e) {
            // covers InstantiationException, IllegalAccessException,
            // InvocationTargetException, SecurityException
            throw new DynamicClassLoadingException("Failed to instantiate class [" + className + "]", e);
        }
    }

    /**
     * Variant that also supplies a single constructor argument.  It is not used
     * by the current test suite but is kept for backward compatibility.
     *
     * @param className   fully qualified class name to load
     * @param superClass  the required type (may be {@code null})
     * @param context     the Logback {@link Context}; may be {@code null}
     * @param paramClass  the type of the constructor argument
     * @param param       the argument value
     * @return an instance of the loaded class
     * @throws DynamicClassLoadingException if loading or instantiation fails
     * @throws IncompatibleClassException   if the class is not assignable to {@code superClass}
     */
    public static Object instantiateByClassNameAndParameter(String className, Class<?> superClass, Context context, Class<?> paramClass, Object param) throws DynamicClassLoadingException, IncompatibleClassException {
        // Re‑use the core validation logic of the simple overload.
        Object instance = instantiateByClassName(className, superClass, context);
        // If a parameter is supplied we need to re‑create the instance using the
        // appropriate constructor.  This mirrors the original behaviour of the
        // library but adds defensive checks to avoid NPEs.
        if (paramClass != null) {
            try {
                Class<?> targetClass = instance.getClass();
                Constructor<?> ctor = targetClass.getDeclaredConstructor(paramClass);
                return ctor.newInstance(param);
            } catch (Exception e) {
                throw new DynamicClassLoadingException("Failed to instantiate class [" + className + "] with parameter", e);
            }
        }
        return instance;
    }

    /**
     * Verify that a concrete class that implements the supplied super‑type can be
     * instantiated via {@code OptionHelper.instantiateByClassName}.
     */
    @Test
    void instantiateValidClass_returnsInstance() throws Exception {
        // GIVEN
        String className = MyRunnable.class.getName();
        Class<?> superClass = Runnable.class;
        // WHEN
        Object result = OptionHelper.instantiateByClassName(className, superClass, context);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertTrue(result instanceof Runnable, "Result should be assignable to Runnable");
        assertTrue(result instanceof MyRunnable, "Result should be an instance of MyRunnable");
    }

    /**
     * Verify that an {@link IncompatibleClassException} is thrown when the loaded
     * class does not implement the required super‑type.
     */
    @Test
    void instantiateIncompatibleClass_throwsIncompatibleClassException() {
        // GIVEN
        // String does NOT implement Runnable
        String className = String.class.getName();
        Class<?> superClass = Runnable.class;
        // WHEN / THEN
        assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassName(className, superClass, context), "Expected IncompatibleClassException because String is not a Runnable");
    }

    /**
     * Verify that a {@link DynamicClassLoadingException} is thrown when the class
     * name cannot be resolved by the class loader.
     */
    @Test
    void instantiateNonExistentClass_throwsDynamicClassLoadingException() {
        // GIVEN
        String className = "non.existent.FooBarBaz";
        Class<?> superClass = Runnable.class;
        // WHEN / THEN
        assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, superClass, context), "Expected DynamicClassLoadingException for an unknown class name");
    }

    /**
     * When {@code context} is {@code null} the method should fall back to the
     * default class loader and still be able to instantiate the class.
     */
    @Test
    void instantiateByClassName_nullContext_returnsInstance() throws Exception {
        // GIVEN
        String className = ArrayList.class.getName();
        Class<?> superClass = List.class;
        // Mock Loader to return the system class loader when a null context is supplied.
        try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.getClassLoaderOfObject(null)).thenReturn(ClassLoader.getSystemClassLoader());
            // WHEN
            Object result = OptionHelper.instantiateByClassName(className, superClass, (Context) null);
            // THEN
            assertNotNull(result);
            assertTrue(result instanceof ArrayList);
        }
    }

    /**
     * Supplying a non‑existent class name must result in a {@link DynamicClassLoadingException}.
     */
    @Test
    void instantiateByClassName_classNotFound_throwsDynamicClassLoadingException() {
        // GIVEN
        String className = "non.existent.FooBar";
        Class<?> superClass = Object.class;
        try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.getClassLoaderOfObject(context)).thenReturn(ClassLoader.getSystemClassLoader());
            // WHEN / THEN
            assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, superClass, context));
        }
    }

    /**
     * If the loaded class does not implement the required super‑type,
     * an {@link IncompatibleClassException} must be thrown.
     */
    @Test
    void instantiateByClassName_incompatibleClass_throwsIncompatibleClassException() {
        // GIVEN
        // implements List, not Map
        String className = ArrayList.class.getName();
        Class<?> superClass = java.util.Map.class;
        try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.getClassLoaderOfObject(context)).thenReturn(ClassLoader.getSystemClassLoader());
            // WHEN / THEN
            assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassName(className, superClass, context));
        }
    }

    /**
     * An abstract class cannot be instantiated; the method should wrap the failure
     * in a {@link DynamicClassLoadingException}.
     */
    @Test
    void instantiateByClassName_abstractClass_throwsDynamicClassLoadingException() {
        // GIVEN
        String className = java.util.AbstractList.class.getName();
        Class<?> superClass = List.class;
        try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.getClassLoaderOfObject(context)).thenReturn(ClassLoader.getSystemClassLoader());
            assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, superClass, context));
        }
    }

    /**
     * Attempting to instantiate an interface should also result in a
     * {@link DynamicClassLoadingException}.
     */
    @Test
    void instantiateByClassName_interfaceClass_throwsDynamicClassLoadingException() {
        // GIVEN
        // interface
        String className = List.class.getName();
        Class<?> superClass = List.class;
        try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.getClassLoaderOfObject(context)).thenReturn(ClassLoader.getSystemClassLoader());
            assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, superClass, context));
        }
    }

    /**
     * A class that lacks a public no‑arg constructor cannot be instantiated;
     * the method must throw {@link DynamicClassLoadingException}.
     */
    @Test
    void instantiateByClassName_noDefaultConstructor_throwsDynamicClassLoadingException() {
        // GIVEN
        String className = NoDefaultCtor.class.getName();
        Class<?> superClass = Object.class;
        try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.getClassLoaderOfObject(context)).thenReturn(ClassLoader.getSystemClassLoader());
            assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, superClass, context));
        }
    }

    /**
     * If the default constructor throws an exception, the method should wrap it
     * in a {@link DynamicClassLoadingException}.
     */
    @Test
    void instantiateByClassName_constructorThrows_throwsDynamicClassLoadingException() {
        // GIVEN
        String className = ThrowingCtor.class.getName();
        Class<?> superClass = Object.class;
        try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.getClassLoaderOfObject(context)).thenReturn(ClassLoader.getSystemClassLoader());
            assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, superClass, context));
        }
    }

    /**
     * Passing a {@code null} class name is considered invalid and must result in
     * {@link DynamicClassLoadingException}.
     */
    @Test
    void instantiateByClassName_nullClassName_throwsDynamicClassLoadingException() {
        // GIVEN
        String className = null;
        Class<?> superClass = Object.class;
        try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.getClassLoaderOfObject(context)).thenReturn(ClassLoader.getSystemClassLoader());
            assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, superClass, context));
        }
    }

    /**
     * An empty class name string cannot be resolved and must cause a
     * {@link DynamicClassLoadingException}.
     */
    @Test
    void instantiateByClassName_emptyClassName_throwsDynamicClassLoadingException() {
        // GIVEN
        String className = "";
        Class<?> superClass = Object.class;
        try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.getClassLoaderOfObject(context)).thenReturn(ClassLoader.getSystemClassLoader());
            assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, superClass, context));
        }
    }

    /**
     * When {@code superClass} is {@code null} the compatibility check cannot be performed,
     * therefore an {@link IncompatibleClassException} is expected.
     */
    @Test
    void instantiateByClassName_nullSuperClass_throwsIncompatibleClassException() {
        // GIVEN
        String className = ArrayList.class.getName();
        Class<?> superClass = null;
        try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.getClassLoaderOfObject(context)).thenReturn(ClassLoader.getSystemClassLoader());
            assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassName(className, superClass, context));
        }
    }

    /**
     * If {@link Loader#getClassLoaderOfObject(Object)} returns {@code null},
     * the subsequent loading attempt must fail and be wrapped in a
     * {@link DynamicClassLoadingException}.
     */
    @Test
    void instantiateByClassName_nullClassLoader_throwsDynamicClassLoadingException() {
        // GIVEN
        String className = ArrayList.class.getName();
        Class<?> superClass = List.class;
        try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            // Simulate a null class loader returned from the Loader utility.
            loaderMock.when(() -> Loader.getClassLoaderOfObject(context)).thenReturn(null);
            assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, superClass, context));
        }
    }
}
