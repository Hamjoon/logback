package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.util.AggregationType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class PropertySetter_addComplexProperty_Test {

    /**
     * shared test context
     */
    private static Context context;

    /**
     * cache used by all {@link PropertySetter} instances
     */
    private static BeanDescriptionCache beanDescriptionCache;

    /**
     * Helper bean that does **not** provide any {@code addXxx(...)} method.
     * It is used to verify that {@code PropertySetter} logs an error when the
     * adder method cannot be found.
     */
    static class BeanWithoutAdder {
        // intentionally empty
    }

    /**
     * Bean that provides a perfectly matching {@code addValidName(Object)} method.
     */
    static class BeanWithObjectAdder {

        private Object received;

        public void addValidName(Object o) {
            this.received = o;
        }

        Object getReceived() {
            return received;
        }
    }

    /**
     * Bean whose adder expects a {@code String} – used to provoke a sanity‑check failure.
     */
    static class BeanWithStringAdder {

        public void addInvalidType(String s) {
            // no‑op
        }
    }

    /**
     * Bean whose adder deliberately throws a runtime exception.
     */
    static class BeanWithThrowingAdder {

        public void addValidName(Object o) {
            throw new RuntimeException("boom");
        }
    }

    /* --------------------------------------------------------------------- *
     * Helper bean used by the two original tests (kept for backward compatibility)
     * --------------------------------------------------------------------- */
    static class HouseWithDoorAdder {

        private final List<Object> doors = new ArrayList<>();

        // the method name follows the convention expected by PropertySetter:
        // "add" + capitalised property name
        public void addDoor(Object door) {
            doors.add(door);
        }

        List<Object> getDoors() {
            return doors;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
        beanDescriptionCache = new BeanDescriptionCache(context);
    }

    /* --------------------------------------------------------------------- *
     * Utility to inject a mocked {@code AggregationAssessor} into a {@code PropertySetter}
     * --------------------------------------------------------------------- */
    private static void injectAggregationAssessor(PropertySetter setter, AggregationAssessor assessor) throws Exception {
        Field f = PropertySetter.class.getDeclaredField("aggregationAssessor");
        f.setAccessible(true);
        f.set(setter, assessor);
    }

    @Test
    void addComplexProperty_usesAdderMethodWhenPresent() {
        // GIVEN
        HouseWithDoorAdder house = new HouseWithDoorAdder();
        PropertySetter setter = new PropertySetter(beanDescriptionCache, house);
        // required for status handling
        setter.setContext(context);
        // WHEN
        String expectedDoor = "frontDoor";
        setter.addComplexProperty("Door", expectedDoor);
        // THEN
        List<Object> doors = house.getDoors();
        assertEquals(1, doors.size(), "Exactly one door should have been added");
        assertSame(expectedDoor, doors.get(0), "The added door must be the supplied object");
    }

    @Test
    void addComplexProperty_logsErrorWhenAdderMethodMissing() {
        // GIVEN
        BeanWithoutAdder bean = new BeanWithoutAdder();
        // Create a spy so that we can verify the protected addError(...) call.
        PropertySetter setter = Mockito.spy(new PropertySetter(beanDescriptionCache, bean));
        setter.setContext(context);
        // WHEN
        setter.addComplexProperty("NonExisting", new Object());
        // THEN
        // Verify that the protected addError method was invoked with a message that
        // starts with the expected prefix.
        verify(setter, times(1)).addError(startsWith("Could not find method [add"));
    }

    /* --------------------------------------------------------------------- *
     * 1. Happy path – adder method found and sanity check passes
     * --------------------------------------------------------------------- */
    @Test
    void addComplexProperty_adderFoundAndSanityCheckPasses() throws Exception {
        // GIVEN
        BeanWithObjectAdder bean = new BeanWithObjectAdder();
        PropertySetter setter = Mockito.spy(new PropertySetter(beanDescriptionCache, bean));
        setter.setContext(context);
        // mock AggregationAssessor to return the correct Method
        AggregationAssessor mockAssessor = mock(AggregationAssessor.class);
        Method adder = BeanWithObjectAdder.class.getMethod("addValidName", Object.class);
        when(mockAssessor.findAdderMethod("validName")).thenReturn(adder);
        injectAggregationAssessor(setter, mockAssessor);
        // WHEN
        Object payload = new Object();
        setter.addComplexProperty("validName", payload);
        // THEN
        // the adder should have been invoked exactly once
        verify(setter, times(1)).invokeMethodWithSingleParameterOnThisObject(eq(adder), eq(payload));
        assertSame(payload, bean.getReceived(), "The bean must have received the exact object that was passed to addComplexProperty");
        // no error should be logged
        verify(setter, never()).addError(anyString());
    }

    /* --------------------------------------------------------------------- *
     * 2. Adder found but sanity check fails (incompatible parameter type)
     * --------------------------------------------------------------------- */
    @Test
    void addComplexProperty_adderFoundButIncompatibleParameter() throws Exception {
        // GIVEN
        BeanWithStringAdder bean = new BeanWithStringAdder();
        PropertySetter setter = Mockito.spy(new PropertySetter(beanDescriptionCache, bean));
        setter.setContext(context);
        AggregationAssessor mockAssessor = mock(AggregationAssessor.class);
        Method adder = BeanWithStringAdder.class.getMethod("addInvalidType", String.class);
        when(mockAssessor.findAdderMethod("incompatible")).thenReturn(adder);
        injectAggregationAssessor(setter, mockAssessor);
        // WHEN
        // not a String
        Object payload = new Object();
        setter.addComplexProperty("incompatible", payload);
        // THEN
        // sanity check should reject the call → invokeMethodWithSingleParameterOnThisObject never called
        verify(setter, never()).invokeMethodWithSingleParameterOnThisObject(any(Method.class), any());
        // no “could not find method” error – the failure is internal
        verify(setter, never()).addError(startsWith("Could not find method"));
    }

    /* --------------------------------------------------------------------- *
     * 3. Adder found but sanity check fails because the supplied value is null
     * --------------------------------------------------------------------- */
    @Test
    void addComplexProperty_adderFoundButNullComplexProperty() throws Exception {
        // GIVEN
        BeanWithObjectAdder bean = new BeanWithObjectAdder();
        PropertySetter setter = Mockito.spy(new PropertySetter(beanDescriptionCache, bean));
        setter.setContext(context);
        AggregationAssessor mockAssessor = mock(AggregationAssessor.class);
        Method adder = BeanWithObjectAdder.class.getMethod("addValidName", Object.class);
        when(mockAssessor.findAdderMethod("validName")).thenReturn(adder);
        injectAggregationAssessor(setter, mockAssessor);
        // WHEN
        setter.addComplexProperty("validName", null);
        // THEN
        // sanity check should reject null → no reflective invocation
        verify(setter, never()).invokeMethodWithSingleParameterOnThisObject(any(Method.class), any());
        // still no “could not find method” error
        verify(setter, never()).addError(startsWith("Could not find method"));
    }

    /* --------------------------------------------------------------------- *
     * 4. No adder method found (including null / empty property names)
     * --------------------------------------------------------------------- */
    @Test
    void addComplexProperty_noAdderMethodFound() throws Exception {
        // GIVEN
        BeanWithoutAdder bean = new BeanWithoutAdder();
        PropertySetter setter = Mockito.spy(new PropertySetter(beanDescriptionCache, bean));
        setter.setContext(context);
        AggregationAssessor mockAssessor = mock(AggregationAssessor.class);
        when(mockAssessor.findAdderMethod("unknown")).thenReturn(null);
        injectAggregationAssessor(setter, mockAssessor);
        // WHEN
        setter.addComplexProperty("unknown", new Object());
        // THEN
        verify(setter, times(1)).addError(startsWith("Could not find method [addunknown]"));
        verify(setter, never()).invokeMethodWithSingleParameterOnThisObject(any(Method.class), any());
    }

    @Test
    void addComplexProperty_nullNameTreatedAsMissingAdder() throws Exception {
        // GIVEN
        BeanWithoutAdder bean = new BeanWithoutAdder();
        PropertySetter setter = Mockito.spy(new PropertySetter(beanDescriptionCache, bean));
        setter.setContext(context);
        AggregationAssessor mockAssessor = mock(AggregationAssessor.class);
        when(mockAssessor.findAdderMethod(null)).thenReturn(null);
        injectAggregationAssessor(setter, mockAssessor);
        // WHEN
        setter.addComplexProperty(null, new Object());
        // THEN
        verify(setter, times(1)).addError(startsWith("Could not find method [addnull]"));
        verify(setter, never()).invokeMethodWithSingleParameterOnThisObject(any(Method.class), any());
    }

    @Test
    void addComplexProperty_emptyNameTreatedAsMissingAdder() throws Exception {
        // GIVEN
        BeanWithoutAdder bean = new BeanWithoutAdder();
        PropertySetter setter = Mockito.spy(new PropertySetter(beanDescriptionCache, bean));
        setter.setContext(context);
        AggregationAssessor mockAssessor = mock(AggregationAssessor.class);
        when(mockAssessor.findAdderMethod("")).thenReturn(null);
        injectAggregationAssessor(setter, mockAssessor);
        // WHEN
        setter.addComplexProperty("", new Object());
        // THEN
        verify(setter, times(1)).addError(startsWith("Could not find method [add]"));
        verify(setter, never()).invokeMethodWithSingleParameterOnThisObject(any(Method.class), any());
    }

    /* --------------------------------------------------------------------- *
     * 5. Adder method throws an exception during reflective invocation
     * --------------------------------------------------------------------- */
    @Test
    void addComplexProperty_adderThrowsException_isHandledGracefully() throws Exception {
        // GIVEN
        BeanWithThrowingAdder bean = new BeanWithThrowingAdder();
        PropertySetter setter = Mockito.spy(new PropertySetter(beanDescriptionCache, bean));
        setter.setContext(context);
        AggregationAssessor mockAssessor = mock(AggregationAssessor.class);
        Method adder = BeanWithThrowingAdder.class.getMethod("addValidName", Object.class);
        when(mockAssessor.findAdderMethod("validName")).thenReturn(adder);
        injectAggregationAssessor(setter, mockAssessor);
        // WHEN
        Object payload = new Object();
        setter.addComplexProperty("validName", payload);
        // THEN
        // the reflective call should have been attempted
        verify(setter, times(1)).invokeMethodWithSingleParameterOnThisObject(eq(adder), eq(payload));
        // the exception must be caught and reported via addError
        verify(setter, times(1)).addError(contains("boom"));
    }

    /* --------------------------------------------------------------------- *
     * 6. AggregationAssessor.findAdderMethod throws an unexpected exception
     * --------------------------------------------------------------------- */
    @Test
    void addComplexProperty_aggregationAssessorThrows_propagatesException() throws Exception {
        // GIVEN
        BeanWithObjectAdder bean = new BeanWithObjectAdder();
        PropertySetter setter = new PropertySetter(beanDescriptionCache, bean);
        setter.setContext(context);
        AggregationAssessor mockAssessor = mock(AggregationAssessor.class);
        when(mockAssessor.findAdderMethod("validName")).thenThrow(new RuntimeException("unexpected"));
        injectAggregationAssessor(setter, mockAssessor);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> setter.addComplexProperty("validName", new Object()));
        assertEquals("unexpected", ex.getMessage(), "The original exception from AggregationAssessor must propagate");
    }

    /* --------------------------------------------------------------------- *
     * 7. aggregationAssessor field is null – expect NPE
     * --------------------------------------------------------------------- */
    @Test
    void addComplexProperty_nullAggregationAssessor_throwsNPE() throws Exception {
        // GIVEN
        BeanWithObjectAdder bean = new BeanWithObjectAdder();
        PropertySetter setter = new PropertySetter(beanDescriptionCache, bean);
        setter.setContext(context);
        // force the aggregationAssessor field to null via reflection
        Field f = PropertySetter.class.getDeclaredField("aggregationAssessor");
        f.setAccessible(true);
        f.set(setter, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> setter.addComplexProperty("anyName", new Object()));
    }
}
