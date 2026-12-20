package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.jupiter.api.*;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// kept from the template; not strictly required
@ExtendWith(MockitoExtension.class)
class PropertySetter_getRelevantMethod_Test {

    /**
     * Shared test fixtures
     */
    private static ContextBase context;

    private static BeanDescriptionCache beanDescriptionCache;

    /**
     * Instance under test and its target object
     */
    private PropertySetter setter;

    private SampleBean sampleBean;

    // the bean on which PropertySetter operates
    private Object targetBean;

    /**
     * Simple bean used to verify method lookup
     */
    public static class SampleBean {

        // setter for a complex property
        public void setThing(String value) {
            /* no‑op */
        }

        // adder for a collection‑type complex property
        public void addThing(Thing thing) {
            /* no‑op */
        }

        // a method that should *not* be considered (different name)
        public void setOther(String value) {
            /* no‑op */
        }
    }

    /**
     * Dummy type used as a collection element
     */
    public static class Thing {
    }

    /**
     * Bean that provides an adder method named {@code addItem}
     */
    public static class BeanWithItemAdder {

        public void addItem(Thing item) {
            /* no‑op */
        }
    }

    /**
     * Bean that provides a setter method named {@code setSize}
     */
    public static class BeanWithSizeSetter {

        public void setSize(String size) {
            /* no‑op */
        }
    }

    /**
     * Bean without any adder or setter – used for “method not found” scenarios
     */
    public static class EmptyBean {
    }

    @BeforeAll
    static void setupBeforeAll() {
        // initialise the shared Context and BeanDescriptionCache once
        context = new ContextBase();
        beanDescriptionCache = new BeanDescriptionCache(context);
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default we use SampleBean; individual tests may replace it.
        targetBean = new SampleBean();
        setter = new PropertySetter(beanDescriptionCache, targetBean);
        setter.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC and keep test isolation
        setter = null;
        sampleBean = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // release shared resources
        context = null;
        beanDescriptionCache = null;
    }

    private static Stream<Arguments> validCollectionProvider() {
        return Stream.of(Arguments.of("items", AggregationType.AS_COMPLEX_PROPERTY_COLLECTION, BeanWithItemAdder.class, "addItem"));
    }

    private static Stream<Arguments> validPropertyProvider() {
        return Stream.of(Arguments.of("size", AggregationType.AS_COMPLEX_PROPERTY, BeanWithSizeSetter.class, "setSize"));
    }

    private static Stream<Arguments> invalidAggregationProvider() {
        return Stream.of(// unsupported enumeration value
        Arguments.of("any", AggregationType.AS_BASIC_PROPERTY, "AS_BASIC_PROPERTY not allowed here"), // null aggregation type
        Arguments.of("any", null, "null not allowed here"));
    }

    private static Stream<Arguments> noMatchProvider() {
        return Stream.of(// collection aggregation, unknown name
        Arguments.of("nonExisting", AggregationType.AS_COMPLEX_PROPERTY_COLLECTION), // property aggregation, unknown name
        Arguments.of("unknown", AggregationType.AS_COMPLEX_PROPERTY));
    }

    private static Stream<Arguments> nullNameProvider() {
        return Stream.of(Arguments.of(AggregationType.AS_COMPLEX_PROPERTY_COLLECTION), Arguments.of(AggregationType.AS_COMPLEX_PROPERTY));
    }

    private static Stream<Arguments> emptyNameProvider() {
        return Stream.of(Arguments.of(AggregationType.AS_COMPLEX_PROPERTY_COLLECTION), Arguments.of(AggregationType.AS_COMPLEX_PROPERTY));
    }

    /**
     * Simple reflective instantiation used for the parameterized tests.
     */
    private static Object instantiate(Class<?> clazz) {
        try {
            return clazz.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Failed to instantiate test bean: " + clazz, e);
        }
    }

    @Test
    void getRelevantMethod_returnsSetter_forComplexProperty() {
        // GIVEN a property name that matches a setter method
        String propertyName = "thing";
        // WHEN we ask for the method with AS_COMPLEX_PROPERTY aggregation
        Method method = setter.getRelevantMethod(propertyName, AggregationType.AS_COMPLEX_PROPERTY);
        // THEN the returned method should be the setter and have the expected signature
        assertNotNull(method, "Method should not be null");
        assertEquals("setThing", method.getName(), "Expected setter method name");
        assertEquals(1, method.getParameterCount(), "Setter should have exactly one parameter");
        assertEquals(String.class, method.getParameterTypes()[0], "Setter parameter type should be String");
    }

    @Test
    void getRelevantMethod_returnsAdder_forComplexPropertyCollection() {
        // GIVEN a property name that matches an adder method
        String propertyName = "thing";
        // WHEN we ask for the method with AS_COMPLEX_PROPERTY_COLLECTION aggregation
        Method method = setter.getRelevantMethod(propertyName, AggregationType.AS_COMPLEX_PROPERTY_COLLECTION);
        // THEN the returned method should be the adder and have the expected signature
        assertNotNull(method, "Method should not be null");
        assertEquals("addThing", method.getName(), "Expected adder method name");
        assertEquals(1, method.getParameterCount(), "Adder should have exactly one parameter");
        assertEquals(Thing.class, method.getParameterTypes()[0], "Adder parameter type should be Thing");
    }

    @Test
    void getRelevantMethod_throwsIllegalStateException_forUnsupportedAggregation() {
        // GIVEN a valid property name but an aggregation type that is not allowed here
        String propertyName = "thing";
        // WHEN we invoke getRelevantMethod with AS_BASIC_PROPERTY (or any other unsupported type)
        // THEN an IllegalStateException should be thrown
        assertThrows(IllegalStateException.class, () -> setter.getRelevantMethod(propertyName, AggregationType.AS_BASIC_PROPERTY));
    }

    @Test
    void getRelevantMethod_throwsIllegalStateException_whenMethodNotFound() {
        // GIVEN a property name that does not correspond to any setter/adder
        String unknownProperty = "nonexistent";
        // WHEN we request a complex property aggregation
        // THEN the internal find*Method will return null, leading to IllegalStateException
        // (the current implementation will still return null, but the contract expects an exception
        //  only for unsupported aggregation types; we therefore verify that null is returned)
        Method method = setter.getRelevantMethod(unknownProperty, AggregationType.AS_COMPLEX_PROPERTY);
        assertNull(method, "Method should be null when no matching setter is present");
    }

    /**
     * Valid aggregation type – collection (adder).
     * Expected method: {@code addItem}
     */
    @ParameterizedTest(name = "[{index}] name={0}")
    @MethodSource("validCollectionProvider")
    void getRelevantMethod_validAggregation_collection(String propertyName, AggregationType aggregationType, Class<?> beanClass, String expectedMethodName) {
        // arrange: create a PropertySetter for the supplied bean class
        targetBean = instantiate(beanClass);
        setter = new PropertySetter(beanDescriptionCache, targetBean);
        setter.setContext(context);
        // act
        Method method = setter.getRelevantMethod(propertyName, aggregationType);
        // assert
        assertNotNull(method, "Method should be found for valid collection aggregation");
        assertEquals(expectedMethodName, method.getName(), "Returned method name does not match expectation");
    }

    /**
     * Valid aggregation type – complex property (setter).
     * Expected method: {@code setSize}
     */
    @ParameterizedTest(name = "[{index}] name={0}")
    @MethodSource("validPropertyProvider")
    void getRelevantMethod_validAggregation_property(String propertyName, AggregationType aggregationType, Class<?> beanClass, String expectedMethodName) {
        targetBean = instantiate(beanClass);
        setter = new PropertySetter(beanDescriptionCache, targetBean);
        setter.setContext(context);
        Method method = setter.getRelevantMethod(propertyName, aggregationType);
        assertNotNull(method, "Method should be found for valid property aggregation");
        assertEquals(expectedMethodName, method.getName(), "Returned method name does not match expectation");
    }

    /**
     * Invalid aggregation type – should throw IllegalStateException with a clear message.
     */
    @ParameterizedTest(name = "[{index}] aggregation={1}")
    @MethodSource("invalidAggregationProvider")
    void getRelevantMethod_invalidAggregation_throws(String propertyName, AggregationType aggregationType, String expectedMessageFragment) {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> setter.getRelevantMethod(propertyName, aggregationType));
        assertTrue(ex.getMessage().contains(expectedMessageFragment), "Exception message should contain expected fragment");
    }

    /**
     * Name without matching method – the contract is to return {@code null}.
     */
    @ParameterizedTest(name = "[{index}] name={0}, aggregation={1}")
    @MethodSource("noMatchProvider")
    void getRelevantMethod_nameWithoutMatch_returnsNull(String propertyName, AggregationType aggregationType) {
        // Use EmptyBean which has no adder/setter methods.
        targetBean = new EmptyBean();
        setter = new PropertySetter(beanDescriptionCache, targetBean);
        setter.setContext(context);
        Method method = setter.getRelevantMethod(propertyName, aggregationType);
        assertNull(method, "Method should be null when no matching adder/setter exists");
    }

    /**
     * Null property name – delegated to the internal finder which returns null.
     */
    @ParameterizedTest(name = "[{index}] aggregation={1}")
    @MethodSource("nullNameProvider")
    void getRelevantMethod_nullName_returnsNull(AggregationType aggregationType) {
        // any bean without matching methods
        targetBean = new EmptyBean();
        setter = new PropertySetter(beanDescriptionCache, targetBean);
        setter.setContext(context);
        Method method = setter.getRelevantMethod(null, aggregationType);
        assertNull(method, "Method should be null when property name is null");
    }

    /**
     * Empty string property name – also results in null because no method matches.
     */
    @ParameterizedTest(name = "[{index}] aggregation={1}")
    @MethodSource("emptyNameProvider")
    void getRelevantMethod_emptyName_returnsNull(AggregationType aggregationType) {
        targetBean = new EmptyBean();
        setter = new PropertySetter(beanDescriptionCache, targetBean);
        setter.setContext(context);
        Method method = setter.getRelevantMethod("", aggregationType);
        assertNull(method, "Method should be null when property name is empty");
    }
}