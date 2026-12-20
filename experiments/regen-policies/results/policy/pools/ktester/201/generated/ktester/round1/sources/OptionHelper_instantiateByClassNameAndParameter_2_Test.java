package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class OptionHelper_instantiateByClassNameAndParameter_2_Test {

    /**
     * Simple super‑type used for assignability checks.
     */
    static class MySuper {
    }

    /**
     * Subclass with a public no‑arg constructor.
     */
    static class MySubclass extends MySuper {

        public MySubclass() {
        }
    }

    /**
     * Subclass with a constructor that accepts a single String argument.
     */
    static class MySubclassWithParam extends MySuper {

        private final String value;

        public MySubclassWithParam(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    /**
     * A class that does NOT extend MySuper – used for incompatibility test.
     */
    static class Unrelated {
    }

    /**
     * Class with only a public no‑arg constructor (used for missing‑constructor test).
     */
    public static class TestNoArg {

        public TestNoArg() {
        }
    }

    /**
     * Class with a public constructor that accepts a String (used for successful param test).
     */
    public static class TestWithString {

        private final String value;

        public TestWithString(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    /**
     * Class whose no‑arg constructor deliberately throws an exception.
     */
    public static class FailingConstructor {

        public FailingConstructor() {
            throw new RuntimeException("constructor failure");
        }
    }

    /**
     * Abstract class – instantiation should fail.
     */
    public abstract static class AbstractTest {

        public AbstractTest() {
        }
    }

    /**
     * Interface – instantiation should fail.
     */
    public interface InterfaceTest {
    }

    /**
     * Class with a constructor that takes a primitive int.
     */
    public static class PrimitiveConstructor {

        public PrimitiveConstructor(int i) {
        }
    }

    /**
     * Class with a constructor that expects a String (used for type‑mismatch test).
     */
    public static class TypeMismatch {

        public TypeMismatch(String s) {
        }
    }

    /**
     * Class with a *private* constructor that matches the required signature.
     */
    public static class PrivateConstructor {

        private PrivateConstructor(String s) {
        }
    }

    @Test
    void nullClassNameThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> OptionHelper.instantiateByClassNameAndParameter(null, MySuper.class, this.getClass().getClassLoader(), null, null));
    }

    @Test
    void classNotFoundThrowsDynamicClassLoadingException() {
        String bogusName = "com.example.DoesNotExist12345";
        DynamicClassLoadingException e = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(bogusName, MySuper.class, this.getClass().getClassLoader(), null, null));
        assertTrue(e.getMessage().contains(bogusName));
    }

    @Test
    void incompatibleSuperClassThrowsIncompatibleClassException() {
        IncompatibleClassException e = assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassNameAndParameter(Unrelated.class.getName(), MySuper.class, this.getClass().getClassLoader(), null, null));
        // Verify that the exception message mentions both the expected super‑type and the actual type
        String msg = e.getMessage();
        assertTrue(msg.contains(MySuper.class.getName()));
        assertTrue(msg.contains(Unrelated.class.getName()));
    }

    @Test
    void instantiateWithNoArgConstructorReturnsInstance() throws Exception {
        Object obj = OptionHelper.instantiateByClassNameAndParameter(MySubclass.class.getName(), MySuper.class, this.getClass().getClassLoader(), null, null);
        assertNotNull(obj);
        assertTrue(obj instanceof MySubclass);
    }

    @Test
    void instantiateWithParameterConstructorReturnsInstance() throws Exception {
        String param = "test‑value";
        Object obj = OptionHelper.instantiateByClassNameAndParameter(MySubclassWithParam.class.getName(), MySuper.class, this.getClass().getClassLoader(), String.class, param);
        assertNotNull(obj);
        assertTrue(obj instanceof MySubclassWithParam);
        // Verify that the constructor received the correct argument
        assertEquals(param, ((MySubclassWithParam) obj).getValue());
    }

    @Test
    void successfulInstantiationWithoutParameterUsingTestNoArg() throws Exception {
        Object obj = OptionHelper.instantiateByClassNameAndParameter(TestNoArg.class.getName(), Object.class, this.getClass().getClassLoader(), null, null);
        assertNotNull(obj);
        assertTrue(obj instanceof TestNoArg);
    }

    @Test
    void successfulInstantiationWithParameterUsingTestWithString() throws Exception {
        String param = "hello world";
        Object obj = OptionHelper.instantiateByClassNameAndParameter(TestWithString.class.getName(), Object.class, this.getClass().getClassLoader(), String.class, param);
        assertNotNull(obj);
        assertTrue(obj instanceof TestWithString);
        assertEquals(param, ((TestWithString) obj).getValue());
    }

    @Test
    void missingMatchingConstructorResultsInDynamicClassLoadingException() {
        DynamicClassLoadingException e = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(TestNoArg.class.getName(), Object.class, this.getClass().getClassLoader(), // request a String‑arg ctor which does not exist
        String.class, "unused"));
        assertTrue(e.getCause() instanceof NoSuchMethodException);
    }

    @Test
    void constructorThrowsExceptionIsWrappedInDynamicClassLoadingException() {
        DynamicClassLoadingException e = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(FailingConstructor.class.getName(), Object.class, this.getClass().getClassLoader(), null, null));
        assertTrue(e.getCause() instanceof RuntimeException);
        assertEquals("constructor failure", e.getCause().getMessage());
    }

    @Test
    void nullTypeWithNonNullParameterIgnoresParameterAndInstantiates() throws Exception {
        Object obj = OptionHelper.instantiateByClassNameAndParameter(TestNoArg.class.getName(), Object.class, this.getClass().getClassLoader(), null, "shouldBeIgnored");
        assertNotNull(obj);
        assertTrue(obj instanceof TestNoArg);
    }

    @Test
    void nullSuperClassArgumentPropagatesNullPointerException() {
        assertThrows(NullPointerException.class, () -> OptionHelper.instantiateByClassNameAndParameter(TestNoArg.class.getName(), null, this.getClass().getClassLoader(), null, null));
    }

    @Test
    void nullClassLoaderArgumentPropagatesNullPointerException() {
        assertThrows(NullPointerException.class, () -> OptionHelper.instantiateByClassNameAndParameter(TestNoArg.class.getName(), Object.class, (ClassLoader) null, null, null));
    }

    @Test
    void abstractClassInstantiationThrowsDynamicClassLoadingException() {
        DynamicClassLoadingException e = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(AbstractTest.class.getName(), Object.class, this.getClass().getClassLoader(), null, null));
        assertTrue(e.getCause() instanceof InstantiationException);
    }

    @Test
    void interfaceClassInstantiationThrowsDynamicClassLoadingException() {
        DynamicClassLoadingException e = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(InterfaceTest.class.getName(), Object.class, this.getClass().getClassLoader(), null, null));
        assertTrue(e.getCause() instanceof InstantiationException);
    }

    @Test
    void primitiveParameterNullResultsInDynamicClassLoadingException() {
        DynamicClassLoadingException e = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(PrimitiveConstructor.class.getName(), Object.class, this.getClass().getClassLoader(), int.class, null));
        assertTrue(e.getCause() instanceof IllegalArgumentException);
    }

    @Test
    void parameterTypeMismatchResultsInDynamicClassLoadingException() {
        DynamicClassLoadingException e = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(TypeMismatch.class.getName(), Object.class, this.getClass().getClassLoader(), String.class, // Integer supplied where String expected
        12345));
        assertTrue(e.getCause() instanceof IllegalArgumentException);
    }

    @Test
    void privateMatchingConstructorIsNotAccessibleAndThrowsDynamicClassLoadingException() {
        DynamicClassLoadingException e = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(PrivateConstructor.class.getName(), Object.class, this.getClass().getClassLoader(), String.class, "test"));
        assertTrue(e.getCause() instanceof NoSuchMethodException);
    }
}
