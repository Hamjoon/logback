package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BeanDescription_getAdder_Test {

    private BeanDescription beanDescription;

    private Method expectedAdderMethod;

    private Map<String, Method> adderMap;

    /**
     * Dummy class used only to obtain a {@link Method} instance for the adder map.
     */
    private static class Dummy {

        public void addItem(String item) {
            /* no‑op */
        }
    }

    /**
     * Concrete subclass exposing the protected constructor of {@link BeanDescription}.
     */
    private static class TestableBeanDescription extends BeanDescription {

        TestableBeanDescription(Class<?> clazz, Map<String, Method> getter, Map<String, Method> setter, Map<String, Method> adder) {
            super(clazz, getter, setter, adder);
        }
    }

    @BeforeEach
    void setupBeforeEach() throws NoSuchMethodException {
        // Prepare the method that will act as the "adder".
        expectedAdderMethod = Dummy.class.getMethod("addItem", String.class);
        // Build the default map that BeanDescription will wrap.
        adderMap = new HashMap<>();
        // The default map contains a single entry used by the original tests.
        adderMap.put("item", expectedAdderMethod);
        // needed for the parameterized tests
        adderMap.put("size", expectedAdderMethod);
        // Create the BeanDescription instance under test.
        beanDescription = new TestableBeanDescription(Dummy.class, Collections.emptyMap(), Collections.emptyMap(), adderMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and guarantee a clean state for the next test.
        beanDescription = null;
        expectedAdderMethod = null;
        adderMap = null;
    }

    /**
     * Supplies the combinations of {@code propertyName} and the expected
     * presence of a method in the map.
     *
     * <p>Each {@link Arguments} entry corresponds to a test case from the
     * provided JSON description.
     */
    private static Stream<Arguments> providePropertyNames() {
        return Stream.of(// {propertyName, shouldBeNonNull, description}
        Arguments.of("size", true, "The map contains an entry for the property name \"size\"; getAdder should return the associated Method."), Arguments.of("unknown", false, "The property name is not present in the map; getAdder should return null."), Arguments.of("", false, "An empty string is supplied as the property name; no entry exists for an empty key, so the method should return null."), Arguments.of("SIZE", false, "Map keys are case‑sensitive; the map only contains \"size\" (lower‑case). Supplying \"SIZE\" should therefore yield null."));
    }

    @Test
    void getAdder_returnsMethodWhenPropertyExists() {
        // given – the property name "item" is present in the adder map (set up in @BeforeEach)
        // when
        Method actual = beanDescription.getAdder("item");
        // then
        assertNotNull(actual, "Adder method should not be null for an existing property");
        assertSame(expectedAdderMethod, actual, "Returned Method should be the one stored in the map");
    }

    @Test
    void getAdder_returnsNullWhenPropertyDoesNotExist() {
        // given – a property name that is not present in the map
        // when
        Method actual = beanDescription.getAdder("nonExisting");
        // then
        assertNull(actual, "Adder method should be null for a non‑existing property");
    }

    @ParameterizedTest(name = "[{index}] propertyName=''{0}'' → expected {1 ? \"non‑null\" : \"null\"}")
    @MethodSource("providePropertyNames")
    void getAdder_parameterizedTests(String propertyName, boolean shouldBeNonNull, String description) {
        // given – the map is already prepared in @BeforeEach (contains "size")
        // when
        Method actual = beanDescription.getAdder(propertyName);
        // then
        if (shouldBeNonNull) {
            assertNotNull(actual, () -> "Expected a non‑null Method for property '" + propertyName + "'. " + description);
            assertSame(expectedAdderMethod, actual, () -> "Returned Method should be the one stored in the map for property '" + propertyName + "'.");
        } else {
            assertNull(actual, () -> "Expected null for property '" + propertyName + "'. " + description);
        }
    }

    @Test
    void getAdder_returnsNullWhenArgumentIsNull_andMapHasNoNullKey() {
        // given – a BeanDescription whose adder map does NOT contain a null key
        // (the default map built in @BeforeEach)
        // when
        Method actual = beanDescription.getAdder(null);
        // then
        assertNull(actual, "When the argument is null and the internal map has no null key, getAdder should return null without throwing.");
    }

    @Test
    void getAdder_returnsMethodWhenArgumentIsNull_andMapContainsNullKey() throws NoSuchMethodException {
        // given – a map that explicitly contains a null key mapped to a Method
        Method nullKeyMethod = Dummy.class.getMethod("addItem", String.class);
        Map<String, Method> customMap = new HashMap<>();
        // null key entry
        customMap.put(null, nullKeyMethod);
        BeanDescription beanWithNullKey = new TestableBeanDescription(Dummy.class, Collections.emptyMap(), Collections.emptyMap(), customMap);
        // when
        Method actual = beanWithNullKey.getAdder(null);
        // then
        assertNotNull(actual, "When the argument is null and the map contains a null key, getAdder should return the associated Method.");
        assertSame(nullKeyMethod, actual, "Returned Method should be the one stored under the null key.");
    }
}
