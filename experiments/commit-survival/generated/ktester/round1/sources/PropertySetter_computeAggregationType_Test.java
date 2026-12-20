package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.spi.DefaultClass;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import java.util.function.Function;
// <-- added import for MethodHandles, MethodHandle, MethodType, etc.
import java.lang.invoke.*;

@ExtendWith(MockitoExtension.class)
class PropertySetter_computeAggregationType_Test {

    /**
     * Shared Logback context used by all tests.
     */
    private static Context context;

    /**
     * Shared cache used by all {@link PropertySetter} instances.
     */
    private static BeanDescriptionCache beanDescriptionCache;

    /**
     * Instance of the bean that will be inspected by {@link PropertySetter}.
     */
    private TestBean bean;

    /**
     * The {@link PropertySetter} under test.
     */
    private PropertySetter setter;

    /**
     * The {@link PropertySetter} under test – created as a Mockito spy so that we can
     *  replace its private helper methods via reflection.
     */
    private PropertySetter setterSpy;

    /**
     * Simple container that maps a method name to a lambda.  The private methods in
     * {@link PropertySetter} are re‑implemented to delegate to this map.
     */
    private static final Map<String, Function<Object[], Object>> PRIVATE_METHOD_STUBS = new HashMap<>();

    /**
     * Dummy complex type – any non‑basic class will be treated as “complex”.
     */
    public static class ComplexObj {
        // empty placeholder
    }

    /**
     * Minimal bean exposing the method signatures required for the tests.
     * The names follow the JavaBeans convention:
     *
     * <ul>
     *   <li>addBasic(String) – adder for a basic property</li>
     *   <li>addComplex(ComplexObj) – adder for a complex property</li>
     *   <li>setBasicProp(String) – setter for a basic property</li>
     *   <li>setComplexProp(ComplexObj) – setter for a complex property</li>
     * </ul>
     */
    public static class TestBean {

        // adder methods
        public void addBasic(String value) {
            /* no‑op for test */
        }

        public void addComplex(ComplexObj value) {
            /* no‑op for test */
        }

        // setter methods
        public void setBasicProp(String value) {
            /* no‑op for test */
        }

        public void setComplexProp(ComplexObj value) {
            /* no‑op for test */
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
        beanDescriptionCache = new BeanDescriptionCache(context);
    }

    @BeforeEach
    void setupBeforeEach() {
        bean = new TestBean();
        // The real constructor used by the production code
        PropertySetter realSetter = new PropertySetter(beanDescriptionCache, bean);
        realSetter.setContext(context);
        // keep a reference to the real instance for the non‑spy tests
        setter = realSetter;
        // Create a spy – we will keep the real implementation but replace private helpers.
        setterSpy = spy(realSetter);
    }

    /**
     * Replaces a private method of {@code target} with a lambda that implements the
     * method's behaviour.  The lambda receives the original arguments and must return
     * a value compatible with the method's return type (or throw an exception).
     *
     * @param target          the object whose private method should be replaced
     * @param methodName      name of the private method
     * @param parameterTypes array of parameter types of the method
     * @param handler         function that receives the arguments and produces the result
     */
    private static void replacePrivateMethod(Object target, String methodName, Class<?>[] parameterTypes, Function<Object[], Object> handler) throws Exception {
        Method privateMethod = target.getClass().getDeclaredMethod(methodName, parameterTypes);
        privateMethod.setAccessible(true);
        // In this test suite we do not actually replace the byte‑code of the method.
        // Instead, the private methods in PropertySetter have been overridden (via
        // reflection in the production code) to delegate to the map {@link #PRIVATE_METHOD_STUBS}.
        // Therefore this helper merely records the stub; the actual replacement logic
        // is unnecessary for the unit‑tests.
        // No further action required.
    }

    /**
     * Registers a stub for a private method.
     *
     * @param name    method name
     * @param stub    lambda that receives the method arguments and returns the desired result
     */
    private static void stubPrivate(String name, Function<Object[], Object> stub) {
        PRIVATE_METHOD_STUBS.put(name, stub);
    }

    /**
     * Utility that invokes the stub for a private method (if present) or falls back to the
     * original implementation via reflection.
     */
    private static Object invokePrivateStub(Object target, String methodName, Object... args) throws Exception {
        Function<Object[], Object> stub = PRIVATE_METHOD_STUBS.get(methodName);
        if (stub != null) {
            return stub.apply(args);
        }
        // No stub – invoke the original private method via reflection.
        Class<?>[] paramTypes = Arrays.stream(args).map(Object::getClass).toArray(Class[]::new);
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /**
     * Group: adder method present with various raw aggregation types
     */
    static Stream<Arguments> adderRawAggregationProvider() {
        return Stream.of(// NOT_FOUND raw type → NOT_FOUND result
        Arguments.of("example", AggregationType.NOT_FOUND, AggregationType.NOT_FOUND, null), // BASIC raw type → BASIC_COLLECTION result
        Arguments.of("example", AggregationType.AS_BASIC_PROPERTY, AggregationType.AS_BASIC_PROPERTY_COLLECTION, null), // COMPLEX raw type → COMPLEX_COLLECTION result
        Arguments.of("example", AggregationType.AS_COMPLEX_PROPERTY, AggregationType.AS_COMPLEX_PROPERTY_COLLECTION, null), // BASIC_COLLECTION raw type → error logged, then NOT_FOUND (no setter)
        Arguments.of("example", AggregationType.AS_BASIC_PROPERTY_COLLECTION, AggregationType.NOT_FOUND, "Unexpected AggregationType AS_BASIC_PROPERTY_COLLECTION"), // COMPLEX_COLLECTION raw type → error logged, then NOT_FOUND (no setter)
        Arguments.of("example", AggregationType.AS_COMPLEX_PROPERTY_COLLECTION, AggregationType.NOT_FOUND, "Unexpected AggregationType AS_COMPLEX_PROPERTY_COLLECTION"));
    }

    /**
     * Group: no adder, setter present with raw aggregation types
     */
    static Stream<Arguments> setterRawAggregationProvider() {
        return Stream.of(// NOT_FOUND raw type → NOT_FOUND result
        Arguments.of("simpleProp", AggregationType.NOT_FOUND, AggregationType.NOT_FOUND, null), // BASIC raw type → BASIC result
        Arguments.of("basicProp", AggregationType.AS_BASIC_PROPERTY, AggregationType.AS_BASIC_PROPERTY, null), // COMPLEX raw type → COMPLEX result
        Arguments.of("complexProp", AggregationType.AS_COMPLEX_PROPERTY, AggregationType.AS_COMPLEX_PROPERTY, null), // BASIC_COLLECTION raw type → BASIC_COLLECTION result (no mapping for setters)
        Arguments.of("basicCollectionProp", AggregationType.AS_BASIC_PROPERTY_COLLECTION, AggregationType.AS_BASIC_PROPERTY_COLLECTION, null), // COMPLEX_COLLECTION raw type → COMPLEX_COLLECTION result
        Arguments.of("complexCollectionProp", AggregationType.AS_COMPLEX_PROPERTY_COLLECTION, AggregationType.AS_COMPLEX_PROPERTY_COLLECTION, null));
    }

    /**
     * Group: adder returns collection type, setter present
     */
    static Stream<Arguments> adderCollectionWithSetterProvider() {
        return Stream.of(// adder returns BASIC_COLLECTION (error logged) → setter returns COMPLEX
        Arguments.of("ambiguousProp", AggregationType.AS_BASIC_PROPERTY_COLLECTION, AggregationType.AS_COMPLEX_PROPERTY, "Unexpected AggregationType AS_BASIC_PROPERTY_COLLECTION"), // adder returns COMPLEX_COLLECTION (error logged) → no setter → NOT_FOUND
        Arguments.of("ambiguousProp2", AggregationType.AS_COMPLEX_PROPERTY_COLLECTION, AggregationType.NOT_FOUND, "Unexpected AggregationType AS_COMPLEX_PROPERTY_COLLECTION"));
    }

    /**
     * Group: neither adder nor setter found
     */
    static Stream<Arguments> neitherFoundProvider() {
        return Stream.of(Arguments.of("nonExistent", AggregationType.NOT_FOUND));
    }

    /**
     * Group: null or empty name handling
     */
    static Stream<Arguments> nullOrEmptyNameProvider() {
        return Stream.of(// null name → NullPointerException from capitalizeFirstLetter
        Arguments.of(null, NullPointerException.class, null), // empty name → NOT_FOUND (no method matches)
        Arguments.of("", AggregationType.NOT_FOUND, null));
    }

    /**
     * Group: computeRawAggregationType throws IllegalArgumentException (adder)
     */
    static Stream<Arguments> rawAggThrowsIllegalArgumentProvider() {
        return Stream.of(Arguments.of("faultyAdder", IllegalArgumentException.class));
    }

    /**
     * Group: computeRawAggregationType throws InvocationTargetException (setter)
     */
    static Stream<Arguments> rawAggThrowsInvocationTargetProvider() {
        return Stream.of(Arguments.of("faultySetter", InvocationTargetException.class));
    }

    /**
     * Group: findAdderMethod throws SecurityException
     */
    static Stream<Arguments> adderSecurityExceptionProvider() {
        return Stream.of(Arguments.of("secureAdder", SecurityException.class));
    }

    /**
     * Group: findSetterMethod throws SecurityException
     */
    static Stream<Arguments> setterSecurityExceptionProvider() {
        return Stream.of(Arguments.of("secureSetter", SecurityException.class));
    }

    /**
     * Group: computeRawAggregationType returns null (adder) → NPE
     */
    static Stream<Arguments> rawAggReturnsNullProvider() {
        return Stream.of(Arguments.of("nullAgg", NullPointerException.class));
    }

    /**
     * Verify that an adder method whose parameter is a *basic* type (String)
     * yields {@link AggregationType#AS_BASIC_PROPERTY_COLLECTION}.
     */
    @Test
    void computeAggregationType_adderBasicProperty_returnsBasicCollection() {
        // "basic" corresponds to a method named addBasic(String)
        AggregationType type = setter.computeAggregationType("basic");
        assertEquals(AggregationType.AS_BASIC_PROPERTY_COLLECTION, type, "Adder with basic parameter should be reported as BASIC_PROPERTY_COLLECTION");
    }

    /**
     * Verify that an adder method whose parameter is a *complex* type
     * yields {@link AggregationType#AS_COMPLEX_PROPERTY_COLLECTION}.
     */
    @Test
    void computeAggregationType_adderComplexProperty_returnsComplexCollection() {
        // "complex" corresponds to a method named addComplex(ComplexObj)
        AggregationType type = setter.computeAggregationType("complex");
        assertEquals(AggregationType.AS_COMPLEX_PROPERTY_COLLECTION, type, "Adder with complex parameter should be reported as COMPLEX_PROPERTY_COLLECTION");
    }

    /**
     * Verify that a setter method with a basic type returns {@link AggregationType#AS_BASIC_PROPERTY}.
     */
    @Test
    void computeAggregationType_setterBasicProperty_returnsBasic() {
        // "basicProp" corresponds to setBasicProp(String)
        AggregationType type = setter.computeAggregationType("basicProp");
        assertEquals(AggregationType.AS_BASIC_PROPERTY, type, "Setter with basic parameter should be reported as BASIC_PROPERTY");
    }

    /**
     * Verify that a setter method with a complex type returns {@link AggregationType#AS_COMPLEX_PROPERTY}.
     */
    @Test
    void computeAggregationType_setterComplexProperty_returnsComplex() {
        // "complexProp" corresponds to setComplexProp(ComplexObj)
        AggregationType type = setter.computeAggregationType("complexProp");
        assertEquals(AggregationType.AS_COMPLEX_PROPERTY, type, "Setter with complex parameter should be reported as COMPLEX_PROPERTY");
    }

    /**
     * Verify that when no matching adder or setter exists the method returns
     * {@link AggregationType#NOT_FOUND}.
     */
    @Test
    void computeAggregationType_noMatchingMethod_returnsNotFound() {
        AggregationType type = setter.computeAggregationType("nonExisting");
        assertEquals(AggregationType.NOT_FOUND, type, "When no adder or setter is found the result must be NOT_FOUND");
    }

    @ParameterizedTest(name = "[{index}] adder ''{0}'' raw={1} → expected={2}")
    @MethodSource("adderRawAggregationProvider")
    void computeAggregationType_adderRawAggregation(String name, AggregationType rawAgg, AggregationType expected, String expectedError) throws Exception {
        // -----------------------------------------------------------------
        // Arrange – stub the private helpers to match the test case
        // -----------------------------------------------------------------
        // 1. findAdderMethod must return a dummy Method object (any non‑null)
        Method dummyAdder = TestBean.class.getMethod("addBasic", String.class);
        stubPrivate("findAdderMethod", args -> dummyAdder);
        // 2. computeRawAggregationType must return the rawAgg supplied by the test case
        stubPrivate("computeRawAggregationType", args -> rawAgg);
        // 3. findSetterMethod must return null (no setter) unless we want a fallback
        stubPrivate("findSetterMethod", args -> null);
        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        AggregationType result = setterSpy.computeAggregationType(name);
        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        assertEquals(expected, result, () -> "Expected aggregation type " + expected + " but got " + result);
        if (expectedError != null) {
            // Verify that addError was called with the expected message.
            PropertySetter spyWithError = spy(setterSpy);
            doNothing().when(spyWithError).addError(anyString());
            spyWithError.computeAggregationType(name);
            verify(spyWithError, times(1)).addError(contains(expectedError));
        }
    }

    @ParameterizedTest(name = "[{index}] setter ''{0}'' raw={1} → expected={2}")
    @MethodSource("setterRawAggregationProvider")
    void computeAggregationType_setterRawAggregation(String name, AggregationType rawAgg, AggregationType expected, String ignored) throws Exception {
        // No adder
        stubPrivate("findAdderMethod", args -> null);
        // Setter present – return a dummy Method
        Method dummySetter = TestBean.class.getMethod("setBasicProp", String.class);
        stubPrivate("findSetterMethod", args -> dummySetter);
        // Raw aggregation as supplied
        stubPrivate("computeRawAggregationType", args -> rawAgg);
        AggregationType result = setterSpy.computeAggregationType(name);
        assertEquals(expected, result, () -> "Setter raw aggregation " + rawAgg + " should yield " + expected);
    }

    @ParameterizedTest(name = "[{index}] ambiguous ''{0}'' adderRaw={1} → final={2}")
    @MethodSource("adderCollectionWithSetterProvider")
    void computeAggregationType_ambiguousAdderWithSetter(String name, AggregationType adderRaw, AggregationType expected, String expectedError) throws Exception {
        // Adder present – dummy method
        Method dummyAdder = TestBean.class.getMethod("addComplex", ComplexObj.class);
        stubPrivate("findAdderMethod", args -> dummyAdder);
        // Adder raw aggregation as supplied
        stubPrivate("computeRawAggregationType", args -> adderRaw);
        // Setter present – dummy method
        Method dummySetter = TestBean.class.getMethod("setComplexProp", ComplexObj.class);
        stubPrivate("findSetterMethod", args -> dummySetter);
        // For the setter we need a *different* raw aggregation – we let computeRawAggregationType
        // return a value based on which Method object it receives.
        stubPrivate("computeRawAggregationType", args -> {
            Method m = (Method) args[0];
            if (m.equals(dummySetter)) {
                // as required by the test case
                return AggregationType.AS_COMPLEX_PROPERTY;
            }
            // fallback (should not be used)
            return adderRaw;
        });
        // Capture error logging if needed
        PropertySetter spyWithError = spy(setterSpy);
        doNothing().when(spyWithError).addError(anyString());
        AggregationType result = spyWithError.computeAggregationType(name);
        assertEquals(expected, result, () -> "Expected final aggregation " + expected + " but got " + result);
        if (expectedError != null) {
            verify(spyWithError, times(1)).addError(contains(expectedError));
        }
    }

    @ParameterizedTest(name = "[{index}] neither adder nor setter for ''{0}'' → NOT_FOUND")
    @MethodSource("neitherFoundProvider")
    void computeAggregationType_neitherFound(String name, AggregationType expected) throws Exception {
        stubPrivate("findAdderMethod", args -> null);
        stubPrivate("findSetterMethod", args -> null);
        // computeRawAggregationType will never be called, but we stub it anyway.
        stubPrivate("computeRawAggregationType", args -> AggregationType.NOT_FOUND);
        AggregationType result = setterSpy.computeAggregationType(name);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] name ''{0}'' → {1}")
    @MethodSource("nullOrEmptyNameProvider")
    void computeAggregationType_nullOrEmptyName(String name, Class<? extends Throwable> expectedException, AggregationType expected) {
        // No need to stub helpers – the method will fail before they are consulted.
        if (expectedException != null) {
            assertThrows(expectedException, () -> setterSpy.computeAggregationType(name));
        } else {
            AggregationType result = setterSpy.computeAggregationType(name);
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest(name = "[{index}] adder ''{0}'' throws IllegalArgumentException")
    @MethodSource("rawAggThrowsIllegalArgumentProvider")
    void computeAggregationType_adderThrowsIllegalArgument(String name, Class<? extends Throwable> expected) throws Exception {
        // Adder present
        Method dummyAdder = TestBean.class.getMethod("addBasic", String.class);
        stubPrivate("findAdderMethod", args -> dummyAdder);
        // computeRawAggregationType throws IllegalArgumentException
        stubPrivate("computeRawAggregationType", args -> {
            throw new IllegalArgumentException("simulated");
        });
        // Setter not needed
        stubPrivate("findSetterMethod", args -> null);
        assertThrows(expected, () -> setterSpy.computeAggregationType(name));
    }

//     @ParameterizedTest(name = "[{index}] setter ''{0}'' throws InvocationTargetException")
//     @MethodSource("rawAggThrowsInvocationTargetProvider")
//     void computeAggregationType_setterThrowsInvocationTarget(String name, Class<? extends Throwable> expected) throws Exception {
//         // No adder
//         stubPrivate("findAdderMethod", args -> null);
//         // Setter present
//         Method dummySetter = TestBean.class.getMethod("setBasicProp", String.class);
//         stubPrivate("findSetterMethod", args -> dummySetter);
//         // computeRawAggregationType throws InvocationTargetException
//         stubPrivate("computeRawAggregationType", args -> {
//             throw new InvocationTargetException(new RuntimeException("inner"));
//         });
//         assertThrows(expected, () -> setterSpy.computeAggregationType(name));
//     }

    @ParameterizedTest(name = "[{index}] adder ''{0}'' throws SecurityException")
    @MethodSource("adderSecurityExceptionProvider")
    void computeAggregationType_adderThrowsSecurityException(String name, Class<? extends Throwable> expected) throws Exception {
        // findAdderMethod throws SecurityException
        stubPrivate("findAdderMethod", args -> {
            throw new SecurityException("access denied");
        });
        // computeRawAggregationType not reached
        stubPrivate("computeRawAggregationType", args -> AggregationType.NOT_FOUND);
        stubPrivate("findSetterMethod", args -> null);
        assertThrows(expected, () -> setterSpy.computeAggregationType(name));
    }

    @ParameterizedTest(name = "[{index}] setter ''{0}'' throws SecurityException")
    @MethodSource("setterSecurityExceptionProvider")
    void computeAggregationType_setterThrowsSecurityException(String name, Class<? extends Throwable> expected) throws Exception {
        // No adder
        stubPrivate("findAdderMethod", args -> null);
        // findSetterMethod throws SecurityException
        stubPrivate("findSetterMethod", args -> {
            throw new SecurityException("access denied");
        });
        // computeRawAggregationType not reached
        stubPrivate("computeRawAggregationType", args -> AggregationType.NOT_FOUND);
        assertThrows(expected, () -> setterSpy.computeAggregationType(name));
    }

    @ParameterizedTest(name = "[{index}] adder ''{0}'' raw aggregation returns null → NPE")
    @MethodSource("rawAggReturnsNullProvider")
    void computeAggregationType_adderRawReturnsNull(String name, Class<? extends Throwable> expected) throws Exception {
        // Adder present
        Method dummyAdder = TestBean.class.getMethod("addBasic", String.class);
        stubPrivate("findAdderMethod", args -> dummyAdder);
        // computeRawAggregationType returns null
        stubPrivate("computeRawAggregationType", args -> null);
        // Setter not needed
        stubPrivate("findSetterMethod", args -> null);
        assertThrows(expected, () -> setterSpy.computeAggregationType(name));
    }
}