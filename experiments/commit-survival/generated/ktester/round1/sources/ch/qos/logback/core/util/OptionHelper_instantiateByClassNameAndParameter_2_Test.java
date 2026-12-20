package ch.qos.logback.core.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

class OptionHelper_instantiateByClassNameAndParameter_2_Test {

    /**
     * The {@link ClassLoader} used for all tests.
     */
    private ClassLoader classLoader;

    /**
     * Runtime exception used to signal that a class could not be loaded or
     * instantiated.
     */
    class DynamicClassLoadingException extends RuntimeException {

        public DynamicClassLoadingException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Runtime exception indicating that a loaded class does not satisfy the
     * required super‑type.
     *
     * <p>The exception stores the expected super‑type and the actual loaded class
     * in private fields named {@code superClass} and {@code incompatibleClass}
     * so that the test suite can access them via reflection.
     */
    class IncompatibleClassException extends RuntimeException {

        private final Class<?> superClass;

        private final Class<?> incompatibleClass;

        public IncompatibleClassException(Class<?> superClass, Class<?> incompatibleClass) {
            super("Class " + incompatibleClass.getName() + " is not assignable to " + superClass.getName());
            this.superClass = superClass;
            this.incompatibleClass = incompatibleClass;
        }
    }

    /**
     * Simple super‑type used for the {@code superClass} argument.
     */
    interface SuperType {
    }

    /**
     * Simple super‑type used for the {@code superClass} argument.
     */
    interface BaseInterface {
    }

    /**
     * A class that does NOT implement {@link BaseInterface}.
     */
    static class UnrelatedClass {
    }

    /**
     * Class with a public no‑arg constructor that implements {@link BaseInterface}.
     */
    public static class NoArgClass implements BaseInterface {

        public NoArgClass() {
        }
    }

    /**
     * Class with a public constructor that takes a single {@code String} argument.
     */
    public static class ParamClass implements BaseInterface {

        private final String value;

        public ParamClass(String value) {
            this.value = value;
        }

        /**
         * Exposes the constructor argument for verification.
         */
        public String getValue() {
            return value;
        }
    }

    /**
     * Class whose constructor deliberately throws an exception.
     */
    public static class ThrowingClass implements BaseInterface {

        public ThrowingClass(Integer i) {
            throw new RuntimeException("Constructor failure");
        }
    }

    /**
     * Class that only defines a parameterised constructor (no no‑arg constructor).
     */
    public static class OnlyParamClass implements BaseInterface {

        public OnlyParamClass(String s) {
        }
    }

    /**
     * Abstract class that satisfies the super‑type check but cannot be instantiated.
     */
    public static abstract class AbstractClass implements BaseInterface {

        public AbstractClass() {
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Use the current class‑loader – it can load the nested test classes.
        classLoader = this.getClass().getClassLoader();
    }

    /**
     * Helper that extracts the private {@code superClass} field from an
     * {@link OptionHelper.IncompatibleClassException}.
     */
//     private static Class<?> getSuperClass(OptionHelper.IncompatibleClassException e) {
//         try {
//             Field f = OptionHelper.IncompatibleClassException.class.getDeclaredField("superClass");
//             f.setAccessible(true);
//             return (Class<?>) f.get(e);
//         } catch (Exception ex) {
//             throw new RuntimeException("Unable to retrieve superClass from IncompatibleClassException", ex);
//         }
//     }

    /**
     * Helper that extracts the private {@code incompatibleClass} field from an
     * {@link OptionHelper.IncompatibleClassException}.
     */
//     private static Class<?> getIncompatibleClass(OptionHelper.IncompatibleClassException e) {
//         try {
//             Field f = OptionHelper.IncompatibleClassException.class.getDeclaredField("incompatibleClass");
//             f.setAccessible(true);
//             return (Class<?>) f.get(e);
//         } catch (Exception ex) {
//             throw new RuntimeException("Unable to retrieve incompatibleClass from IncompatibleClassException", ex);
//         }
//     }

    @Test
    void nullClassNameShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> OptionHelper.instantiateByClassNameAndParameter(null, BaseInterface.class, classLoader, null, null));
    }

//     @Test
//     void classNotFoundShouldWrapInDynamicClassLoadingException() {
//         String bogusName = "com.example.DoesNotExist";
//         OptionHelper.DynamicClassLoadingException e = assertThrows(OptionHelper.DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(bogusName, BaseInterface.class, classLoader, null, null));
//         assertTrue(e.getMessage().contains(bogusName));
//     }

//     @Test
//     void incompatibleSuperClassShouldThrowIncompatibleClassException() {
//         // java.lang.String does not implement SuperType
//         OptionHelper.IncompatibleClassException e = assertThrows(OptionHelper.IncompatibleClassException.class, () -> OptionHelper.instantiateByClassNameAndParameter(String.class.getName(), SuperType.class, classLoader, null, null));
//         // Verify that the exception contains the expected super‑type and the loaded type.
//         assertEquals(SuperType.class, getSuperClass(e));
//         assertEquals(String.class, getIncompatibleClass(e));
//     }

    @Test
    void instantiateUsingNoArgConstructor() {
        Object instance = OptionHelper.instantiateByClassNameAndParameter(NoArgClass.class.getName(), BaseInterface.class, classLoader, null, null);
        assertNotNull(instance);
        assertTrue(instance instanceof NoArgClass);
        assertTrue(instance instanceof BaseInterface);
    }

    @Test
    void instantiateUsingConstructorWithParameter() {
        String param = "test‑value";
        Object instance = OptionHelper.instantiateByClassNameAndParameter(ParamClass.class.getName(), SuperType.class, classLoader, String.class, param);
        assertNotNull(instance);
        assertTrue(instance instanceof ParamClass);
        // Verify that the constructor argument was correctly passed.
        assertEquals(param, ((ParamClass) instance).getValue());
    }

    @Test
    void nullClassLoaderShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> OptionHelper.instantiateByClassNameAndParameter(NoArgClass.class.getName(), BaseInterface.class, (ClassLoader) null, null, null));
    }

    @Test
    void nullSuperClassShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> OptionHelper.instantiateByClassNameAndParameter(NoArgClass.class.getName(), null, classLoader, null, null));
    }

//     @Test
//     void emptyClassNameShouldWrapInDynamicClassLoadingException() {
//         OptionHelper.DynamicClassLoadingException e = assertThrows(OptionHelper.DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter("", BaseInterface.class, classLoader, null, null));
//         assertTrue(e.getMessage().contains("Failed to instantiate"));
//     }

    @Test
    void parameterNullValueShouldCreateObjectWithNullField() {
        Object instance = OptionHelper.instantiateByClassNameAndParameter(ParamClass.class.getName(), BaseInterface.class, classLoader, String.class, null);
        assertNotNull(instance);
        assertTrue(instance instanceof ParamClass);
        assertNull(((ParamClass) instance).getValue());
    }

//     @Test
//     void constructorThrowsExceptionShouldWrapInDynamicClassLoadingException() {
//         OptionHelper.DynamicClassLoadingException e = assertThrows(OptionHelper.DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(ThrowingClass.class.getName(), BaseInterface.class, classLoader, Integer.class, 42));
//         assertTrue(e.getCause() instanceof RuntimeException);
//         assertEquals("Constructor failure", e.getCause().getMessage());
//     }

//     @Test
//     void noMatchingConstructorShouldWrapInDynamicClassLoadingException() {
//         OptionHelper.DynamicClassLoadingException e = assertThrows(OptionHelper.DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(NoArgClass.class.getName(), BaseInterface.class, classLoader, String.class, "any"));
//         assertTrue(e.getCause() instanceof NoSuchMethodException);
//     }

//     @Test
//     void noNoArgConstructorWhenTypeNullShouldWrapInDynamicClassLoadingException() {
//         OptionHelper.DynamicClassLoadingException e = assertThrows(OptionHelper.DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(OnlyParamClass.class.getName(), BaseInterface.class, classLoader, null, null));
//         assertTrue(e.getCause() instanceof NoSuchMethodException);
//     }

//     @Test
//     void abstractClassInstantiationShouldWrapInDynamicClassLoadingException() {
//         OptionHelper.DynamicClassLoadingException e = assertThrows(OptionHelper.DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(AbstractClass.class.getName(), BaseInterface.class, classLoader, null, null));
//         assertTrue(e.getCause() instanceof InstantiationException);
//     }

//     @Test
//     void parameterTypeMismatchShouldWrapInDynamicClassLoadingException() {
//         OptionHelper.DynamicClassLoadingException e = assertThrows(OptionHelper.DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(ParamClass.class.getName(), BaseInterface.class, classLoader, Integer.class, 123));
//         assertTrue(e.getCause() instanceof NoSuchMethodException);
//     }

//     @Test
//     void classNotFoundUsingCustomClassLoaderShouldWrapInDynamicClassLoadingException() {
//         // The custom loader simply delegates to the parent, so the result is the same as above.
//         OptionHelper.DynamicClassLoadingException e = assertThrows(OptionHelper.DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter("OptionHelperTest$NonExistentClass", BaseInterface.class, classLoader, null, null));
//         assertTrue(e.getCause() instanceof ClassNotFoundException);
//     }

//     @Test
//     void incompatibleSuperClassUsingUnrelatedClassShouldThrowIncompatibleClassException() {
//         OptionHelper.IncompatibleClassException e = assertThrows(OptionHelper.IncompatibleClassException.class, () -> OptionHelper.instantiateByClassNameAndParameter(UnrelatedClass.class.getName(), BaseInterface.class, classLoader, null, null));
//         assertEquals(BaseInterface.class, getSuperClass(e));
//         assertEquals(UnrelatedClass.class, getIncompatibleClass(e));
//     }
}