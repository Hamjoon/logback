package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

class OptionHelper_instantiateByClassNameAndParameter_2_Test {

    /**
     * The {@link ClassLoader} used for all tests.
     */
    private ClassLoader classLoader;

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

    @BeforeEach
    void setupBeforeEach() {
        // Use the current class‑loader – it can load the nested test classes.
        classLoader = this.getClass().getClassLoader();
    }

    private static Class<?> getSuperClass(IncompatibleClassException e) {
        try {
            Field f = IncompatibleClassException.class.getDeclaredField("superClass");
            f.setAccessible(true);
            return (Class<?>) f.get(e);
        } catch (Exception ex) {
            throw new RuntimeException("Unable to retrieve superClass from IncompatibleClassException", ex);
        }
    }

    private static Class<?> getIncompatibleClass(IncompatibleClassException e) {
        try {
            Field f = IncompatibleClassException.class.getDeclaredField("incompatibleClass");
            f.setAccessible(true);
            return (Class<?>) f.get(e);
        } catch (Exception ex) {
            throw new RuntimeException("Unable to retrieve incompatibleClass from IncompatibleClassException", ex);
        }
    }

    @Test
    void nullClassNameShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> OptionHelper.instantiateByClassNameAndParameter(null, BaseInterface.class, classLoader, null, null));
    }

    @Test
    void classNotFoundShouldWrapInDynamicClassLoadingException() {
        String bogusName = "com.example.DoesNotExist";
        DynamicClassLoadingException e = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(bogusName, BaseInterface.class, classLoader, null, null));
        assertTrue(e.getMessage().contains(bogusName));
    }

    @Test
    void incompatibleSuperClassShouldThrowIncompatibleClassException() {
        // java.lang.String does not implement SuperType
        IncompatibleClassException e = assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassNameAndParameter(String.class.getName(), SuperType.class, classLoader, null, null));
        // Verify that the exception contains the expected super‑type and the loaded type.
        assertEquals(SuperType.class, getSuperClass(e));
        assertEquals(String.class, getIncompatibleClass(e));
    }

    @Test
    void instantiateUsingNoArgConstructor() throws Exception {
        Object instance = OptionHelper.instantiateByClassNameAndParameter(NoArgClass.class.getName(), BaseInterface.class, classLoader, null, null);
        assertNotNull(instance);
        assertTrue(instance instanceof NoArgClass);
        assertTrue(instance instanceof BaseInterface);
    }

    @Test
    void instantiateUsingConstructorWithParameter() throws Exception {
        String param = "test‑value";
        Object instance = OptionHelper.instantiateByClassNameAndParameter(ParamClass.class.getName(), SuperType.class, classLoader, String.class, param);
        assertNotNull(instance);
        assertTrue(instance instanceof ParamClass);
        // Verify that the constructor argument was correctly passed.
        assertEquals(param, ((ParamClass) instance).getValue());
    }

    @Test
    void nullClassLoaderShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> OptionHelper.instantiateByClassNameAndParameter(NoArgClass.class.getName(), BaseInterface.class, // explicit cast to resolve overload ambiguity
        (ClassLoader) null, null, null));
    }

    @Test
    void nullSuperClassShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> OptionHelper.instantiateByClassNameAndParameter(NoArgClass.class.getName(), // <-- null super class
        null, classLoader, null, null));
    }

    @Test
    void emptyClassNameShouldWrapInDynamicClassLoadingException() {
        DynamicClassLoadingException e = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(// empty string
        "", BaseInterface.class, classLoader, null, null));
        assertTrue(e.getMessage().contains("Failed to instantiate"));
    }

    @Test
    void parameterNullValueShouldCreateObjectWithNullField() throws Exception {
        Object instance = OptionHelper.instantiateByClassNameAndParameter(ParamClass.class.getName(), BaseInterface.class, classLoader, // null parameter value
        String.class, null);
        assertNotNull(instance);
        assertTrue(instance instanceof ParamClass);
        assertNull(((ParamClass) instance).getValue());
    }

    @Test
    void constructorThrowsExceptionShouldWrapInDynamicClassLoadingException() {
        DynamicClassLoadingException e = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(ThrowingClass.class.getName(), BaseInterface.class, classLoader, Integer.class, 42));
        assertTrue(e.getCause() instanceof RuntimeException);
        assertEquals("Constructor failure", e.getCause().getMessage());
    }

    @Test
    void noMatchingConstructorShouldWrapInDynamicClassLoadingException() {
        DynamicClassLoadingException e = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(NoArgClass.class.getName(), BaseInterface.class, classLoader, // No such constructor
        String.class, "any"));
        assertTrue(e.getCause() instanceof NoSuchMethodException);
    }

    @Test
    void noNoArgConstructorWhenTypeNullShouldWrapInDynamicClassLoadingException() {
        DynamicClassLoadingException e = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(OnlyParamClass.class.getName(), BaseInterface.class, classLoader, // type null → expect no‑arg ctor
        null, null));
        assertTrue(e.getCause() instanceof NoSuchMethodException);
    }

    @Test
    void abstractClassInstantiationShouldWrapInDynamicClassLoadingException() {
        DynamicClassLoadingException e = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(AbstractClass.class.getName(), BaseInterface.class, classLoader, null, null));
        assertTrue(e.getCause() instanceof InstantiationException);
    }

    @Test
    void parameterTypeMismatchShouldWrapInDynamicClassLoadingException() {
        DynamicClassLoadingException e = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(ParamClass.class.getName(), BaseInterface.class, classLoader, // mismatch: constructor expects String
        Integer.class, 123));
        assertTrue(e.getCause() instanceof NoSuchMethodException);
    }

    @Test
    void classNotFoundUsingCustomClassLoaderShouldWrapInDynamicClassLoadingException() {
        // The custom loader simply delegates to the parent, so the result is the same as above.
        DynamicClassLoadingException e = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter("OptionHelperTest$NonExistentClass", BaseInterface.class, classLoader, null, null));
        assertTrue(e.getCause() instanceof ClassNotFoundException);
    }

    @Test
    void incompatibleSuperClassUsingUnrelatedClassShouldThrowIncompatibleClassException() {
        IncompatibleClassException e = assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassNameAndParameter(UnrelatedClass.class.getName(), BaseInterface.class, classLoader, null, null));
        assertEquals(BaseInterface.class, getSuperClass(e));
        assertEquals(UnrelatedClass.class, getIncompatibleClass(e));
    }
}
