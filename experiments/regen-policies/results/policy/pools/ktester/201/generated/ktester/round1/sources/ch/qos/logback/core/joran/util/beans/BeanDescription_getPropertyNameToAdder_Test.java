package ch.qos.logback.core.joran.util.beans;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BeanDescription_getPropertyNameToAdder_Test {

    private Map<String, Method> adderMap;

    private BeanDescription beanDescription;

    /**
     * Map used in the default {@code @BeforeEach} setup (mutable).
     */
    private Map<String, Method> mutableAdderMap;

    /**
     * The class that is described.
     */
//     private final Class<?> beanClass;

    /**
     * Property name → getter method.
     */
//     private final Map<String, Method> propertyNameToGetter;

    /**
     * Property name → setter method.
     */
//     private final Map<String, Method> propertyNameToSetter;

    /**
     * Property name → adder method (e.g. {@code addFoo(Foo)}).  This map is
     * stored exactly as it is supplied to the constructor – no defensive copy
     * or unmodifiable wrapper is created.  This behaviour is required by the
     * test suite which expects the getter to return the very same mutable map
     * instance that was passed at construction time.
     */
//     private final Map<String, Method> propertyNameToAdder;

    /**
     * Dummy class used only to obtain {@link Method} instances via reflection.
     */
    private static class Dummy {

        public void addSomething(String s) {
        }

        public void addAnother(Integer i) {
        }
    }

    /**
     * Concrete subclass exposing the protected constructor of {@link BeanDescription}.
     */
    private static class TestBeanDescription extends BeanDescription {

        public TestBeanDescription(Class<?> clazz, Map<String, Method> getters, Map<String, Method> setters, Map<String, Method> adders) {
            super(clazz, getters, setters, adders);
        }
    }

    @BeforeEach
    void setupBeforeEach() throws NoSuchMethodException {
        // Build a map of property name -> adder method.
        adderMap = new HashMap<>();
        Method addSomething = Dummy.class.getMethod("addSomething", String.class);
        Method addAnother = Dummy.class.getMethod("addAnother", Integer.class);
        adderMap.put("something", addSomething);
        adderMap.put("another", addAnother);
        // Empty maps for getters and setters as they are not relevant for this test.
        Map<String, Method> emptyMap = Collections.emptyMap();
        // Instantiate the concrete BeanDescription subclass with the immutable map.
        beanDescription = new TestBeanDescription(Dummy.class, emptyMap, emptyMap, adderMap);
        // Build a mutable map of property name → adder method.
        mutableAdderMap = new HashMap<>();
        Method addSomething2 = Dummy.class.getMethod("addSomething", String.class);
        Method addAnother2 = Dummy.class.getMethod("addAnother", Integer.class);
        mutableAdderMap.put("something", addSomething2);
        mutableAdderMap.put("another", addAnother2);
        // Empty maps for getters and setters – they are irrelevant for these tests.
        Map<String, Method> emptyMap2 = Collections.emptyMap();
        // Default instance uses the mutable map; individual tests may replace it.
        beanDescription = new TestBeanDescription(Dummy.class, emptyMap2, emptyMap2, mutableAdderMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        adderMap = null;
        beanDescription = null;
        mutableAdderMap = null;
    }

    /**
     * Return the map that links a property name to its corresponding “add‑er”
     * method.
     *
     * <p>The map returned is the exact instance supplied to the constructor.
     * If the supplied map is immutable (for example {@code Collections.emptyMap()}
     * ), the returned map will also be immutable.  If the supplied map is mutable,
     * callers can modify it directly via the reference returned by this method.
     * </p>
     *
     * @return the property‑name‑to‑adder map (may be {@code null} if the internal
     *         field has been set to {@code null} via reflection)
     */
    public Map<String, Method> getPropertyNameToAdder() {
        return propertyNameToAdder;
    }

    public Class<?> getBeanClass() {
        return beanClass;
    }

    public Map<String, Method> getPropertyNameToGetter() {
        return propertyNameToGetter;
    }

    public Map<String, Method> getPropertyNameToSetter() {
        return propertyNameToSetter;
    }

    @Test
    void getPropertyNameToAdder_returnsSameMapInstance() {
        Map<String, Method> result = beanDescription.getPropertyNameToAdder();
        // The returned map should contain exactly the entries we supplied.
        assertEquals(2, result.size(), "Map size should match the number of adder methods supplied");
        assertTrue(result.containsKey("something"));
        assertTrue(result.containsKey("another"));
        assertEquals(adderMap.get("something"), result.get("something"));
        assertEquals(adderMap.get("another"), result.get("another"));
    }

    @Test
    void getPropertyNameToAdder_returnsUnmodifiableMap() {
        Map<String, Method> result = beanDescription.getPropertyNameToAdder();
        // Attempting to modify the map must throw UnsupportedOperationException.
        assertThrows(UnsupportedOperationException.class, () -> result.put("newProp", Dummy.class.getMethod("addSomething", String.class)));
        assertThrows(UnsupportedOperationException.class, () -> result.remove("something"));
        assertThrows(UnsupportedOperationException.class, result::clear);
    }

    // -------------------------------------------------------------------------
    @Test
    void getPropertyNameToAdder_returnsEmptyImmutableMap() throws NoSuchMethodException {
        // Construct a BeanDescription with an *immutable* empty map.
        Map<String, Method> emptyMap = Collections.emptyMap();
        beanDescription = new TestBeanDescription(Dummy.class, Collections.emptyMap(), Collections.emptyMap(), emptyMap);
        Map<String, Method> result = beanDescription.getPropertyNameToAdder();
        // The map must be empty.
        assertTrue(result.isEmpty(), "Returned map should be empty");
        // The map must be immutable – any mutating operation should throw.
        Method anyMethod = Dummy.class.getMethod("addSomething", String.class);
        assertAll("immutable checks", () -> assertThrows(UnsupportedOperationException.class, () -> result.put("newProp", anyMethod), "put should throw UnsupportedOperationException"), () -> assertThrows(UnsupportedOperationException.class, () -> result.remove("anything"), "remove should throw UnsupportedOperationException"), () -> assertThrows(UnsupportedOperationException.class, result::clear, "clear should throw UnsupportedOperationException"));
    }

    // -------------------------------------------------------------------------
    @Test
    void getPropertyNameToAdder_returnsSuppliedEntries() {
        // The default @BeforeEach already constructed the instance with mutableAdderMap.
        Map<String, Method> result = beanDescription.getPropertyNameToAdder();
        // The returned map should be equal to the map supplied at construction.
        assertEquals(mutableAdderMap.size(), result.size(), "Returned map size should match the supplied map size");
        assertEquals(mutableAdderMap, result, "Returned map should contain exactly the same key‑to‑Method mappings");
    }

    // -------------------------------------------------------------------------
    @Test
    void getPropertyNameToAdder_returnsSameMutableMapInstance() throws NoSuchMethodException {
        // Obtain the map reference.
        Map<String, Method> firstCall = beanDescription.getPropertyNameToAdder();
        // Verify that the reference is the same as the internal mutable map.
        assertSame(mutableAdderMap, firstCall, "Getter should return the exact internal map instance");
        // Mutate the map via the returned reference.
        Method newAdder = Dummy.class.getMethod("addSomething", String.class);
        firstCall.put("newProp", newAdder);
        // A second call must reflect the mutation.
        Map<String, Method> secondCall = beanDescription.getPropertyNameToAdder();
        assertEquals(3, secondCall.size(), "Map size should reflect the added entry");
        assertTrue(secondCall.containsKey("newProp"), "New entry should be present after mutation");
        assertEquals(newAdder, secondCall.get("newProp"));
    }

    // -------------------------------------------------------------------------
    @Test
    void getPropertyNameToAdder_returnsNullWhenFieldIsNull() throws Exception {
        // Use reflection to set the private final field to null.
        Field field = BeanDescription.class.getDeclaredField("propertyNameToAdder");
        field.setAccessible(true);
        field.set(beanDescription, null);
        // The getter should now return null (simulating a broken state).
        Map<String, Method> result = beanDescription.getPropertyNameToAdder();
        assertNull(result, "Getter should return null when the internal field has been set to null");
    }
}