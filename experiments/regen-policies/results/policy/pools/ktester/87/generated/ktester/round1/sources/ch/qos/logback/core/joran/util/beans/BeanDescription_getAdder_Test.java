package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class BeanDescription_getAdder_Test {

    private BeanDescription beanDescription;

    private Map<String, Method> adderMap;

    /**
     * Concrete subclass that simply forwards to the protected constructor.
     */
    private static class TestableBeanDescription extends BeanDescription {

        TestableBeanDescription(Class<?> clazz, Map<String, Method> getterMap, Map<String, Method> setterMap, Map<String, Method> adderMap) {
            super(clazz, getterMap, setterMap, adderMap);
        }
    }

    /**
     * Simple bean used only to obtain real {@link Method} instances.
     */
    static class SampleBean {

        public void addItem(String item) {
            /* no‑op */
        }

        public void addAnotherThing(Integer i) {
            /* no‑op */
        }

        // An extra method to demonstrate that only methods starting with “add”
        // are considered adder methods by the surrounding infrastructure.
        public void addItems(String... items) {
            /* no‑op */
        }
    }

    @BeforeEach
    void setupBeforeEach() throws NoSuchMethodException {
        // Build a map that mimics the internal structure of BeanDescription.
        adderMap = new HashMap<>();
        // The property name is the lower‑camel‑cased part after the "add" prefix.
        // For method "addItem" the property name is "item".
        Method addItemMethod = SampleBean.class.getMethod("addItem", String.class);
        adderMap.put("item", addItemMethod);
        // Another entry to ensure the map can hold multiple values.
        Method addAnotherThingMethod = SampleBean.class.getMethod("addAnotherThing", Integer.class);
        adderMap.put("anotherThing", addAnotherThingMethod);
        // A third entry with a plural name to illustrate that the map key must match exactly.
        Method addItemsMethod = SampleBean.class.getMethod("addItems", String[].class);
        adderMap.put("items", addItemsMethod);
        // The other maps (getter / setter) are not relevant for this test, so we pass empty ones.
        Map<String, Method> emptyMap = Collections.emptyMap();
        beanDescription = new TestableBeanDescription(SampleBean.class, // getters
        emptyMap, // setters
        emptyMap, // adders
        adderMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance references to help GC; not strictly required.
        beanDescription = null;
        adderMap = null;
    }

    /**
     * Provides pairs of {@code propertyName} and the expected method name.
     * The data reflects the entries we populated in {@link #setupBeforeEach()}.
     */
    private static Stream<Arguments> validPropertyProvider() {
        return Stream.of(Arguments.of("item", "addItem"), Arguments.of("anotherThing", "addAnotherThing"), // plural case from the JSON example
        Arguments.of("items", "addItems"));
    }

    @Test
    void getAdder_returnsMethodWhenPropertyExists() {
        // given
        String propertyName = "item";
        // when
        Method result = beanDescription.getAdder(propertyName);
        // then
        assertNotNull(result, "Adder method should be found for existing property");
        assertEquals("addItem", result.getName(), "Returned method name should match the underlying add‑method");
    }

    @Test
    void getAdder_returnsNullWhenPropertyDoesNotExist() {
        // given
        String unknownProperty = "nonExisting";
        // when
        Method result = beanDescription.getAdder(unknownProperty);
        // then
        assertNull(result, "Adder method should be null for unknown property");
    }

    @Test
    void getAdder_isCaseSensitive() {
        // given
        // The map contains the key "item" (lower‑case). Using a different case should fail.
        String wrongCase = "Item";
        // when
        Method result = beanDescription.getAdder(wrongCase);
        // then
        assertNull(result, "Property name lookup should be case‑sensitive");
    }

    @Test
    void getAdder_canRetrieveMultipleAdders() {
        // given
        String firstProp = "item";
        String secondProp = "anotherThing";
        // when
        Method first = beanDescription.getAdder(firstProp);
        Method second = beanDescription.getAdder(secondProp);
        // then
        assertAll(() -> assertNotNull(first, "First adder should be present"), () -> assertEquals("addItem", first.getName()), () -> assertNotNull(second, "Second adder should be present"), () -> assertEquals("addAnotherThing", second.getName()));
    }

    @Test
    void getAdder_returnsNullForNullArgument() {
        // given
        String nullProperty = null;
        // when
        Method result = beanDescription.getAdder(nullProperty);
        // then
        assertNull(result, "Passing null should return null (no NPE expected)");
    }

    @ParameterizedTest(name = "[{index}] property=''{0}'' → method=''{1}''")
    @MethodSource("validPropertyProvider")
    void getAdder_returnsCorrespondingMethodForValidProperty(String propertyName, String expectedMethodName) {
        // when
        Method result = beanDescription.getAdder(propertyName);
        // then
        assertNotNull(result, () -> "Expected a Method for property '" + propertyName + "'");
        assertEquals(expectedMethodName, result.getName(), () -> "Method name mismatch for property '" + propertyName + "'");
    }
}
