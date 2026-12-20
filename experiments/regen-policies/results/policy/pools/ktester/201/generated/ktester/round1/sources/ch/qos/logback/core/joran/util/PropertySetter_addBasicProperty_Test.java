package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.StringUtil;
import java.lang.reflect.Method;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import org.mockito.*;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class PropertySetter_addBasicProperty_Test {

    /**
     * shared Logback context used by all tests
     */
    private static Context context;

    /**
     * helper that inspects the {@link StatusManager} of the context
     */
//     private StatusChecker statusChecker;

    /**
     * bean on which the {@link PropertySetter} will act
     */
    private DoorHolder bean;

    /**
     * the class under test
     */
    private PropertySetter setter;

    /**
     * mock that simulates {@link AggregationAssessor} behaviour
     */
    @Mock
    private AggregationAssessor aggregationAssessorMock;

    public static class DoorHolder {

        private final List<String> doors = new ArrayList<>();

        public void addDoor(String door) {
            doors.add(door);
        }

        public List<String> getDoors() {
            return doors;
        }
    }

    public static class SimplePropertyHolder {

        private final List<String> values = new ArrayList<>();

        public void addSimpleproperty(String v) {
            values.add(v);
        }

        public List<String> getValues() {
            return values;
        }
    }

    public static class AlreadyCapitalizedHolder {

        private final List<String> values = new ArrayList<>();

        public void addAlreadyCapitalized(String v) {
            values.add(v);
        }

        public List<String> getValues() {
            return values;
        }
    }

    public static class NoParamHolder {

        public void addNoParam() {
            // nothing
        }
    }

    public static class BadParamHolder {

        public void addBad(String a, String b) {
            // nothing
        }
    }

    public static class PrimitiveHolder {

        private int value;

        public void addIntPrimitive(int v) {
            this.value = v;
        }

        public int getValue() {
            return value;
        }
    }

    public static class IntegerHolder {

        private Integer value;

        public void addIntProperty(Integer v) {
            this.value = v;
        }

        public Integer getValue() {
            return value;
        }
    }

    public static class NullConversionHolder {

        private Object obj;

        public void addCustomObject(Object o) {
            this.obj = o;
        }

        public Object getObj() {
            return obj;
        }
    }

    public static class EmptyStringHolder {

        private String value;

        public void addStringProp(String v) {
            this.value = v;
        }

        public String getValue() {
            return value;
        }
    }

    public static class FaultyHolder {

        public void addFaultyProp(String v) {
            throw new IllegalStateException("faulty");
        }
    }

    /**
     * Very small helper that mirrors the behaviour required by the original
     * {@code StatusChecker}.  It records the {@link Status} objects attached to
     * a {@link Context}'s {@link StatusManager} and provides utility methods
     * used in the assertions.
     */
    private static class SimpleStatusChecker {

        private final StatusManager statusManager;

        SimpleStatusChecker(Context ctx) {
            this.statusManager = ctx.getStatusManager();
        }

        /**
         * Returns the total number of error‑level status entries.
         */
        int getErrorCount() {
            int cnt = 0;
            for (Status s : statusManager.getCopyOfStatusList()) {
                if (s.getLevel() == Status.ERROR) {
                    cnt++;
                }
            }
            return cnt;
        }

        /**
         * Returns a copy of all recorded status objects.
         */
        List<Status> getAllStatus() {
            return new ArrayList<>(statusManager.getCopyOfStatusList());
        }

        /**
         * Checks whether any status message contains the given substring.
         */
        boolean containsMessage(String substr) {
            for (Status s : statusManager.getCopyOfStatusList()) {
                if (s.getMessage() != null && s.getMessage().contains(substr)) {
                    return true;
                }
            }
            return false;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh context for each test – this also gives us a clean StatusManager
        context = new ContextBase();
        // initialise the status‑checker
        statusChecker = new SimpleStatusChecker(context);
        // generic bean – each test will replace it with a concrete one
//         bean = new Object();
        // PropertySetter needs a BeanDescriptionCache bound to a context
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        setter = new PropertySetter(cache, bean);
        setter.setContext(context);
        // inject the mocked AggregationAssessor via reflection
        java.lang.reflect.Field aggField = PropertySetter.class.getDeclaredField("aggregationAssessor");
        aggField.setAccessible(true);
        aggField.set(setter, aggregationAssessorMock);
    }

    @Test
    void addBasicPropertyAddsElementToCollection() {
        bean = new DoorHolder();
        setter = spy(new PropertySetter(new BeanDescriptionCache(context), bean));
        setter.setContext(context);
        // inject mock aggregation assessor
        java.lang.reflect.Field aggField = PropertySetter.class.getDeclaredField("aggregationAssessor");
        aggField.setAccessible(true);
        aggField.set(setter, aggregationAssessorMock);
        Method adder = DoorHolder.class.getMethod("addDoor", String.class);
        when(aggregationAssessorMock.findAdderMethod("Door")).thenReturn(adder);
        setter.addBasicProperty("door", "front");
        DoorHolder dh = (DoorHolder) bean;
        assertEquals(1, dh.getDoors().size(), "The door should have been added to the collection");
        assertEquals("front", dh.getDoors().get(0));
    }

    @Test
    void addBasicPropertyIgnoresNullValue() {
        bean = new DoorHolder();
        setter = new PropertySetter(new BeanDescriptionCache(context), bean);
        setter.setContext(context);
        // No interaction with aggregationAssessorMock should happen
        setter.addBasicProperty("door", null);
        DoorHolder dh = (DoorHolder) bean;
        assertTrue(dh.getDoors().isEmpty(), "No door must be added when the value is null");
        assertTrue(statusChecker.getAllStatus().isEmpty(), "No error should be logged for a null value");
    }

    @Test
    void addBasicPropertyLogsErrorWhenNoAdderFound() {
        bean = new DoorHolder();
        setter = new PropertySetter(new BeanDescriptionCache(context), bean);
        setter.setContext(context);
        when(aggregationAssessorMock.findAdderMethod("Window")).thenReturn(null);
        setter.addBasicProperty("window", "big");
        DoorHolder dh = (DoorHolder) bean;
        assertTrue(dh.getDoors().isEmpty(), "Bean should remain unchanged when no adder exists");
        assertEquals(1, statusChecker.getErrorCount(), "An error should have been recorded for the missing adder");
        assertTrue(statusChecker.containsMessage("No adder for property [Window]"), "Error message must mention the missing adder");
    }

//     @Test
//     void conversionFailureLogsError() throws Exception {
//         bean = new IntegerHolder();
//         setter = spy(new PropertySetter(new BeanDescriptionCache(context), bean));
//         setter.setContext(context);
//         // inject mock aggregation assessor
//         java.lang.reflect.Field aggField = PropertySetter.class.getDeclaredField("aggregationAssessor");
//         aggField.setAccessible(true);
//         aggField.set(setter, aggregationAssessorMock);
//         Method adder = IntegerHolder.class.getMethod("addIntProperty", Integer.class);
//         when(aggregationAssessorMock.findAdderMethod("IntProperty")).thenReturn(adder);
//         try (MockedStatic<StringToObjectConverter> mocked = mockStatic(StringToObjectConverter.class)) {
//             mocked.when(() -> StringToObjectConverter.convertArg(any(), eq("notANumber"), eq(Integer.class))).thenThrow(new NumberFormatException("For input string: \"notANumber\""));
//             setter.addBasicProperty("intProperty", "notANumber");
//             assertEquals(1, statusChecker.getErrorCount(), "Conversion failure should be logged as an error");
//             assertTrue(statusChecker.containsMessage("Conversion to type [class java.lang.Integer] failed."), "Error message must contain conversion failure hint");
//         }
//     }

//     @Test
//     void conversionReturnsNullDoesNotInvokeAdder() throws Exception {
//         bean = new NullConversionHolder();
//         setter = spy(new PropertySetter(new BeanDescriptionCache(context), bean));
//         setter.setContext(context);
//         java.lang.reflect.Field aggField = PropertySetter.class.getDeclaredField("aggregationAssessor");
//         aggField.setAccessible(true);
//         aggField.set(setter, aggregationAssessorMock);
//         Method adder = NullConversionHolder.class.getMethod("addCustomObject", Object.class);
//         when(aggregationAssessorMock.findAdderMethod("CustomObject")).thenReturn(adder);
//         try (MockedStatic<StringToObjectConverter> mocked = mockStatic(StringToObjectConverter.class)) {
//             mocked.when(() -> StringToObjectConverter.convertArg(any(), eq("nullValueIndicator"), eq(Object.class))).thenReturn(null);
//             setter.addBasicProperty("customObject", "nullValueIndicator");
//             verify(setter, never()).invokeMethodWithSingleParameterOnThisObject(any(Method.class), any());
//             assertTrue(statusChecker.getAllStatus().isEmpty(), "No error should be logged when conversion returns null");
//         }
//     }

//     @Test
//     void successfulConversionAndInvocation() throws Exception {
//         bean = new IntegerHolder();
//         setter = spy(new PropertySetter(new BeanDescriptionCache(context), bean));
//         setter.setContext(context);
//         java.lang.reflect.Field aggField = PropertySetter.class.getDeclaredField("aggregationAssessor");
//         aggField.setAccessible(true);
//         aggField.set(setter, aggregationAssessorMock);
//         Method adder = IntegerHolder.class.getMethod("addIntProperty", Integer.class);
//         when(aggregationAssessorMock.findAdderMethod("ListItem")).thenReturn(adder);
//         try (MockedStatic<StringToObjectConverter> mocked = mockStatic(StringToObjectConverter.class)) {
//             mocked.when(() -> StringToObjectConverter.convertArg(any(), eq("42"), eq(Integer.class))).thenReturn(42);
//             setter.addBasicProperty("listItem", "42");
//             verify(setter, times(1)).invokeMethodWithSingleParameterOnThisObject(eq(adder), eq(42));
//             assertTrue(statusChecker.getAllStatus().isEmpty(), "Successful conversion should not generate any error status");
//         }
//     }

//     @Test
//     void nameCapitalizationIsApplied() throws Exception {
//         bean = new SimplePropertyHolder();
//         setter = spy(new PropertySetter(new BeanDescriptionCache(context), bean));
//         setter.setContext(context);
//         java.lang.reflect.Field aggField = PropertySetter.class.getDeclaredField("aggregationAssessor");
//         aggField.setAccessible(true);
//         aggField.set(setter, aggregationAssessorMock);
//         Method adder = SimplePropertyHolder.class.getMethod("addSimpleproperty", String.class);
//         when(aggregationAssessorMock.findAdderMethod("Simpleproperty")).thenReturn(adder);
//         try (MockedStatic<StringToObjectConverter> mocked = mockStatic(StringToObjectConverter.class)) {
//             mocked.when(() -> StringToObjectConverter.convertArg(any(), eq("value"), eq(String.class))).thenReturn("value");
//             setter.addBasicProperty("simpleproperty", "value");
//             verify(setter, times(1)).invokeMethodWithSingleParameterOnThisObject(eq(adder), eq("value"));
//             assertTrue(statusChecker.getAllStatus().isEmpty(), "No error should be logged for a correctly capitalised name");
//         }
//     }

//     @Test
//     void alreadyCapitalizedNameIsHandledWithoutChange() throws Exception {
//         bean = new AlreadyCapitalizedHolder();
//         setter = spy(new PropertySetter(new BeanDescriptionCache(context), bean));
//         setter.setContext(context);
//         java.lang.reflect.Field aggField = PropertySetter.class.getDeclaredField("aggregationAssessor");
//         aggField.setAccessible(true);
//         aggField.set(setter, aggregationAssessorMock);
//         Method adder = AlreadyCapitalizedHolder.class.getMethod("addAlreadyCapitalized", String.class);
//         when(aggregationAssessorMock.findAdderMethod("AlreadyCapitalized")).thenReturn(adder);
//         try (MockedStatic<StringToObjectConverter> mocked = mockStatic(StringToObjectConverter.class)) {
//             mocked.when(() -> StringToObjectConverter.convertArg(any(), eq("value"), eq(String.class))).thenReturn("value");
//             setter.addBasicProperty("AlreadyCapitalized", "value");
//             verify(setter, times(1)).invokeMethodWithSingleParameterOnThisObject(eq(adder), eq("value"));
//             assertTrue(statusChecker.getAllStatus().isEmpty(), "No error should be logged for an already‑capitalised name");
//         }
//     }

//     @Test
//     void emptyStringConversionInvokesAdder() throws Exception {
//         bean = new EmptyStringHolder();
//         setter = spy(new PropertySetter(new BeanDescriptionCache(context), bean));
//         setter.setContext(context);
//         java.lang.reflect.Field aggField = PropertySetter.class.getDeclaredField("aggregationAssessor");
//         aggField.setAccessible(true);
//         aggField.set(setter, aggregationAssessorMock);
//         Method adder = EmptyStringHolder.class.getMethod("addStringProp", String.class);
//         when(aggregationAssessorMock.findAdderMethod("StringProp")).thenReturn(adder);
//         try (MockedStatic<StringToObjectConverter> mocked = mockStatic(StringToObjectConverter.class)) {
//             mocked.when(() -> StringToObjectConverter.convertArg(any(), eq(""), eq(String.class))).thenReturn("");
//             setter.addBasicProperty("stringProp", "");
//             verify(setter, times(1)).invokeMethodWithSingleParameterOnThisObject(eq(adder), eq(""));
//             assertTrue(statusChecker.getAllStatus().isEmpty(), "Empty string conversion should succeed without errors");
//         }
//     }

//     @Test
//     void invalidAdderSignatureCausesArrayIndexOutOfBoundsException() throws Exception {
//         bean = new NoParamHolder();
//         setter = new PropertySetter(new BeanDescriptionCache(context), bean);
//         setter.setContext(context);
//         Method adder = NoParamHolder.class.getMethod("addNoParam");
//         when(aggregationAssessorMock.findAdderMethod("NoParam")).thenReturn(adder);
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> setter.addBasicProperty("noParam", "any"));
//     }

//     @Test
//     void invocationExceptionIsLogged() throws Exception {
//         bean = new FaultyHolder();
//         setter = spy(new PropertySetter(new BeanDescriptionCache(context), bean));
//         setter.setContext(context);
//         java.lang.reflect.Field aggField = PropertySetter.class.getDeclaredField("aggregationAssessor");
//         aggField.setAccessible(true);
//         aggField.set(setter, aggregationAssessorMock);
//         Method adder = FaultyHolder.class.getMethod("addFaultyProp", String.class);
//         when(aggregationAssessorMock.findAdderMethod("FaultyProp")).thenReturn(adder);
//         // Force the helper that actually invokes the method to throw
//         doThrow(new IllegalStateException("forced failure")).when(setter).invokeMethodWithSingleParameterOnThisObject(eq(adder), any());
//         setter.addBasicProperty("faultyProp", "123");
//         assertEquals(1, statusChecker.getErrorCount(), "Invocation failure should be logged as an error");
//         assertTrue(statusChecker.containsMessage("Failed to invoke adder method"), "Error message should indicate invocation failure");
//     }

//     @Test
//     void conversionToPrimitiveTypeIsHandled() throws Exception {
//         bean = new PrimitiveHolder();
//         setter = spy(new PropertySetter(new BeanDescriptionCache(context), bean));
//         setter.setContext(context);
//         java.lang.reflect.Field aggField = PropertySetter.class.getDeclaredField("aggregationAssessor");
//         aggField.setAccessible(true);
//         aggField.set(setter, aggregationAssessorMock);
//         Method adder = PrimitiveHolder.class.getMethod("addIntPrimitive", int.class);
//         when(aggregationAssessorMock.findAdderMethod("IntPrimitiveProp")).thenReturn(adder);
//         try (MockedStatic<StringToObjectConverter> mocked = mockStatic(StringToObjectConverter.class)) {
//             mocked.when(() -> StringToObjectConverter.convertArg(any(), eq("7"), eq(int.class))).thenReturn(7);
//             setter.addBasicProperty("intPrimitiveProp", "7");
//             verify(setter, times(1)).invokeMethodWithSingleParameterOnThisObject(eq(adder), eq(7));
//             assertTrue(statusChecker.getAllStatus().isEmpty(), "Primitive conversion should not generate errors");
//         }
//     }

    @Test
    void nullNameParameterThrowsNullPointerException() {
        // StringUtil.capitalizeFirstLetter does not accept null
        assertThrows(NullPointerException.class, () -> setter.addBasicProperty(null, "any"));
    }

    @Test
    void aggregationAssessorRuntimeExceptionPropagates() throws Exception {
        bean = new DoorHolder();
        setter = new PropertySetter(new BeanDescriptionCache(context), bean);
        setter.setContext(context);
        when(aggregationAssessorMock.findAdderMethod(anyString())).thenThrow(new RuntimeException("boom"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> setter.addBasicProperty("someProp", "value"));
        assertEquals("boom", ex.getMessage(), "The RuntimeException from AggregationAssessor should propagate");
    }

//     @Test
//     void sanityCheckExceptionPropagates() throws Exception {
//         bean = new BadParamHolder();
//         setter = new PropertySetter(new BeanDescriptionCache(context), bean);
//         setter.setContext(context);
//         Method adder = BadParamHolder.class.getMethod("addBad", String.class, String.class);
//         when(aggregationAssessorMock.findAdderMethod("BadProp")).thenReturn(adder);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> setter.addBasicProperty("badProp", "value"));
//         assertNotNull(ex);
//     }

//     @Test
//     void conversionThrowsErrorIsCaughtAndLogged() throws Exception {
//         bean = new IntegerHolder();
//         setter = spy(new PropertySetter(new BeanDescriptionCache(context), bean));
//         setter.setContext(context);
//         java.lang.reflect.Field aggField = PropertySetter.class.getDeclaredField("aggregationAssessor");
//         aggField.setAccessible(true);
//         aggField.set(setter, aggregationAssessorMock);
//         Method adder = IntegerHolder.class.getMethod("addIntProperty", Integer.class);
//         when(aggregationAssessorMock.findAdderMethod("IntProp")).thenReturn(adder);
//         try (MockedStatic<StringToObjectConverter> mocked = mockStatic(StringToObjectConverter.class)) {
//             mocked.when(() -> StringToObjectConverter.convertArg(any(), eq("123"), eq(Integer.class))).thenThrow(new AssertionError("assertion failure"));
//             setter.addBasicProperty("intProp", "123");
//             assertEquals(1, statusChecker.getErrorCount(), "Error thrown as an Error should be caught and logged");
//             assertTrue(statusChecker.containsMessage("Conversion to type"), "Logged message should mention conversion failure");
//         }
//     }
}