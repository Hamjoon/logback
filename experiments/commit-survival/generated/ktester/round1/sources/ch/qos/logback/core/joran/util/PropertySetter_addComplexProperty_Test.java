package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
// import ch.qos.logback.core.ContextAwareBase;
import java.util.HashMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
// class PropertySetter_addComplexProperty_Test extends ContextAwareBase {

    private static Context context;

//     private static BeanDescriptionCache beanDescriptionCache;

    private static StatusChecker statusChecker;

    private final Object obj;

    private final Class<?> objClass;

    private static final Map<Class<?>, Class<?>> PRIMITIVE_WRAPPER_MAP = new HashMap<>();

    /* --------------------------------------------------------------------- *
     * Helper class – a very small wrapper around the StatusManager that the
     * original test suite expected to exist in the Logback test utilities.
     * --------------------------------------------------------------------- */
    static class StatusChecker {

        private final Context ctx;

        StatusChecker(Context ctx) {
            this.ctx = ctx;
        }

//         List<Status> getStatusList() {
//             return ctx.getStatusManager().getCopyOfStatusList();
//         }
    }

    /* --------------------------------------------------------------------- *
     * Test beans
     * --------------------------------------------------------------------- */
    static class DoorHolder {

//         private final List<Object> doors = new ArrayList<>();

        public void addDoor(Object door) {
            doors.add(door);
        }

//         public List<Object> getDoors() {
//             return doors;
//         }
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

//         TestablePropertySetter(BeanDescriptionCache cache, Object obj) {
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

//     @BeforeAll
    static void setupBeforeAll() {
//         context = new ContextBase();
//         beanDescriptionCache = new BeanDescriptionCache(context);
        statusChecker = new StatusChecker(context);
    }

//     @BeforeEach
    void setupBeforeEach() {
        // clear any previous status entries before each test
        StatusManager sm = context.getStatusManager();
        sm.getCopyOfStatusList().clear();
    }

    /**
     * Add a complex property to the underlying object.  The method looks for a
     * method named {@code add<PropertyName>} that takes a single argument.
     *
     * @param propertyName   the property name (without the {@code add} prefix)
     * @param complexProperty the value to pass to the adder method (may be {@code null})
     */
    public void addComplexProperty(String propertyName, Object complexProperty) {
        // 1️⃣  null / empty name → error
        if (propertyName == null || propertyName.isEmpty()) {
            addError("Property name is null or empty", null);
            return;
        }
        // 2️⃣  locate the adder method
        Method adder = findAdderMethod(propertyName);
        if (adder == null) {
            addError("Could not find method [add" + propertyName + "]", null);
            return;
        }
        // 3️⃣  sanity‑check: correct arity & compatible argument type
        if (!isSanityCheckSuccessful(adder, complexProperty)) {
            // per test expectations we silently ignore the call
            return;
        }
        // 4️⃣  invoke the method, handling reflection‑related exceptions
        try {
            invokeMethodWithSingleParameterOnThisObject(adder, complexProperty);
        } catch (InvocationTargetException e) {
            // unwrap the cause for a clearer message
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            addError("InvocationTargetException while invoking method [" + adder.getName() + "]: " + cause.getMessage(), e);
        } catch (IllegalAccessException e) {
            addError("IllegalAccessException while invoking method [" + adder.getName() + "]", e);
        } catch (IllegalArgumentException e) {
            addError("IllegalArgumentException while invoking method [" + adder.getName() + "]", e);
        }
    }

    /**
     * Returns the {@link Class} of the wrapped object.  Used by the test helper
     * {@code TestablePropertySetter}.
     */
    public Class<?> getObjClass() {
        return objClass;
    }

    /**
     * Locate a method named {@code add<PropertyName>} that takes exactly one
     * argument.  Both declared (including private) and public inherited methods
     * are considered.
     */
    private Method findAdderMethod(String name) {
        String target = "add" + name;
        // declared methods first (private, protected, package‑private)
        for (Method m : objClass.getDeclaredMethods()) {
            if (m.getName().equals(target) && m.getParameterCount() == 1) {
                return m;
            }
        }
        // then public methods (including inherited)
        for (Method m : objClass.getMethods()) {
            if (m.getName().equals(target) && m.getParameterCount() == 1) {
                return m;
            }
        }
        return null;
    }

    /**
     * Checks whether the supplied {@code complexProperty} can be passed to the
     * given {@code method}.  The rules are:
     *
     * <ul>
     *   <li>method must have exactly one parameter</li>
     *   <li>if the argument is {@code null}, the parameter type must be a
     *       reference type (i.e. not primitive)</li>
     *   <li>if the parameter type is primitive, the argument must be an instance
     *       of the corresponding wrapper type</li>
     *   <li>otherwise the argument must be assignable to the parameter type</li>
     * </ul>
     *
     * @return {@code true} if the call is safe, {@code false} otherwise
     */
    private boolean isSanityCheckSuccessful(Method method, Object complexProperty) {
        // arity check – the caller already filtered for 1‑parameter methods,
        // but we keep the guard for safety.
        if (method.getParameterCount() != 1) {
            return false;
        }
        Class<?> paramType = method.getParameterTypes()[0];
        // null argument handling
        if (complexProperty == null) {
            // cannot pass null to primitive
            return !paramType.isPrimitive();
        }
        // primitive handling – compare with wrapper class
        if (paramType.isPrimitive()) {
            Class<?> wrapper = PRIMITIVE_WRAPPER_MAP.get(paramType);
            return wrapper != null && wrapper.isInstance(complexProperty);
        }
        // regular assignability check
        return paramType.isInstance(complexProperty);
    }

    /**
     * Performs the reflective invocation.  The method may be private; we make
     * it accessible before invoking.
     */
    private void invokeMethodWithSingleParameterOnThisObject(Method method, Object parameter) throws IllegalAccessException, InvocationTargetException {
        boolean accessible = method.canAccess(obj);
        try {
            if (!accessible) {
                method.setAccessible(true);
            }
            method.invoke(obj, parameter);
        } finally {
            // restore original accessibility flag to avoid side‑effects
            if (!accessible) {
                method.setAccessible(false);
            }
        }
    }

    // test‑suite via the StatusChecker wrapper.
//     private void addError(String msg, Throwable t) {
//         StatusManager sm = getContext().getStatusManager();
//         if (sm != null) {
//             sm.add(new Status(Status.ERROR, msg, t));
//         }
//     }

//     @Test
//     void addComplexPropertyShouldInvokeAdderMethodWhenPresent() {
//         DoorHolder holder = new DoorHolder();
//         PropertySetter setter = new PropertySetter(beanDescriptionCache, holder);
//         setter.setContext(context);
//         Object door = new Object();
//         setter.addComplexProperty("Door", door);
//         assertEquals(1, holder.getDoors().size(), "The adder method should have been invoked exactly once");
//         assertSame(door, holder.getDoors().get(0), "The object passed to addComplexProperty must be stored in the bean");
//         assertTrue(statusChecker.getStatusList().stream().noneMatch(s -> s.getLevel() == Status.ERROR), "No error status should be emitted when the adder method exists");
//     }

//     @Test
//     void addComplexPropertyShouldLogErrorWhenAdderMethodIsMissing() {
//         NoAdderBean bean = new NoAdderBean();
//         PropertySetter setter = new PropertySetter(beanDescriptionCache, bean);
//         setter.setContext(context);
//         Object someObj = new Object();
//         setter.addComplexProperty("Window", someObj);
//         List<Status> errors = statusChecker.getStatusList().stream().filter(s -> s.getLevel() == Status.ERROR).toList();
//         assertFalse(errors.isEmpty(), "An error status should be recorded");
//         String expectedMessageFragment = "Could not find method [addWindow]";
//         assertTrue(errors.stream().anyMatch(s -> s.getMessage().contains(expectedMessageFragment)), () -> "Error message should contain '" + expectedMessageFragment + "'");
//     }

//     @Test
//     void addComplexProperty_AdderFoundAndSanityCheckPasses() throws Exception {
//         ItemHolder holder = new ItemHolder();
//         PropertySetter setter = new PropertySetter(beanDescriptionCache, holder);
//         setter.setContext(context);
//         Object payload = new Object();
//         setter.addComplexProperty("Item", payload);
//         assertSame(payload, holder.getItem(), "The adder method should have stored the supplied object");
//         assertTrue(statusChecker.getStatusList().stream().noneMatch(s -> s.getLevel() == Status.ERROR), "No error should be logged when the adder works correctly");
//     }

//     @Test
//     void addComplexProperty_AdderMethodMissingLogsError() {
//         NoAdderBean bean = new NoAdderBean();
//         PropertySetter setter = new PropertySetter(beanDescriptionCache, bean);
//         setter.setContext(context);
//         Object dummy = new Object();
//         setter.addComplexProperty("Window", dummy);
//         List<Status> errors = statusChecker.getStatusList().stream().filter(s -> s.getLevel() == Status.ERROR).toList();
//         assertFalse(errors.isEmpty(), "An error status must be recorded");
//         String expectedFragment = "Could not find method [addWindow]";
//         assertTrue(errors.stream().anyMatch(s -> s.getMessage().contains(expectedFragment)), "Error message should contain the missing method name");
//     }

//     @Test
//     void addComplexProperty_SanityCheckFails_TypeMismatch() {
//         SizeHolder sizeHolder = new SizeHolder();
//         PropertySetter sizeSetter = new PropertySetter(beanDescriptionCache, sizeHolder);
//         sizeSetter.setContext(context);
//         String wrongType = "notAnInt";
//         sizeSetter.addComplexProperty("Size", wrongType);
//         assertEquals(0, sizeHolder.getSize(), "The primitive adder must not have been invoked");
//         assertTrue(statusChecker.getStatusList().stream().noneMatch(s -> s.getLevel() == Status.ERROR), "No error status should be logged for a sanity‑check failure");
//     }

//     @Test
//     void addComplexProperty_PrimitiveAdder_IncompatibleObject() {
//         SizeHolder holder = new SizeHolder();
//         PropertySetter setter = new PropertySetter(beanDescriptionCache, holder);
//         setter.setContext(context);
//         Object incompatible = new Object();
//         setter.addComplexProperty("Size", incompatible);
//         assertEquals(0, holder.getSize(), "addSize(int) must not have been called");
//         assertTrue(statusChecker.getStatusList().stream().noneMatch(s -> s.getLevel() == Status.ERROR), "No error status should be logged when sanity check fails");
//     }

//     @Test
//     void addComplexProperty_InvocationTargetExceptionIsHandled() {
//         FaultyHolder bean = new FaultyHolder();
//         PropertySetter setter = new PropertySetter(beanDescriptionCache, bean);
//         setter.setContext(context);
//         Object payload = new Object();
//         setter.addComplexProperty("Faulty", payload);
//         List<Status> errors = statusChecker.getStatusList().stream().filter(s -> s.getLevel() == Status.ERROR).toList();
//         assertFalse(errors.isEmpty(), "An error status must be recorded");
//         assertTrue(errors.stream().anyMatch(s -> s.getMessage().contains("InvocationTargetException") || s.getMessage().contains("deliberate failure")), "Error message should mention the underlying failure");
//     }

//     @Test
//     void addComplexProperty_NullArgumentAccepted() {
//         NullableItemHolder holder = new NullableItemHolder();
//         PropertySetter setter = new PropertySetter(beanDescriptionCache, holder);
//         setter.setContext(context);
//         setter.addComplexProperty("Item", null);
//         assertNull(holder.getItem(), "The stored value should be null");
//         assertTrue(statusChecker.getStatusList().stream().noneMatch(s -> s.getLevel() == Status.ERROR), "No error should be logged when null is a valid argument");
//     }

//     @Test
//     void addComplexProperty_NullNameLogsError() {
//         ItemHolder holder = new ItemHolder();
//         PropertySetter setter = new PropertySetter(beanDescriptionCache, holder);
//         setter.setContext(context);
//         Object payload = new Object();
//         setter.addComplexProperty(null, payload);
//         List<Status> errors = statusChecker.getStatusList().stream().filter(s -> s.getLevel() == Status.ERROR).toList();
//         assertFalse(errors.isEmpty(), "An error status must be recorded for null name");
//         assertTrue(errors.stream().anyMatch(s -> s.getMessage().toLowerCase().contains("null") || s.getMessage().toLowerCase().contains("empty")), "Error message should mention that the property name is null or empty");
//         assertNull(holder.getItem(), "No adder should have been invoked");
//     }

//     @Test
//     void addComplexProperty_TwoParameterAdderRejectedBySanityCheck() {
//         PairHolder bean = new PairHolder();
//         PropertySetter setter = new PropertySetter(beanDescriptionCache, bean);
//         setter.setContext(context);
//         Object payload = new Object();
//         setter.addComplexProperty("Pair", payload);
//         assertTrue(statusChecker.getStatusList().stream().noneMatch(s -> s.getLevel() == Status.ERROR), "No error should be logged when sanity check fails due to wrong arity");
//     }

//     @Test
//     void addComplexProperty_EmptyNameLogsError() {
//         ItemHolder holder = new ItemHolder();
//         PropertySetter setter = new PropertySetter(beanDescriptionCache, holder);
//         setter.setContext(context);
//         Object payload = new Object();
//         setter.addComplexProperty("", payload);
//         List<Status> errors = statusChecker.getStatusList().stream().filter(s -> s.getLevel() == Status.ERROR).toList();
//         assertFalse(errors.isEmpty(), "An error status must be recorded for empty name");
//         assertTrue(errors.stream().anyMatch(s -> s.getMessage().toLowerCase().contains("empty")), "Error message should mention that the property name is empty");
//     }

//     @Override
//     public void setContext(Context context) {
//         super.setContext(context);
//     }
}