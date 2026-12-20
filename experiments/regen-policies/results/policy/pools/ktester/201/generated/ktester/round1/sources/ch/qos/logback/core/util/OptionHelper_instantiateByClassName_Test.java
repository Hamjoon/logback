import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.Closeable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OptionHelper_instantiateByClassName_Test {

    private Context context;

    // mock for the static Loader utility
//     private MockedStatic<Loader> loaderMock;

    /**
     * Simple class that implements {@link Runnable}. Used for the successful
     * instantiation test.
     */
    public static class DummyRunnable implements Runnable {

        @Override
        public void run() {
            // No‑op
        }
    }

    // Empty – purposefully does not implement Runnable
    public static class NotRunnable {
    }

    // No special behaviour – just a concrete Context implementation.
    static class SimpleContext extends ContextBase {
    }

    // No extra code – the static mock will throw when this instance is used.
    static class FaultyContext extends ContextBase {
    }

    /**
     * Context that supplies a custom ClassLoader capable of loading PluginClass.
     */
    static class ContextWithCustomClassLoader extends ContextBase {

        private final ClassLoader customClassLoader = new CustomClassLoader();

        ClassLoader getCustomClassLoader() {
            return customClassLoader;
        }

        /**
         * Very small custom loader that knows only about PluginClass.
         */
        private static class CustomClassLoader extends ClassLoader {

            @Override
            protected Class<?> findClass(String name) throws ClassNotFoundException {
                if (Objects.equals(name, OptionHelper_instantiateByClassName_Test.PluginClass.class.getName())) {
                    // delegate to the system loader – PluginClass is already on the classpath
                    return OptionHelper_instantiateByClassName_Test.PluginClass.class;
                }
                return super.findClass(name);
            }
        }
    }

    /**
     * Very small custom loader that knows only about PluginClass.
     */
    private static class CustomClassLoader extends ClassLoader {

        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            if (Objects.equals(name, OptionHelper_instantiateByClassName_Test.PluginClass.class.getName())) {
                // delegate to the system loader – PluginClass is already on the classpath
                return OptionHelper_instantiateByClassName_Test.PluginClass.class;
            }
            return super.findClass(name);
        }
    }

    /**
     * Very small custom loader that knows only about PluginClass.
     */
//     private static class CustomClassLoader extends ClassLoader {

        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            if (Objects.equals(name, OptionHelper_instantiateByClassName_Test.PluginClass.class.getName())) {
                // delegate to the system loader – PluginClass is already on the classpath
                return OptionHelper_instantiateByClassName_Test.PluginClass.class;
            }
            return super.findClass(name);
        }
    }

    // No code – the static mock will throw for this instance.
    static class ContextWithFailingClassLoader extends ContextBase {
    }

    // No code – the static mock returns null for this instance.
    static class ContextWithNullClassLoader extends ContextBase {
    }

    // No code – the static mock throws for this instance.
    static class ContextWithSecurityExceptionClassLoader extends ContextBase {
    }

    // empty marker class
    static class DummySuper {
    }

    /**
     * Concrete implementation with a public no‑arg constructor.
     */
    static class DummyImpl extends DummySuper implements Runnable {

        public DummyImpl() {
            /* public no‑arg ctor */
        }

        @Override
        public void run() {
            /* no‑op */
        }

        /**
         * Static inner class – also public no‑arg ctor.
         */
        public static class InnerStatic extends DummySuper {

            public InnerStatic() {
            }
        }
    }

    /**
     * Static inner class – also public no‑arg ctor.
     */
    public static class InnerStatic extends DummySuper {

        public InnerStatic() {
        }
    }

    /**
     * Static inner class – also public no‑arg ctor.
     */
//     public static class InnerStatic extends DummySuper {

        public InnerStatic() {
        }
    }

    // empty
    static class UnrelatedClass {
    }

    /**
     * Class with a private no‑arg constructor.
     */
    static class PrivateNoArgCtor extends DummySuper {

        private PrivateNoArgCtor() {
        }
    }

    /**
     * Class with only a constructor that takes an argument.
     */
    static class NoNoArgCtor extends DummySuper {

        public NoNoArgCtor(String ignored) {
        }
    }

    /**
     * Abstract class – cannot be instantiated.
     */
    static abstract class AbstractImpl extends DummySuper {
    }

    /**
     * Non‑static inner class – requires an outer instance.
     */
    class InnerNonStatic extends DummySuper {

        public InnerNonStatic() {
        }
    }

    /**
     * Constructor deliberately throws a RuntimeException.
     */
    static class CtorThrowsException extends DummySuper {

        public CtorThrowsException() {
            throw new RuntimeException("constructor failure");
        }
    }

    /**
     * Static initializer throws an error.
     */
    static class BadStaticInit extends DummySuper {

        static {
            if (true) {
                throw new ExceptionInInitializerError("static init failure");
            }
        }
    }

    /**
     * Protected no‑arg constructor – not accessible via Class.newInstance().
     */
    static class ProtectedNoArgCtor extends DummySuper {

        protected ProtectedNoArgCtor() {
        }
    }

    /**
     * Simple plugin interface for the custom class‑loader test.
     */
    interface PluginInterface {

        void execute();
    }

    /**
     * Plugin implementation that will be loaded via a custom ClassLoader.
     */
    static class PluginClass implements PluginInterface {

        public PluginClass() {
        }

        @Override
        public void execute() {
            /* no‑op */
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh, simple context for the majority of tests
        context = new SimpleContext();
        // mock the static Loader class – by default it returns the thread‑context loader
//         loaderMock = mockStatic(Loader.class);
//         loaderMock.when(() -> Loader.getClassLoaderOfObject(any())).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            // If the caller passes a custom context we will configure the mock
            // in the individual test method; otherwise fall back to the default.
            if (arg instanceof ContextWithCustomClassLoader) {
                return ((ContextWithCustomClassLoader) arg).getCustomClassLoader();
            }
            if (arg instanceof ContextWithFailingClassLoader) {
                throw new ClassNotFoundException("forced failure");
            }
            if (arg instanceof ContextWithNullClassLoader) {
                return null;
            }
            if (arg instanceof ContextWithSecurityExceptionClassLoader) {
                throw new SecurityException("forced security exception");
            }
            // default behaviour – thread‑context class loader
            return Thread.currentThread().getContextClassLoader();
        });
    }

    @AfterEach
    void tearDown() {
        loaderMock.close();
    }

    private static Stream<Arguments> successfulInstantiationProvider() {
        // simple public class with no‑arg ctor
        // static inner class
        // null superClass – assignability check is skipped
        // context is null – falls back to thread‑context loader
        // interface as superClass (Runnable)
        // custom class loader loading PluginClass
        return Stream.of(Arguments.of("Valid public class", OptionHelper_instantiateByClassName_Test.DummyImpl.class.getName(), OptionHelper_instantiateByClassName_Test.DummySuper.class, new SimpleContext(), OptionHelper_instantiateByClassName_Test.DummyImpl.class), Arguments.of("Static inner class", OptionHelper_instantiateByClassName_Test.DummyImpl.InnerStatic.class.getName(), OptionHelper_instantiateByClassName_Test.DummySuper.class, new SimpleContext(), OptionHelper_instantiateByClassName_Test.DummyImpl.InnerStatic.class), Arguments.of("Null superClass (skip check)", OptionHelper_instantiateByClassName_Test.DummyImpl.class.getName(), null, new SimpleContext(), OptionHelper_instantiateByClassName_Test.DummyImpl.class), Arguments.of("Null context (fallback loader)", OptionHelper_instantiateByClassName_Test.DummyImpl.class.getName(), OptionHelper_instantiateByClassName_Test.DummySuper.class, null, OptionHelper_instantiateByClassName_Test.DummyImpl.class), Arguments.of("Interface superClass (Runnable)", OptionHelper_instantiateByClassName_Test.DummyImpl.class.getName(), Runnable.class, new SimpleContext(), OptionHelper_instantiateByClassName_Test.DummyImpl.class), Arguments.of("Custom class loader loads PluginClass", OptionHelper_instantiateByClassName_Test.PluginClass.class.getName(), OptionHelper_instantiateByClassName_Test.PluginInterface.class, new ContextWithCustomClassLoader(), OptionHelper_instantiateByClassName_Test.PluginClass.class));
    }

//     private static Stream<Arguments> dynamicLoadingFailureProvider() {
//         return Stream.of(Arguments.of("Non‑existent class", "non.existent.ClassXYZ", Object.class, new SimpleContext(), DynamicClassLoadingException.class), Arguments.of("Empty class name", "", Object.class, new SimpleContext(), DynamicClassLoadingException.class), Arguments.of("Null class name", null, Object.class, new SimpleContext(), DynamicClassLoadingException.class), Arguments.of("Faulty context – Loader throws", OptionHelper_instantiateByClassName_Test.DummyImpl.class.getName(), OptionHelper_instantiateByClassName_Test.DummySuper.class, new FaultyContext(), DynamicClassLoadingException.class), Arguments.of("Context with failing class loader", OptionHelper_instantiateByClassName_Test.PluginClass.class.getName(), OptionHelper_instantiateByClassName_Test.PluginInterface.class, new ContextWithFailingClassLoader(), DynamicClassLoadingException.class), Arguments.of("Context with null class loader", OptionHelper_instantiateByClassName_Test.DummyImpl.class.getName(), OptionHelper_instantiateByClassName_Test.DummySuper.class, new ContextWithNullClassLoader(), DynamicClassLoadingException.class), Arguments.of("Context with security‑exception class loader", OptionHelper_instantiateByClassName_Test.DummyImpl.class.getName(), OptionHelper_instantiateByClassName_Test.DummySuper.class, new ContextWithSecurityExceptionClassLoader(), DynamicClassLoadingException.class), Arguments.of("Class name with surrounding whitespace", (" " + OptionHelper_instantiateByClassName_Test.DummyImpl.class.getName()) + " ", OptionHelper_instantiateByClassName_Test.DummySuper.class, new SimpleContext(), DynamicClassLoadingException.class), Arguments.of("Primitive type name as class name", "int", Object.class, new SimpleContext(), DynamicClassLoadingException.class));
//     }

    private static Stream<Arguments> incompatibleHierarchyProvider() {
        return Stream.of(Arguments.of("ArrayList does not implement Closeable", ArrayList.class.getName(), Closeable.class, new SimpleContext()), Arguments.of("Unrelated class does not extend DummySuper", OptionHelper_instantiateByClassName_Test.UnrelatedClass.class.getName(), OptionHelper_instantiateByClassName_Test.DummySuper.class, new SimpleContext()), Arguments.of("Primitive superClass type (int)", String.class.getName(), int.class, new SimpleContext()));
    }

    private static Stream<Arguments> constructorProblemProvider() {
        return Stream.of(Arguments.of("Private no‑arg constructor", OptionHelper_instantiateByClassName_Test.PrivateNoArgCtor.class.getName(), OptionHelper_instantiateByClassName_Test.DummySuper.class, new SimpleContext()), Arguments.of("No no‑arg constructor (only arg ctor)", OptionHelper_instantiateByClassName_Test.NoNoArgCtor.class.getName(), OptionHelper_instantiateByClassName_Test.DummySuper.class, new SimpleContext()), Arguments.of("Abstract class cannot be instantiated", OptionHelper_instantiateByClassName_Test.AbstractImpl.class.getName(), OptionHelper_instantiateByClassName_Test.DummySuper.class, new SimpleContext()), Arguments.of("Non‑static inner class (requires outer instance)", OptionHelper_instantiateByClassName_Test.InnerNonStatic.class.getName(), OptionHelper_instantiateByClassName_Test.DummySuper.class, new SimpleContext()), Arguments.of("Constructor throws RuntimeException", OptionHelper_instantiateByClassName_Test.CtorThrowsException.class.getName(), OptionHelper_instantiateByClassName_Test.DummySuper.class, new SimpleContext()), Arguments.of("Static initializer throws ExceptionInInitializerError", OptionHelper_instantiateByClassName_Test.BadStaticInit.class.getName(), Object.class, new SimpleContext()), Arguments.of("Protected no‑arg constructor (illegal access)", OptionHelper_instantiateByClassName_Test.ProtectedNoArgCtor.class.getName(), OptionHelper_instantiateByClassName_Test.DummySuper.class, new SimpleContext()));
    }

    /**
     * Verify that a class that implements the requested super‑type can be instantiated.
     */
//     @Test
//     void instantiateValidClass_success() throws Exception {
//         // GIVEN
//         String className = OptionHelper_instantiateByClassName_Test.DummyRunnable.class.getName();
//         // WHEN
//         Object result = OptionHelper.instantiateByClassName(className, Runnable.class, context);
//         // THEN
//         assertNotNull(result, "Result should not be null");
//         assertTrue(result instanceof Runnable, "Result must implement Runnable");
//         assertEquals(OptionHelper_instantiateByClassName_Test.DummyRunnable.class, result.getClass(), "Result should be an instance of the expected class");
//     }

    /**
     * Verify that attempting to instantiate a class that does NOT extend/implement the
     * required super‑type results in an {@link IncompatibleClassException}.
     */
//     @Test
//     void instantiateIncompatibleClass_throwsIncompatibleClassException() {
//         // GIVEN
//         String className = OptionHelper_instantiateByClassName_Test.NotRunnable.class.getName();
//         // WHEN / THEN
//         IncompatibleClassException thrown = assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassName(className, Runnable.class, context), "Expected IncompatibleClassException for incompatible type");
//         assertTrue(thrown.getMessage().contains(className), "Exception message should contain the offending class name");
//     }

    /**
     * Verify that trying to load a class that does not exist results in a
     * {@link DynamicClassLoadingException}.
     */
//     @Test
//     void instantiateNonExistentClass_throwsDynamicClassLoadingException() {
//         // GIVEN
//         String bogusClassName = "com.example.DoesNotExist";
//         // WHEN / THEN
//         DynamicClassLoadingException thrown = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(bogusClassName, Runnable.class, context), "Expected DynamicClassLoadingException for a missing class");
//         assertTrue(thrown.getMessage().contains(bogusClassName), "Exception message should contain the missing class name");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("successfulInstantiationProvider")
//     void instantiate_success(String description, String className, Class<?> superClass, Context ctx, Class<?> expectedClass) throws Exception {
//         // GIVEN – the Loader mock already returns the appropriate class loader
//         // WHEN
//         Object result = OptionHelper.instantiateByClassName(className, superClass, ctx);
//         // THEN
//         assertNotNull(result, "Result must not be null");
//         assertTrue(expectedClass.isInstance(result), () -> "Result should be an instance of " + expectedClass.getName());
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("dynamicLoadingFailureProvider")
//     void instantiate_dynamicLoadingFailure(String description, String className, Class<?> superClass, Context ctx, Class<? extends Exception> expectedException) {
//         // GIVEN – Loader mock may be configured inside the provider
//         // WHEN / THEN
//         Exception ex = assertThrows(expectedException, () -> OptionHelper.instantiateByClassName(className, superClass, ctx), "Expected " + expectedException.getSimpleName());
//         assertTrue(ex.getMessage().contains(className != null ? className : "null"), "Exception message should contain the offending class name");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("incompatibleHierarchyProvider")
//     void instantiate_incompatibleHierarchy(String description, String className, Class<?> superClass, Context ctx) {
//         IncompatibleClassException ex = assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassName(className, superClass, ctx), "Expected IncompatibleClassException");
//         assertTrue(ex.getMessage().contains(className), "Exception message should contain the offending class name");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("constructorProblemProvider")
//     void instantiate_constructorProblem(String description, String className, Class<?> superClass, Context ctx) {
//         DynamicClassLoadingException ex = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, superClass, ctx), "Expected DynamicClassLoadingException");
//         assertTrue(ex.getMessage().contains(className), "Exception message should contain the offending class name");
//     }
}