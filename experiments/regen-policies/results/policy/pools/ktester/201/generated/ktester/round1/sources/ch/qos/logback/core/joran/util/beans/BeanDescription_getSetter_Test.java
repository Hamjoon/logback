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
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class BeanDescription_getSetter_Test {

    private BeanDescription beanDescription;

    private Map<String, Method> setterMap;

    /**
     * Simple bean used only to obtain real {@link Method} instances for setters.
     */
    public static class DummyBean {

        public void setFoo(String foo) {
            /* no‑op */
        }

        public void setBar(int bar) {
            /* no‑op */
        }

        public void setSize(int size) {
            /* no‑op */
        }

        public void setEmpty(String empty) {
            /* no‑op */
        }

        public void setName(String name) {
            /* no‑op */
        }

        public void setAge(int age) {
            /* no‑op */
        }
    }

    /**
     * Concrete subclass that exposes the protected constructor of {@link BeanDescription}.
     */
    private static class TestableBeanDescription extends BeanDescription {

        TestableBeanDescription(Class<?> clazz, Map<String, Method> getterMap, Map<String, Method> setterMap, Map<String, Method> adderMap) {
            super(clazz, getterMap, setterMap, adderMap);
        }
    }

    @BeforeEach
    void setupBeforeEach() throws NoSuchMethodException {
        // Build a map that mimics the internal property‑name‑to‑setter mapping.
        setterMap = new HashMap<>();
        // The property name stored in the map is the lower‑camel‑case version
        // of the JavaBeans property (i.e., "foo" for setFoo, "bar" for setBar).
        Method setFooMethod = DummyBean.class.getMethod("setFoo", String.class);
        Method setBarMethod = DummyBean.class.getMethod("setBar", int.class);
        setterMap.put("foo", setFooMethod);
        setterMap.put("bar", setBarMethod);
        // Other maps are not required for the getSetter test, so we pass empty ones.
        beanDescription = new TestableBeanDescription(DummyBean.class, Collections.emptyMap(), setterMap, Collections.emptyMap());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid cross‑test interference.
        beanDescription = null;
        setterMap = null;
    }

    /**
     * Provides arguments for {@link #getSetter_variousScenarios}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>property name to look up (may be {@code null} or empty)</li>
     *   <li>the expected {@link Method} instance (or {@code null})</li>
     *   <li>a {@link Map} that will be injected as the internal setter map</li>
     *   <li>a textual description (used only for readability in the test code)</li>
     * </ul>
     */
    private static Stream<Arguments> getSetterProvider() throws NoSuchMethodException {
        Method setSize = DummyBean.class.getMethod("setSize", int.class);
        Method setEmpty = DummyBean.class.getMethod("setEmpty", String.class);
        Method setName = DummyBean.class.getMethod("setName", String.class);
        Method setAge = DummyBean.class.getMethod("setAge", int.class);
        // 1. map contains a setter for "size"
        Map<String, Method> mapWithSize = new HashMap<>();
        mapWithSize.put("size", setSize);
        // 2. map does NOT contain a null key
        Map<String, Method> mapWithoutNull = new HashMap<>();
        mapWithoutNull.put("foo", DummyBean.class.getMethod("setFoo", String.class));
        // 3. map contains an empty string key
        Map<String, Method> mapWithEmptyKey = new HashMap<>();
        mapWithEmptyKey.put("", setEmpty);
        // 4. empty map (used for the "any" property case)
        Map<String, Method> emptyMap = Collections.emptyMap();
        // 5. map with several entries (size, name, age)
        Map<String, Method> mapWithMultiple = new HashMap<>();
        mapWithMultiple.put("size", setSize);
        mapWithMultiple.put("name", setName);
        mapWithMultiple.put("age", setAge);
        // 6. unmodifiable singleton map (only "age")
        Map<String, Method> singletonUnmodifiable = Collections.singletonMap("age", setAge);
        return Stream.of(// {propertyName, expectedMethod, map, description}
        Arguments.of("size", setSize, mapWithSize, "When the map contains a setter for the given property name, getSetter should return the exact Method instance stored in the map."), Arguments.of("missing", null, mapWithSize, "If the property name is not present in the map, getSetter should return null."), Arguments.of(null, null, mapWithoutNull, "A null property name is a valid key for HashMap; when the map does not contain a null key, getSetter should return null (no NullPointerException)."), Arguments.of("", setEmpty, mapWithEmptyKey, "The map can contain an empty string as a key; getSetter must return the associated Method for that empty key."), Arguments.of("any", null, emptyMap, "When the underlying map is empty, any property name lookup must yield null."), Arguments.of("name", setName, mapWithMultiple, "With a map containing several entries, getSetter should correctly return the Method that matches the requested property name without being confused by other entries."), Arguments.of("age", setAge, singletonUnmodifiable, "Even when the map is an unmodifiable collection (e.g., Collections.singletonMap), getSetter must still retrieve the stored Method for the given property."));
    }

    @Test
    void getSetter_existingProperty_returnsCorrespondingMethod() {
        // given
        String propertyName = "foo";
        // when
        Method result = beanDescription.getSetter(propertyName);
        // then
        assertNotNull(result, "Expected a non‑null Method for existing property");
        assertEquals(setterMap.get(propertyName), result, "Returned Method should be the one stored in the map");
    }

    @Test
    void getSetter_anotherExistingProperty_returnsCorrespondingMethod() {
        // given
        String propertyName = "bar";
        // when
        Method result = beanDescription.getSetter(propertyName);
        // then
        assertNotNull(result);
        assertEquals(setterMap.get(propertyName), result);
    }

    @Test
    void getSetter_nonExistingProperty_returnsNull() {
        // given
        String propertyName = "nonExisting";
        // when
        Method result = beanDescription.getSetter(propertyName);
        // then
        assertNull(result, "Expected null for a property that is not present in the map");
    }

    @ParameterizedTest(name = "[{index}] property=''{0}'' → expected={2}")
    @MethodSource("getSetterProvider")
    void getSetter_variousScenarios(String propertyName, Method expectedMethod, Map<String, Method> mapUnderTest, String description) {
        // Re‑create BeanDescription with the map specific to this scenario.
        beanDescription = new TestableBeanDescription(DummyBean.class, Collections.emptyMap(), mapUnderTest, Collections.emptyMap());
        // Act
        Method actual = beanDescription.getSetter(propertyName);
        // Assert
        if (expectedMethod == null) {
            assertNull(actual, () -> "Expected null for property '" + propertyName + "'. Description: " + description);
        } else {
            assertNotNull(actual, () -> "Expected non‑null Method for property '" + propertyName + "'. Description: " + description);
            assertEquals(expectedMethod, actual, () -> "Returned Method does not match the one stored in the map. Description: " + description);
        }
    }
}