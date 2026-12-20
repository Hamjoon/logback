package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;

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
