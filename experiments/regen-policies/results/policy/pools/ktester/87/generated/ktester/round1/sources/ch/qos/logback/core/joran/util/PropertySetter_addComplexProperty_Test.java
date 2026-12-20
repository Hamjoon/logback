package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.util.AggregationType;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import static org.mockito.Mockito.*;
// corrected import
// import ch.qos.logback.core.status.StatusChecker;

// ← fixed import
@ExtendWith(MockitoExtension.class)
class PropertySetter_addComplexProperty_Test {

    /**
     * Shared test context.
     */
    private static Context context;

    /**
     * Helper that records status messages produced by {@link PropertySetter}.
     */
//     private static StatusChecker statusChecker;

    /**
     * The bean on which the adder method will be invoked.
     */
    private SimpleBean bean;

    /**
     * The {@link PropertySetter} under test.
     */
    private PropertySetter setter;

    /**
     * Mocked {@link AggregationAssessor} that drives method lookup.
     */
    @Mock
    private AggregationAssessor aggregationAssessorMock;

    /**
     * Minimal bean that offers a single {@code addBar(Object)} method.
     */
    public static class SimpleBean {

        private final List<Object> added = new ArrayList<>();

        public void addBar(Object o) {
            added.add(o);
        }

        public List<Object> getAdded() {
            return added;
        }
    }

    /**
     * Bean with an adder that accepts any {@code Object} – sanity check will pass.
     */
    public static class BeanWithObjectAdder {

        private final List<Object> added = new ArrayList<>();

        public void addFoo(Object o) {
            added.add(o);
        }

        public List<Object> getAdded() {
            return added;
        }
    }

    /**
     * Bean with an adder that accepts only {@code String} – used to force a sanity‑check failure.
     */
    public static class BeanWithStringAdder {

        private final List<String> added = new ArrayList<>();

        public void addBar(String s) {
            added.add(s);
        }

        public List<String> getAdded() {
            return added;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a real Context is required because BeanDescriptionCache needs it
        context = new ContextBase();
//         statusChecker = new StatusChecker(context);
    }

    @BeforeEach
    void setupBeforeEach() {
        // default bean for the majority of tests
        initSetter(new SimpleBean());
    }

    @AfterEach
    void teardownAfterEach() {
        statusChecker.reset();
    }

    @AfterAll
    static void teardownAfterAll() {
        context = null;
        statusChecker = null;
    }

    /**
     * Helper that creates a fresh {@link PropertySetter} for the supplied bean,
     * spies it and injects the {@code aggregationAssessorMock} via reflection.
     */
//     private void initSetter(Object newBean) {
//         this.bean = newBean;
//         BeanDescriptionCache cache = new BeanDescriptionCache(context);
//         PropertySetter real = new PropertySetter(cache, newBean);
//         real.setContext(context);
//         this.setter = spy(real);
//         try {
//             java.lang.reflect.Field f = PropertySetter.class.getDeclaredField("aggregationAssessor");
//             f.setAccessible(true);
//             f.set(this.setter, aggregationAssessorMock);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Verify that {@code addComplexProperty} correctly finds the {@code addBar}
     * method on {@link SimpleBean} and forwards the supplied argument.
     */
    @Test
    void shouldInvokeAdderMethodWhenPresent() {
        String expected = "myBarValue";
        setter.addComplexProperty("Bar", expected);
        SimpleBean simple = (SimpleBean) bean;
        assertEquals(1, simple.getAdded().size(), "The adder method should have been invoked once");
        assertEquals(expected, simple.getAdded().get(0), "The argument passed to the adder method should be stored");
        assertTrue(statusChecker.getStatusList().isEmpty(), "No error status should be present for a successful call");
    }

    /**
     * When no matching {@code addXxx} method exists, {@code addComplexProperty}
     * must log an error. The bean must remain unchanged.
     */
    @Test
    void shouldLogErrorWhenAdderMethodIsMissing() {
        setter.addComplexProperty("NonExisting", "value");
        SimpleBean simple = (SimpleBean) bean;
        assertTrue(simple.getAdded().isEmpty(), "Bean should not be modified when the adder method cannot be found");
        assertTrue(statusChecker.containsErrorMessageContaining("Could not find method [addNonExisting]"), "An appropriate error message should be logged");
    }

    @Test
    @DisplayName("Adder method found and sanity check passes – invoke adder")
    void shouldInvokeAdderWhenSanityCheckPasses() throws Exception {
        // arrange
        BeanWithObjectAdder objAdder = new BeanWithObjectAdder();
        initSetter(objAdder);
        Method adderMethod = BeanWithObjectAdder.class.getMethod("addFoo", Object.class);
        when(aggregationAssessorMock.findAdderMethod("Foo")).thenReturn(adderMethod);
        Object complexProperty = new Object();
        // act
        setter.addComplexProperty("Foo", complexProperty);
        // assert
        assertEquals(1, objAdder.getAdded().size(), "Adder should have been invoked once");
        assertSame(complexProperty, objAdder.getAdded().get(0), "Argument passed to the adder must be the original complexProperty");
        verify(setter, times(1)).invokeMethodWithSingleParameterOnThisObject(adderMethod, complexProperty);
        assertTrue(statusChecker.getStatusList().isEmpty(), "No error status should be present for a successful invocation");
    }

    @Test
    @DisplayName("Adder method found but sanity check fails – do not invoke")
    void shouldNotInvokeAdderWhenSanityCheckFails() throws Exception {
        // arrange
        BeanWithStringAdder stringAdder = new BeanWithStringAdder();
        initSetter(stringAdder);
        Method adderMethod = BeanWithStringAdder.class.getMethod("addBar", String.class);
        when(aggregationAssessorMock.findAdderMethod("Bar")).thenReturn(adderMethod);
        // not a String → sanity check fails
        Object complexProperty = new Object();
        // act
        setter.addComplexProperty("Bar", complexProperty);
        // assert
        assertTrue(stringAdder.getAdded().isEmpty(), "Adder should not be invoked when sanity check fails");
        verify(setter, never()).invokeMethodWithSingleParameterOnThisObject(any(Method.class), any());
        assertTrue(statusChecker.getStatusList().isEmpty(), "No error status should be logged when sanity check fails");
    }

    @Test
    @DisplayName("Adder method not found – error is logged")
    void shouldLogErrorWhenAdderMethodMissing() {
        // arrange
        SimpleBean simple = new SimpleBean();
        initSetter(simple);
        when(aggregationAssessorMock.findAdderMethod("Baz")).thenReturn(null);
        // act
        setter.addComplexProperty("Baz", new Object());
        // assert
        assertTrue(simple.getAdded().isEmpty(), "Bean should not be modified when adder method is missing");
        assertTrue(statusChecker.containsErrorMessageContaining("Could not find method [addBaz]"), "An appropriate error message should be logged");
    }

    @Test
    @DisplayName("Null property name – treated as missing method")
    void shouldLogErrorWhenNameIsNull() {
        // arrange
        SimpleBean simple = new SimpleBean();
        initSetter(simple);
        when(aggregationAssessorMock.findAdderMethod(null)).thenReturn(null);
        // act
        setter.addComplexProperty(null, new Object());
        // assert
        assertTrue(simple.getAdded().isEmpty(), "Bean should not be modified when name is null");
        assertTrue(statusChecker.containsErrorMessageContaining("Could not find method [addnull]"), "Error message should contain the generated method name for null property");
    }

    @Test
    @DisplayName("AggregationAssessor is null – NullPointerException is thrown")
    void shouldThrowNPEWhenAggregationAssessorIsNull() {
        // arrange – create a real PropertySetter and then nullify its assessor via reflection
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        PropertySetter realSetter = new PropertySetter(cache, new SimpleBean());
        realSetter.setContext(context);
        try {
            java.lang.reflect.Field f = PropertySetter.class.getDeclaredField("aggregationAssessor");
            f.setAccessible(true);
            f.set(realSetter, null);
        } catch (Exception e) {
            fail("Failed to nullify aggregationAssessor via reflection", e);
        }
        // act & assert
        assertThrows(NullPointerException.class, () -> realSetter.addComplexProperty("Foo", new Object()), "Calling addComplexProperty with a null aggregationAssessor should throw NPE");
    }
}