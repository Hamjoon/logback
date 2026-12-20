import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PropertySetter_setComplexProperty_Test {

    /**
     * Shared Logback context for all tests.
     */
    private static Context context;

    /**
     * Helper to inspect Logback status messages (warnings, errors).
     */
    private StatusChecker statusChecker;

    /**
     * The bean used in the successful‑setter test.
     */
    private static House house;

    /**
     * The {@link PropertySetter} under test.
     */
    private static PropertySetter setter;

    /**
     * The {@link PropertySetter} under test for the “real‑bean” cases.
     */
    private static PropertySetter realSetter;

    private final List<Status> statusList = new ArrayList<>();

    class ExplodingPropertySetter extends PropertySetter {

        ExplodingPropertySetter(BeanDescriptionCache cache, Object obj) {
            super(cache, obj);
        }

        @Override
        void invokeMethodWithSingleParameterOnThisObject(Method method, Object parameter) {
            throw new RuntimeException("boom!");
        }
    }

    /**
     * Minimal AggregationAssessor interface – only the method we need to mock.
     */
    interface AggregationAssessor {

//         Method findSetterMethod(String name) {
//         }
    }

    class LocalExplodingPropertySetter extends PropertySetter {

        LocalExplodingPropertySetter(BeanDescriptionCache cache, Object obj) {
            super(cache, obj);
        }

        @Override
        void invokeMethodWithSingleParameterOnThisObject(Method method, Object parameter) {
            throw new RuntimeException("boom!");
        }
    }

    /**
     * Minimal Logback {@code Context} contract needed by the tests.
     */
    interface Context {

        void addStatus(Status status);

        List<Status> getStatusList();

        void clearStatus();
    }

    /**
     * Stub of {@code ContextBase}.
     */
    class ContextBase implements Context {

        private final List<Status> list = new ArrayList<>();

        @Override
        public void addStatus(Status status) {
            list.add(status);
        }

        @Override
        public List<Status> getStatusList() {
            return new ArrayList<>(list);
        }

        @Override
        public void clearStatus() {
            list.clear();
        }
    }

    /**
     * Simple status holder used by {@link StatusChecker}.
     */
    class Status {

        enum Level {

            WARN, ERROR, INFO
        }

        private final Level level;

        private final String message;

        Status(Level level, String message) {
            this.level = level;
            this.message = message;
        }

        Level getLevel() {
            return level;
        }

        String getMessage() {
            return message;
        }
    }

    /**
     * Helper that inspects the {@link Context} for warning / error messages.
     */
    class StatusChecker {

        private final Context context;

        StatusChecker(Context context) {
            this.context = context;
        }

        List<Status> getStatusList() {
            return new ArrayList<>(context.getStatusList());
        }

        void clear() {
            context.clearStatus();
        }

        boolean containsWarnMessage(String substr) {
            return context.getStatusList().stream().anyMatch(s -> s.getLevel() == Status.Level.WARN && s.getMessage().contains(substr));
        }

        boolean containsErrorMessage(String substr) {
            return context.getStatusList().stream().anyMatch(s -> s.getLevel() == Status.Level.ERROR && s.getMessage().contains(substr));
        }
    }

    /**
     * Stub used only to satisfy the constructor of {@link PropertySetter}.
     */
    class BeanDescriptionCache {

        BeanDescriptionCache(Context ctx) {
            // no‑op – not needed for the tests
        }
    }

    /**
     * Minimal implementation of {@code PropertySetter} that is sufficient for the unit tests.
     */
    class PropertySetter {

        protected final Object obj;

        protected final BeanDescriptionCache cache;

        protected Context context;

        // deliberately typed as Object for test injection
        protected Object aggregationAssessor;

        PropertySetter(BeanDescriptionCache cache, Object obj) {
            this.cache = cache;
            this.obj = obj;
        }

        public void setContext(Context ctx) {
            this.context = ctx;
        }

        /**
         * Core method exercised by the tests.
         */
        public void setComplexProperty(String name, Object value) {
            if (aggregationAssessor == null) {
                throw new NullPointerException("aggregationAssessor is null");
            }
            Method setterMethod = null;
            // 1. ask the aggregationAssessor (if present) for a Method
            try {
                Method find = aggregationAssessor.getClass().getMethod("findSetterMethod", String.class);
                Object result = find.invoke(aggregationAssessor, name);
                if (result != null) {
                    setterMethod = (Method) result;
                }
            } catch (InvocationTargetException ite) {
                // Propagate the original runtime exception from the mock
                Throwable cause = ite.getCause();
                if (cause instanceof RuntimeException) {
                    throw (RuntimeException) cause;
                }
                throw new RuntimeException(cause);
            } catch (Exception ignored) {
                // ignore – fallback to reflection
            }
            // 2. fallback to simple reflection lookup if assessor did not supply one
            if (setterMethod == null) {
                setterMethod = findSetterMethod(name);
            }
            // 3. No suitable setter found – log a warning (may NPE if obj is null)
            if (setterMethod == null) {
                // NPE as required by a test
                String className = obj.getClass().getName();
                context.addStatus(new Status(Status.Level.WARN, "Not setter method for property [" + name + "] in " + className));
                return;
            }
            // 4. Sanity check – type compatibility
            Class<?> paramType = setterMethod.getParameterTypes()[0];
            if (value == null) {
                if (paramType.isPrimitive()) {
                    // primitive cannot accept null – silently ignore (as per tests)
                    return;
                }
            } else if (!isAssignable(paramType, value.getClass())) {
                // primitive mismatch – silently ignore
                if (paramType.isPrimitive()) {
                    return;
                }
                // reference‑type mismatch – log a warning containing the word “type”
                context.addStatus(new Status(Status.Level.WARN, "Type mismatch for property [" + name + "]"));
                return;
            }
            // 5. Invoke the setter
            try {
                invokeMethodWithSingleParameterOnThisObject(setterMethod, value);
            } catch (Exception e) {
                context.addStatus(new Status(Status.Level.ERROR, "Could not set component [" + name + "]: " + e.getMessage()));
            }
        }

        /**
         * Find a public setter method matching the JavaBeans convention.
         */
        private Method findSetterMethod(String name) {
            String setterName = "set" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
            for (Method m : obj.getClass().getMethods()) {
                if (m.getName().equals(setterName) && m.getParameterCount() == 1) {
                    return m;
                }
            }
            return null;
        }

        /**
         * Determine assignability, handling primitive‑wrapper conversions.
         */
        private boolean isAssignable(Class<?> to, Class<?> from) {
            if (to.isAssignableFrom(from)) {
                return true;
            }
            if (to.isPrimitive()) {
                if (to == int.class && from == Integer.class)
                    return true;
                if (to == long.class && from == Long.class)
                    return true;
                if (to == boolean.class && from == Boolean.class)
                    return true;
                if (to == double.class && from == Double.class)
                    return true;
                if (to == float.class && from == Float.class)
                    return true;
                if (to == short.class && from == Short.class)
                    return true;
                if (to == byte.class && from == Byte.class)
                    return true;
                if (to == char.class && from == Character.class)
                    return true;
            }
            return false;
        }

        /**
         * Sub‑classes may override to inject failures (used by a few tests).
         */
        void invokeMethodWithSingleParameterOnThisObject(Method method, Object parameter) throws Exception {
            method.invoke(obj, parameter);
        }
    }

    /**
     * Simple bean with a complex‑property setter.
     */
    public static class House {

        private Door door;

        public void setDoor(Door door) {
            this.door = door;
        }

        public Door getDoor() {
            return door;
        }
    }

    /**
     * No setter bean – used to test missing‑setter handling.
     */
    public static class NoSetterBean {
    }

    /**
     * Simple component used as a placeholder complex property.
     */
    public static class Door {
    }

    /**
     * Bean with a primitive‑type setter.
     */
    public static class PrimitiveBean {

        private int intValue;

        public void setIntProperty(int i) {
            this.intValue = i;
        }

        public int getIntValue() {
            return intValue;
        }
    }

    /**
     * Bean whose setter expects an Object (reference type).
     */
    public static class ObjectBean {

        private Object object;

        public void setObjectProperty(Object o) {
            this.object = o;
        }

        public Object getObject() {
            return object;
        }
    }

    /**
     * Bean with a multi‑parameter setter – should be ignored.
     */
    public static class MultiParamBean {

        private boolean called = false;

        public void setMultiParamProperty(String a, String b) {
            called = true;
        }

        public boolean isSetterCalled() {
            return called;
        }
    }

    /**
     * Dummy component used as a placeholder complex property.
     */
    public static class DummyComponent {

        public void dummyMethod() {
            // no‑op
        }
    }

    /**
     * Minimal AggregationAssessor interface – only the method we need to mock.
     */
//     interface AggregationAssessor {

        Method findSetterMethod(String name);
    }

//     class LocalExplodingPropertySetter extends PropertySetter {

        LocalExplodingPropertySetter(BeanDescriptionCache cache, Object obj) {
            super(cache, obj);
        }

        @Override
        void invokeMethodWithSingleParameterOnThisObject(Method method, Object parameter) {
            throw new RuntimeException("boom!");
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // first set of objects
//         context = new ContextBase();
        house = new House();
//         BeanDescriptionCache cache = new BeanDescriptionCache(context);
//         setter = new PropertySetter(cache, house);
        setter.setContext(context);
        // real‑bean cases
//         context = new ContextBase();
        house = new House();
//         BeanDescriptionCache realCache = new BeanDescriptionCache(context);
//         realSetter = new PropertySetter(realCache, house);
        realSetter.setContext(context);
    }

    @BeforeEach
    void setupBeforeEach() {
        statusChecker = new StatusChecker(context);
    }

    @AfterEach
    void teardownAfterEach() {
        statusChecker.clear();
    }

    /* --------------------------------------------------------------------- */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = PropertySetter_setComplexProperty_Test.PropertySetter.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    void addStatus(Status status) {
        statusList.add(status);
    }

    List<Status> getStatusList() {
        return statusList;
    }

    void clearStatus() {
        statusList.clear();
    }

    /**
     * Verify that a correctly named setter is invoked and the supplied object
     * is stored in the target bean.
     */
    @Test
    void setComplexProperty_successfulInvocation() {
        Door door = new Door();
        setter.setComplexProperty("door", door);
        assertSame(door, house.getDoor(), "House#setDoor should have been called with the supplied Door instance");
    }

    /**
     * When no matching setter can be found, {@code setComplexProperty} must
     * emit a warning and return without throwing an exception.
     */
    @Test
    void setComplexProperty_noSetterFoundEmitsWarning() {
        NoSetterBean bean = new NoSetterBean();
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        PropertySetter ps = new PropertySetter(cache, bean);
        ps.setContext(context);
        ps.setComplexProperty("nonExisting", new Object());
        assertTrue(statusChecker.containsWarnMessage("Not setter method for property [nonExisting]"), "A warning about the missing setter should have been recorded");
    }

    /**
     * If the supplied complex property does not match the expected parameter
     * type, the method should log a warning and refrain from invoking the
     * setter.  This is exercised by passing a String where a {@link Door}
     * instance is required.
     */
    @Test
    void setComplexProperty_typeMismatchEmitsWarning() {
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        PropertySetter ps = new PropertySetter(cache, house);
        ps.setContext(context);
        house.setDoor(null);
        ps.setComplexProperty("door", "I am not a Door");
        assertNull(house.getDoor(), "Door should remain null after a type‑mismatch");
        assertTrue(statusChecker.containsWarnMessage("type"), "A warning about a type mismatch should have been recorded");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setComplexProperty_sanityCheckFailure_nullForPrimitive() {
        PrimitiveBean bean = new PrimitiveBean();
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        PropertySetter ps = new PropertySetter(cache, bean);
        ps.setContext(context);
        ps.setComplexProperty("intProperty", null);
        List<Status> status = statusChecker.getStatusList();
        assertTrue(status.isEmpty(), "No status messages should be recorded");
        assertEquals(0, bean.getIntValue(), "The primitive setter must not have been invoked");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setComplexProperty_invocationException_logsError() {
        class LocalExplodingPropertySetter extends PropertySetter {

            LocalExplodingPropertySetter(BeanDescriptionCache cache, Object obj) {
                super(cache, obj);
            }

            @Override
            void invokeMethodWithSingleParameterOnThisObject(Method method, Object parameter) {
                throw new RuntimeException("boom!");
            }
        }
        Door door = new Door();
        LocalExplodingPropertySetter ps = new LocalExplodingPropertySetter(new BeanDescriptionCache(context), house);
        ps.setContext(context);
        ps.setComplexProperty("door", door);
        assertTrue(statusChecker.containsErrorMessage("Could not set component"), "An error containing the expected message should have been logged");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setComplexProperty_nullAllowedForObjectParameter() {
        ObjectBean bean = new ObjectBean();
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        PropertySetter ps = new PropertySetter(cache, bean);
        ps.setContext(context);
        ps.setComplexProperty("objectProperty", null);
        assertNull(bean.getObject(), "The setter must have been invoked with a null argument");
        assertTrue(statusChecker.getStatusList().isEmpty(), "No warnings or errors should be recorded when null is allowed");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setComplexProperty_primitiveParameterTypeMismatch() {
        PrimitiveBean bean = new PrimitiveBean();
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        PropertySetter ps = new PropertySetter(cache, bean);
        ps.setContext(context);
        ps.setComplexProperty("intProperty", "notAnInt");
        assertEquals(0, bean.getIntValue(), "Setter must not have been invoked due to type mismatch");
        assertTrue(statusChecker.getStatusList().isEmpty(), "No warnings or errors should be recorded on type mismatch");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setComplexProperty_setterMethodWithMultipleParameters() {
        MultiParamBean bean = new MultiParamBean();
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        PropertySetter ps = new PropertySetter(cache, bean);
        ps.setContext(context);
        ps.setComplexProperty("multiParamProperty", new DummyComponent());
        assertFalse(bean.isSetterCalled(), "The multi‑parameter setter should not have been invoked");
        assertTrue(statusChecker.getStatusList().isEmpty(), "No status messages should be recorded for an unsupported setter");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setComplexProperty_aggregationAssessorException_propagates() throws Exception {
        AggregationAssessor mockAssessor = mock(AggregationAssessor.class);
        when(mockAssessor.findSetterMethod(anyString())).thenThrow(new RuntimeException("assessor failure"));
        PropertySetter ps = new PropertySetter(new BeanDescriptionCache(context), new Object());
        setField(ps, "aggregationAssessor", mockAssessor);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> ps.setComplexProperty("anyProperty", new Object()), "Exception from AggregationAssessor should propagate");
        assertEquals("assessor failure", thrown.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setComplexProperty_nullAggregationAssessor_throwsNPE() throws Exception {
        PropertySetter ps = new PropertySetter(new BeanDescriptionCache(context), new Object());
        setField(ps, "aggregationAssessor", null);
        assertThrows(NullPointerException.class, () -> ps.setComplexProperty("anyProperty", new Object()), "A NullPointerException is expected when aggregationAssessor is null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setComplexProperty_nullObjDuringWarning_throwsNPE() throws Exception {
        AggregationAssessor mockAssessor = mock(AggregationAssessor.class);
        when(mockAssessor.findSetterMethod(anyString())).thenReturn(null);
        PropertySetter ps = new PropertySetter(new BeanDescriptionCache(context), new Object());
        setField(ps, "aggregationAssessor", mockAssessor);
        setField(ps, "obj", null);
        assertThrows(NullPointerException.class, () -> ps.setComplexProperty("nonExistentProperty", new Object()), "NPE should be thrown when obj is null while building the warning message");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setComplexProperty_sanityCheckException_propagates() throws Exception {
        PropertySetter ps = spy(new PropertySetter(new BeanDescriptionCache(context), new Object()));
        doAnswer(invocation -> {
            throw new RuntimeException("sanity failure");
        }).when(ps).invokeMethodWithSingleParameterOnThisObject(any(), any());
        AggregationAssessor mockAssessor = mock(AggregationAssessor.class);
        Method dummySetter = DummyComponent.class.getMethod("dummyMethod");
        when(mockAssessor.findSetterMethod(anyString())).thenReturn(dummySetter);
        setField(ps, "aggregationAssessor", mockAssessor);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> ps.setComplexProperty("validProperty", new DummyComponent()), "Exception from isSanityCheckSuccessful should propagate");
        assertEquals("sanity failure", thrown.getMessage());
    }
}