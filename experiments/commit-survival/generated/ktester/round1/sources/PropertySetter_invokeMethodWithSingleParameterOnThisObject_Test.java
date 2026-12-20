package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.AggregationType;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.InvocationTargetException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class PropertySetter_invokeMethodWithSingleParameterOnThisObject_Test {

    private static Context context;

    private BeanDescriptionCache cache;

    private PropertySetter setter;

    private SimpleBean simpleBean;

    private IntegerBean integerBean;

    /**
     * Bean whose setter expects an Integer – we will deliberately pass a wrong type.
     */
    static class IntegerBean {

        private Integer number;

        void setNumber(Integer n) {
            this.number = n;
        }

        Integer getNumber() {
            return number;
        }
    }

    /**
     * Simple bean used for the happy‑path test.
     */
    static class SimpleBean {

        private String stringValue;

        void setStringValue(String v) {
            this.stringValue = v;
        }

        String getStringValue() {
            return stringValue;
        }
    }

    /**
     * Bean that deliberately throws a checked exception.
     */
    static class CheckedExceptionBean {

        private String value;

        void setStringValue(String v) throws Exception {
            throw new Exception("checked exception");
        }

        String getStringValue() {
            return value;
        }
    }

    /**
     * Bean that deliberately throws a runtime exception.
     */
    static class RuntimeExceptionBean {

        private String value;

        void setStringValue(String v) {
            throw new IllegalStateException("runtime exception");
        }

        String getStringValue() {
            return value;
        }
    }

    /**
     * Bean with a private setter – not accessible via reflection without setAccessible(true).
     */
    static class PrivateSetterBean {

        private String secret;

        private void setSecret(String s) {
            this.secret = s;
        }

        String getSecret() {
            return secret;
        }
    }

    /**
     * Bean with a zero‑argument method (getter).
     */
    static class GetterOnlyBean {

        String getStringValue() {
            return "fixed";
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a real ContextBase is sufficient – it also provides a StatusManager
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh beans for each test
        simpleBean = new SimpleBean();
        integerBean = new IntegerBean();
        // a new cache for each test (no sharing – cache is not thread‑safe)
        cache = new BeanDescriptionCache(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear any statuses that might have been added during a test
        StatusManager sm = context.getStatusManager();
        sm.clear();
    }

    /**
     * Returns true if the context contains an ERROR status whose message contains the given substring.
     */
    private boolean hasErrorContaining(String fragment) {
        return context.getStatusManager().getCopyOfStatusList().stream().anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains(fragment));
    }

    /**
     * Retrieves the first ERROR status (or null if none).
     */
    private Status getFirstError() {
        return context.getStatusManager().getCopyOfStatusList().stream().filter(s -> s.getLevel() == Status.ERROR).findFirst().orElse(null);
    }

    /**
     * Supplies the data for the parameterised test – mirrors the JSON specification.
     */
    private static Stream<Arguments> provideTestScenarios() {
        // Beans
        SimpleBean simpleBean = new SimpleBean();
        IntegerBean integerBean = new IntegerBean();
        CheckedExceptionBean checkedBean = new CheckedExceptionBean();
        RuntimeExceptionBean runtimeBean = new RuntimeExceptionBean();
        PrivateSetterBean privateBean = new PrivateSetterBean();
        GetterOnlyBean getterBean = new GetterOnlyBean();
        return Stream.of(// Happy‑path
        Arguments.of("Happy path – setStringValue(String)", simpleBean, "setStringValue", new Class[] { String.class }, "hello", null, false), // Checked exception
        Arguments.of("Checked exception thrown by method", checkedBean, "setStringValue", new Class[] { String.class }, "any", null, true), // Runtime exception
        Arguments.of("Runtime exception thrown by method", runtimeBean, "setStringValue", new Class[] { String.class }, "any", null, true), // IllegalArgumentException due to type mismatch
        Arguments.of("Parameter type mismatch (String → Integer)", integerBean, "setNumber", new Class[] { Integer.class }, "not-an-integer", null, true), // Null parameter – NPE before try
        Arguments.of("Null parameter causes NPE before try", simpleBean, "setStringValue", new Class[] { String.class }, null, NullPointerException.class, false), // Null method – NPE inside wrapper
        Arguments.of("Null Method reference causes NPE", simpleBean, null, null, "any", NullPointerException.class, false), // Private method – IllegalAccessException
        Arguments.of("Private method not accessible", privateBean, "setSecret", new Class[] { String.class }, "test", null, true), // Wrong arity – IllegalArgumentException
        Arguments.of("Method with zero parameters invoked with one argument", getterBean, "getStringValue", new Class[] {}, "unused", null, true), // Null target object – NPE caught and logged
        Arguments.of("Null target object in PropertySetter", null, "setStringValue", new Class[] { String.class }, "value", null, true));
    }

    /**
     * Verify that a correctly typed parameter is passed to the target method
     * and that no error is recorded.
     */
    @Test
    void invokeMethodWithSingleParameterOnThisObject_successfulInvocation() throws Exception {
        // arrange
        setter = new PropertySetter(cache, simpleBean);
        setter.setContext(context);
        Method method = SimpleBean.class.getDeclaredMethod("setStringValue", String.class);
        assertNotNull(method, "Method setStringValue(String) should exist");
        // act
        setter.invokeMethodWithSingleParameterOnThisObject(method, "hello");
        // assert
        assertEquals("hello", simpleBean.getStringValue(), "The bean's setter should have been invoked with the supplied argument");
        // no error should have been added to the context
        assertTrue(context.getStatusManager().getCopyOfStatusList().stream().noneMatch(s -> s.getLevel() == Status.ERROR), "No error status should be present after a successful invocation");
    }

    /**
     * Verify that when the underlying reflection call throws an exception,
     * {@code PropertySetter} records an error via {@code addError}.
     */
    @Test
    void invokeMethodWithSingleParameterOnThisObject_reflectionExceptionRecorded() throws Exception {
        // arrange
        setter = new PropertySetter(cache, integerBean);
        setter.setContext(context);
        Method method = IntegerBean.class.getDeclaredMethod("setNumber", Integer.class);
        assertNotNull(method, "Method setNumber(Integer) should exist");
        // deliberately pass a String – this will cause IllegalArgumentException inside Method.invoke
        String wrongParameter = "not-an-integer";
        // act
        setter.invokeMethodWithSingleParameterOnThisObject(method, wrongParameter);
        // assert – an error status must have been added
        boolean errorFound = context.getStatusManager().getCopyOfStatusList().stream().anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("Could not invoke method setNumber"));
        assertTrue(errorFound, "An error status containing the method name should be recorded");
    }

    /**
     * Happy‑path: method exists, parameter type matches, no exception is thrown.
     */
    @Test
    void invokeMethodWithSingleParameterOnThisObject_happyPath() throws Exception {
        SimpleBean bean = new SimpleBean();
        PropertySetter setter = new PropertySetter(cache, bean);
        setter.setContext(context);
        Method method = SimpleBean.class.getDeclaredMethod("setStringValue", String.class);
        setter.invokeMethodWithSingleParameterOnThisObject(method, "hello");
        assertEquals("hello", bean.getStringValue(), "The bean's field should be set to the supplied value");
        assertFalse(hasErrorContaining("Could not invoke method"), "No error should be recorded for a successful invocation");
    }

    /**
     * The target method declares a checked exception and throws it.
     * The wrapper must catch the resulting {@link InvocationTargetException},
     * log an error and not propagate the exception.
     */
    @Test
    void invokeMethodWithSingleParameterOnThisObject_checkedExceptionIsLogged() throws Exception {
        CheckedExceptionBean bean = new CheckedExceptionBean();
        PropertySetter setter = new PropertySetter(cache, bean);
        setter.setContext(context);
        Method method = CheckedExceptionBean.class.getDeclaredMethod("setStringValue", String.class);
        setter.invokeMethodWithSingleParameterOnThisObject(method, "any");
        assertTrue(hasErrorContaining("Could not invoke method setStringValue"), "An error status containing the method name must be recorded");
        Status err = getFirstError();
        assertNotNull(err, "Error status should exist");
        assertTrue(err.getThrowable() instanceof InvocationTargetException, "The throwable should be InvocationTargetException");
        assertTrue(err.getThrowable().getCause() instanceof Exception, "The cause of the InvocationTargetException should be the original checked exception");
    }

    /**
     * The target method throws a runtime exception.
     * It should be wrapped in {@link InvocationTargetException} and logged.
     */
    @Test
    void invokeMethodWithSingleParameterOnThisObject_runtimeExceptionIsLogged() throws Exception {
        RuntimeExceptionBean bean = new RuntimeExceptionBean();
        PropertySetter setter = new PropertySetter(cache, bean);
        setter.setContext(context);
        Method method = RuntimeExceptionBean.class.getDeclaredMethod("setStringValue", String.class);
        setter.invokeMethodWithSingleParameterOnThisObject(method, "any");
        assertTrue(hasErrorContaining("Could not invoke method setStringValue"), "An error status containing the method name must be recorded");
        Status err = getFirstError();
        assertNotNull(err);
        assertTrue(err.getThrowable() instanceof InvocationTargetException);
        assertTrue(err.getThrowable().getCause() instanceof IllegalStateException);
    }

    /**
     * Parameter type does not match the method signature, causing {@link IllegalArgumentException}.
     */
    @Test
    void invokeMethodWithSingleParameterOnThisObject_illegalArgumentExceptionIsLogged() throws Exception {
        IntegerBean bean = new IntegerBean();
        PropertySetter setter = new PropertySetter(cache, bean);
        setter.setContext(context);
        Method method = IntegerBean.class.getDeclaredMethod("setNumber", Integer.class);
        // deliberately pass a String – Method.invoke will throw IllegalArgumentException
        setter.invokeMethodWithSingleParameterOnThisObject(method, "not-an-integer");
        assertTrue(hasErrorContaining("Could not invoke method setNumber"), "Error status should mention the method name");
        Status err = getFirstError();
        assertNotNull(err);
        assertTrue(err.getThrowable() instanceof IllegalArgumentException);
        assertNull(bean.getNumber(), "Bean state must remain unchanged");
    }

    /**
     * Passing {@code null} as the parameter triggers a {@link NullPointerException}
     * before the try‑block (because of {@code parameter.getClass()}).
     */
    @Test
    void invokeMethodWithSingleParameterOnThisObject_nullParameterPropagatesNPE() throws Exception {
        SimpleBean bean = new SimpleBean();
        PropertySetter setter = new PropertySetter(cache, bean);
        setter.setContext(context);
        Method method = SimpleBean.class.getDeclaredMethod("setStringValue", String.class);
        // Expect NPE from parameter.getClass()
        assertThrows(NullPointerException.class, () -> setter.invokeMethodWithSingleParameterOnThisObject(method, null), "Null parameter should cause NullPointerException before error handling");
        // No error status should have been added
        assertFalse(hasErrorContaining("Could not invoke method"), "No error status should be recorded when NPE occurs before the try block");
    }

    /**
     * Passing {@code null} as the {@link Method} reference.
     * The NPE occurs inside the try‑block and the catch block attempts
     * {@code method.getName()}, causing a second NPE which propagates outward.
     */
    @Test
    void invokeMethodWithSingleParameterOnThisObject_nullMethodPropagatesNPE() {
        SimpleBean bean = new SimpleBean();
        PropertySetter setter = new PropertySetter(cache, bean);
        setter.setContext(context);
        // The call should throw NPE; we do not expect any status entry.
        assertThrows(NullPointerException.class, () -> setter.invokeMethodWithSingleParameterOnThisObject(null, "any"), "Null method reference should result in NullPointerException");
        assertFalse(hasErrorContaining("Could not invoke method"), "No error status should be recorded when method is null");
    }

    /**
     * Private method – not accessible – leads to {@link IllegalAccessException}.
     */
    @Test
    void invokeMethodWithSingleParameterOnThisObject_privateMethodIsLogged() throws Exception {
        PrivateSetterBean bean = new PrivateSetterBean();
        PropertySetter setter = new PropertySetter(cache, bean);
        setter.setContext(context);
        Method method = PrivateSetterBean.class.getDeclaredMethod("setSecret", String.class);
        // Do NOT call setAccessible(true); we want the illegal access case.
        setter.invokeMethodWithSingleParameterOnThisObject(method, "test");
        assertTrue(hasErrorContaining("Could not invoke method setSecret"), "Error status should contain the private method name");
        Status err = getFirstError();
        assertNotNull(err);
        assertTrue(err.getThrowable() instanceof IllegalAccessException);
        assertNull(bean.getSecret(), "Bean state must remain unchanged");
    }

    /**
     * Method expects zero arguments but we supply one – {@link IllegalArgumentException}.
     */
    @Test
    void invokeMethodWithSingleParameterOnThisObject_wrongArityIsLogged() throws Exception {
        GetterOnlyBean bean = new GetterOnlyBean();
        PropertySetter setter = new PropertySetter(cache, bean);
        setter.setContext(context);
        Method method = GetterOnlyBean.class.getDeclaredMethod("getStringValue");
        setter.invokeMethodWithSingleParameterOnThisObject(method, "unused");
        assertTrue(hasErrorContaining("Could not invoke method getStringValue"), "Error status should mention the method with wrong arity");
        Status err = getFirstError();
        assertNotNull(err);
        assertTrue(err.getThrowable() instanceof IllegalArgumentException);
    }

    /**
     * The {@code PropertySetter} is constructed with a {@code null} target object.
     * The reflective call throws {@link NullPointerException}, which is caught and logged.
     */
    @Test
    void invokeMethodWithSingleParameterOnThisObject_nullTargetObjectIsLogged() throws Exception {
        // Construct PropertySetter with a null target object.
        PropertySetter setter = new PropertySetter(cache, null);
        setter.setContext(context);
        Method method = SimpleBean.class.getDeclaredMethod("setStringValue", String.class);
        setter.invokeMethodWithSingleParameterOnThisObject(method, "value");
        assertTrue(hasErrorContaining("Could not invoke method setStringValue"), "Error status should be recorded when target object is null");
        Status err = getFirstError();
        assertNotNull(err);
        assertTrue(err.getThrowable() instanceof NullPointerException);
    }

    /**
     * Parameterised version that iterates over the JSON‑derived test matrix.
     * Each row supplies the bean class, method name, argument, and the expected
     * type of throwable (or null for the happy‑path).
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideTestScenarios")
    void invokeMethodWithSingleParameterOnThisObject_parameterised(String description, Object beanInstance, String methodName, Class<?>[] paramTypes, Object argument, Class<? extends Throwable> expectedThrowable, boolean expectErrorStatus) throws Exception {
        PropertySetter setter = new PropertySetter(cache, beanInstance);
        setter.setContext(context);
        Method method = (methodName == null) ? null : beanInstance.getClass().getDeclaredMethod(methodName, paramTypes);
        if (expectedThrowable != null) {
            // We expect an exception to be thrown from the wrapper itself (e.g., NPE before try)
            Throwable thrown = assertThrows(expectedThrowable, () -> setter.invokeMethodWithSingleParameterOnThisObject(method, argument));
            // For NPE cases we do not expect any error status unless the test explicitly says so
            if (expectErrorStatus) {
                assertTrue(hasErrorContaining("Could not invoke method"), "An error status should have been recorded");
            } else {
                assertFalse(hasErrorContaining("Could not invoke method"), "No error status should be recorded");
            }
        } else {
            // Happy‑path: no exception, no error status
            assertDoesNotThrow(() -> setter.invokeMethodWithSingleParameterOnThisObject(method, argument));
            assertFalse(hasErrorContaining("Could not invoke method"));
        }
    }
}
