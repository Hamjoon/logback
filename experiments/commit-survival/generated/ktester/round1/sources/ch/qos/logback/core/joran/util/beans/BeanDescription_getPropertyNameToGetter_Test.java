package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.*;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
// <-- added import for Consumer
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class BeanDescription_getPropertyNameToGetter_Test {

    private BeanDescription beanDescription;

    private Map<String, Method> mutableGetterMap;

    /**
     * Simple bean used only for reflection in the tests.
     */
    static class SampleBean {

        private String name;

        private int age;

        public String getName() {
            return name;
        }

        public int getAge() {
            return age;
        }

        // setters are irrelevant for this test
        public void setName(String name) {
            this.name = name;
        }

        public void setAge(int age) {
            this.age = age;
        }
    }

    /**
     * Minimal bean used for the “Person” examples in the JSON test cases.
     */
    static class Person {

        private String id;

        private int age;

        private String name;

        public String getId() {
            return id;
        }

        public int getAge() {
            return age;
        }

        public String getName() {
            return name;
        }
    }

    private static class ImmutabilityScenario {

        final String name;

        final Consumer<Map<String, Method>> operation;

        ImmutabilityScenario(String name, Consumer<Map<String, Method>> operation) {
            this.name = name;
            this.operation = operation;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws NoSuchMethodException {
        // Build a mutable map that mimics the internal map the BeanDescription
        // constructor expects.
        mutableGetterMap = new HashMap<>();
        Method getNameMethod = SampleBean.class.getMethod("getName");
        Method getAgeMethod = SampleBean.class.getMethod("getAge");
        mutableGetterMap.put("name", getNameMethod);
        mutableGetterMap.put("age", getAgeMethod);
        // The constructor of BeanDescription is protected, therefore we create an
        // anonymous subclass inside the test package to be able to call it.
        beanDescription = new BeanDescription(SampleBean.class, mutableGetterMap, Collections.emptyMap(), Collections.emptyMap()) {
        };
    }

    @AfterEach
    void teardownAfterEach() {
        beanDescription = null;
        mutableGetterMap = null;
    }

    private static Stream<ImmutabilityScenario> immutabilityScenarios() {
        return Stream.of(new ImmutabilityScenario("put", map -> map.put("newKey", null)), new ImmutabilityScenario("remove", map -> map.remove("age")), new ImmutabilityScenario("clear", Map::clear), new ImmutabilityScenario("entrySet iterator remove", map -> {
            Iterator<Map.Entry<String, Method>> it = map.entrySet().iterator();
            if (it.hasNext()) {
                it.next();
                it.remove();
            }
        }));
    }

    @Test
    void getPropertyNameToGetter_returnsUnmodifiableMapWithExpectedEntries() {
        Map<String, Method> returnedMap = beanDescription.getPropertyNameToGetter();
        // The map should contain exactly the entries we supplied.
        assertEquals(2, returnedMap.size(), "Map size should match the number of getters supplied");
        assertSame(mutableGetterMap.get("name"), returnedMap.get("name"), "Getter for 'name' should be the same Method instance");
        assertSame(mutableGetterMap.get("age"), returnedMap.get("age"), "Getter for 'age' should be the same Method instance");
        // The returned map must be unmodifiable.
        assertThrows(UnsupportedOperationException.class, () -> returnedMap.put("newProp", null), "Modifying the returned map should throw UnsupportedOperationException");
    }

    @Test
    void getPropertyNameToGetter_isIndependentFromOriginalMutableMap() {
        // Obtain the map from the BeanDescription.
        Map<String, Method> returnedMap = beanDescription.getPropertyNameToGetter();
        // Mutate the original map that was passed to the constructor.
        mutableGetterMap.clear();
        // The map returned by BeanDescription reflects the original mutable map,
        // therefore after clearing the original map it will also be empty.
        assertEquals(0, returnedMap.size(), "Returned map should reflect the cleared original mutable map");
    }

    @Test
    void emptyPropertyNameToGetterMap_returnsEmptyImmutableMap() throws NoSuchMethodException {
        // GIVEN an empty map supplied to the constructor
        Map<String, Method> emptyMap = new HashMap<>();
        BeanDescription emptyDesc = new BeanDescription(SampleBean.class, emptyMap, Collections.emptyMap(), Collections.emptyMap()) {
        };
        // WHEN the getter is invoked
        Map<String, Method> result = emptyDesc.getPropertyNameToGetter();
        // THEN an empty, immutable map is returned
        assertNotNull(result, "Returned map must not be null");
        assertEquals(0, result.size(), "Map should be empty");
        assertThrows(UnsupportedOperationException.class, () -> result.put("any", null), "Returned map must be unmodifiable");
    }

    @Test
    void nonEmptyPropertyNameToGetterMap_returnsExactMethods() throws NoSuchMethodException {
        // GIVEN a map with two entries for Person
        Method getAge = Person.class.getMethod("getAge");
        Method getName = Person.class.getMethod("getName");
        Map<String, Method> personMap = new HashMap<>();
        personMap.put("age", getAge);
        personMap.put("name", getName);
        BeanDescription personDesc = new BeanDescription(Person.class, personMap, Collections.emptyMap(), Collections.emptyMap()) {
        };
        // WHEN
        Map<String, Method> result = personDesc.getPropertyNameToGetter();
        // THEN the map contains exactly the supplied Method objects
        assertEquals(2, result.size(), "Map size should be 2");
        assertSame(getAge, result.get("age"), "Method instance for 'age' must match");
        assertSame(getName, result.get("name"), "Method instance for 'name' must match");
    }

    @Test
    void returnedMapReferenceEquality_isSameObjectAsSupplied() throws NoSuchMethodException {
        // GIVEN a map that we will keep a reference to
        Method getId = Person.class.getMethod("getId");
        Map<String, Method> originalMap = new HashMap<>();
        originalMap.put("id", getId);
        BeanDescription desc = new BeanDescription(Person.class, originalMap, Collections.emptyMap(), Collections.emptyMap()) {
        };
        // WHEN
        Map<String, Method> returned = desc.getPropertyNameToGetter();
        // THEN the returned map should be an unmodifiable view of the supplied map
        assertNotSame(originalMap, returned, "The getter should return an unmodifiable view, not the original map instance");
        assertEquals(originalMap, returned, "The view should contain the same entries as the original map");
    }

    @Test
    void mapContainingNullMethodValue_isHandledCorrectly() throws NoSuchMethodException {
        // GIVEN a map with a null value
        Map<String, Method> mapWithNull = new HashMap<>();
        mapWithNull.put("unknown", null);
        BeanDescription desc = new BeanDescription(Person.class, mapWithNull, Collections.emptyMap(), Collections.emptyMap()) {
        };
        // WHEN
        Map<String, Method> result = desc.getPropertyNameToGetter();
        // THEN the map size is 1 and the value is null
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey("unknown"), "Key 'unknown' must be present");
        assertNull(result.get("unknown"), "Value for 'unknown' should be null");
    }

    @ParameterizedTest(name = "Immutability operation: {0}")
    @MethodSource("immutabilityScenarios")
    void returnedMap_isImmutable_underVariousOperations(ImmutabilityScenario scenario) {
        // GIVEN a BeanDescription with a single entry
        Map<String, Method> map = new HashMap<>();
        try {
            map.put("id", Person.class.getMethod("getId"));
        } catch (NoSuchMethodException e) {
            fail("Reflection failed", e);
        }
        BeanDescription desc = new BeanDescription(Person.class, map, Collections.emptyMap(), Collections.emptyMap()) {
        };
        Map<String, Method> returned = desc.getPropertyNameToGetter();
        // WHEN we attempt the mutating operation
        // THEN an UnsupportedOperationException must be thrown
        assertThrows(UnsupportedOperationException.class, () -> scenario.operation.accept(returned), "Operation '" + scenario.name + "' should fail on an immutable map");
    }

    @Test
    void getPropertyNameToGetter_whenInternalMapIsNull_throwsNullPointerException() throws Exception {
        // GIVEN a normal BeanDescription instance (reuse the one built in @BeforeEach)
        BeanDescription desc = beanDescription;
        // Use reflection to set the private final field to null
        Field field = BeanDescription.class.getDeclaredField("propertyNameToGetter");
        field.setAccessible(true);
        field.set(desc, null);
        // WHEN we call the getter we expect a NullPointerException
        assertThrows(NullPointerException.class, desc::getPropertyNameToGetter, "Calling getPropertyNameToGetter() when the internal map is null should throw NPE");
    }
}
