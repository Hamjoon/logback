package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Collections;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class PropertySetter_setComplexProperty_Test {

    private Context context;

    private StatusChecker checker;

    /**
     * Simple bean used in several tests.
     */
    static class Door {

        private final String label;

        Door(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    /**
     * Bean whose setter deliberately throws an unchecked exception.
     */
    static class ExplodingHouse {

        public void setDoor(Door door) {
            throw new IllegalStateException("boom!");
        }
    }

    /**
     * Bean with a private setter – used to provoke {@link IllegalAccessException}.
     */
    static class SecretHouse {

        private String secret;

        private void setSecret(String secret) {
            this.secret = secret;
        }

        public String getSecret() {
            return secret;
        }
    }

    /**
     * Bean whose setter throws a checked exception ( {@link IOException} ).
     */
    static class CheckedExceptionHouse {

        public void setFailingChecked(String value) throws IOException {
            throw new IOException("checked failure");
        }
    }

    /**
     * Bean with a primitive‑type setter.
     */
    static class PrimitiveHouse {

        private int primitiveInt;

        public void setPrimitiveInt(int primitiveInt) {
            this.primitiveInt = primitiveInt;
        }

        public int getPrimitiveInt() {
            return primitiveInt;
        }
    }

    /**
     * Regular bean used for the happy‑path tests.
     */
    static class House {

        private Door door;

        private String name;

        private int count;

        public void setDoor(Door door) {
            this.door = door;
        }

        public Door getDoor() {
            return door;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public int getCount() {
            return count;
        }
    }

    /**
     * Minimal replacement for the missing {@code StatusChecker}.
     */
    static class StatusChecker {

        private final Context context;

        StatusChecker(Context context) {
            this.context = context;
        }

        /**
         * Returns the list of {@link Status} objects recorded by the context.
         */
        List<Status> listStatus() {
            StatusManager sm = context.getStatusManager();
            return (sm != null) ? sm.getCopyOfStatusList() : Collections.emptyList();
        }

        /**
         * Asserts that the context does not contain any {@link Status#WARN} or
         * {@link Status#ERROR} entries.
         */
        void assertIsWarningOrErrorFree() {
            boolean hasProblem = listStatus().stream().anyMatch(s -> s.getLevel() == Status.WARN || s.getLevel() == Status.ERROR);
            if (hasProblem) {
                throw new AssertionError("Unexpected warning or error status found");
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        checker = new StatusChecker(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // ensure no unexpected warnings or errors remain
        checker.assertIsWarningOrErrorFree();
        // each test asserts its own expectations; any stray warnings/errors are failures.
        checker.assertIsWarningOrErrorFree();
    }

    /**
     * Happy‑path: the target bean has a matching setter and the argument type
     * matches the parameter type. The property should be set and no status
     * messages should be generated.
     */
    @Test
    void setComplexProperty_successfulInvocation() {
        House house = new House();
        Door door = new Door("front");
        PropertySetter setter = new PropertySetter(new BeanDescriptionCache(context), house);
        setter.setContext(context);
        setter.setComplexProperty("door", door);
        assertNotNull(house.getDoor(), "door should have been set");
        assertEquals("front", house.getDoor().getLabel(), "door label must match");
        // no warnings or errors
        assertTrue(checker.listStatus().isEmpty(), "no status messages expected");
    }

    /**
     * When no setter method can be found for the supplied property name the
     * {@link PropertySetter} should log a warning and return without throwing.
     */
    @Test
    void setComplexProperty_noSetterMethod_logsWarning() {
        House house = new House();
        PropertySetter setter = new PropertySetter(new BeanDescriptionCache(context), house);
        setter.setContext(context);
        // property name "window" does not exist on House
        setter.setComplexProperty("window", new Object());
        // verify a warning containing the property name is present
        boolean warningFound = checker.listStatus().stream().anyMatch(s -> s.getLevel() == Status.WARN && s.getMessage().contains("Not setter method for property [window]"));
        assertTrue(warningFound, "expected a warning about missing setter");
    }

    /**
     * If the supplied complex property is not assignable to the parameter type
     * of the discovered setter, the sanity check fails. The method should log a
     * warning and not invoke the setter.
     */
    @Test
    void setComplexProperty_sanityCheckFails_logsWarning() {
        House house = new House();
        PropertySetter setter = new PropertySetter(new BeanDescriptionCache(context), house);
        setter.setContext(context);
        // The "door" setter expects a Door, we give it a plain String → type mismatch
        setter.setComplexProperty("door", "I am not a Door");
        // The setter must not have been called, therefore house.door stays null
        assertNull(house.getDoor(), "door must remain null after failed sanity check");
        // a warning about the type mismatch should be recorded
        boolean warningFound = checker.listStatus().stream().anyMatch(s -> s.getLevel() == Status.WARN && s.getMessage().contains("type mismatch"));
        assertTrue(warningFound, "expected a warning about type mismatch");
    }

    /**
     * When the underlying setter throws an exception, {@code setComplexProperty}
     * must catch it and log an error.
     */
    @Test
    void setComplexProperty_setterThrowsException_logsError() {
        ExplodingHouse explodingHouse = new ExplodingHouse();
        Door door = new Door("back");
        PropertySetter setter = new PropertySetter(new BeanDescriptionCache(context), explodingHouse);
        setter.setContext(context);
        setter.setComplexProperty("door", door);
        // an error should be present in the status manager
        boolean errorFound = checker.listStatus().stream().anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("Could not set component"));
        assertTrue(errorFound, "expected an error status because the setter threw an exception");
    }

    /**
     * Private setter case.
     *
     * The {@code findSetterMethod} will locate the method (it is declared), but
     * {@code invokeMethodWithSingleParameterOnThisObject} will attempt to invoke it
     * without making it accessible, causing an {@link IllegalAccessException}.
     * The method must catch the exception and log an error.
     */
    @Test
    void setComplexProperty_privateSetter_logsError() {
        SecretHouse house = new SecretHouse();
        PropertySetter setter = new PropertySetter(new BeanDescriptionCache(context), house);
        setter.setContext(context);
        setter.setComplexProperty("secret", "mySecret");
        // The private setter should NOT have been executed.
        assertNull(house.getSecret(), "private setter must not have been invoked");
        // An error status containing the expected text must be present.
        boolean errorFound = checker.listStatus().stream().anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("Could not set component"));
        assertTrue(errorFound, "expected an error status because of IllegalAccessException");
    }

    /**
     * Checked exception wrapped in {@link InvocationTargetException}.
     *
     * The underlying setter throws {@link IOException}; reflection wraps it.
     * The {@code setComplexProperty} implementation must treat it like any other
     * exception and log an error.
     */
    @Test
    void setComplexProperty_checkedExceptionWrapped_logsError() {
        CheckedExceptionHouse house = new CheckedExceptionHouse();
        PropertySetter setter = new PropertySetter(new BeanDescriptionCache(context), house);
        setter.setContext(context);
        setter.setComplexProperty("failingChecked", "trigger");
        boolean errorFound = checker.listStatus().stream().anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("Could not set component"));
        assertTrue(errorFound, "expected an error status because of InvocationTargetException");
    }

    /**
     * Primitive‑type setter invoked with {@code null}.
     *
     * The sanity check only validates the number of parameters, so it passes.
     * Reflection then throws {@link IllegalArgumentException} because a primitive
     * cannot accept {@code null}. The method must log an error.
     */
    @Test
    void setComplexProperty_primitiveSetterWithNull_logsError() {
        PrimitiveHouse house = new PrimitiveHouse();
        PropertySetter setter = new PropertySetter(new BeanDescriptionCache(context), house);
        setter.setContext(context);
        // Passing null for a primitive int parameter.
        setter.setComplexProperty("primitiveInt", null);
        // The primitive field should retain its default value (0).
        assertEquals(0, house.getPrimitiveInt(), "primitive field must remain unchanged");
        boolean errorFound = checker.listStatus().stream().anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("Could not set component"));
        assertTrue(errorFound, "expected an error status because of IllegalArgumentException");
    }

    /**
     * Null property name.
     *
     * According to the specification, a {@code NullPointerException} propagates
     * out of {@code setComplexProperty} (most likely from {@code findSetterMethod}).
     * The test asserts that the exception is indeed thrown.
     */
    @Test
    void setComplexProperty_nullPropertyName_throwsNPE() {
        // reuse the simple bean from the original suite
        House house = new House();
        PropertySetter setter = new PropertySetter(new BeanDescriptionCache(context), house);
        setter.setContext(context);
        assertThrows(NullPointerException.class, () -> setter.setComplexProperty(null, "any"), "expected NullPointerException when property name is null");
    }
}
