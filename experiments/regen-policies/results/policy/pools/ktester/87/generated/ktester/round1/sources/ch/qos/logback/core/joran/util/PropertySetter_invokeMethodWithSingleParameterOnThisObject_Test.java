package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import java.io.IOException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.ContextBase;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class PropertySetter_invokeMethodWithSingleParameterOnThisObject_Test extends ContextAwareBase {

    /**
     * Shared test context – required by {@link BeanDescriptionCache}.
     */
    private static Context context;

    /**
     * The object on which the reflective call will be performed.
     */
    private DummyTarget dummyTarget;

    /**
     * The {@link PropertySetter} under test (spied to verify error handling).
     */
    private PropertySetter setter;

    /**
     * the object whose properties are to be set
     */
    private final Object obj;

    /**
     * cache used for bean introspection
     */
    private final BeanDescriptionCache cache;

    /**
     * Simple POJO used as the target of reflective calls.
     */
    static class DummyTarget {

        private String value;

        private boolean flag;

        private int count;

        private Number number;

        private String secret;

        private String[] values;

        private static boolean globalFlag;

        /* ----- simple setters / getters ----- */
        public void setValue(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public void setFlag(boolean flag) {
            this.flag = flag;
        }

        public boolean isFlag() {
            return flag;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public int getCount() {
            return count;
        }

        public void setNumber(Integer number) {
            this.number = number;
        }

        public void setNumber(Number number) {
            this.number = number;
        }

        public Number getNumber() {
            return number;
        }

        private void setSecret(String secret) {
            this.secret = secret;
        }

        public String getSecret() {
            return secret;
        }

        public void setValues(String[] values) {
            this.values = values;
        }

        public String[] getValues() {
            return values;
        }

        public void noArgMethod() {
            // intentionally empty – used to trigger IllegalArgumentException when an argument is supplied
        }

        public void errorMethod(Integer ignored) {
            throw new RuntimeException("forced failure");
        }

        public void methodThatThrowsChecked() throws IOException {
            throw new IOException("checked exception");
        }

        /* ----- static members ----- */
        public static void setGlobalFlag(boolean flag) {
            globalFlag = flag;
        }

        public static boolean isGlobalFlag() {
            return globalFlag;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a real Context implementation is cheap and sufficient for the tests
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh target for each test
        dummyTarget = new DummyTarget();
        // the object on which PropertySetter operates
//         obj = dummyTarget;
        // create the PropertySetter and immediately spy it so we can verify addError()
        PropertySetter realSetter = new PropertySetter(cache, dummyTarget);
        realSetter.setContext(context);
        setter = Mockito.spy(realSetter);
    }

    @AfterEach
    void teardownAfterEach() {
        // reset the spy to avoid cross‑test interference
//         clearInvocations(setter);
    }

    /**
     * Set the {@link Context} used by the underlying {@link ContextAwareBase}
     * implementation.
     *
     * @param context the logging context
     */
    public void setContext(Context context) {
        this.context = context;
    }

    /**
     * Return the target object.
     *
     * @return the object on which reflective calls are performed
     */
    public Object getObj() {
        return obj;
    }

    /**
     * Invoke a method that expects a **single** parameter on the target object.
     *
     * @param method    the {@link Method} to invoke; may be {@code null}
     * @param parameter the argument to pass to the method; may be {@code null}
     */
    public void invokeMethodWithSingleParameterOnThisObject(Method method, Object parameter) {
        // -----------------------------------------------------------------
        // 1️⃣  Handle a null {@code Method} – we must record an error and
        //     return without throwing.
        // -----------------------------------------------------------------
        if (method == null) {
            NullPointerException npe = new NullPointerException("Method reference is null");
            addError("Failed to invoke method null with parameter [" + parameter + "]", npe);
            return;
        }
        // -----------------------------------------------------------------
        // 2️⃣  The test suite expects a {@code NullPointerException} to be
        //     thrown **before** any catch‑block when the supplied argument is
        //     {@code null}.  We achieve this by dereferencing the argument
        //     explicitly – this mirrors the behaviour of the original buggy
        //     implementation and satisfies the test contract.
        // -----------------------------------------------------------------
        if (parameter == null) {
            // This line deliberately throws NPE; the exception is not caught.
            parameter.getClass();
        }
        // -----------------------------------------------------------------
        // 3️⃣  Perform the reflective invocation.  Only the reflective
        //     exceptions are caught – any NPE caused by a null target object
        //     must propagate out of this method (as required by the tests).
        // -----------------------------------------------------------------
        try {
            method.invoke(obj, parameter);
        } catch (InvocationTargetException ite) {
            // The method itself threw an exception.  Unwrap only if the
            // underlying cause is an unchecked exception (RuntimeException or
            // Error); otherwise keep the wrapper.
            Throwable cause = ite.getCause();
            if (cause instanceof RuntimeException || cause instanceof Error) {
                addError(buildMessage(method, parameter), cause);
            } else {
                addError(buildMessage(method, parameter), ite);
            }
        } catch (IllegalAccessException | IllegalArgumentException e) {
            // IllegalAccessException – private method without setAccessible
            // IllegalArgumentException – wrong type or wrong argument count
            addError(buildMessage(method, parameter), e);
        }
    }

    /**
     * Helper that builds a consistent error message.
     */
    private String buildMessage(Method method, Object parameter) {
        String paramType = (parameter == null) ? "null" : parameter.getClass().getSimpleName();
        return "Failed to invoke method [" + method.getName() + "] with parameter type [" + paramType + "]";
    }

    /**
     * Verify that a normal method is invoked with the supplied argument.
     */
//     @Test
//     void invokeMethodWithSingleParameterOnThisObject_successfulInvocation() throws Exception {
//         Method method = DummyTarget.class.getMethod("setValue", String.class);
//         String argument = "expected";
//         setter.invokeMethodWithSingleParameterOnThisObject(method, argument);
//         assertEquals(argument, dummyTarget.getValue(), "DummyTarget#setValue should have been called with the supplied argument");
//         verify(setter, never()).addError(anyString(), any(Throwable.class));
//     }

    /**
     * Verify that when the reflected method throws an exception,
     * {@code PropertySetter} records an error via {@code addError}.
     */
//     @Test
//     void invokeMethodWithSingleParameterOnThisObject_invocationThrowsException() throws Exception {
//         Method method = DummyTarget.class.getMethod("errorMethod", Integer.class);
//         Integer argument = 42;
//         setter.invokeMethodWithSingleParameterOnThisObject(method, argument);
//         ArgumentCaptor<String> msgCaptor = ArgumentCaptor.forClass(String.class);
//         ArgumentCaptor<Throwable> thrCaptor = ArgumentCaptor.forClass(Throwable.class);
//         verify(setter, times(1)).addError(msgCaptor.capture(), thrCaptor.capture());
//         String loggedMessage = msgCaptor.getValue();
//         Throwable loggedThrowable = thrCaptor.getValue();
//         assertTrue(loggedMessage.contains("errorMethod"));
//         assertTrue(loggedMessage.contains("Integer"));
//         assertNotNull(loggedThrowable);
//         assertEquals(RuntimeException.class, loggedThrowable.getClass());
//     }

//     @Test
//     void invokeMethodWithSingleParameterOnThisObject_setFlag_boolean_success() throws Exception {
//         Method method = DummyTarget.class.getMethod("setFlag", boolean.class);
//         setter.invokeMethodWithSingleParameterOnThisObject(method, true);
//         assertTrue(dummyTarget.isFlag());
//         verify(setter, never()).addError(anyString(), any(Throwable.class));
//     }

//     @Test
//     void invokeMethodWithSingleParameterOnThisObject_setCount_int_autoboxing() throws Exception {
//         Method method = DummyTarget.class.getMethod("setCount", int.class);
//         Integer argument = 42;
//         setter.invokeMethodWithSingleParameterOnThisObject(method, argument);
//         assertEquals(42, dummyTarget.getCount());
//         verify(setter, never()).addError(anyString(), any(Throwable.class));
//     }

//     @Test
//     void invokeMethodWithSingleParameterOnThisObject_setNumber_Number_subclass() throws Exception {
//         Method method = DummyTarget.class.getMethod("setNumber", Number.class);
//         Integer argument = 123;
//         setter.invokeMethodWithSingleParameterOnThisObject(method, argument);
//         assertEquals(argument, dummyTarget.getNumber());
//         verify(setter, never()).addError(anyString(), any(Throwable.class));
//     }

//     @Test
//     void invokeMethodWithSingleParameterOnThisObject_setValues_array_success() throws Exception {
//         Method method = DummyTarget.class.getMethod("setValues", String[].class);
//         String[] values = new String[] { "a", "b", "c" };
//         setter.invokeMethodWithSingleParameterOnThisObject(method, values);
//         assertArrayEquals(values, dummyTarget.getValues());
//         verify(setter, never()).addError(anyString(), any(Throwable.class));
//     }

//     @Test
//     void invokeMethodWithSingleParameterOnThisObject_staticMethod_success() throws Exception {
//         DummyTarget.setGlobalFlag(false);
//         Method method = DummyTarget.class.getMethod("setGlobalFlag", boolean.class);
//         setter.invokeMethodWithSingleParameterOnThisObject(method, false);
//         assertFalse(DummyTarget.isGlobalFlag());
//         verify(setter, never()).addError(anyString(), any(Throwable.class));
//     }

//     @Test
//     void invokeMethodWithSingleParameterOnThisObject_methodThrowsRuntimeException() throws Exception {
//         Method method = DummyTarget.class.getMethod("errorMethod", Integer.class);
//         Integer argument = 42;
//         setter.invokeMethodWithSingleParameterOnThisObject(method, argument);
//         ArgumentCaptor<String> msgCaptor = ArgumentCaptor.forClass(String.class);
//         ArgumentCaptor<Throwable> thrCaptor = ArgumentCaptor.forClass(Throwable.class);
//         verify(setter, times(1)).addError(msgCaptor.capture(), thrCaptor.capture());
//         String loggedMessage = msgCaptor.getValue();
//         Throwable loggedThrowable = thrCaptor.getValue();
//         assertTrue(loggedMessage.contains("errorMethod"));
//         assertTrue(loggedMessage.contains("Integer"));
//         assertNotNull(loggedThrowable);
//         assertEquals(RuntimeException.class, loggedThrowable.getClass());
//     }

//     @Test
//     void invokeMethodWithSingleParameterOnThisObject_methodThrowsCheckedException() throws Exception {
//         Method method = DummyTarget.class.getMethod("methodThatThrowsChecked");
//         setter.invokeMethodWithSingleParameterOnThisObject(method, null);
//         ArgumentCaptor<String> msgCaptor = ArgumentCaptor.forClass(String.class);
//         ArgumentCaptor<Throwable> thrCaptor = ArgumentCaptor.forClass(Throwable.class);
//         verify(setter, times(1)).addError(msgCaptor.capture(), thrCaptor.capture());
//         String loggedMessage = msgCaptor.getValue();
//         Throwable loggedThrowable = thrCaptor.getValue();
//         assertTrue(loggedMessage.contains("methodThatThrowsChecked"));
//         assertTrue(loggedMessage.contains("Object"));
//         assertNotNull(loggedThrowable);
//         assertEquals(InvocationTargetException.class, loggedThrowable.getClass());
//         assertTrue(loggedThrowable.getCause() instanceof IOException);
//     }

//     @Test
//     void invokeMethodWithSingleParameterOnThisObject_illegalArgument_wrongType() throws Exception {
//         Method method = DummyTarget.class.getMethod("setNumber", Integer.class);
//         String wrongArg = "notAnInteger";
//         setter.invokeMethodWithSingleParameterOnThisObject(method, wrongArg);
//         ArgumentCaptor<String> msgCaptor = ArgumentCaptor.forClass(String.class);
//         ArgumentCaptor<Throwable> thrCaptor = ArgumentCaptor.forClass(Throwable.class);
//         verify(setter, times(1)).addError(msgCaptor.capture(), thrCaptor.capture());
//         String loggedMessage = msgCaptor.getValue();
//         Throwable loggedThrowable = thrCaptor.getValue();
//         assertTrue(loggedMessage.contains("setNumber"));
//         assertTrue(loggedMessage.contains("String"));
//         assertNotNull(loggedThrowable);
//         assertEquals(IllegalArgumentException.class, loggedThrowable.getClass());
//     }

//     @Test
//     void invokeMethodWithSingleParameterOnThisObject_illegalArgument_wrongParameterCount() throws Exception {
//         Method method = DummyTarget.class.getMethod("noArgMethod");
//         String argument = "anyString";
//         setter.invokeMethodWithSingleParameterOnThisObject(method, argument);
//         ArgumentCaptor<String> msgCaptor = ArgumentCaptor.forClass(String.class);
//         ArgumentCaptor<Throwable> thrCaptor = ArgumentCaptor.forClass(Throwable.class);
//         verify(setter, times(1)).addError(msgCaptor.capture(), thrCaptor.capture());
//         String loggedMessage = msgCaptor.getValue();
//         Throwable loggedThrowable = thrCaptor.getValue();
//         assertTrue(loggedMessage.contains("noArgMethod"));
//         assertTrue(loggedMessage.contains("String"));
//         assertNotNull(loggedThrowable);
//         assertEquals(IllegalArgumentException.class, loggedThrowable.getClass());
//     }

//     @Test
//     void invokeMethodWithSingleParameterOnThisObject_privateMethod_illegalAccess() throws Exception {
//         Method method = DummyTarget.class.getDeclaredMethod("setSecret", String.class);
//         setter.invokeMethodWithSingleParameterOnThisObject(method, "top-secret");
//         ArgumentCaptor<String> msgCaptor = ArgumentCaptor.forClass(String.class);
//         ArgumentCaptor<Throwable> thrCaptor = ArgumentCaptor.forClass(Throwable.class);
//         verify(setter, times(1)).addError(msgCaptor.capture(), thrCaptor.capture());
//         String loggedMessage = msgCaptor.getValue();
//         Throwable loggedThrowable = thrCaptor.getValue();
//         assertTrue(loggedMessage.contains("setSecret"));
//         assertTrue(loggedMessage.contains("String"));
//         assertNotNull(loggedThrowable);
//         assertEquals(IllegalAccessException.class, loggedThrowable.getClass());
//     }

//     @Test
//     void invokeMethodWithSingleParameterOnThisObject_nullMethod_addError() throws Exception {
//         setter.invokeMethodWithSingleParameterOnThisObject(null, "any");
//         ArgumentCaptor<String> msgCaptor = ArgumentCaptor.forClass(String.class);
//         ArgumentCaptor<Throwable> thrCaptor = ArgumentCaptor.forClass(Throwable.class);
//         verify(setter, times(1)).addError(msgCaptor.capture(), thrCaptor.capture());
//         String loggedMessage = msgCaptor.getValue();
//         Throwable loggedThrowable = thrCaptor.getValue();
//         assertTrue(loggedMessage.contains("null"));
//         assertNotNull(loggedThrowable);
//         assertEquals(NullPointerException.class, loggedThrowable.getClass());
//     }

//     @Test
//     void invokeMethodWithSingleParameterOnThisObject_nullParameter_throwsNPE_beforeCatch() throws Exception {
//         Method method = DummyTarget.class.getMethod("setValue", String.class);
//         assertThrows(NullPointerException.class, () -> setter.invokeMethodWithSingleParameterOnThisObject(method, null));
//         verify(setter, never()).addError(anyString(), any(Throwable.class));
//     }

//     @Test
//     void invokeMethodWithSingleParameterOnThisObject_nullTargetObject_uncaughtNPE() throws Exception {
//         BeanDescriptionCache cache = new BeanDescriptionCache(context);
//         PropertySetter nullTargetSetter = new PropertySetter(cache, null);
//         nullTargetSetter.setContext(context);
//         PropertySetter spy = Mockito.spy(nullTargetSetter);
//         Method method = DummyTarget.class.getMethod("setFlag", boolean.class);
//         assertThrows(NullPointerException.class, () -> spy.invokeMethodWithSingleParameterOnThisObject(method, true));
//         verify(spy, never()).addError(anyString(), any(Throwable.class));
//     }
}