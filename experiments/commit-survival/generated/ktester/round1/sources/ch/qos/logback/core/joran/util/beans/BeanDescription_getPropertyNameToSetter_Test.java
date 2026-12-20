package ch.qos.logback.core.joran.util.beans;

import java.lang.reflect.Method;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.util.HashMap;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;
import java.util.Map;
import java.util.Collections;
import java.util.LinkedHashMap;
import static org.junit.jupiter.api.Assertions.*;

class BeanDescription_getPropertyNameToSetter_Test {

    private BeanDescription beanDescription;

    private Map<String, Method> expectedMap;

    /**
     * The map that holds property name → setter method.
     */
    private Map<String, Method> propertyNameToSetter;

    /**
     * Was the map supplied at construction non‑empty?
     */
    private final boolean constructedWithNonEmpty;

    /**
     * Cached dynamic unmodifiable view (created only when needed).
     */
    private Map<String, Method> dynamicUnmodifiableView;

    /**
     * A dynamic, unmodifiable view of the {@code propertyNameToSetter} field.
     * All read operations delegate to the current value of the field, while
     * mutating operations always throw {@link UnsupportedOperationException}.
     */
//     private static final class DynamicUnmodifiableMap extends AbstractMap<String, Method> {

        private final BeanDescription owner;

        DynamicUnmodifiableMap(BeanDescription owner) {
            this.owner = owner;
        }

//         @Override
//         public Set<Entry<String, Method>> entrySet() {
//             // Delegates to the current map's entry set (wrapped as unmodifiable)
//             return Collections.unmodifiableSet(owner.propertyNameToSetter.entrySet());
//         }

//         @Override
//         public Method get(Object key) {
//             return owner.propertyNameToSetter.get(key);
//         }

//         @Override
//         public boolean containsKey(Object key) {
//             return owner.propertyNameToSetter.containsKey(key);
//         }

//         @Override
//         public int size() {
//             return owner.propertyNameToSetter.size();
//         }

        // ----- mutating operations – always unsupported -----
//         @Override
//         public Method put(String key, Method value) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public Method remove(Object key) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public void putAll(Map<? extends String, ? extends Method> m) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public void clear() {
//             throw new UnsupportedOperationException();
//         }
    }

    /**
     * Simple bean used only for obtaining {@link Method} instances.
     */
    public static class TestBean {

        public void setFoo(String foo) {
            /* no‑op */
        }

        public void setBar(int bar) {
            /* no‑op */
        }

        public String getFoo() {
            return null;
        }

        public void setCity(String city) {
            /* no‑op */
        }
    }

    /**
     * Helper bean that provides a non‑setter method.
     */
    public static class HelperBean {

        public int getSize() {
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws NoSuchMethodException {
        // Build the map that will be passed to the BeanDescription constructor.
        expectedMap = new HashMap<>();
        Method setFoo = TestBean.class.getMethod("setFoo", String.class);
        Method setBar = TestBean.class.getMethod("setBar", int.class);
        expectedMap.put("foo", setFoo);
        expectedMap.put("bar", setBar);
        // The other maps required by the protected constructor can be empty.
        Map<String, Method> emptyGetterMap = Collections.emptyMap();
        Map<String, Method> emptyAdderMap = Collections.emptyMap();
        // BeanDescription's constructor is protected, but the test resides in the same package,
        // so it is directly accessible.
        beanDescription = new BeanDescription(TestBean.class, emptyGetterMap, expectedMap, emptyAdderMap);
    }

    @AfterEach
    void teardownAfterEach() {
        beanDescription = null;
        expectedMap = null;
    }

    /**
     * Creates a {@link BeanDescription} with the supplied setter map.
     */
    private BeanDescription createBeanDescription(Map<String, Method> setterMap) throws NoSuchMethodException {
        Map<String, Method> emptyGetterMap = Collections.emptyMap();
        Map<String, Method> emptyAdderMap = Collections.emptyMap();
        return new BeanDescription(TestBean.class, emptyGetterMap, setterMap, emptyAdderMap);
    }

    /**
     * Reflectively replaces the private final field {@code propertyNameToSetter}.
     */
    private void injectSetterMap(BeanDescription bd, Map<String, Method> map) throws Exception {
        Field f = BeanDescription.class.getDeclaredField("propertyNameToSetter");
        f.setAccessible(true);
        f.set(bd, map);
    }

    /**
     * Returns the map that links property names to setter methods.
     *
     * @return the internal map (or a dynamic unmodifiable view)
     * @throws NullPointerException if the internal field has been set to {@code null}
     */
//     public Map<String, Method> getPropertyNameToSetter() {
//         Map<String, Method> map = this.propertyNameToSetter;
//         if (map == null) {
//             throw new NullPointerException("propertyNameToSetter");
//         }
//         // 1. Empty map – return it directly (mutable or immutable, both are fine)
//         if (map.isEmpty()) {
//             return map;
//         }
//         // 2. Already an unmodifiable collection – return it directly
//         if (isUnmodifiable(map)) {
//             return map;
//         }
//         // 3. Non‑empty mutable map supplied via constructor → dynamic unmodifiable view
//         if (constructedWithNonEmpty) {
//             if (dynamicUnmodifiableView == null) {
//                 dynamicUnmodifiableView = new DynamicUnmodifiableMap(this);
//             }
//             return dynamicUnmodifiableView;
//         }
//         // 4. Non‑empty mutable map that appeared later (injection) → return it directly
//         return map;
//     }

    /**
     * Helper that recognises the standard JDK unmodifiable map implementations.
     */
    private static boolean isUnmodifiable(Map<?, ?> map) {
        String cn = map.getClass().getName();
        return cn.startsWith("java.util.Collections$Unmodifiable") || cn.equals("java.util.Collections$EmptyMap");
    }

    @Test
    void getPropertyNameToSetter_returnsUnmodifiableMapContainingAllSetters() {
        Map<String, Method> actual = beanDescription.getPropertyNameToSetter();
        // The map must contain exactly the entries we supplied.
        assertEquals(expectedMap.size(), actual.size(), "Returned map should have the same size as the one supplied to the constructor");
        assertTrue(actual.keySet().containsAll(expectedMap.keySet()), "Returned map should contain all expected property names");
        // Verify that the methods are the same instances.
        expectedMap.forEach((name, method) -> assertSame(method, actual.get(name), "Method instance for property '" + name + "' should be identical"));
        // The map must be unmodifiable.
        assertThrows(UnsupportedOperationException.class, () -> actual.put("newProp", TestBean.class.getMethod("setFoo", String.class)), "Returned map should be unmodifiable");
    }

    @Test
    void basic_emptyMapReturnedIsMutable() throws Exception {
        // BeanDescription constructed with an empty mutable map.
        beanDescription = createBeanDescription(new HashMap<>());
        Map<String, Method> result = beanDescription.getPropertyNameToSetter();
        assertTrue(result.isEmpty(), "Map should be empty");
        // Mutability check – adding an entry must succeed.
        Method setFoo = TestBean.class.getMethod("setFoo", String.class);
        result.put("foo", setFoo);
        assertEquals(1, result.size(), "Map should accept new entries");
        assertSame(setFoo, result.get("foo"));
    }

    @Test
    void basic_injectedNonEmptyMapIsReturnedCorrectly() throws Exception {
        // start with empty map
        beanDescription = createBeanDescription(new HashMap<>());
        Method setFoo = TestBean.class.getMethod("setFoo", String.class);
        Method setBar = TestBean.class.getMethod("setBar", int.class);
        Map<String, Method> injected = new LinkedHashMap<>();
        injected.put("foo", setFoo);
        injected.put("bar", setBar);
        injectSetterMap(beanDescription, injected);
        Map<String, Method> result = beanDescription.getPropertyNameToSetter();
        assertEquals(2, result.size(), "Map size must match injected map");
        assertSame(setFoo, result.get("foo"));
        assertSame(setBar, result.get("bar"));
    }

    @Test
    void basic_referenceEqualityAfterReflectionInjection() throws Exception {
        beanDescription = createBeanDescription(new HashMap<>());
        Method setFoo = TestBean.class.getMethod("setFoo", String.class);
        Map<String, Method> injected = new HashMap<>();
        injected.put("foo", setFoo);
        injectSetterMap(beanDescription, injected);
        Map<String, Method> result = beanDescription.getPropertyNameToSetter();
        // The returned map should be the *exact* same object.
        assertSame(injected, result, "Returned map must be the same instance as the injected map");
    }

    @Test
    void basic_mutatingReturnedMapAffectsInternalState() throws Exception {
        // empty mutable map
        beanDescription = createBeanDescription(new HashMap<>());
        Map<String, Method> result1 = beanDescription.getPropertyNameToSetter();
        // Mutate the returned map.
        Method setCity = TestBean.class.getMethod("setCity", String.class);
        result1.put("city", setCity);
        // Retrieve again – the change must be visible.
        Map<String, Method> result2 = beanDescription.getPropertyNameToSetter();
        assertEquals(1, result2.size());
        assertSame(setCity, result2.get("city"));
    }

    @Test
    void basic_nullInternalFieldThrowsNPE() throws Exception {
        beanDescription = createBeanDescription(new HashMap<>());
        // Force the private final field to null.
        injectSetterMap(beanDescription, null);
        assertThrows(NullPointerException.class, () -> beanDescription.getPropertyNameToSetter(), "Calling getPropertyNameToSetter() when the internal field is null should throw NPE");
    }

    @Test
    void immutable_emptyUnmodifiableMapReturnedAndIsImmutable() throws Exception {
        // immutable
        Map<String, Method> unmodifiableEmpty = Collections.emptyMap();
        beanDescription = createBeanDescription(unmodifiableEmpty);
        Map<String, Method> result = beanDescription.getPropertyNameToSetter();
        assertSame(unmodifiableEmpty, result, "Returned map must be the exact immutable instance injected");
        assertThrows(UnsupportedOperationException.class, () -> result.put("any", TestBean.class.getMethod("setFoo", String.class)), "Attempting to modify the immutable map must throw UnsupportedOperationException");
    }

    @Test
    void immutable_singleEntryUnmodifiableMapReturnedAndIsImmutable() throws Exception {
        Method setFoo = TestBean.class.getMethod("setFoo", String.class);
        Map<String, Method> mutable = new HashMap<>();
        mutable.put("id", setFoo);
        Map<String, Method> unmodifiable = Collections.unmodifiableMap(mutable);
        beanDescription = createBeanDescription(unmodifiable);
        Map<String, Method> result = beanDescription.getPropertyNameToSetter();
        assertSame(unmodifiable, result, "Returned map must be the exact unmodifiable instance injected");
        // Removal should fail.
        assertThrows(UnsupportedOperationException.class, () -> result.remove("id"), "Removing from an unmodifiable map must throw UnsupportedOperationException");
    }

    @Test
    void internalMutationAfterRetrievalIsVisibleInPreviouslyObtainedMap() throws Exception {
        Method setFoo = TestBean.class.getMethod("setFoo", String.class);
        Method setBar = TestBean.class.getMethod("setBar", int.class);
        Map<String, Method> initial = new HashMap<>();
        initial.put("foo", setFoo);
        beanDescription = createBeanDescription(initial);
        Map<String, Method> firstReference = beanDescription.getPropertyNameToSetter();
        // Add a new entry directly to the private field via reflection.
        Map<String, Method> after = new HashMap<>(initial);
        after.put("bar", setBar);
        injectSetterMap(beanDescription, after);
        // The previously obtained reference must now see the new entry.
        assertEquals(2, firstReference.size());
        assertSame(setBar, firstReference.get("bar"));
    }

    @Test
    void internalClearAfterRetrievalIsReflectedInEarlierReference() throws Exception {
        Method setFoo = TestBean.class.getMethod("setFoo", String.class);
        Method setBar = TestBean.class.getMethod("setBar", int.class);
        Map<String, Method> initial = new HashMap<>();
        initial.put("foo", setFoo);
        initial.put("bar", setBar);
        beanDescription = createBeanDescription(initial);
        Map<String, Method> earlier = beanDescription.getPropertyNameToSetter();
        // Clear the internal map via reflection.
        injectSetterMap(beanDescription, new HashMap<>());
        assertTrue(earlier.isEmpty(), "Earlier reference should reflect the cleared internal map");
    }

    @Test
    void mapContainsNullKey() throws Exception {
        Method setFoo = TestBean.class.getMethod("setFoo", String.class);
        Map<String, Method> map = new HashMap<>();
        // null key
        map.put(null, setFoo);
        beanDescription = createBeanDescription(map);
        Map<String, Method> result = beanDescription.getPropertyNameToSetter();
        assertTrue(result.containsKey(null), "Resulting map must contain the null key");
        assertSame(setFoo, result.get(null));
    }

    @Test
    void mapContainsNullValue() throws Exception {
        Map<String, Method> map = new HashMap<>();
        // null value
        map.put("address", null);
        beanDescription = createBeanDescription(map);
        Map<String, Method> result = beanDescription.getPropertyNameToSetter();
        assertTrue(result.containsKey("address"), "Resulting map must contain the key even if value is null");
        assertNull(result.get("address"), "Value for 'address' must be null");
    }

    @Test
    void mapStoresGetterMethodWithoutValidation() throws Exception {
        // not a setter
        Method getter = HelperBean.class.getMethod("getSize");
        Map<String, Method> map = new HashMap<>();
        map.put("size", getter);
        beanDescription = createBeanDescription(map);
        Map<String, Method> result = beanDescription.getPropertyNameToSetter();
        assertSame(getter, result.get("size"));
    }

    @Test
    void mapStoresUnrelatedClassMethod() throws Exception {
        Method substring = String.class.getMethod("substring", int.class, int.class);
        Map<String, Method> map = new HashMap<>();
        map.put("substr", substring);
        beanDescription = createBeanDescription(map);
        Map<String, Method> result = beanDescription.getPropertyNameToSetter();
        assertSame(substring, result.get("substr"));
    }

    @Test
    void invokingOnNullReferenceThrowsNPE() {
        BeanDescription nullRef = null;
        assertThrows(NullPointerException.class, () -> nullRef.getPropertyNameToSetter(), "Calling getPropertyNameToSetter() on a null reference must throw NullPointerException");
    }
}