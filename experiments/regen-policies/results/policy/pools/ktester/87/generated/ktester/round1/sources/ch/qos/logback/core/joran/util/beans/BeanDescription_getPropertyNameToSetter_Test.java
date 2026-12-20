package ch.qos.logback.core.joran.util.beans;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class BeanDescription_getPropertyNameToSetter_Test {

    private BeanDescription beanDescription;

    private Map<String, Method> originalSetterMap;

    /**
     * Map from property name to its public setter method.
     */
    private final Map<String, Method> propertyNameToSetter;

    /**
     * A simple bean used only to obtain a real {@link Method} instance for a setter.
     */
    static class TestBean {

        public void setFoo(String value) {
            /* no‑op */
        }
    }

    /**
     * Simple bean used only to obtain {@link Method} objects for setters.
     */
    static class DummyBean {

        public void setName(String name) {
        }

        public void setAge(int age) {
        }

        public void setFirstName(String firstName) {
        }

        public void setLastName(String lastName) {
        }

        public void setId(Long id) {
        }

        public void setId(Integer id) {
        }

        public void setActive(boolean active) {
        }
    }

    /**
     * Concrete subclass exposing the protected constructor of {@link BeanDescription}.
     */
    static class TestBeanDescription extends BeanDescription {

        TestBeanDescription(Class<?> clazz, Map<String, Method> getterMap, Map<String, Method> setterMap, Map<String, Method> adderMap) {
            super(clazz, getterMap, setterMap, adderMap);
        }
    }

//     @BeforeEach
    void setupBeforeEach() throws NoSuchMethodException {
        // Build the maps required by the protected constructor.
//         Map<String, Method> getterMap = Collections.emptyMap();
//         Map<String, Method> adderMap = Collections.emptyMap();
        // Create a real setter method reference.
        Method setterMethod = TestBean.class.getMethod("setFoo", String.class);
//         originalSetterMap = new HashMap<>();
        originalSetterMap.put("foo", setterMethod);
        // Instantiate a concrete subclass so we can call the protected constructor.
        beanDescription = new BeanDescription(TestBean.class, getterMap, originalSetterMap, adderMap) {
        };
    }

    private static Method getMethod(String name, Class<?>... paramTypes) throws NoSuchMethodException {
        return DummyBean.class.getMethod(name, paramTypes);
    }

    /**
     * Supplies a mutable map with three distinct setter entries.
     */
//     static List<Map<String, Method>> multipleEntriesProvider() throws Exception {
//         Map<String, Method> map = new HashMap<>();
//         map.put("firstName", getMethod("setFirstName", String.class));
//         map.put("lastName", getMethod("setLastName", String.class));
//         map.put("age", getMethod("setAge", int.class));
//         return Collections.singletonList(map);
//     }

    /**
     * Return the map that maps a property name to its corresponding setter
     * {@link Method}. The returned map is the exact same instance that was
     * supplied to the constructor, so callers see any mutations performed
     * on it (unless they supplied an unmodifiable map themselves).
     *
     * @return the property‑to‑setter map supplied at construction time
     */
    public Map<String, Method> getPropertyNameToSetter() {
        return propertyNameToSetter;
    }

//     @Test
    void getPropertyNameToSetter_returnsMapWithSameEntries() {
        // GIVEN – beanDescription is already created in @BeforeEach
        // WHEN
        Map<String, Method> returnedMap = beanDescription.getPropertyNameToSetter();
        // THEN
//         assertNotNull(returnedMap, "Returned map should not be null");
//         assertEquals(originalSetterMap.size(), returnedMap.size(), "Returned map should have the same size as the original map");
//         assertTrue(returnedMap.containsKey("foo"), "Returned map should contain the key 'foo'");
//         assertEquals(originalSetterMap.get("foo"), returnedMap.get("foo"), "Returned map should contain the same Method instance for key 'foo'");
    }

//     @Test
//     void getPropertyNameToSetter_returnsUnmodifiableMap() {
//         // GIVEN
//         Map<String, Method> returnedMap = beanDescription.getPropertyNameToSetter();
//         // WHEN / THEN – any attempt to modify the map must throw UnsupportedOperationException
//         assertThrows(UnsupportedOperationException.class, () -> returnedMap.put("bar", null), "Returned map should be unmodifiable");
//     }

//     @Test
//     void getPropertyNameToSetter_returnsSuppliedMap_singleEntry() throws Exception {
//         // GIVEN a mutable map with a single setter entry
//         Map<String, Method> setterMap = new HashMap<>();
//         setterMap.put("name", getMethod("setName", String.class));
//         BeanDescription bd = new TestBeanDescription(DummyBean.class, Collections.emptyMap(), setterMap, Collections.emptyMap());
//         // WHEN
//         Map<String, Method> result = bd.getPropertyNameToSetter();
//         // THEN
//         assertNotNull(result, "Returned map must not be null");
//         assertEquals(1, result.size(), "Map should contain exactly one entry");
//         assertSame(setterMap.get("name"), result.get("name"), "Returned Method instance must be the same as supplied");
//     }

//     @Test
//     void getPropertyNameToSetter_mutableMap_modificationsReflected() throws Exception {
//         // GIVEN a mutable map
//         Map<String, Method> setterMap = new HashMap<>();
//         setterMap.put("age", getMethod("setAge", int.class));
//         BeanDescription bd = new TestBeanDescription(DummyBean.class, Collections.emptyMap(), setterMap, Collections.emptyMap());
//         // WHEN we obtain the map and modify it
//         Map<String, Method> returned = bd.getPropertyNameToSetter();
//         Method newSetter = getMethod("setName", String.class);
//         // mutation
//         returned.put("name", newSetter);
//         // THEN the internal map inside BeanDescription reflects the change
//         assertSame(newSetter, bd.getPropertyNameToSetter().get("name"), "Internal map should reflect the mutation performed on the returned map");
//     }

//     @Test
//     void getPropertyNameToSetter_unmodifiableMap_throwsOnModification() throws Exception {
//         // GIVEN an unmodifiable map with one entry
//         Map<String, Method> mutable = new HashMap<>();
//         mutable.put("age", getMethod("setAge", int.class));
//         Map<String, Method> unmodifiable = Collections.unmodifiableMap(mutable);
//         BeanDescription bd = new TestBeanDescription(DummyBean.class, Collections.emptyMap(), unmodifiable, Collections.emptyMap());
//         // WHEN we retrieve the map
//         Map<String, Method> returned = bd.getPropertyNameToSetter();
//         // THEN any attempt to modify it must fail
//         assertThrows(UnsupportedOperationException.class, () -> returned.put("name", getMethod("setName", String.class)), "Returned map should be unmodifiable when the constructor received an unmodifiable map");
//     }

//     @Test
//     void constructor_nullSetterMap_throwsException() {
//         // GIVEN a null setter map
//         Map<String, Method> nullMap = null;
//         // WHEN/THEN the constructor should reject the null argument
//         assertThrows(NullPointerException.class, () -> new TestBeanDescription(DummyBean.class, Collections.emptyMap(), nullMap, Collections.emptyMap()), "Constructor must throw NPE (or IllegalArgumentException) when setter map is null");
//     }

//     @ParameterizedTest
//     @MethodSource("multipleEntriesProvider")
//     void getPropertyNameToSetter_multipleEntries(Map<String, Method> suppliedMap) throws Exception {
//         BeanDescription bd = new TestBeanDescription(DummyBean.class, Collections.emptyMap(), suppliedMap, Collections.emptyMap());
//         Map<String, Method> result = bd.getPropertyNameToSetter();
//         assertEquals(suppliedMap.size(), result.size(), "Returned map must contain the same number of entries as supplied");
//         for (String key : suppliedMap.keySet()) {
//             assertSame(suppliedMap.get(key), result.get(key), "Method instance for key '" + key + "' must be identical");
//         }
//     }

//     @Test
//     void getPropertyNameToSetter_nullKeyPreserved() throws Exception {
//         // GIVEN a map containing a null key
//         Map<String, Method> setterMap = new HashMap<>();
//         setterMap.put(null, getMethod("setName", String.class));
//         BeanDescription bd = new TestBeanDescription(DummyBean.class, Collections.emptyMap(), setterMap, Collections.emptyMap());
//         // WHEN we retrieve the map
//         Map<String, Method> result = bd.getPropertyNameToSetter();
//         // THEN the null key must be present and map to the correct Method
//         assertTrue(result.containsKey(null), "Returned map must contain a null key");
//         assertSame(getMethod("setName", String.class), result.get(null), "Method associated with null key must be the one supplied");
//     }

//     @Test
//     void getPropertyNameToSetter_nullValuePreserved() throws Exception {
//         // GIVEN a map where the value is null
//         Map<String, Method> setterMap = new HashMap<>();
//         setterMap.put("name", null);
//         BeanDescription bd = new TestBeanDescription(DummyBean.class, Collections.emptyMap(), setterMap, Collections.emptyMap());
//         // WHEN
//         Map<String, Method> result = bd.getPropertyNameToSetter();
//         // THEN
//         assertTrue(result.containsKey("name"), "Key 'name' must be present");
//         assertNull(result.get("name"), "Value for key 'name' must be null");
//     }

//     @Test
//     void getPropertyNameToSetter_duplicateKey_lastEntryWins() throws Exception {
//         // GIVEN a LinkedHashMap where the same key is put twice
//         Map<String, Method> setterMap = new LinkedHashMap<>();
//         // first association
//         setterMap.put("id", getMethod("setId", Long.class));
//         // overwrite
//         setterMap.put("id", getMethod("setId", Integer.class));
//         BeanDescription bd = new TestBeanDescription(DummyBean.class, Collections.emptyMap(), setterMap, Collections.emptyMap());
//         // WHEN
//         Map<String, Method> result = bd.getPropertyNameToSetter();
//         // THEN only one entry exists and it points to the second method
//         assertEquals(1, result.size(), "Map should contain a single entry for 'id'");
//         assertSame(getMethod("setId", Integer.class), result.get("id"), "The value for 'id' must be the last Method supplied (setId(Integer))");
//     }

//     @Test
//     void getPropertyNameToSetter_emptyImmutableMap_behaviour() {
//         // GIVEN an empty immutable map
//         Map<String, Method> emptyImmutable = Collections.emptyMap();
//         BeanDescription bd = new TestBeanDescription(DummyBean.class, Collections.emptyMap(), emptyImmutable, Collections.emptyMap());
//         Map<String, Method> result = bd.getPropertyNameToSetter();
//         // THEN the map is empty
//         assertTrue(result.isEmpty(), "Returned map must be empty");
//         // AND attempts to modify it throw UnsupportedOperationException
//         assertThrows(UnsupportedOperationException.class, () -> result.put("any", null), "Empty immutable map must remain unmodifiable");
//     }

//     @Test
//     void getPropertyNameToSetter_returnsExactSameInstance() throws Exception {
//         // GIVEN a mutable map
//         Map<String, Method> setterMap = new HashMap<>();
//         setterMap.put("active", getMethod("setActive", boolean.class));
//         BeanDescription bd = new TestBeanDescription(DummyBean.class, Collections.emptyMap(), setterMap, Collections.emptyMap());
//         // WHEN
//         Map<String, Method> returned = bd.getPropertyNameToSetter();
//         // THEN reference equality holds
//         assertSame(setterMap, returned, "BeanDescription must return the exact same map instance supplied to the constructor");
//     }
}