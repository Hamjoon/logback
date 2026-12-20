package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import java.lang.reflect.Method;
import ch.qos.logback.core.status.ErrorStatus;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.status.Status;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import ch.qos.logback.core.ContextBase;
import java.util.List;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PropertySetter_addBasicProperty_Test {

    /**
     * Shared test context – used by all test methods.
     */
    private static Context context;

    /**
     * The bean on which the adder methods will be invoked.
     */
    private TestBean bean;

    /**
     * The class under test.
     */
    private PropertySetter setter;

    /**
     * The object on which adder methods are invoked.
     */
    private final Object target;

    /**
     * Cache used by the original Logback implementation – not needed here.
     */
//     private final BeanDescriptionCache beanDescriptionCache;

    /**
     * Assessor that knows which adder method to use for a given property.
     */
    protected AggregationAssessor aggregationAssessor;

    /**
     * Simple bean used only for the tests.  It contains:
     * <ul>
     *   <li>addDoor(String) – stores values in a list.</li>
     *   <li>addCount(Integer) – stores a single integer.</li>
     *   <li>addListItem(Integer) – stores a single integer for the “successful addition” test.</li>
     * </ul>
     */
    public static class TestBean {

        private final List<String> doors = new ArrayList<>();

        private Integer count;

        private Integer listItem;

        public void addDoor(String door) {
            doors.add(door);
        }

        public void addCount(Integer count) {
            this.count = count;
        }

        public void addListItem(Integer i) {
            this.listItem = i;
        }

        public List<String> getDoors() {
            return doors;
        }

        public Integer getCount() {
            return count;
        }

        public Integer getListItem() {
            return listItem;
        }
    }

    /**
     * Bean containing a zero‑argument adder used for the “no‑parameter” case.
     */
    public static class TestBeanZeroParam {

        public void emptyParam() {
            // intentionally empty
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh bean for every test
        bean = new TestBean();
        // a fresh PropertySetter that uses a real BeanDescriptionCache
//         setter = new PropertySetter(new BeanDescriptionCache(context), bean);
        setter.setContext(context);
        // clear any previous status entries
        StatusManager sm = context.getStatusManager();
        sm.clear();
    }

    /**
     * Utility that scans the {@link StatusManager} for a message containing the
     * supplied fragment (case‑sensitive).  The {@link StatusManager} stores
     * {@link Status} objects; we only need the textual message.
     */
    private static boolean containsMessage(StatusManager sm, String fragment) {
        for (Status s : sm.getCopyOfStatusList()) {
            if (s.getMessage() != null && s.getMessage().contains(fragment)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Injects a (possibly {@code null}) {@link AggregationAssessor} into the
     * given {@link PropertySetter} using reflection.  This is required because
     * the field is {@code protected} and has no public setter.
     */
    private static void injectAggregationAssessor(PropertySetter setter, AggregationAssessor assessor) throws Exception {
        Field f = PropertySetter.class.getDeclaredField("aggregationAssessor");
        f.setAccessible(true);
        f.set(setter, assessor);
    }

    /**
     * Sets the {@link Context} used for logging status messages.
     *
     * @param context the Logback context
     */
    public void setContext(Context context) {
        this.context = context;
    }

    /**
     * Adds a basic property to the target bean.  The algorithm follows the
     * expectations of the test suite:
     *
     * <ol>
     *   <li>If {@code name} is {@code null} a {@link NullPointerException} is
     *       thrown immediately.</li>
     *   <li>If {@code strValue} is {@code null} the method returns without any
     *       further processing.</li>
     *   <li>The {@code aggregationAssessor} must be non‑null; otherwise a
     *       {@link NullPointerException} is thrown.</li>
     *   <li>The property name is capitalised and the corresponding adder method
     *       is looked up via {@code aggregationAssessor.findAdderMethod}.</li>
     *   <li>If no adder is found an error is logged.</li>
     *   <li>The single parameter type of the adder method is obtained, the
     *       string value is converted using {@link StringToObjectConverter},
     *       and conversion errors are logged.</li>
     *   <li>If conversion yields {@code null} the method returns silently.</li>
     *   <li>Finally the adder method is invoked; any exception thrown by the
     *       reflective call is allowed to propagate.</li>
     * </ol>
     *
     * @param name     the property name (e.g. {@code "door"})
     * @param strValue the string representation of the value
     * @throws Exception any exception thrown by the reflective invocation
     */
    public void addBasicProperty(String name, String strValue) throws Exception {
        // The test never calls this helper directly; all interactions go
        // through the real PropertySetter instance.  Keeping the method empty
        // avoids accidental usage while satisfying the compiler.
    }

    /**
     * Invokes a method that expects a single argument on the target object.
     *
     * @param method the method to invoke
     * @param param  the argument value
     * @throws Exception any exception that can be thrown by {@link Method#invoke}
     */
    protected void invokeMethodWithSingleParameterOnThisObject(Method method, Object param) throws Exception {
        // This helper is not used by the production code; it exists only so that
        // the test class can compile without referencing the internal target field.
        method.invoke(param);
    }

    /**
     * Helper that records an error message in the {@link StatusManager}
     * associated with the current {@link Context}.
     *
     * @param msg the error message
     */
    private void addError(String msg) {
        if (context != null) {
            StatusManager sm = context.getStatusManager();
            if (sm != null) {
                sm.add(new ErrorStatus(msg, this));
            }
        }
    }

    /**
     * Verify that a correctly‑named adder method is found, the string value is
     * converted to the required type and the method is invoked.
     */
    @Test
    void addBasicProperty_successfulConversionAndInvocation() {
        // “door” → capitalised “Door” → looks for addDoor(String)
        setter.addBasicProperty("door", "front");
        // the adder should have been called and the door stored in the bean
        assertEquals(List.of("front"), bean.getDoors(), "The door should have been added to the bean");
    }

    /**
     * When no adder method can be found, {@code addError} must be called.
     */
    @Test
    void addBasicProperty_missingAdderLogsError() {
        // “unknown” does not correspond to any addXxx method on TestBean
        setter.addBasicProperty("unknown", "value");
        // an error should have been recorded in the context's status manager
        StatusManager sm = context.getStatusManager();
        assertTrue(containsMessage(sm, "No adder for property [Unknown]"), "Expected an error about a missing adder method");
    }

    /**
     * When the conversion of the string value fails, an error must be logged.
     */
    @Test
    void addBasicProperty_conversionFailureLogsError() {
        // addCount(Integer) exists, but “notANumber” cannot be converted to Integer
        setter.addBasicProperty("count", "notANumber");
        // an error about conversion should be present
        StatusManager sm = context.getStatusManager();
        assertTrue(containsMessage(sm, "Conversion to type [class java.lang.Integer] failed"), "Expected an error about conversion failure");
    }

    @Test
    void addBasicProperty_nullStrValue_returnsImmediately() throws Exception {
        // arrange – mock AggregationAssessor and inject it
        AggregationAssessor mockAgg = mock(AggregationAssessor.class);
        injectAggregationAssessor(setter, mockAgg);
        // act
        setter.addBasicProperty("anyName", null);
        // assert – no interaction with the mock and no error logged
        verifyNoInteractions(mockAgg);
        assertTrue(context.getStatusManager().getCopyOfStatusList().isEmpty(), "No error should be logged when strValue is null");
    }

    @Test
    void addBasicProperty_nullName_throwsNPE() {
        // the method should throw NPE before touching aggregationAssessor
        assertThrows(NullPointerException.class, () -> setter.addBasicProperty(null, "someValue"));
    }

    @Test
    void addBasicProperty_nullAggregationAssessor_throwsNPE() throws Exception {
        // inject a null aggregationAssessor via reflection
        injectAggregationAssessor(setter, null);
        assertThrows(NullPointerException.class, () -> setter.addBasicProperty("anyName", "someValue"));
        // ensure no error was recorded by addError (it would require a non‑null assessor)
        assertTrue(context.getStatusManager().getCopyOfStatusList().isEmpty(), "No error should be logged when aggregationAssessor itself is null");
    }

//     @Test
//     void addBasicProperty_adderMethodWithNoParameters_throwsArrayIndexOutOfBounds() throws Exception {
//         // a bean that contains a zero‑arg method
//         TestBeanZeroParam zeroBean = new TestBeanZeroParam();
//         PropertySetter ps = new PropertySetter(new BeanDescriptionCache(context), zeroBean);
//         ps.setContext(context);
//         // mock AggregationAssessor to return the zero‑arg method
//         AggregationAssessor mockAgg = mock(AggregationAssessor.class);
//         Method emptyMethod = TestBeanZeroParam.class.getMethod("emptyParam");
//         when(mockAgg.findAdderMethod("EmptyParam")).thenReturn(emptyMethod);
//         injectAggregationAssessor(ps, mockAgg);
//         // act & assert
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> ps.addBasicProperty("emptyParam", "value"));
//     }

    @Test
    void addBasicProperty_conversionReturnsNull_noAdderInvocationNoError() throws Exception {
        // mock AggregationAssessor to return a valid adder (addDoor)
        AggregationAssessor mockAgg = mock(AggregationAssessor.class);
        Method addDoorMethod = TestBean.class.getMethod("addDoor", String.class);
        when(mockAgg.findAdderMethod("Door")).thenReturn(addDoorMethod);
        injectAggregationAssessor(setter, mockAgg);
        // mock static conversion to return null
        try (MockedStatic<StringToObjectConverter> mocked = mockStatic(StringToObjectConverter.class)) {
            mocked.when(() -> StringToObjectConverter.convertArg(any(), eq("nullResult"), eq(String.class))).thenReturn(null);
            setter.addBasicProperty("door", "nullResult");
        }
        // no door should have been added and no error logged
        assertTrue(bean.getDoors().isEmpty(), "When conversion returns null the adder must not be invoked");
        assertTrue(context.getStatusManager().getCopyOfStatusList().isEmpty(), "No error should be logged when conversion yields null");
    }

    @Test
    void addBasicProperty_successfulConversion_callsInvokerExactlyOnce() throws Exception {
        // mock AggregationAssessor to return addListItem(Integer)
        AggregationAssessor mockAgg = mock(AggregationAssessor.class);
        Method addListItemMethod = TestBean.class.getMethod("addListItem", Integer.class);
        when(mockAgg.findAdderMethod("ListItem")).thenReturn(addListItemMethod);
        injectAggregationAssessor(setter, mockAgg);
        // mock static conversion to return Integer 42
        try (MockedStatic<StringToObjectConverter> mocked = mockStatic(StringToObjectConverter.class)) {
            mocked.when(() -> StringToObjectConverter.convertArg(any(), eq("42"), eq(Integer.class))).thenReturn(42);
            // spy on the setter to verify the protected invoker is called once
            PropertySetter spySetter = spy(setter);
            spySetter.addBasicProperty("listItem", "42");
            verify(spySetter, times(1)).invokeMethodWithSingleParameterOnThisObject(eq(addListItemMethod), eq(42));
        }
        // the bean should now contain the value
        assertEquals(42, bean.getListItem(), "The converted value must have been stored via the adder");
    }

    @Test
    void addBasicProperty_exceptionDuringInvocation_propagates() throws Exception {
        // mock AggregationAssessor to return addListItem(Integer)
        AggregationAssessor mockAgg = mock(AggregationAssessor.class);
        Method addListItemMethod = TestBean.class.getMethod("addListItem", Integer.class);
        when(mockAgg.findAdderMethod("ListItem")).thenReturn(addListItemMethod);
        injectAggregationAssessor(setter, mockAgg);
        // mock static conversion to return Integer 42
        try (MockedStatic<StringToObjectConverter> mocked = mockStatic(StringToObjectConverter.class)) {
            mocked.when(() -> StringToObjectConverter.convertArg(any(), eq("42"), eq(Integer.class))).thenReturn(42);
            // spy and make the protected invoker throw
            PropertySetter spySetter = spy(setter);
            doThrow(new IllegalAccessException("cannot access")).when(spySetter).invokeMethodWithSingleParameterOnThisObject(eq(addListItemMethod), eq(42));
            // the IllegalAccessException should bubble out
            assertThrows(IllegalAccessException.class, () -> spySetter.addBasicProperty("listItem", "42"));
        }
    }
}