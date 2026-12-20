package ch.qos.logback.core.util;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OptionHelper_instantiateByClassNameAndParameter_2_Test {

    private ClassLoader classLoader;

    /**
     * Dummy super‑type used for the tests.
     */
    interface SuperType {
    }

    /**
     * Class that implements {@link SuperType} and has a public no‑arg constructor.
     */
    public static class NoArgImpl implements SuperType {
        // No state needed.
    }

    /**
     * Class that implements {@link SuperType} and has a constructor that accepts a single {@code String}.
     */
    public static class OneArgImpl implements SuperType {

        private final String value;

        public OneArgImpl(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    /**
     * Class that does *not* implement {@link SuperType}. Used to trigger IncompatibleClassException.
     */
    public static class NotAssignable {
    }

    /**
     * Class with a public no‑arg constructor used for the “default constructor” test.
     */
    public static class DefaultCtorClass implements SuperType {
        // empty
    }

    /**
     * Class with a public constructor that takes a {@code String}.
     */
    public static class StringParamClass implements SuperType {

        private final String value;

        public StringParamClass(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    /**
     * Class that lacks a no‑arg constructor – used to test missing default constructor handling.
     */
    public static class NoDefaultCtorClass implements SuperType {

        public NoDefaultCtorClass(String dummy) {
            // dummy constructor
        }
    }

    /**
     * Class whose constructor deliberately throws an exception.
     */
    public static class FailingCtorClass implements SuperType {

        public FailingCtorClass() {
            throw new IllegalStateException("constructor failure");
        }
    }

    /**
     * Class with a constructor that takes a primitive {@code int}.
     */
    public static class IntParamClass implements SuperType {

        private final int value;

        public IntParamClass(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the class loader that loaded this test class – it can see the inner test classes.
        classLoader = this.getClass().getClassLoader();
    }

    @Test
    void whenClassNameIsNull_thenThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> OptionHelper.instantiateByClassNameAndParameter(null, SuperType.class, classLoader, null, null));
    }

    @Test
    void whenClassCannotBeLoaded_thenThrowDynamicClassLoadingException() {
        String bogusName = "com.this.class.DoesNotExist";
        DynamicClassLoadingException ex = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(bogusName, SuperType.class, classLoader, null, null));
        assertTrue(ex.getMessage().contains(bogusName));
    }

    @Test
    void whenClassIsNotAssignable_thenThrowIncompatibleClassException() {
        IncompatibleClassException ex = assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassNameAndParameter(NotAssignable.class.getName(), SuperType.class, classLoader, null, null));
        // Verify that the exception message mentions both the expected super‑type and the actual type.
        assertTrue(ex.getMessage().contains(SuperType.class.getName()));
        assertTrue(ex.getMessage().contains(NotAssignable.class.getName()));
    }

    @Test
    void whenNoArgConstructor_thenInstantiateSuccessfully() throws Exception {
        Object instance = OptionHelper.instantiateByClassNameAndParameter(NoArgImpl.class.getName(), SuperType.class, classLoader, null, null);
        assertNotNull(instance);
        assertTrue(instance instanceof NoArgImpl);
    }

    @Test
    void whenOneArgConstructor_thenInstantiateSuccessfully() throws Exception {
        String expected = "test‑value";
        Object instance = OptionHelper.instantiateByClassNameAndParameter(OneArgImpl.class.getName(), SuperType.class, classLoader, String.class, expected);
        assertNotNull(instance);
        assertTrue(instance instanceof OneArgImpl);
        // Cast to the concrete type to verify the injected argument.
        assertEquals(expected, ((OneArgImpl) instance).getValue());
    }

    @Test
    void whenClassLoaderIsNull_thenThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> OptionHelper.instantiateByClassNameAndParameter(Object.class.getName(), Object.class, // explicitly cast null to ClassLoader to avoid overload ambiguity
        (ClassLoader) null, null, null));
    }

    @Test
    void whenSuperClassIsNull_thenThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> OptionHelper.instantiateByClassNameAndParameter(Object.class.getName(), null, classLoader, null, null));
    }

    @Test
    void whenInstantiateWithDefaultConstructor_thenReturnInstance() throws Exception {
        Object instance = OptionHelper.instantiateByClassNameAndParameter(DefaultCtorClass.class.getName(), SuperType.class, classLoader, null, null);
        assertNotNull(instance);
        assertTrue(instance instanceof DefaultCtorClass);
    }

    @Test
    void whenInstantiateWithMatchingParameterConstructor_thenReturnInstance() throws Exception {
        String expected = "testValue";
        Object instance = OptionHelper.instantiateByClassNameAndParameter(StringParamClass.class.getName(), SuperType.class, classLoader, String.class, expected);
        assertNotNull(instance);
        assertTrue(instance instanceof StringParamClass);
        assertEquals(expected, ((StringParamClass) instance).getValue());
    }

    @Test
    void whenInstantiateWithNullParameter_thenAcceptNullForObjectConstructor() throws Exception {
        Object instance = OptionHelper.instantiateByClassNameAndParameter(StringParamClass.class.getName(), // null argument is allowed for reference types
        SuperType.class, // null argument is allowed for reference types
        classLoader, // null argument is allowed for reference types
        String.class, null);
        assertNotNull(instance);
        assertTrue(instance instanceof StringParamClass);
        assertNull(((StringParamClass) instance).getValue());
    }

    @Test
    void whenMissingDefaultConstructor_thenThrowDynamicClassLoadingException() {
        DynamicClassLoadingException ex = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(NoDefaultCtorClass.class.getName(), SuperType.class, classLoader, null, null));
        // The cause should be a NoSuchMethodException wrapped inside DynamicClassLoadingException
        assertTrue(ex.getCause() instanceof NoSuchMethodException);
    }

    @Test
    void whenMissingMatchingConstructor_thenThrowDynamicClassLoadingException() {
        DynamicClassLoadingException ex = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(StringParamClass.class.getName(), SuperType.class, classLoader, Integer.class, 42));
        assertTrue(ex.getCause() instanceof NoSuchMethodException);
    }

    @Test
    void whenConstructorThrowsException_thenWrapInDynamicClassLoadingException() {
        DynamicClassLoadingException ex = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(FailingCtorClass.class.getName(), SuperType.class, classLoader, null, null));
        // The underlying cause should be the IllegalStateException thrown from the ctor
        assertTrue(ex.getCause() instanceof IllegalStateException);
        assertEquals("constructor failure", ex.getCause().getMessage());
    }

    @Test
    void whenInstantiatingAbstractClass_thenWrapInDynamicClassLoadingException() {
        DynamicClassLoadingException ex = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(java.util.AbstractList.class.getName(), java.util.List.class, classLoader, null, null));
        // Instantiating an abstract class results in InstantiationException
        assertTrue(ex.getCause() instanceof InstantiationException);
    }

    @Test
    void whenPrimitiveParameterWithNullArgument_thenWrapInDynamicClassLoadingException() {
        DynamicClassLoadingException ex = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(IntParamClass.class.getName(), SuperType.class, classLoader, // null argument -> IllegalArgumentException
        int.class, null));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
    }

    @Test
    void whenParameterTypeMismatch_thenWrapInDynamicClassLoadingException() {
        DynamicClassLoadingException ex = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(StringParamClass.class.getName(), SuperType.class, classLoader, String.class, 123));
        // The reflective call will throw IllegalArgumentException
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
    }
}
