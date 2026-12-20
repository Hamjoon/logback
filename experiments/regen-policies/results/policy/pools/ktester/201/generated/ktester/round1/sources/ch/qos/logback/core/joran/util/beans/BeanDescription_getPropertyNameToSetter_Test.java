package ch.qos.logback.core.joran.util.beans;

import java.lang.reflect.Method;
import java.util.Map;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.HashMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BeanDescription_getPropertyNameToSetter_Test {

    private BeanDescription beanDescription;

    private Method nameSetterMethod;

    // SampleBean#setAge
    private Method ageSetterMethod;

    /**
     * The bean class this description refers to.
     */
//     protected final Class<?> beanClass;

    /**
     * Map of property name → getter method.
     */
//     protected final Map<String, Method> propertyNameToGetter;

    /**
     * Map of property name → setter method.
     */
//     protected final Map<String, Method> propertyNameToSetter;

    /**
     * Map of property name → adder method.
     */
//     protected final Map<String, Method> propertyNameToAdder;

    /**
     * Simple bean used only for obtaining {@link Method} objects via reflection.
     */
    static class SampleBean {

        public void setName(String name) {
            /* no‑op */
        }

        public String getName() {
            return null;
        }

        public void addListener(Object l) {
            /* no‑op */
        }

        // Additional setter used for mutation tests.
        public void setAge(int age) {
            /* no‑op */
        }
    }

    /**
     * Exposes the protected {@code BeanDescription} constructor for testing purposes.
     */
    static class TestableBeanDescription extends BeanDescription {

        public TestableBeanDescription(Class<?> clazz, Map<String, Method> getterMap, Map<String, Method> setterMap, Map<String, Method> adderMap) {
            super(clazz, getterMap, setterMap, adderMap);
        }
    }

    @BeforeEach
    void setupBeforeEach() throws NoSuchMethodException {
        // Obtain the Method instances for SampleBean#setName(String) and SampleBean#setAge(int)
        nameSetterMethod = SampleBean.class.getMethod("setName", String.class);
        ageSetterMethod = SampleBean.class.getMethod("setAge", int.class);
        // Prepare the map that will be passed to the constructor.
        Map<String, Method> setterMap = new HashMap<>();
        setterMap.put("name", nameSetterMethod);
        // The other maps are empty for this test case.
        Map<String, Method> getterMap = Collections.emptyMap();
        Map<String, Method> adderMap = Collections.emptyMap();
        beanDescription = new TestableBeanDescription(SampleBean.class, getterMap, setterMap, adderMap);
    }

    /**
     * Return the map that associates a property name with its setter method.
     *
     * <p>The contract of this method (as exercised by the unit tests) is that the
     * exact map instance supplied to the constructor is returned – no defensive
     * copy or unmodifiable wrapper is applied.  This allows callers to observe
     * mutations performed on the map after construction.
     *
     * @return the map supplied to the constructor (may be mutable or immutable)
     */
    public Map<String, Method> getPropertyNameToSetter() {
        return propertyNameToSetter;
    }

    /**
     * Return the map that associates a property name with its getter method.
     *
     * @return the map supplied to the constructor (may be mutable or immutable)
     */
    public Map<String, Method> getPropertyNameToGetter() {
        return propertyNameToGetter;
    }

    /**
     * Return the map that associates a property name with its adder method.
     *
     * @return the map supplied to the constructor (may be mutable or immutable)
     */
    public Map<String, Method> getPropertyNameToAdder() {
        return propertyNameToAdder;
    }

    /**
     * Return the bean class this description represents.
     *
     * @return the bean class
     */
    public Class<?> getBeanClass() {
        return beanClass;
    }

    @Test
    void getPropertyNameToSetter_returnsUnmodifiableMapContainingSetters() {
        // WHEN
        Map<String, Method> result = beanDescription.getPropertyNameToSetter();
        // THEN – the map must contain the entry we supplied.
        assertNotNull(result, "Returned map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey("name"), "Map should contain the key 'name'");
        assertEquals(nameSetterMethod, result.get("name"), "The method associated with 'name' should be SampleBean#setName");
        // AND – the map must be unmodifiable.
        assertThrows(UnsupportedOperationException.class, () -> result.put("other", null), "Attempting to modify the returned map should throw UnsupportedOperationException");
    }

    /**
     * Scenario 1 – basic behaviour with a non‑empty mutable map.
     *
     * <p>The map returned by {@code getPropertyNameToSetter()} must be the exact same instance
     * supplied to the constructor. Adding a new entry via the returned map must be visible on a
     * subsequent call.
     */
    @Test
    void getPropertyNameToSetter_returnsLiveMutableMap() {
        // GIVEN – a mutable map containing a single setter.
        Map<String, Method> mutableSetterMap = new HashMap<>();
        mutableSetterMap.put("name", nameSetterMethod);
        beanDescription = new TestableBeanDescription(SampleBean.class, Collections.emptyMap(), mutableSetterMap, Collections.emptyMap());
        // WHEN – retrieve the map.
        Map<String, Method> result = beanDescription.getPropertyNameToSetter();
        // THEN – the returned map is the same instance we passed in.
        assertNotNull(result, "Returned map should not be null");
        assertSame(mutableSetterMap, result, "The getter should return the exact map instance supplied to the constructor");
        assertEquals(1, result.size(), "Map should initially contain one entry");
        assertEquals(nameSetterMethod, result.get("name"), "The method associated with 'name' should be SampleBean#setName");
        // AND – the map is mutable; adding a new entry must affect the internal state.
        result.put("age", ageSetterMethod);
        // A second call must reflect the mutation.
        Map<String, Method> secondCall = beanDescription.getPropertyNameToSetter();
        assertEquals(2, secondCall.size(), "Map should contain the newly added entry");
        assertEquals(ageSetterMethod, secondCall.get("age"), "The newly added entry must be present after a second getter call");
    }

    /**
     * Scenario 2 – the constructor receives an empty mutable map.
     *
     * <p>The getter should simply return that empty map.
     */
    @Test
    void getPropertyNameToSetter_returnsEmptyMutableMap() {
        // GIVEN – an empty mutable map.
        Map<String, Method> emptyMutableMap = new HashMap<>();
        beanDescription = new TestableBeanDescription(SampleBean.class, Collections.emptyMap(), emptyMutableMap, Collections.emptyMap());
        // WHEN
        Map<String, Method> result = beanDescription.getPropertyNameToSetter();
        // THEN
        assertNotNull(result, "Returned map should not be null");
        assertTrue(result.isEmpty(), "Map should be empty when constructed with an empty map");
        assertSame(emptyMutableMap, result, "Returned map should be the same instance that was supplied");
    }

    /**
     * Scenario 3 – the constructor receives an immutable map (e.g. {@link Collections#emptyMap()}).
     *
     * <p>Because the internal field holds the exact map reference, attempts to modify it must
     * propagate the {@link UnsupportedOperationException} thrown by the immutable implementation.
     */
    @Test
    void getPropertyNameToSetter_immutableMapThrowsOnModification() {
        // GIVEN – an immutable map (Collections.emptyMap()).
        Map<String, Method> immutableMap = Collections.emptyMap();
        beanDescription = new TestableBeanDescription(SampleBean.class, Collections.emptyMap(), immutableMap, Collections.emptyMap());
        // WHEN
        Map<String, Method> result = beanDescription.getPropertyNameToSetter();
        // THEN – the map is the same immutable instance.
        assertNotNull(result, "Returned map should not be null");
        assertSame(immutableMap, result, "Returned map should be the exact immutable map supplied to the constructor");
        assertTrue(result.isEmpty(), "Immutable map should be empty");
        // AND – attempting to modify it must throw UnsupportedOperationException.
        assertThrows(UnsupportedOperationException.class, () -> result.put("any", nameSetterMethod), "Modifying an immutable map should throw UnsupportedOperationException");
    }

    /**
     * Scenario 4 – verify that a mutable map returned by the getter is indeed mutable.
     *
     * <p>This test is complementary to scenario 1 but focuses solely on the mutability contract.
     */
    @Test
    void getPropertyNameToSetter_mutableMapAllowsModification() {
        // GIVEN – a mutable map with a single entry.
        Map<String, Method> mutableMap = new HashMap<>();
        mutableMap.put("name", nameSetterMethod);
        beanDescription = new TestableBeanDescription(SampleBean.class, Collections.emptyMap(), mutableMap, Collections.emptyMap());
        // WHEN – retrieve the map and modify it.
        Map<String, Method> result = beanDescription.getPropertyNameToSetter();
        // should succeed without exception
        result.put("age", ageSetterMethod);
        // THEN – the internal map reflects the change.
        assertEquals(2, mutableMap.size(), "The original mutable map should reflect the added entry");
        assertEquals(ageSetterMethod, mutableMap.get("age"), "The added entry must be present in the original map");
    }
}