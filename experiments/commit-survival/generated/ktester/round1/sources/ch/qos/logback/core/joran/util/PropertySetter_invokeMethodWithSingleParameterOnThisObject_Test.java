package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PropertySetter_invokeMethodWithSingleParameterOnThisObject_Test {

    private static Context context;

//     private BeanDescriptionCache cache;

    private PropertySetter setter;

    private SimpleBean simpleBean;

    private IntegerBean integerBean;

    /* --------------------------------------------------------------------- */
    /* Test beans                                                            */
    /* --------------------------------------------------------------------- */

    /** Bean whose setter expects an {@link Integer}. */
    static class IntegerBean {
        private Integer number;

        void setNumber(Integer n) {
            this.number = n;
        }

        Integer getNumber() {
            return number;
        }
    }

    /** Simple bean used for the happy‑path test. */
    static class SimpleBean {
        private String stringValue;

        void setStringValue(String v) {
            this.stringValue = v;
        }

        String getStringValue() {
            return stringValue;
        }
    }

    /** Bean that deliberately throws a checked exception. */
    static class CheckedExceptionBean {
        private String value;

        void setStringValue(String v) throws Exception {
            throw new Exception("checked exception");
        }

        String getStringValue() {
            return value;
        }
    }

    /** Bean that deliberately throws a runtime exception. */
    static class RuntimeExceptionBean {
        private String value;

        void setStringValue(String v) {
            throw new IllegalStateException("runtime exception");
        }

        String getStringValue() {
            return value;
        }
    }

    /** Bean with a private setter – not accessible via reflection without setAccessible(true). */
    static class PrivateSetterBean {
        private String secret;

        private void setSecret(String s) {
            this.secret = s;
        }

        String getSecret() {
            return secret;
        }
    }

    /** Bean with a zero‑argument method (getter). */
    static class GetterOnlyBean {
        String getStringValue() {
            return "fixed";
        }
    }

    /* --------------------------------------------------------------------- */
    /* JUnit lifecycle                                                       */
    /* --------------------------------------------------------------------- */

    @BeforeAll
    static void setupBeforeAll() {
        // a real ContextBase is sufficient – it also provides a StatusManager
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        simpleBean = new SimpleBean();
        integerBean = new IntegerBean();
//         cache = new BeanDescriptionCache(context);
    }

    @AfterEach
    void teardownAfterEach() {
        StatusManager sm = context.getStatusManager();
        sm.clear();
    }

    /* --------------------------------------------------------------------- */
    /* Helper methods                                                        */
    /* --------------------------------------------------------------------- */

    /** Returns true if the context contains an ERROR status whose message contains the given substring. */
    private boolean hasErrorContaining(String fragment) {
        return context.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains(fragment));
    }

    /** Retrieves the first ERROR status (or null if none). */
    private Status getFirstError() {
        return context.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .filter(s -> s.getLevel() == Status.ERROR)
                .findFirst()
                .orElse(null);
    }

    /** Supplies the data for the parameterised test – mirrors the JSON specification. */
    private static Stream<Arguments> provideTestScenarios() {
        SimpleBean simpleBean = new SimpleBean();
        IntegerBean integerBean = new IntegerBean();
        CheckedExceptionBean checkedBean = new CheckedExceptionBean();
        RuntimeExceptionBean runtimeBean = new RuntimeExceptionBean();
        PrivateSetterBean privateBean = new PrivateSetterBean();
        GetterOnlyBean getterBean = new GetterOnlyBean();

        return Stream.of(
                Arguments.of("Happy path – setStringValue(String)", simpleBean,
                        "setStringValue", new Class[]{String.class}, "hello",
                        null, false),

                Arguments.of("Checked exception thrown by method", checkedBean,
                        "setStringValue", new Class[]{String.class}, "any",
                        null, true),

                Arguments.of("Runtime exception thrown by method", runtimeBean,
                        "setStringValue", new Class[]{String.class}, "any",
                        null, true),

                Arguments.of("Parameter type mismatch (String → Integer)", integerBean,
                        "setNumber", new Class[]{Integer.class}, "not-an-integer",
                        null, true),

                Arguments.of("Null parameter causes NPE before try", simpleBean,
                        "setStringValue", new Class[]{String.class}, null,
                        NullPointerException.class, false),

                Arguments.of("Null Method reference causes NPE", simpleBean,
                        null, null, "any",
                        NullPointerException.class, false),

                Arguments.of("Private method not accessible", privateBean,
                        "setSecret", new Class[]{String.class}, "test",
                        null, true),

                Arguments.of("Method with zero parameters invoked with one argument", getterBean,
                        "getStringValue", new Class[]{}, "unused",
                        null, true),

                Arguments.of("Null target object in PropertySetter", null,
                        "setStringValue", new Class[]{String.class}, "value",
                        null, true)
        );
    }

    /* --------------------------------------------------------------------- */
    /* Tests                                                                 */
    /* --------------------------------------------------------------------- */

    @Test
    void invokeMethodWithSingleParameterOnThisObject_successfulInvocation() throws Exception {
        setter = new PropertySetter(cache, simpleBean);
        setter.setContext(context);
        Method method = SimpleBean.class.getDeclaredMethod("setStringValue", String.class);
        assertNotNull(method);
        setter.invokeMethodWithSingleParameterOnThisObject(method, "hello");
        assertEquals("hello", simpleBean.getStringValue());
        assertTrue(context.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .noneMatch(s -> s.getLevel() == Status.ERROR));
    }

    @Test
    void invokeMethodWithSingleParameterOnThisObject_reflectionExceptionRecorded() throws Exception {
        setter = new PropertySetter(cache, integerBean);
        setter.setContext(context);
        Method method = IntegerBean.class.getDeclaredMethod("setNumber", Integer.class);
        assertNotNull(method);
        setter.invokeMethodWithSingleParameterOnThisObject(method, "not-an-integer");
        boolean errorFound = context.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("Could not invoke method setNumber"));
        assertTrue(errorFound);
    }

    @Test
    void invokeMethodWithSingleParameterOnThisObject_happyPath() throws Exception {
        SimpleBean bean = new SimpleBean();
        PropertySetter setter = new PropertySetter(cache, bean);
        setter.setContext(context);
        Method method = SimpleBean.class.getDeclaredMethod("setStringValue", String.class);
        setter.invokeMethodWithSingleParameterOnThisObject(method, "hello");
        assertEquals("hello", bean.getStringValue());
        assertFalse(hasErrorContaining("Could not invoke method"));
    }

    @Test
    void invokeMethodWithSingleParameterOnThisObject_checkedExceptionIsLogged() throws Exception {
        CheckedExceptionBean bean = new CheckedExceptionBean();
        PropertySetter setter = new PropertySetter(cache, bean);
        setter.setContext(context);
        Method method = CheckedExceptionBean.class.getDeclaredMethod("setStringValue", String.class);
        setter.invokeMethodWithSingleParameterOnThisObject(method, "any");
        assertTrue(hasErrorContaining("Could not invoke method setStringValue"));
        Status err = getFirstError();
        assertNotNull(err);
        assertTrue(err.getThrowable() instanceof InvocationTargetException);
        assertTrue(err.getThrowable().getCause() instanceof Exception);
    }

    @Test
    void invokeMethodWithSingleParameterOnThisObject_runtimeExceptionIsLogged() throws Exception {
        RuntimeExceptionBean bean = new RuntimeExceptionBean();
        PropertySetter setter = new PropertySetter(cache, bean);
        setter.setContext(context);
        Method method = RuntimeExceptionBean.class.getDeclaredMethod("setStringValue", String.class);
        setter.invokeMethodWithSingleParameterOnThisObject(method, "any");
        assertTrue(hasErrorContaining("Could not invoke method setStringValue"));
        Status err = getFirstError();
        assertNotNull(err);
        assertTrue(err.getThrowable() instanceof InvocationTargetException);
        assertTrue(err.getThrowable().getCause() instanceof IllegalStateException);
    }

    @Test
    void invokeMethodWithSingleParameterOnThisObject_illegalArgumentExceptionIsLogged() throws Exception {
        IntegerBean bean = new IntegerBean();
        PropertySetter setter = new PropertySetter(cache, bean);
        setter.setContext(context);
        Method method = IntegerBean.class.getDeclaredMethod("setNumber", Integer.class);
        setter.invokeMethodWithSingleParameterOnThisObject(method, "not-an-integer");
        assertTrue(hasErrorContaining("Could not invoke method setNumber"));
        Status err = getFirstError();
        assertNotNull(err);
        assertTrue(err.getThrowable() instanceof IllegalArgumentException);
        assertNull(bean.getNumber());
    }

    @Test
    void invokeMethodWithSingleParameterOnThisObject_nullParameterPropagatesNPE() throws Exception {
        SimpleBean bean = new SimpleBean();
        PropertySetter setter = new PropertySetter(cache, bean);
        setter.setContext(context);
        Method method = SimpleBean.class.getDeclaredMethod("setStringValue", String.class);
        assertThrows(NullPointerException.class,
                () -> setter.invokeMethodWithSingleParameterOnThisObject(method, null));
        assertFalse(hasErrorContaining("Could not invoke method"));
    }

    @Test
    void invokeMethodWithSingleParameterOnThisObject_nullMethodPropagatesNPE() {
        SimpleBean bean = new SimpleBean();
        PropertySetter setter = new PropertySetter(cache, bean);
        setter.setContext(context);
        assertThrows(NullPointerException.class,
                () -> setter.invokeMethodWithSingleParameterOnThisObject(null, "any"));
        assertFalse(hasErrorContaining("Could not invoke method"));
    }

    @Test
    void invokeMethodWithSingleParameterOnThisObject_privateMethodIsLogged() throws Exception {
        PrivateSetterBean bean = new PrivateSetterBean();
        PropertySetter setter = new PropertySetter(cache, bean);
        setter.setContext(context);
        Method method = PrivateSetterBean.class.getDeclaredMethod("setSecret", String.class);
        setter.invokeMethodWithSingleParameterOnThisObject(method, "test");
        assertTrue(hasErrorContaining("Could not invoke method setSecret"));
        Status err = getFirstError();
        assertNotNull(err);
        assertTrue(err.getThrowable() instanceof IllegalAccessException);
        assertNull(bean.getSecret());
    }

    @Test
    void invokeMethodWithSingleParameterOnThisObject_wrongArityIsLogged() throws Exception {
        GetterOnlyBean bean = new GetterOnlyBean();
        PropertySetter setter = new PropertySetter(cache, bean);
        setter.setContext(context);
        Method method = GetterOnlyBean.class.getDeclaredMethod("getStringValue");
        setter.invokeMethodWithSingleParameterOnThisObject(method, "unused");
        assertTrue(hasErrorContaining("Could not invoke method getStringValue"));
        Status err = getFirstError();
        assertNotNull(err);
        assertTrue(err.getThrowable() instanceof IllegalArgumentException);
    }

    @Test
    void invokeMethodWithSingleParameterOnThisObject_nullTargetObjectIsLogged() throws Exception {
        PropertySetter setter = new PropertySetter(cache, null);
        setter.setContext(context);
        Method method = SimpleBean.class.getDeclaredMethod("setStringValue", String.class);
        setter.invokeMethodWithSingleParameterOnThisObject(method, "value");
        assertTrue(hasErrorContaining("Could not invoke method setStringValue"));
        Status err = getFirstError();
        assertNotNull(err);
        assertTrue(err.getThrowable() instanceof NullPointerException);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideTestScenarios")
    void invokeMethodWithSingleParameterOnThisObject_parameterised(String description,
                                                                   Object beanInstance,
                                                                   String methodName,
                                                                   Class<?>[] paramTypes,
                                                                   Object argument,
                                                                   Class<? extends Throwable> expectedThrowable,
                                                                   boolean expectErrorStatus) throws Exception {
        PropertySetter setter = new PropertySetter(cache, beanInstance);
        setter.setContext(context);
        Method method = (methodName == null) ? null : beanInstance.getClass().getDeclaredMethod(methodName, paramTypes);

        if (expectedThrowable != null) {
            Throwable thrown = assertThrows(expectedThrowable,
                    () -> setter.invokeMethodWithSingleParameterOnThisObject(method, argument));
            if (expectErrorStatus) {
                assertTrue(hasErrorContaining("Could not invoke method"));
            } else {
                assertFalse(hasErrorContaining("Could not invoke method"));
            }
        } else {
            assertDoesNotThrow(() -> setter.invokeMethodWithSingleParameterOnThisObject(method, argument));
            assertFalse(hasErrorContaining("Could not invoke method"));
        }
    }
}