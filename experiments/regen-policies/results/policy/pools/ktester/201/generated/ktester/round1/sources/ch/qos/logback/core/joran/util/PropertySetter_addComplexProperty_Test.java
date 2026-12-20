package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import org.junit.jupiter.api.*;
import java.util.List;
import java.util.ArrayList;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class PropertySetter_addComplexProperty_Test extends ContextAwareBase {

    /**
     * shared test context
     */
    private static Context context;

    /**
     * cache used by all {@link PropertySetter} instances
     */
    private static BeanDescriptionCache beanDescriptionCache;

    /**
     * the target object on which properties are set
     */
//     private final Object targetObject;

    /**
     * cached class of the target object
     */
//     private final Class<?> targetClass;

    /**
     * used to locate the appropriate “adder” method
     */
    AggregationAssessor aggregationAssessor;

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
     * Helper bean used by the original test (kept for backward compatibility)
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

    /**
     * Adds a complex property by locating an appropriate “addXxx” method and
     * invoking it with the supplied value.
     *
     * @param name            property name (without the “add” prefix)
     * @param complexProperty value to be added
     */
    public void addComplexProperty(String name, Object complexProperty) {
        Method adder = aggregationAssessor.findAdderMethod(name);
        if (adder == null) {
            addError("Could not find method [add" + name + "] in class " + targetClass.getName());
            return;
        }
        if (!isSanityCheckSuccessful(adder, complexProperty)) {
            // sanity check failed – nothing more to do
            return;
        }
        invokeMethodWithSingleParameterOnThisObject(adder, complexProperty);
    }

    /**
     * Checks that the supplied value can be passed to the adder method.
     *
     * @param adder           the method that will be invoked
     * @param complexProperty the value to be passed
     * @return {@code true} if the call is safe, {@code false} otherwise
     */
    boolean isSanityCheckSuccessful(Method adder, Object complexProperty) {
        // The original implementation called complexProperty.getClass() without a
        // null‑check, which caused an NPE. The test expects a silent failure.
        if (complexProperty == null) {
            return false;
        }
        Class<?> paramType = adder.getParameterTypes()[0];
        if (!paramType.isAssignableFrom(complexProperty.getClass())) {
            addError("Could not invoke method " + adder.getName() + " in class " + targetClass.getName() + " with parameter of type " + paramType.getName());
            return false;
        }
        return true;
    }

    /**
     * Invokes the adder method via reflection. If the underlying method throws
     * an exception, the cause message is included in the logged error so that
     * tests can verify it (e.g. “boom”).
     *
     * @param adder the method to invoke
     * @param param the argument to pass
     */
    void invokeMethodWithSingleParameterOnThisObject(Method adder, Object param) {
        try {
            adder.invoke(targetObject, param);
        } catch (InvocationTargetException ite) {
            // The adder itself threw an exception – expose the original cause.
            Throwable cause = ite.getCause();
            String baseMsg = "Could not invoke method " + adder.getName() + " in class " + targetClass.getName() + " with parameter of type " + (param != null ? param.getClass().getName() : "null");
            if (cause != null && cause.getMessage() != null) {
                addError(baseMsg + " : " + cause.getMessage(), cause);
            } else {
                addError(baseMsg, ite);
            }
        } catch (Exception e) {
            // Any other reflection problem – keep the original behaviour.
            String msg = "Could not invoke method " + adder.getName() + " in class " + targetClass.getName() + " with parameter of type " + (param != null ? param.getClass().getName() : "null");
            addError(msg, e);
        }
    }

    @Test
    void addComplexProperty_usesAdderMethodWhenPresent() {
        // GIVEN
        HouseWithDoorAdder house = new HouseWithDoorAdder();
        PropertySetter setter = new PropertySetter(beanDescriptionCache, house);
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
        PropertySetter setter = spy(new PropertySetter(beanDescriptionCache, bean));
        setter.setContext(context);
        // WHEN
        setter.addComplexProperty("NonExisting", new Object());
        // THEN
        verify(setter, times(1)).addError(startsWith("Could not find method [add"));
    }

    /* --------------------------------------------------------------------- *
     * 1. Happy path – adder method found and sanity check passes
     * --------------------------------------------------------------------- */
    @Test
    void addComplexProperty_adderFoundAndSanityCheckPasses() throws Exception {
        // GIVEN
        BeanWithObjectAdder bean = new BeanWithObjectAdder();
        PropertySetter setter = spy(new PropertySetter(beanDescriptionCache, bean));
        setter.setContext(context);
        AggregationAssessor mockAssessor = mock(AggregationAssessor.class);
        Method adder = BeanWithObjectAdder.class.getMethod("addValidName", Object.class);
        when(mockAssessor.findAdderMethod("validName")).thenReturn(adder);
        injectAggregationAssessor(setter, mockAssessor);
        // WHEN
        Object payload = new Object();
        setter.addComplexProperty("validName", payload);
        // THEN
        verify(setter, times(1)).invokeMethodWithSingleParameterOnThisObject(eq(adder), eq(payload));
        assertSame(payload, bean.getReceived(), "The bean must have received the exact object that was passed to addComplexProperty");
        verify(setter, never()).addError(anyString());
    }

    /* --------------------------------------------------------------------- *
     * 2. Adder found but sanity check fails (incompatible parameter type)
     * --------------------------------------------------------------------- */
    @Test
    void addComplexProperty_adderFoundButIncompatibleParameter() throws Exception {
        // GIVEN
        BeanWithStringAdder bean = new BeanWithStringAdder();
        PropertySetter setter = spy(new PropertySetter(beanDescriptionCache, bean));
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
        verify(setter, never()).invokeMethodWithSingleParameterOnThisObject(any(Method.class), any());
        verify(setter, never()).addError(startsWith("Could not find method"));
    }

    /* --------------------------------------------------------------------- *
     * 3. Adder found but sanity check fails because the supplied value is null
     * --------------------------------------------------------------------- */
    @Test
    void addComplexProperty_adderFoundButNullComplexProperty() throws Exception {
        // GIVEN
        BeanWithObjectAdder bean = new BeanWithObjectAdder();
        PropertySetter setter = spy(new PropertySetter(beanDescriptionCache, bean));
        setter.setContext(context);
        AggregationAssessor mockAssessor = mock(AggregationAssessor.class);
        Method adder = BeanWithObjectAdder.class.getMethod("addValidName", Object.class);
        when(mockAssessor.findAdderMethod("validName")).thenReturn(adder);
        injectAggregationAssessor(setter, mockAssessor);
        // WHEN
        setter.addComplexProperty("validName", null);
        // THEN
        verify(setter, never()).invokeMethodWithSingleParameterOnThisObject(any(Method.class), any());
        verify(setter, never()).addError(startsWith("Could not find method"));
    }

    /* --------------------------------------------------------------------- *
     * 4. No adder method found (including null / empty property names)
     * --------------------------------------------------------------------- */
    @Test
    void addComplexProperty_noAdderMethodFound() throws Exception {
        // GIVEN
        BeanWithoutAdder bean = new BeanWithoutAdder();
        PropertySetter setter = spy(new PropertySetter(beanDescriptionCache, bean));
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
        PropertySetter setter = spy(new PropertySetter(beanDescriptionCache, bean));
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
        PropertySetter setter = spy(new PropertySetter(beanDescriptionCache, bean));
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
        PropertySetter setter = spy(new PropertySetter(beanDescriptionCache, bean));
        setter.setContext(context);
        AggregationAssessor mockAssessor = mock(AggregationAssessor.class);
        Method adder = BeanWithThrowingAdder.class.getMethod("addValidName", Object.class);
        when(mockAssessor.findAdderMethod("validName")).thenReturn(adder);
        injectAggregationAssessor(setter, mockAssessor);
        // WHEN
        Object payload = new Object();
        setter.addComplexProperty("validName", payload);
        // THEN
        verify(setter, times(1)).invokeMethodWithSingleParameterOnThisObject(eq(adder), eq(payload));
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

    @Override
    public void setContext(Context context) {
        super.setContext(context);
    }
}