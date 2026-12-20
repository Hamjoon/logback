import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.AbstractList;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OptionHelper_instantiateByClassName_2_Test {

    /**
     * Class loader used for all tests – the current thread's context class loader is sufficient.
     */
    private static ClassLoader testClassLoader;

    /**
     * Simple concrete class used for the successful‑instantiation test.
     * It has a public no‑arg constructor, which is the default.
     */
    public static class Dummy {
    }

    /**
     * A class that does NOT extend {@link Dummy}. Used to provoke an
     * {@link IncompatibleClassException}.
     */
    public static class NotADummy {
    }

    /**
     * Simple service interface used for assignability checks.
     */
    public interface ServiceInterface {
    }

    /**
     * Concrete class with a public no‑arg constructor – happy path.
     */
    public static class SimpleService implements ServiceInterface {

        public SimpleService() {
        }
    }

    /**
     * Class that does not implement {@link ServiceInterface}.
     */
    public static class UnrelatedClass {

        public UnrelatedClass() {
        }
    }

    /**
     * Implements the interface but has only a parameterised constructor.
     */
    public static class NoDefaultConstructorClass implements ServiceInterface {

        public NoDefaultConstructorClass(String arg) {
        }
    }

    /**
     * Implements the interface but its no‑arg constructor throws an exception.
     */
    public static class ThrowingConstructorClass implements ServiceInterface {

        public ThrowingConstructorClass() {
            throw new RuntimeException("constructor failure");
        }
    }

    /**
     * Abstract class implementing the interface – cannot be instantiated.
     */
    public static abstract class AbstractService implements ServiceInterface {
    }

    /**
     * Implements the interface but its no‑arg constructor is private.
     */
    public static class PrivateConstructorClass implements ServiceInterface {

        private PrivateConstructorClass() {
        }
    }

    /**
     * Outer class containing a non‑static inner class.
     */
    public static class Outer {

        public class InnerClass implements ServiceInterface {

            public InnerClass() {
            }
        }
    }

    public class InnerClass implements ServiceInterface {

        public InnerClass() {
        }
    }

//     public class InnerClass implements ServiceInterface {

        public InnerClass() {
        }
    }

    /**
     * Custom {@link ClassLoader} that deliberately fails to load a specific class name.
     * All other classes are delegated to the parent loader.
     */
    public static class UnloadableClassLoader extends ClassLoader {

        private final String blockedClassName;

        public UnloadableClassLoader(String blockedClassName) {
            super(testClassLoader);
            this.blockedClassName = blockedClassName;
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (name.equals(blockedClassName)) {
                throw new ClassNotFoundException("Blocked by test ClassLoader");
            }
            return super.loadClass(name, resolve);
        }
    }

    /**
     * Simple holder for arguments passed to the parameterized tests.
     */
    private static class ArgumentsHolder {

        final String className;

        final Class<?> superClass;

        final ClassLoader classLoader;

        // null when an exception is expected
        final Class<?> expectedClass;

        ArgumentsHolder(String className, Class<?> superClass, ClassLoader classLoader, Class<?> expectedClass) {
            this.className = className;
            this.superClass = superClass;
            this.classLoader = classLoader;
            this.expectedClass = expectedClass;
        }

        @Override
        public String toString() {
            return String.format("className=%s, superClass=%s, loader=%s", className, superClass == null ? "null" : superClass.getName(), classLoader == null ? "null" : classLoader.getClass().getSimpleName());
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        testClassLoader = Thread.currentThread().getContextClassLoader();
    }

    /**
     * Successful instantiation scenarios (public no‑arg constructor).
     */
//     static Stream<ArgumentsHolder> successfulProvider() {
//         return Stream.of(new ArgumentsHolder(SimpleService.class.getName(), Object.class, null, SimpleService.class), new ArgumentsHolder("java.util.ArrayList", List.class, null, ArrayList.class), new ArgumentsHolder("java.util.ArrayList", AbstractList.class, null, ArrayList.class), new ArgumentsHolder(SimpleService.class.getName(), null, null, SimpleService.class));
//     }

    /**
     * Scenarios that must result in {@link IncompatibleClassException}.
     */
//     static Stream<ArgumentsHolder> incompatibleProvider() {
//         return Stream.of(new ArgumentsHolder(SimpleService.class.getName(), NotADummy.class, null, null));
//     }

    /**
     * Scenarios that must result in {@link DynamicClassLoadingException}.
     */
//     static Stream<ArgumentsHolder> dynamicFailureProvider() {
//         // class not found, no default constructor, constructor throws,
//         // abstract class, private constructor, non‑static inner class,
//         // primitive type name, interface class, class loader that cannot load the class
//         return Stream.of(new ArgumentsHolder("com.example.NonExistentClass", Object.class, null, null), new ArgumentsHolder(NoDefaultConstructorClass.class.getName(), ServiceInterface.class, null, null), new ArgumentsHolder(ThrowingConstructorClass.class.getName(), ServiceInterface.class, null, null), new ArgumentsHolder(AbstractService.class.getName(), ServiceInterface.class, null, null), new ArgumentsHolder(PrivateConstructorClass.class.getName(), ServiceInterface.class, null, null), new ArgumentsHolder(Outer.InnerClass.class.getName(), ServiceInterface.class, null, null), new ArgumentsHolder("int", null, null, null), new ArgumentsHolder("java.util.List", Object.class, null, null), new ArgumentsHolder(SimpleService.class.getName(), ServiceInterface.class, new UnloadableClassLoader(SimpleService.class.getName()), null));
//     }

//     @Test
//     void instantiateByClassName_successful() throws Exception {
//         // GIVEN
//         String className = Dummy.class.getName();
//         Class<?> superClass = Object.class;
//         // WHEN
//         Object instance = OptionHelper.instantiateByClassName(className, superClass, testClassLoader);
//         // THEN
//         assertNotNull(instance, "The returned instance should not be null");
//         assertTrue(instance instanceof Dummy, "The instance should be of type Dummy");
//     }

//     @Test
//     void instantiateByClassName_incompatibleSuperClass() {
//         // GIVEN
//         String className = Dummy.class.getName();
//         // Dummy does NOT extend NotADummy
//         Class<?> superClass = NotADummy.class;
//         // WHEN / THEN
//         assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassName(className, superClass, testClassLoader), "Expected IncompatibleClassException because Dummy is not a subclass of NotADummy");
//     }

//     @Test
//     void instantiateByClassName_classNotFound() {
//         // GIVEN
//         String className = "com.this.does.not.Exist";
//         Class<?> superClass = Object.class;
//         // WHEN / THEN
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, superClass, testClassLoader), "Expected DynamicClassLoadingException for a non‑existent class name");
//     }

//     @Test
//     void instantiateByClassName_nullClassName() {
//         // GIVEN
//         String className = null;
//         Class<?> superClass = Object.class;
//         // WHEN / THEN
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, superClass, testClassLoader), "Passing a null class name should result in DynamicClassLoadingException");
//     }

//     @ParameterizedTest(name = "[{index}] class={0}, super={1}, loader={2}")
//     @MethodSource("dynamicFailureProvider")
//     void instantiateByClassName_dynamicFailures(ArgumentsHolder args) {
//         // WHEN / THEN
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(args.className, args.superClass, args.classLoader), "Expected DynamicClassLoadingException for the given failure scenario");
//     }

//     @Test
//     void instantiateByClassName_emptyClassName() {
//         // GIVEN
//         String className = "";
//         Class<?> superClass = ServiceInterface.class;
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> OptionHelper.instantiateByClassName(className, superClass, testClassLoader), "Empty class name should be rejected with IllegalArgumentException");
//     }

//     @Test
//     void instantiateByClassName_whitespaceClassName() {
//         // GIVEN
//         String className = "   ";
//         Class<?> superClass = ServiceInterface.class;
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> OptionHelper.instantiateByClassName(className, superClass, testClassLoader), "Whitespace‑only class name should be rejected with IllegalArgumentException");
//     }
}