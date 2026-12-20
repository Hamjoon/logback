package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Comparator;
import java.util.List;

// corrected import
@ExtendWith(MockitoExtension.class)
class PropertySetter_invokeMethodWithSingleParameterOnThisObject_Test {

    private static Context context;

//     private static StatusChecker statusChecker;

    private PropertySetter setter;

    private DummyTarget dummyTarget;

    /**
     * Simple POJO used as the {@code obj} argument of {@link PropertySetter}.
     * It records invocations of its methods and stores received arguments.
     */
    static class DummyTarget {

        boolean invoked = false;

        String received = null;

        // used by the original success test
        public void hello(String msg) {
            invoked = true;
            received = msg;
        }

        // setter used by the "success" JSON case
        private String value;

        public void setValue(String v) {
            this.value = v;
        }

        // setter expecting an Integer – used for illegal‑argument test
        private Integer intValue;

        public void setIntValue(Integer v) {
            this.intValue = v;
        }

        // method that deliberately throws a RuntimeException – used for
        // InvocationTargetException test
        public void throwingSetter(String s) {
            throw new RuntimeException("forced failure");
        }

        // private setter – used for illegal‑access test
        private void privateSetValue(String s) {
            // no‑op
        }

        // getters for verification
        String getValue() {
            return value;
        }

        Integer getIntValue() {
            return intValue;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a real Context is required because PropertySetter (via ContextAwareBase)
        // records errors in the context's StatusManager.
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        dummyTarget = new DummyTarget();
        // use a real BeanDescriptionCache – it does not affect the method under test
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        setter = new PropertySetter(cache, dummyTarget);
        setter.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear the status manager by creating a fresh Context for the next test
        // (Logback's StatusManager does not provide a clear method)
        context = new ContextBase();
    }

    /**
     * Helper that extracts the highest‑level status from the current context.
     */
    private static Status getHighestLevelStatus() {
        List<Status> list = context.getStatusManager().getCopyOfStatusList();
        if (list.isEmpty()) {
            return null;
        }
        return list.stream().max(Comparator.comparingInt(Status::getLevel)).orElse(null);
    }

    @Test
    void invokeMethodWithSingleParameterOnThisObject_success() throws Exception {
        Method method = DummyTarget.class.getMethod("hello", String.class);
        setter.invokeMethodWithSingleParameterOnThisObject(method, "test‑msg");
        assertTrue(dummyTarget.invoked, "The target method should have been invoked");
        assertEquals("test‑msg", dummyTarget.received, "The argument should be passed unchanged");
    }

    @Test
    void invokeMethodWithSingleParameterOnThisObject_reflectionException_isLogged() throws Exception {
        Method mockMethod = mock(Method.class);
        when(mockMethod.getName()).thenReturn("brokenMethod");
        when(mockMethod.invoke(any(), any())).thenThrow(new InvocationTargetException(new IllegalArgumentException("forced failure")));
        Object param = new Object();
        setter.invokeMethodWithSingleParameterOnThisObject(mockMethod, param);
        Status errorStatus = getHighestLevelStatus();
        assertNotNull(errorStatus, "An error status should have been recorded");
        assertEquals(Status.ERROR, errorStatus.getLevel(), "The recorded status must be of ERROR level");
        String expectedMessagePart = "Could not invoke method brokenMethod";
        assertTrue(errorStatus.getMessage().contains(expectedMessagePart), "Error message should contain the method name");
        assertTrue(errorStatus.getThrowable() instanceof InvocationTargetException, "The throwable attached to the status should be the InvocationTargetException");
    }

    @Test
    void invokeMethodWithSingleParameterOnThisObject_success_setValue() throws Exception {
        Method method = DummyTarget.class.getMethod("setValue", String.class);
        setter.invokeMethodWithSingleParameterOnThisObject(method, "testValue");
        assertEquals("testValue", dummyTarget.getValue(), "DummyTarget.value field should be set to the supplied string");
        assertNull(getHighestLevelStatus(), "No error status should be recorded for a successful invocation");
    }

    @Test
    void invokeMethodWithSingleParameterOnThisObject_nullParameter_throwsNPE() throws Exception {
        Method method = DummyTarget.class.getMethod("setValue", String.class);
        assertThrows(NullPointerException.class, () -> setter.invokeMethodWithSingleParameterOnThisObject(method, null), "Passing a null parameter should result in NullPointerException");
    }

    @Test
    void invokeMethodWithSingleParameterOnThisObject_nullMethod_throwsNPE() {
        assertThrows(NullPointerException.class, () -> setter.invokeMethodWithSingleParameterOnThisObject(null, "test"), "Passing a null Method should result in NullPointerException");
    }

    @Test
    void invokeMethodWithSingleParameterOnThisObject_illegalArgument_logsError() throws Exception {
        Method method = DummyTarget.class.getMethod("setIntValue", Integer.class);
        setter.invokeMethodWithSingleParameterOnThisObject(method, "notAnInteger");
        Status errorStatus = getHighestLevelStatus();
        assertNotNull(errorStatus, "An error status should have been recorded");
        assertEquals(Status.ERROR, errorStatus.getLevel(), "Error status must be of ERROR level");
        assertTrue(errorStatus.getMessage().contains("Could not invoke method setIntValue"), "Error message should contain the method name");
        assertTrue(errorStatus.getThrowable() instanceof IllegalArgumentException, "Throwable should be the IllegalArgumentException thrown by reflection");
    }

    @Test
    void invokeMethodWithSingleParameterOnThisObject_invocationTargetException_logsError() throws Exception {
        Method method = DummyTarget.class.getMethod("throwingSetter", String.class);
        setter.invokeMethodWithSingleParameterOnThisObject(method, "any");
        Status errorStatus = getHighestLevelStatus();
        assertNotNull(errorStatus, "An error status should have been recorded");
        assertEquals(Status.ERROR, errorStatus.getLevel(), "Error status must be of ERROR level");
        assertTrue(errorStatus.getMessage().contains("Could not invoke method throwingSetter"), "Error message should contain the method name");
        assertTrue(errorStatus.getThrowable() instanceof InvocationTargetException, "Throwable should be InvocationTargetException");
        Throwable cause = errorStatus.getThrowable().getCause();
        assertNotNull(cause, "InvocationTargetException should have a cause");
        assertTrue(cause instanceof RuntimeException, "Underlying cause should be the RuntimeException thrown by the method");
        assertEquals("forced failure", cause.getMessage(), "Cause message should match the exception thrown by the target method");
    }

    @Test
    void invokeMethodWithSingleParameterOnThisObject_illegalAccess_logsError() throws Exception {
        Method method = DummyTarget.class.getDeclaredMethod("privateSetValue", String.class);
        // do NOT make it accessible – the invocation should fail with IllegalAccessException
        setter.invokeMethodWithSingleParameterOnThisObject(method, "test");
        Status errorStatus = getHighestLevelStatus();
        assertNotNull(errorStatus, "An error status should have been recorded");
        assertEquals(Status.ERROR, errorStatus.getLevel(), "Error status must be of ERROR level");
        assertTrue(errorStatus.getMessage().contains("Could not invoke method privateSetValue"), "Error message should contain the method name");
        assertTrue(errorStatus.getThrowable() instanceof IllegalAccessException, "Throwable should be IllegalAccessException");
    }
}