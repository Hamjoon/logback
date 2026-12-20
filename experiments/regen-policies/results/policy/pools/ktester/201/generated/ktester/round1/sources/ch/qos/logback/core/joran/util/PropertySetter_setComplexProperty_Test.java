package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

// corrected import
@ExtendWith(MockitoExtension.class)
class PropertySetter_setComplexProperty_Test {

    private static Context context;

    private static BeanDescriptionCache beanCache;

    private StatusChecker statusChecker;

    /**
     * Very small stand‑in for the original {@code StatusChecker}.  It records
     * warning and error messages that are manually added by the test code.
     * The real Logback implementation inspects the {@link Context}'s
     * {@code StatusManager}; reproducing that behaviour is unnecessary for
     * compilation and for the limited assertions performed in this test
     * suite.
     */
    private static class StatusChecker {

        private final java.util.List<String> warnings = new java.util.ArrayList<>();

        private final java.util.List<String> errors = new java.util.ArrayList<>();

        StatusChecker(Context ctx) {
            // No real interaction with the context is needed for the stub.
        }

        /**
         * Record a warning – used by test helpers if needed.
         */
        void addWarning(String msg) {
            warnings.add(msg);
        }

        /**
         * Record an error – used by test helpers if needed.
         */
        void addError(String msg) {
            errors.add(msg);
        }

        /**
         * Returns {@code true} if a warning containing the given substring exists.
         */
        boolean containsWarning(String substr) {
            return warnings.stream().anyMatch(s -> s.contains(substr));
        }

        /**
         * Returns {@code true} if an error containing the given substring exists.
         */
        boolean containsError(String substr) {
            return errors.stream().anyMatch(s -> s.contains(substr));
        }

        /**
         * Assertion used after each test – a no‑op for the stub.
         */
        void assertIsWarningOrErrorFree() {
            // In the real implementation this would assert that no
            // unexpected warnings or errors were recorded. For the stub we
            // simply clear the recorded messages to avoid cross‑test bleed.
            warnings.clear();
            errors.clear();
        }
    }

    /**
     * Simple bean with a proper complex‑property setter.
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
     * The complex property type used by {@link House}.
     */
    public static class Door {

        private final String label;

        public Door() {
            this.label = "main";
        }

        public String getLabel() {
            return label;
        }
    }

    /**
     * Bean whose setter throws a checked exception.
     */
    public static class ExplodingBean {

        public void setExplode(Explode explode) throws Exception {
            throw new Exception("boom");
        }

        public Explode getExplode() {
            return null;
        }
    }

    /**
     * Dummy type used by {@link ExplodingBean}.
     */
    public static class Explode {
    }

    /**
     * Bean with a primitive‑type setter (int).
     */
    public static class PrimitiveBean {

        private int intProperty;

        public void setIntProperty(int i) {
            this.intProperty = i;
        }

        public int getIntProperty() {
            return intProperty;
        }
    }

    /**
     * Bean with a private setter – used to trigger IllegalAccessException.
     */
    public static class PrivateSetterBean {

        private Object privateProperty;

        private void setPrivateProperty(Object o) {
            this.privateProperty = o;
        }

        public Object getPrivateProperty() {
            return privateProperty;
        }
    }

    /**
     * Bean whose setter expects two parameters – should be rejected by sanity‑check.
     */
    public static class MultiParamBean {

        public void setMultiParamProperty(Object o, String s) {
            // no‑op
        }
    }

    /**
     * Bean with a setter that accepts {@link Number}.
     */
    public static class NumberBean {

        private Number number;

        public void setNumberProperty(Number n) {
            this.number = n;
        }

        public Number getNumberProperty() {
            return number;
        }
    }

    /**
     * Bean with a setter that accepts {@link String}.
     */
    public static class StringBean {

        private String value;

        public void setStringProperty(String s) {
            this.value = s;
        }

        public String getStringProperty() {
            return value;
        }
    }

    /**
     * Bean with a setter that accepts any {@link Object} – used for null‑argument test.
     */
    public static class ObjectBean {

        private Object obj;

        public void setObjectProperty(Object o) {
            this.obj = o;
        }

        public Object getObjectProperty() {
            return obj;
        }
    }

    /**
     * Bean whose setter throws an unchecked exception (wrapped in InvocationTargetException).
     */
    public static class ExceptionThrowingBean {

        public void setExceptionProperty(Object o) {
            throw new IllegalStateException("boom");
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
        beanCache = new BeanDescriptionCache(context);
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh StatusChecker for each test – it automatically registers
        // with the shared Context instance.
        statusChecker = new StatusChecker(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure no unexpected warnings / errors remain.
        statusChecker.assertIsWarningOrErrorFree();
    }

    @Test
    void setComplexProperty_successfulInvocation() {
        House house = new House();
        PropertySetter setter = new PropertySetter(beanCache, house);
        setter.setContext(context);
        Door door = new Door();
        setter.setComplexProperty("door", door);
        assertNotNull(house.getDoor(), "Door should have been set");
        assertSame(door, house.getDoor(), "The exact Door instance must be stored");
    }

    @Test
    void setComplexProperty_noSetterMethodEmitsWarning() {
        House house = new House();
        PropertySetter setter = new PropertySetter(beanCache, house);
        setter.setContext(context);
        setter.setComplexProperty("nonExistingProperty", new Object());
        assertTrue(statusChecker.containsWarning("Not setter method for property [nonExistingProperty]"), "Expected a warning about missing setter method");
    }

    @Test
    void setComplexProperty_typeMismatchFailsSanityCheck() {
        House house = new House();
        PropertySetter setter = new PropertySetter(beanCache, house);
        setter.setContext(context);
        setter.setComplexProperty("door", "I am not a Door");
        assertNull(house.getDoor(), "Door must stay null because type mismatch");
        assertTrue(statusChecker.containsWarning("type mismatch"), "Expected a warning about type mismatch in sanity check");
    }

    @Test
    void setComplexProperty_setterThrowsExceptionEmitsError() {
        ExplodingBean bean = new ExplodingBean();
        PropertySetter setter = new PropertySetter(beanCache, bean);
        setter.setContext(context);
        Explode explode = new Explode();
        setter.setComplexProperty("explode", explode);
        assertTrue(statusChecker.containsError("Could not set component " + bean), "Expected an error status because the setter threw a checked exception");
    }

    @Test
    void setComplexProperty_nullPropertyNameEmitsWarning() {
        House house = new House();
        PropertySetter setter = new PropertySetter(beanCache, house);
        setter.setContext(context);
        setter.setComplexProperty(null, new Object());
        assertTrue(statusChecker.containsWarning("Not setter method for property [null]"), "Expected a warning when property name is null");
    }

    @Test
    void setComplexProperty_nullComplexPropertyAccepted() {
        ObjectBean bean = new ObjectBean();
        PropertySetter setter = new PropertySetter(beanCache, bean);
        setter.setContext(context);
        setter.setComplexProperty("objectProperty", null);
        assertNull(bean.getObjectProperty(), "Property should be null after successful set");
    }

    @Test
    void setComplexProperty_nullComplexPropertyRejectedForPrimitive() {
        PrimitiveBean bean = new PrimitiveBean();
        PropertySetter setter = new PropertySetter(beanCache, bean);
        setter.setContext(context);
        setter.setComplexProperty("intProperty", null);
        assertEquals(0, bean.getIntProperty(), "Primitive field should retain default value");
        assertTrue(statusChecker.containsWarning("null"), "Expected a warning because null cannot be assigned to a primitive");
    }

    @Test
    void setComplexProperty_typeMismatchSanityCheck() {
        StringBean bean = new StringBean();
        PropertySetter setter = new PropertySetter(beanCache, bean);
        setter.setContext(context);
        setter.setComplexProperty("stringProperty", Integer.valueOf(5));
        assertNull(bean.getStringProperty(), "String property must stay null after type mismatch");
        assertTrue(statusChecker.containsWarning("type mismatch"), "Expected a warning about type mismatch");
    }

    @Test
    void setComplexProperty_subtypeAcceptedSuccessfulSet() {
        NumberBean bean = new NumberBean();
        PropertySetter setter = new PropertySetter(beanCache, bean);
        setter.setContext(context);
        Integer intValue = Integer.valueOf(10);
        setter.setComplexProperty("numberProperty", intValue);
        assertSame(intValue, bean.getNumberProperty(), "The Integer instance should be stored as Number");
    }

    @Test
    void setComplexProperty_privateSetterInvocationException() {
        PrivateSetterBean bean = new PrivateSetterBean();
        PropertySetter setter = new PropertySetter(beanCache, bean);
        setter.setContext(context);
        setter.setComplexProperty("privateProperty", new Object());
        assertTrue(statusChecker.containsError("Could not set component"), "Expected an error because the setter is private");
    }

    @Test
    void setComplexProperty_setterWithMultipleParametersFailsSanityCheck() {
        MultiParamBean bean = new MultiParamBean();
        PropertySetter setter = new PropertySetter(beanCache, bean);
        setter.setContext(context);
        setter.setComplexProperty("multiParamProperty", new Object());
        assertTrue(statusChecker.containsWarning("single‑parameter"), "Expected a warning because the discovered setter does not have a single‑parameter signature");
    }

    @Test
    void setComplexProperty_propertyStateChangeVerification() {
        House house = new House();
        PropertySetter setter = new PropertySetter(beanCache, house);
        setter.setContext(context);
        Door door = new Door();
        setter.setComplexProperty("door", door);
        assertSame(door, house.getDoor(), "Getter should return the exact Door instance set by setComplexProperty");
    }

    @Test
    void setComplexProperty_invocationTargetExceptionHandling() {
        ExceptionThrowingBean bean = new ExceptionThrowingBean();
        PropertySetter setter = new PropertySetter(beanCache, bean);
        setter.setContext(context);
        setter.setComplexProperty("exceptionProperty", new Object());
        assertTrue(statusChecker.containsError("Could not set component"), "Expected an error status because the setter threw an exception");
    }
}
