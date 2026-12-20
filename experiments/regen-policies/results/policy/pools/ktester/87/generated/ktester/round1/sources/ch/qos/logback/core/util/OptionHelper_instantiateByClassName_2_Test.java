import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OptionHelper_instantiateByClassName_2_Test {

    /**
     * Simple class without a public no‑argument constructor.
     * Used to verify that {@code instantiateByClassName} propagates a
     * {@link DynamicClassLoadingException} when instantiation fails.
     */
    public static class NoDefaultCtor {

        private NoDefaultCtor() {
            // private constructor – not accessible for reflection
        }
    }

    /**
     * Simple concrete class with a public no‑arg constructor.
     */
    public static class SuccessClass {

        public SuccessClass() {
        }
    }

    /**
     * Class without a public no‑arg constructor (only a constructor with a param).
     */
    public static class NoDefaultConstructor {

        public NoDefaultConstructor(String ignored) {
        }
    }

    /**
     * Abstract class – cannot be instantiated.
     */
    public abstract static class AbstractBase {

        public AbstractBase() {
        }
    }

    /**
     * Class with a private no‑arg constructor.
     */
    public static class PrivateConstructorClass {

        private PrivateConstructorClass() {
        }
    }

    /**
     * Outer class containing a non‑static inner class.
     */
    public static class OuterClass {

        public class InnerClass {

            public InnerClass() {
            }
        }
    }

    public class InnerClass {

        public InnerClass() {
        }
    }

//     public class InnerClass {

        public InnerClass() {
        }
    }

    /**
     * Constructor deliberately throws a RuntimeException.
     */
    public static class ExceptionThrowingConstructor {

        public ExceptionThrowingConstructor() {
            throw new RuntimeException("boom");
        }
    }

    /**
     * Class whose static initializer fails.
     */
    public static class FailingStaticInitializer {

        static {
            if (true) {
                throw new ExceptionInInitializerError("static init failure");
            }
        }

        public FailingStaticInitializer() {
        }
    }

    /**
     * Delegating loader that knows how to load a single supplied class.
     * All other classes are delegated to the parent.
     */
    static class DelegatingClassLoader extends ClassLoader {

        private final Class<?> target;

        DelegatingClassLoader(Class<?> target) {
            super(Thread.currentThread().getContextClassLoader());
            this.target = target;
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (name.equals(target.getName())) {
                return target;
            }
            return super.loadClass(name, resolve);
        }
    }

    /**
     * ClassLoader that never finds a class – forces ClassNotFoundException.
     */
    static class EmptyClassLoader extends ClassLoader {

        EmptyClassLoader() {
            super(Thread.currentThread().getContextClassLoader());
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            throw new ClassNotFoundException("empty loader cannot load " + name);
        }
    }

    /**
     * ClassLoader that throws SecurityException on any load attempt.
     */
    static class SecurityExceptionClassLoader extends ClassLoader {

        SecurityExceptionClassLoader() {
            super(Thread.currentThread().getContextClassLoader());
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            throw new SecurityException("access denied for " + name);
        }
    }

    /**
     * Placeholder for the real IncompatibleClassException.
     */
    public static class IncompatibleClassException extends Exception {

        public IncompatibleClassException(String msg, Throwable cause) {
            super(msg, cause);
        }

        public IncompatibleClassException(String msg) {
            super(msg);
        }
    }

    /**
     * Placeholder for the real DynamicClassLoadingException.
     */
    public static class DynamicClassLoadingException extends Exception {

        public DynamicClassLoadingException(String msg, Throwable cause) {
            super(msg, cause);
        }

        public DynamicClassLoadingException(String msg) {
            super(msg);
        }
    }

//     @Test
//     @DisplayName("Successful instantiation when class exists and matches the super type")
//     void instantiateByClassName_successful() throws Exception {
//         // GIVEN
//         String className = ArrayList.class.getName();
//         Class<?> superClass = List.class;
//         ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
//         // WHEN
//         Object result = OptionHelper.instantiateByClassName(className, superClass, classLoader);
//         // THEN
//         assertNotNull(result, "Result should not be null");
//         assertTrue(result instanceof List, "Result should be an instance of the requested super type");
//         assertTrue(result instanceof ArrayList, "Result should be an ArrayList");
//     }

//     @Test
//     @DisplayName("DynamicClassLoadingException when the class cannot be found")
//     void instantiateByClassName_classNotFound() {
//         // GIVEN
//         String bogusClassName = "com.example.DoesNotExist";
//         Class<?> superClass = Object.class;
//         ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
//         // WHEN / THEN
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(bogusClassName, superClass, classLoader), "Expected DynamicClassLoadingException for a non‑existent class");
//     }

//     @Test
//     @DisplayName("IncompatibleClassException when the loaded class does not extend/implement the supplied super class")
//     void instantiateByClassName_incompatibleClass() {
//         // GIVEN
//         // java.lang.String does NOT implement List
//         String className = String.class.getName();
//         Class<?> superClass = List.class;
//         ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
//         // WHEN / THEN
//         assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassName(className, superClass, classLoader), "Expected IncompatibleClassException when the class is not assignable to the super class");
//     }

//     @Test
//     @DisplayName("DynamicClassLoadingException when the class has no accessible default constructor")
//     void instantiateByClassName_noDefaultConstructor() {
//         // GIVEN
//         String className = NoDefaultCtor.class.getName();
//         // exact class as super type
//         Class<?> superClass = NoDefaultCtor.class;
//         ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
//         // WHEN / THEN
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, superClass, classLoader), "Expected DynamicClassLoadingException because the class lacks a public no‑arg constructor");
//     }

//     @Test
//     @DisplayName("Custom ClassLoader usage – class is loadable by supplied loader")
//     void customClassLoaderLoadsClass() throws Exception {
//         // GIVEN
//         String className = SuccessClass.class.getName();
//         Class<?> superClass = Object.class;
//         ClassLoader customLoader = new DelegatingClassLoader(SuccessClass.class);
//         // WHEN
//         Object instance = OptionHelper.instantiateByClassName(className, superClass, customLoader);
//         // THEN
//         assertNotNull(instance);
//         assertTrue(instance instanceof SuccessClass);
//     }

//     @Test
//     @DisplayName("Successful instantiation with default (null) ClassLoader")
//     void nullClassLoaderFallsBackToThreadContext() throws Exception {
//         String className = SuccessClass.class.getName();
//         Class<?> superClass = Object.class;
//         // explicit null
//         ClassLoader classLoader = null;
//         Object instance = OptionHelper.instantiateByClassName(className, superClass, classLoader);
//         assertNotNull(instance);
//         assertTrue(instance instanceof SuccessClass);
//     }

//     @Test
//     @DisplayName("Null className should cause IllegalArgumentException")
//     void nullClassName() {
//         assertThrows(IllegalArgumentException.class, () -> OptionHelper.instantiateByClassName(null, Object.class, null));
//     }

//     @Test
//     @DisplayName("Empty className should cause IllegalArgumentException")
//     void emptyClassName() {
//         assertThrows(IllegalArgumentException.class, () -> OptionHelper.instantiateByClassName("", Object.class, null));
//     }

//     @Test
//     @DisplayName("Class not found – wrapped in DynamicClassLoadingException")
//     void classNotFoundWrapped() {
//         String className = "com.example.test.NonExistentClass";
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, Object.class, null));
//     }

//     @Test
//     @DisplayName("Class not assignable to supplied superClass")
//     void classNotAssignableToSuper() {
//         String className = SuccessClass.class.getName();
//         assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassName(className, List.class, null));
//     }

//     @Test
//     @DisplayName("Class without no‑arg constructor – IncompatibleClassException")
//     void classWithoutNoArgConstructor() {
//         String className = NoDefaultConstructor.class.getName();
//         assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassName(className, Object.class, null));
//     }

//     @Test
//     @DisplayName("Abstract class – IncompatibleClassException")
//     void abstractClassInstantiation() {
//         String className = AbstractBase.class.getName();
//         assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassName(className, Object.class, null));
//     }

//     @Test
//     @DisplayName("Interface type – IncompatibleClassException")
//     void interfaceTypeInstantiation() {
//         // List is an interface
//         String className = List.class.getName();
//         assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassName(className, Object.class, null));
//     }

//     @Test
//     @DisplayName("Primitive type name – DynamicClassLoadingException")
//     void primitiveTypeName() {
//         String className = "int";
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, Object.class, null));
//     }

//     @Test
//     @DisplayName("Class name with surrounding whitespace – DynamicClassLoadingException")
//     void classNameWithWhitespace() {
//         String className = ("  " + SuccessClass.class.getName()) + "  ";
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, Object.class, null));
//     }

//     @Test
//     @DisplayName("Null superClass – any class is accepted")
//     void nullSuperClassAcceptsAny() throws Exception {
//         String className = SuccessClass.class.getName();
//         Object instance = OptionHelper.instantiateByClassName(className, null, null);
//         assertNotNull(instance);
//         assertTrue(instance instanceof SuccessClass);
//     }

//     @Test
//     @DisplayName("Custom ClassLoader that cannot load class – DynamicClassLoadingException")
//     void customClassLoaderCannotLoad() {
//         ClassLoader emptyLoader = new EmptyClassLoader();
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(SuccessClass.class.getName(), Object.class, emptyLoader));
//     }

//     @Test
//     @DisplayName("Class with private no‑arg constructor – IncompatibleClassException")
//     void privateNoArgConstructor() {
//         String className = PrivateConstructorClass.class.getName();
//         assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassName(className, Object.class, null));
//     }

//     @Test
//     @DisplayName("Non‑static inner class – IncompatibleClassException")
//     void nonStaticInnerClass() {
//         String className = OuterClass.InnerClass.class.getName();
//         assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassName(className, Object.class, null));
//     }

//     @Test
//     @DisplayName("Enum type – IncompatibleClassException")
//     void enumTypeInstantiation() {
//         String className = SampleEnum.class.getName();
//         assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassName(className, Object.class, null));
//     }

//     @Test
//     @DisplayName("Constructor throws exception – IncompatibleClassException")
//     void constructorThrowsException() {
//         String className = ExceptionThrowingConstructor.class.getName();
//         assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassName(className, Object.class, null));
//     }

//     @Test
//     @DisplayName("Static initializer error – DynamicClassLoadingException")
//     void staticInitializerError() {
//         String className = FailingStaticInitializer.class.getName();
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(className, Object.class, null));
//     }

//     @Test
//     @DisplayName("ClassLoader throws SecurityException – DynamicClassLoadingException")
//     void classLoaderThrowsSecurityException() {
//         ClassLoader secLoader = new SecurityExceptionClassLoader();
//         assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassName(SuccessClass.class.getName(), Object.class, secLoader));
//     }
}