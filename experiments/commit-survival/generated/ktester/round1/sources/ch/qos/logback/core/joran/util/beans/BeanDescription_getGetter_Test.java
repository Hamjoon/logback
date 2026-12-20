package ch.qos.logback.core.joran.util.beans;

import java.lang.reflect.Method;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.HashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.util.Map;
import java.util.Collections;
import java.util.TreeMap;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BeanDescription_getGetter_Test {

    private BeanDescription beanDescription;

    private Map<String, Method> getterMap;

    private Map<String, Method> setterMap;

    private Map<String, Method> adderMap;

//     private final Class<?> beanClass;

    /**
     * Defensive copy of the getter map – unmodifiable.
     */
//     private final Map<String, Method> propertyNameToGetter;

//     private final Map<String, Method> propertyNameToSetter;

//     private final Map<String, Method> propertyNameToAdder;

    /**
     * Indicates whether the original map accepted {@code null} as a key.
     * If {@code false} the original map would have thrown a {@link NullPointerException}
     * when {@code get(null)} was invoked (e.g. {@link java.util.TreeMap}).
     */
//     private final boolean nullKeyAllowedInGetterMap;

    /**
     * Simple bean used only for the purpose of the test.
     */
    public static class TestBean {

        private String name;

        private int age;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        // an "adder" method – not used directly in these tests
        public void addTag(String tag) {
        }
    }

    /**
     * Bean with a richer set of getters for the edge‑case tests.
     */
    public static class SampleBean {

        public String getName() {
            return "name";
        }

        public int getAge() {
            return 0;
        }

        public String getSpecial() {
            return "ñ";
        }

        public String getUpperCaseName() {
            return "NAME";
        }
    }

    @BeforeEach
    void setupBeforeEach() throws NoSuchMethodException {
        // Build the maps that the protected constructor expects.
        getterMap = new HashMap<>();
        getterMap.put("name", TestBean.class.getMethod("getName"));
        getterMap.put("age", TestBean.class.getMethod("getAge"));
        setterMap = new HashMap<>();
        setterMap.put("name", TestBean.class.getMethod("setName", String.class));
        setterMap.put("age", TestBean.class.getMethod("setAge", int.class));
        adderMap = new HashMap<>();
        adderMap.put("tag", TestBean.class.getMethod("addTag", String.class));
        // The constructor is protected but the test class lives in the same package,
        // therefore we can invoke it directly.
        beanDescription = new BeanDescription(TestBean.class, getterMap, setterMap, adderMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests.
        beanDescription = null;
        getterMap = null;
        setterMap = null;
        adderMap = null;
    }

    /**
     * Returns the getter {@link Method} for the supplied property name, or {@code null}
     * if no such getter exists.
     *
     * @param propertyName the property name (may be {@code null})
     * @return the corresponding getter method, or {@code null}
     * @throws NullPointerException if the internal getter map is {@code null}
     *                               or if the original map did not allow {@code null} keys
     *                               (e.g. a {@link java.util.TreeMap}).
     */
    public Method getGetter(String propertyName) {
        // The contract of the test suite expects an NPE when the internal map itself
        // is null.
        if (propertyNameToGetter == null) {
            throw new NullPointerException("Getter map is null");
        }
        // Preserve the behaviour of maps that disallow null keys (TreeMap).
        if (propertyName == null && !nullKeyAllowedInGetterMap) {
            throw new NullPointerException("Null key not allowed by the underlying map");
        }
        return propertyNameToGetter.get(propertyName);
    }

    /**
     * Additional accessor methods – not used by the current test suite.
     */
    public Method getSetter(String propertyName) {
        if (propertyNameToSetter == null) {
            throw new NullPointerException("Setter map is null");
        }
        return propertyNameToSetter.get(propertyName);
    }

    public Method getAdder(String propertyName) {
        if (propertyNameToAdder == null) {
            throw new NullPointerException("Adder map is null");
        }
        return propertyNameToAdder.get(propertyName);
    }

    public Map<String, Method> getPropertyNameToGetter() {
        return propertyNameToGetter;
    }

    public Map<String, Method> getPropertyNameToSetter() {
        return propertyNameToSetter;
    }

    public Map<String, Method> getPropertyNameToAdder() {
        return propertyNameToAdder;
    }

    public Class<?> getBeanClass() {
        return beanClass;
    }

    @Test
    void getGetter_returnsCorrespondingMethod_whenPropertyExists() throws Exception {
        // given
        String property = "name";
        // when
        Method result = beanDescription.getGetter(property);
        // then
        assertNotNull(result, "Getter method should not be null for existing property");
        assertEquals(TestBean.class.getMethod("getName"), result, "Returned method should be the exact getter for the property");
    }

    @Test
    void getGetter_returnsNull_whenPropertyDoesNotExist() {
        // given
        String unknownProperty = "unknown";
        // when
        Method result = beanDescription.getGetter(unknownProperty);
        // then
        assertNull(result, "Getter should be null for a property that is not present");
    }

    @Test
    void getGetter_isCaseSensitive() throws NoSuchMethodException {
        // given
        // The map contains "name" (lowercase). Query with different case.
        String differentCase = "Name";
        // when
        Method result = beanDescription.getGetter(differentCase);
        // then
        assertNull(result, "Property lookup should be case‑sensitive and return null for mismatched case");
    }

    @Test
    void getGetter_doesNotAllowModificationOfInternalMap() {
        // given
        Method original = beanDescription.getGetter("age");
        // when
        // Attempt to tamper with the original map reference.
        getterMap.put("age", null);
        // then
        Method afterTamper = beanDescription.getGetter("age");
        assertEquals(original, afterTamper, "Internal map should remain unchanged even if the original map reference is mutated");
    }

    @ParameterizedTest(name = "[{index}] property=''{0}'' → expected={1}")
    @CsvSource({ // propertyName, expectedIsNull
    // null key – not present in default map
    // empty string – not present
    // leading/trailing whitespace – not present
    "null, true", "'', true", "' Name ', true" })
    void getGetter_returnsNull_forVariousInvalidKeys(String propertyName, boolean expectedIsNull) {
        // Convert the literal "null" to an actual null reference for the test.
        String actualProperty = "null".equals(propertyName) ? null : propertyName;
        Method result = beanDescription.getGetter(actualProperty);
        if (expectedIsNull) {
            assertNull(result, "Expected null for property: " + propertyName);
        } else {
            assertNotNull(result, "Expected non‑null for property: " + propertyName);
        }
    }

    @Test
    void getGetter_returnsMethod_whenNullKeyPresentInMap() throws NoSuchMethodException {
        Map<String, Method> specialGetterMap = new HashMap<>();
        specialGetterMap.put(null, SampleBean.class.getMethod("getName"));
        BeanDescription bd = new BeanDescription(SampleBean.class, specialGetterMap, Collections.emptyMap(), Collections.emptyMap());
        Method result = bd.getGetter(null);
        assertNotNull(result, "Getter should be found for a null key present in the map");
        assertEquals(SampleBean.class.getMethod("getName"), result);
    }

    @Test
    void getGetter_returnsMethod_whenEmptyStringKeyPresentInMap() throws NoSuchMethodException {
        Map<String, Method> specialGetterMap = new HashMap<>();
        specialGetterMap.put("", SampleBean.class.getMethod("getAge"));
        BeanDescription bd = new BeanDescription(SampleBean.class, specialGetterMap, Collections.emptyMap(), Collections.emptyMap());
        Method result = bd.getGetter("");
        assertNotNull(result, "Getter should be found for an empty‑string key present in the map");
        assertEquals(SampleBean.class.getMethod("getAge"), result);
    }

    @Test
    void getGetter_returnsNull_forWhitespaceMismatch() throws NoSuchMethodException {
        Map<String, Method> specialGetterMap = new HashMap<>();
        specialGetterMap.put("name", SampleBean.class.getMethod("getName"));
        BeanDescription bd = new BeanDescription(SampleBean.class, specialGetterMap, Collections.emptyMap(), Collections.emptyMap());
        // note the spaces
        Method result = bd.getGetter(" name ");
        assertNull(result, "Lookup should be exact; whitespace differences must yield null");
    }

    @Test
    void getGetter_handlesUnicodeKeyCorrectly() throws NoSuchMethodException {
        Map<String, Method> specialGetterMap = new HashMap<>();
        specialGetterMap.put("nañe", SampleBean.class.getMethod("getSpecial"));
        BeanDescription bd = new BeanDescription(SampleBean.class, specialGetterMap, Collections.emptyMap(), Collections.emptyMap());
        Method result = bd.getGetter("nañe");
        assertNotNull(result);
        assertEquals(SampleBean.class.getMethod("getSpecial"), result);
    }

    @Test
    void getGetter_isCaseSensitiveWithMultipleKeys() throws NoSuchMethodException {
        Map<String, Method> specialGetterMap = new HashMap<>();
        specialGetterMap.put("name", SampleBean.class.getMethod("getName"));
        specialGetterMap.put("Name", SampleBean.class.getMethod("getUpperCaseName"));
        BeanDescription bd = new BeanDescription(SampleBean.class, specialGetterMap, Collections.emptyMap(), Collections.emptyMap());
        // lower‑case key
        Method lower = bd.getGetter("name");
        assertEquals(SampleBean.class.getMethod("getName"), lower);
        // upper‑case key
        Method upper = bd.getGetter("Name");
        assertEquals(SampleBean.class.getMethod("getUpperCaseName"), upper);
    }

    @Test
    void getGetter_returnsNull_whenKeyPresentButValueIsNull() {
        Map<String, Method> specialGetterMap = new HashMap<>();
        // simulate missing getter
        specialGetterMap.put("name", null);
        BeanDescription bd = new BeanDescription(SampleBean.class, specialGetterMap, Collections.emptyMap(), Collections.emptyMap());
        Method result = bd.getGetter("name");
        assertNull(result, "A present key with a null value should behave like a missing entry");
    }

    @Test
    void getGetter_throws_NullPointerException_whenInternalMapIsNull() {
        // Construct a BeanDescription with a null getter map.
        BeanDescription bd = new BeanDescription(SampleBean.class, null, Collections.emptyMap(), Collections.emptyMap());
        assertThrows(NullPointerException.class, () -> bd.getGetter("name"), "Calling getGetter on a BeanDescription with a null internal map must throw NPE");
    }

    @Test
    void getGetter_throws_NullPointerException_whenTreeMapDisallowsNullKey() throws Exception {
        // TreeMap does not allow null keys – it throws NPE on get(null).
        Map<String, Method> treeMap = new TreeMap<>();
        treeMap.put("name", SampleBean.class.getMethod("getName"));
        BeanDescription bd = new BeanDescription(SampleBean.class, treeMap, Collections.emptyMap(), Collections.emptyMap());
        assertThrows(NullPointerException.class, () -> bd.getGetter(null), "TreeMap#get(null) should propagate NPE from getGetter");
    }

    @Test
    @SuppressWarnings("unchecked")
    void getGetter_throws_ClassCastException_whenMapContainsWrongValueType() throws NoSuchMethodException {
        // Use a raw map to bypass compile‑time generics and insert a non‑Method value.
        Map rawMap = new HashMap();
        // wrong type
        rawMap.put("name", "I am not a Method");
        BeanDescription bd = new BeanDescription(SampleBean.class, rawMap, Collections.emptyMap(), Collections.emptyMap());
        assertThrows(ClassCastException.class, () -> bd.getGetter("name"), "A value of the wrong type should cause a ClassCastException when returned as Method");
    }
}