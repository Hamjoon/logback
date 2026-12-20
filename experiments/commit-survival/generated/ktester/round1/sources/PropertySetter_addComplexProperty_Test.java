package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class PropertySetter_addComplexProperty_Test {

    private static Context context;

    private static BeanDescriptionCache beanDescriptionCache;

    private static StatusChecker statusChecker;

    /* --------------------------------------------------------------------- *
     * Helper class – a very small wrapper around the StatusManager that the
     * original test suite expected to exist in the Logback test utilities.
     * --------------------------------------------------------------------- */
    static class StatusChecker {

        private final Context ctx;

        StatusChecker(Context ctx) {
            this.ctx = ctx;
        }

        List<Status> getStatusList() {
            return ctx.getStatusManager().getCopyOfStatusList();
        }
    }

    /* --------------------------------------------------------------------- *
     * Test beans
     * --------------------------------------------------------------------- */
    static class DoorHolder {

        private final List<Object> doors = new ArrayList<>();

        public void addDoor(Object door) {
            doors.add(door);
        }

        public List<Object> getDoors() {
            return doors;
        }
    }

    static class NoAdderBean {
        // intentionally empty
    }

    static class ItemHolder {

        private Object item;

        public void addItem(Object o) {
            this.item = o;
        }

        public Object getItem() {
            return item;
        }
    }

    static class SizeHolder {

        private int size;

        public void addSize(int s) {
            this.size = s;
        }

        public int getSize() {
            return size;
        }
    }

    static class PairHolder {

        public void addPair(Object a, Object b) {
            // no‑op
        }
    }

    static class FaultyHolder {

        public void addFaulty(Object o) {
            throw new RuntimeException("deliberate failure");
        }
    }

    static class SecretHolder {

        @SuppressWarnings("unused")
        private void addSecret(Object o) {
            // never reached
        }
    }

    static class NullableItemHolder {

        private Object item;

        public void addItem(Object o) {
            this.item = o;
        }

        public Object getItem() {
            return item;
        }
    }

    /**
     * Subclass exposing the otherwise non‑public helper methods so that they can be
     * stubbed with Mockito.
     */
    static class TestablePropertySetter extends PropertySetter {

        TestablePropertySetter(BeanDescriptionCache cache, Object obj) {
            super(cache, obj);
        }

        // expose the method that actually performs the reflective invocation
//         public void invokeMethodWithSingleParameterOnThisObject(Method method, Object parameter) throws IllegalAccessException {
//             // the original method in PropertySetter does not declare InvocationTargetException,
//             // so we only propagate IllegalAccessException here.
//             super.invokeMethodWithSingleParameterOnThisObject(method, parameter);
//         }

        // expose a public wrapper that mimics the private findAdderMethod logic
        public Method findAdderMethod(String name) {
            // replicate the logic used inside PropertySetter (private method)
            // look for a method named "add"+name with a single parameter
            String target = "add" + name;
            // first check declared methods (including private)
            for (Method m : getObjClass().getDeclaredMethods()) {
                if (m.getName().equals(target) && m.getParameterCount() == 1) {
                    return m;
                }
            }
            // then public methods (including inherited)
            for (Method m : getObjClass().getMethods()) {
                if (m.getName().equals(target) && m.getParameterCount() == 1) {
                    return m;
                }
            }
            return null;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
        beanDescriptionCache = new BeanDescriptionCache(context);
        statusChecker = new StatusChecker(context);
    }

    @BeforeEach
    void setupBeforeEach() {
        // clear any previous status entries before each test
        StatusManager sm = context.getStatusManager();
        sm.getCopyOfStatusList().clear();
    }

    @Test
    void addComplexPropertyShouldInvokeAdderMethodWhenPresent() {
        DoorHolder holder = new DoorHolder();
        PropertySetter setter = new PropertySetter(beanDescriptionCache, holder);
        setter.setContext(context);
        Object door = new Object();
        setter.addComplexProperty("Door", door);
        assertEquals(1, holder.getDoors().size(), "The adder method should have been invoked exactly once");
        assertSame(door, holder.getDoors().get(0), "The object passed to addComplexProperty must be stored in the bean");
        assertTrue(statusChecker.getStatusList().stream().noneMatch(s -> s.getLevel() == Status.ERROR), "No error status should be emitted when the adder method exists");
    }

    @Test
    void addComplexPropertyShouldLogErrorWhenAdderMethodIsMissing() {
        NoAdderBean bean = new NoAdderBean();
        PropertySetter setter = new PropertySetter(beanDescriptionCache, bean);
        setter.setContext(context);
        Object someObj = new Object();
        setter.addComplexProperty("Window", someObj);
        List<Status> errors = statusChecker.getStatusList().stream().filter(s -> s.getLevel() == Status.ERROR).toList();
        assertFalse(errors.isEmpty(), "An error status should be recorded");
        String expectedMessageFragment = "Could not find method [addWindow]";
        assertTrue(errors.stream().anyMatch(s -> s.getMessage().contains(expectedMessageFragment)), () -> "Error message should contain '" + expectedMessageFragment + "'");
    }

    @Test
    void addComplexProperty_AdderFoundAndSanityCheckPasses() throws Exception {
        ItemHolder holder = new ItemHolder();
        PropertySetter setter = new PropertySetter(beanDescriptionCache, holder);
        setter.setContext(context);
        Object payload = new Object();
        setter.addComplexProperty("Item", payload);
        assertSame(payload, holder.getItem(), "The adder method should have stored the supplied object");
        assertTrue(statusChecker.getStatusList().stream().noneMatch(s -> s.getLevel() == Status.ERROR), "No error should be logged when the adder works correctly");
    }

    @Test
    void addComplexProperty_AdderMethodMissingLogsError() {
        NoAdderBean bean = new NoAdderBean();
        PropertySetter setter = new PropertySetter(beanDescriptionCache, bean);
        setter.setContext(context);
        Object dummy = new Object();
        setter.addComplexProperty("Window", dummy);
        List<Status> errors = statusChecker.getStatusList().stream().filter(s -> s.getLevel() == Status.ERROR).toList();
        assertFalse(errors.isEmpty(), "An error status must be recorded");
        String expectedFragment = "Could not find method [addWindow]";
        assertTrue(errors.stream().anyMatch(s -> s.getMessage().contains(expectedFragment)), "Error message should contain the missing method name");
    }

    @Test
    void addComplexProperty_SanityCheckFails_TypeMismatch() {
        SizeHolder sizeHolder = new SizeHolder();
        PropertySetter sizeSetter = new PropertySetter(beanDescriptionCache, sizeHolder);
        sizeSetter.setContext(context);
        String wrongType = "notAnInt";
        sizeSetter.addComplexProperty("Size", wrongType);
        assertEquals(0, sizeHolder.getSize(), "The primitive adder must not have been invoked");
        assertTrue(statusChecker.getStatusList().stream().noneMatch(s -> s.getLevel() == Status.ERROR), "No error status should be logged for a sanity‑check failure");
    }

    @Test
    void addComplexProperty_PrimitiveAdder_IncompatibleObject() {
        SizeHolder holder = new SizeHolder();
        PropertySetter setter = new PropertySetter(beanDescriptionCache, holder);
        setter.setContext(context);
        Object incompatible = new Object();
        setter.addComplexProperty("Size", incompatible);
        assertEquals(0, holder.getSize(), "addSize(int) must not have been called");
        assertTrue(statusChecker.getStatusList().stream().noneMatch(s -> s.getLevel() == Status.ERROR), "No error status should be logged when sanity check fails");
    }

    @Test
    void addComplexProperty_InvocationTargetExceptionIsHandled() {
        FaultyHolder bean = new FaultyHolder();
        PropertySetter setter = new PropertySetter(beanDescriptionCache, bean);
        setter.setContext(context);
        Object payload = new Object();
        setter.addComplexProperty("Faulty", payload);
        List<Status> errors = statusChecker.getStatusList().stream().filter(s -> s.getLevel() == Status.ERROR).toList();
        assertFalse(errors.isEmpty(), "An error status must be recorded");
        assertTrue(errors.stream().anyMatch(s -> s.getMessage().contains("InvocationTargetException") || s.getMessage().contains("deliberate failure")), "Error message should mention the underlying failure");
    }

    @Test
    void addComplexProperty_NullArgumentAccepted() {
        NullableItemHolder holder = new NullableItemHolder();
        PropertySetter setter = new PropertySetter(beanDescriptionCache, holder);
        setter.setContext(context);
        setter.addComplexProperty("Item", null);
        assertNull(holder.getItem(), "The stored value should be null");
        assertTrue(statusChecker.getStatusList().stream().noneMatch(s -> s.getLevel() == Status.ERROR), "No error should be logged when null is a valid argument");
    }

    @Test
    void addComplexProperty_NullNameLogsError() {
        ItemHolder holder = new ItemHolder();
        PropertySetter setter = new PropertySetter(beanDescriptionCache, holder);
        setter.setContext(context);
        Object payload = new Object();
        setter.addComplexProperty(null, payload);
        List<Status> errors = statusChecker.getStatusList().stream().filter(s -> s.getLevel() == Status.ERROR).toList();
        assertFalse(errors.isEmpty(), "An error status must be recorded for null name");
        assertTrue(errors.stream().anyMatch(s -> s.getMessage().toLowerCase().contains("null") || s.getMessage().toLowerCase().contains("empty")), "Error message should mention that the property name is null or empty");
        assertNull(holder.getItem(), "No adder should have been invoked");
    }

    @Test
    void addComplexProperty_TwoParameterAdderRejectedBySanityCheck() {
        PairHolder bean = new PairHolder();
        PropertySetter setter = new PropertySetter(beanDescriptionCache, bean);
        setter.setContext(context);
        Object payload = new Object();
        setter.addComplexProperty("Pair", payload);
        assertTrue(statusChecker.getStatusList().stream().noneMatch(s -> s.getLevel() == Status.ERROR), "No error should be logged when sanity check fails due to wrong arity");
    }

    @Test
    void addComplexProperty_EmptyNameLogsError() {
        ItemHolder holder = new ItemHolder();
        PropertySetter setter = new PropertySetter(beanDescriptionCache, holder);
        setter.setContext(context);
        Object payload = new Object();
        setter.addComplexProperty("", payload);
        List<Status> errors = statusChecker.getStatusList().stream().filter(s -> s.getLevel() == Status.ERROR).toList();
        assertFalse(errors.isEmpty(), "An error status must be recorded for empty name");
        assertTrue(errors.stream().anyMatch(s -> s.getMessage().toLowerCase().contains("empty")), "Error message should mention that the property name is empty");
    }

//     @Test
//     void addComplexProperty_FindAdderMethodThrowsSecurityException() {
//         PropertySetter setter = new PropertySetter(beanDescriptionCache, new ItemHolder()) {
// 
//             @Override
//             protected Method findAdderMethod(String name) {
//                 throw new SecurityException("forced");
//             }
//         };
//         setter.setContext(context);
//         Object payload = new Object();
//         SecurityException thrown = assertThrows(SecurityException.class, () -> setter.addComplexProperty("Item", payload), "SecurityException should propagate out of addComplexProperty");
//         assertEquals("forced", thrown.getMessage());
//     }

//     @Test
//     void addComplexProperty_InvokeMethodThrowsIllegalAccessException() throws Exception {
//         SecretHolder bean = new SecretHolder();
//         TestablePropertySetter setter = spy(new TestablePropertySetter(beanDescriptionCache, bean));
//         setter.setContext(context);
//         Method privateMethod = SecretHolder.class.getDeclaredMethod("addSecret", Object.class);
//         doReturn(privateMethod).when(setter).findAdderMethod("Secret");
//         doThrow(new IllegalAccessException("forced IA")).when(setter).invokeMethodWithSingleParameterOnThisObject(eq(privateMethod), any());
//         setter.addComplexProperty("Secret", new Object());
//         List<Status> errors = statusChecker.getStatusList().stream().filter(s -> s.getLevel() == Status.ERROR).toList();
//         assertFalse(errors.isEmpty(), "An error status must be recorded for IllegalAccessException");
//         assertTrue(errors.stream().anyMatch(s -> s.getMessage().contains("IllegalAccessException")), "Error message should contain 'IllegalAccessException'");
//     }

//     @Test
//     void addComplexProperty_InvokeMethodThrowsIllegalArgumentException() throws Exception {
//         SizeHolder bean = new SizeHolder();
//         TestablePropertySetter setter = spy(new TestablePropertySetter(beanDescriptionCache, bean));
//         setter.setContext(context);
//         Method intMethod = SizeHolder.class.getMethod("addSize", int.class);
//         doReturn(intMethod).when(setter).findAdderMethod("Size");
//         doThrow(new IllegalArgumentException("null for primitive")).when(setter).invokeMethodWithSingleParameterOnThisObject(eq(intMethod), isNull());
//         setter.addComplexProperty("Size", null);
//         List<Status> errors = statusChecker.getStatusList().stream().filter(s -> s.getLevel() == Status.ERROR).toList();
//         assertFalse(errors.isEmpty(), "An error status must be recorded for IllegalArgumentException");
//         assertTrue(errors.stream().anyMatch(s -> s.getMessage().contains("IllegalArgumentException")), "Error message should contain 'IllegalArgumentException'");
//     }

//     @Test
//     void addComplexProperty_PrivateAdderCausesIllegalAccessException() throws Exception {
//         SecretHolder bean = new SecretHolder();
//         TestablePropertySetter setter = spy(new TestablePropertySetter(beanDescriptionCache, bean));
//         setter.setContext(context);
//         Method privateMethod = SecretHolder.class.getDeclaredMethod("addSecret", Object.class);
//         doReturn(privateMethod).when(setter).findAdderMethod("Secret");
//         // let the real invokeMethod run – it will throw IllegalAccessException
//         setter.addComplexProperty("Secret", new Object());
//         List<Status> errors = statusChecker.getStatusList().stream().filter(s -> s.getLevel() == Status.ERROR).toList();
//         assertFalse(errors.isEmpty(), "An error status must be recorded for IllegalAccessException");
//         assertTrue(errors.stream().anyMatch(s -> s.getMessage().contains("IllegalAccessException")), "Error message should contain 'IllegalAccessException'");
//     }
}