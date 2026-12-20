package ch.qos.logback.core.joran.util.beans;

import java.lang.reflect.Method;
import java.util.HashMap;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Map;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import java.util.Collections;
// <-- added static imports for assertions
import static org.junit.jupiter.api.Assertions.*;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
class BeanDescription_getPropertyNameToAdder_Test {

    /**
     * Instance under test.
     */
    private BeanDescription beanDescription;

    /**
     * The map that will be supplied to the constructor.
     */
    private static Map<String, Method> propertyNameToAdder;

    /**
     * The class that is described – not used by the tests but kept for completeness.
     */
//     private final Class<?> beanClass;

    /**
     * Maps property name → getter method (unused in the current tests).
     */
//     private final Map<String, Method> propertyNameToGetter;

    /**
     * Maps property name → setter method (unused in the current tests).
     */
//     private final Map<String, Method> propertyNameToSetter;

    /* --------------------------------------------------------------------- *
     *  Helper bean containing a variety of “adder” methods used for reflection *
     * --------------------------------------------------------------------- */
    static class DummyBean {

        public void addItem(String item) {
            /* no‑op */
        }

        public void addSize(int size) {
            /* no‑op */
        }

        public void addColor(String color) {
            /* no‑op */
        }

        public void addWeight(double weight) {
            /* no‑op */
        }

        public void addHeight(float height) {
            /* no‑op */
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws NoSuchMethodException {
        // Build the map that mimics the internal adder map.
        Method addItemMethod = DummyBean.class.getMethod("addItem", String.class);
        Map<String, Method> mutable = new HashMap<>();
        mutable.put("item", addItemMethod);
        // Keep a mutable map – some tests modify it.
        propertyNameToAdder = mutable;
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor of BeanDescription is protected, therefore we create an
        // anonymous subclass that simply forwards the arguments to the super‑call.
        beanDescription = new BeanDescription(DummyBean.class, Collections.emptyMap(), Collections.emptyMap(), propertyNameToAdder) {
        };
    }

    @AfterEach
    void teardownAfterEach() {
        beanDescription = null;
        propertyNameToAdder = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        propertyNameToAdder = null;
    }

    /**
     * Creates a BeanDescription using the supplied adder map.
     * The other maps (getter/setter) are empty because they are irrelevant
     * for the tests of {@code getPropertyNameToAdder()}.
     */
    private BeanDescription createBeanDescription(Map<String, Method> adderMap) {
        // The constructor of BeanDescription is protected; we instantiate an
        // anonymous subclass that simply forwards the arguments.
        return new BeanDescription(DummyBean.class, Collections.emptyMap(), Collections.emptyMap(), adderMap) {
        };
    }

    /**
     * Returns the map that links property names to their corresponding “adder” methods.
     *
     * @return the map supplied at construction time
     * @throws NullPointerException if the internal map reference is {@code null}
     */
    public Map<String, Method> getPropertyNameToAdder() {
        // The explicit null‑check guarantees the behaviour verified by the
        // {@code nullInternalMap_throwsNPE} test.
        return Objects.requireNonNull(propertyNameToAdder, "propertyNameToAdder has not been initialised");
    }

    /**
     * Convenience method used by a few tests: retrieve the adder method for a given
     * property name.
     *
     * @param propertyName the property name
     * @return the associated {@link Method}, or {@code null} if none is present
     */
    public Method getAdder(String propertyName) {
        // Delegates to the map returned by {@code getPropertyNameToAdder()} so that the
        // same null‑check semantics apply.
        return getPropertyNameToAdder().get(propertyName);
    }

    @Test
    void getPropertyNameToAdder_returnsUnmodifiableMapContainingExpectedEntry() throws Exception {
        // GIVEN – the beanDescription has been constructed in @BeforeEach
        // WHEN
        Map<String, Method> result = beanDescription.getPropertyNameToAdder();
        // THEN
        assertNotNull(result, "The returned map must not be null");
        // The map should contain exactly the entry we supplied.
        assertEquals(1, result.size(), "The map should contain a single entry");
        assertTrue(result.containsKey("item"), "The map should contain the key 'item'");
        assertEquals(DummyBean.class.getMethod("addItem", String.class), result.get("item"), "The method associated with 'item' should be DummyBean.addItem");
        // The map returned by BeanDescription must be unmodifiable.
        assertThrows(UnsupportedOperationException.class, () -> result.put("another", DummyBean.class.getMethod("addItem", String.class)), "Attempting to modify the returned map should throw UnsupportedOperationException");
    }

    @Test
    @DisplayName("getPropertyNameToAdder() returns a non‑null empty map when constructed with an empty map")
    void emptyMap_returnsEmptyNonNullMap() {
        // GIVEN – beanDescription already built with an empty map (setup)
        // WHEN
        Map<String, Method> result = beanDescription.getPropertyNameToAdder();
        // THEN
        assertNotNull(result, "Returned map must never be null");
        assertTrue(result.isEmpty(), "Returned map should be empty");
    }

    @Test
    @DisplayName("getPropertyNameToAdder() returns exactly the entry supplied at construction")
    void singleEntry_isPreserved() throws NoSuchMethodException {
        // GIVEN
        Method addSizeMethod = DummyBean.class.getMethod("addSize", int.class);
        propertyNameToAdder.put("size", addSizeMethod);
        beanDescription = createBeanDescription(propertyNameToAdder);
        // WHEN
        Map<String, Method> result = beanDescription.getPropertyNameToAdder();
        // THEN
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey("size"), "Key 'size' must be present");
        assertEquals(addSizeMethod, result.get("size"), "Method associated with 'size' must be DummyBean.addSize");
    }

    @Test
    @DisplayName("Returned map is mutable; modifications affect internal state")
    void returnedMap_isMutable_andReflectedInternally() throws NoSuchMethodException {
        // GIVEN – mutable map with one entry
        Method addItem = DummyBean.class.getMethod("addItem", String.class);
        propertyNameToAdder.put("item", addItem);
        beanDescription = createBeanDescription(propertyNameToAdder);
        // WHEN – add a new entry via the map obtained from the getter
        Map<String, Method> mapFromGetter = beanDescription.getPropertyNameToAdder();
        Method addHeight = DummyBean.class.getMethod("addHeight", float.class);
        mapFromGetter.put("height", addHeight);
        // THEN – a subsequent call returns the same entry
        Map<String, Method> secondCall = beanDescription.getPropertyNameToAdder();
        assertEquals(2, secondCall.size(), "Map should now contain two entries");
        assertEquals(addHeight, secondCall.get("height"), "The newly added entry must be visible on subsequent calls");
    }

    @Test
    @DisplayName("Changes to the original map after construction are reflected in the bean")
    void originalMap_modificationsAreReflected() throws NoSuchMethodException {
        // GIVEN – mutable map passed directly to constructor
        Map<String, Method> original = new HashMap<>();
        Method addColor = DummyBean.class.getMethod("addColor", String.class);
        original.put("color", addColor);
        beanDescription = createBeanDescription(original);
        // WHEN – modify the original map
        Method addWeight = DummyBean.class.getMethod("addWeight", double.class);
        original.put("weight", addWeight);
        // THEN – the bean's view reflects the new entry
        Map<String, Method> fromBean = beanDescription.getPropertyNameToAdder();
        assertEquals(2, fromBean.size(), "Bean should see both entries");
        assertEquals(addWeight, fromBean.get("weight"), "New entry added to original map must be visible");
    }

    @Test
    @DisplayName("Map may contain a null Method value without throwing")
    void mapContainsNullValue() {
        // GIVEN – map with a key mapped to null
        propertyNameToAdder.put("nullMethod", null);
        beanDescription = createBeanDescription(propertyNameToAdder);
        // WHEN
        Map<String, Method> result = beanDescription.getPropertyNameToAdder();
        // THEN
        assertTrue(result.containsKey("nullMethod"), "Key should be present");
        assertNull(result.get("nullMethod"), "Associated value must be null");
    }

    @Test
    @DisplayName("All supplied entries are preserved irrespective of order")
    void multipleEntries_arePreserved() throws NoSuchMethodException {
        // GIVEN – three distinct adder methods
        Method addSize = DummyBean.class.getMethod("addSize", int.class);
        Method addColor = DummyBean.class.getMethod("addColor", String.class);
        Method addWeight = DummyBean.class.getMethod("addWeight", double.class);
        propertyNameToAdder.put("size", addSize);
        propertyNameToAdder.put("color", addColor);
        propertyNameToAdder.put("weight", addWeight);
        beanDescription = createBeanDescription(propertyNameToAdder);
        // WHEN
        Map<String, Method> result = beanDescription.getPropertyNameToAdder();
        // THEN
        assertEquals(3, result.size(), "Map must contain three entries");
        assertEquals(addSize, result.get("size"));
        assertEquals(addColor, result.get("color"));
        assertEquals(addWeight, result.get("weight"));
    }

    @Test
    @DisplayName("Adding an entry via the returned map makes getAdder() aware of it")
    void mapModification_isSeenBy_getAdder() throws NoSuchMethodException {
        // GIVEN – empty map at construction
        beanDescription = createBeanDescription(propertyNameToAdder);
        // WHEN – insert a new entry via the map accessor
        Method addHeight = DummyBean.class.getMethod("addHeight", float.class);
        beanDescription.getPropertyNameToAdder().put("height", addHeight);
        // THEN – getAdder returns the newly added method
        Method fetched = beanDescription.getAdder("height");
        assertEquals(addHeight, fetched, "getAdder should return the method that was just inserted");
    }

    @Test
    @DisplayName("If constructed with an unmodifiable map, the returned map throws on mutation")
    void unmodifiableUnderlyingMap_isReturnedUnmodifiable() throws NoSuchMethodException {
        // GIVEN – mutable map wrapped with Collections.unmodifiableMap
        Map<String, Method> mutable = new HashMap<>();
        mutable.put("item", DummyBean.class.getMethod("addItem", String.class));
        Map<String, Method> unmodifiable = Collections.unmodifiableMap(mutable);
        beanDescription = createBeanDescription(unmodifiable);
        // WHEN – attempt to modify the map obtained from the getter
        Map<String, Method> result = beanDescription.getPropertyNameToAdder();
        // THEN – mutation must fail with UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> result.put("new", DummyBean.class.getMethod("addSize", int.class)), "Modifying an unmodifiable map should throw");
    }

    @Test
    @DisplayName("Calling getPropertyNameToAdder() when internal map is null throws NPE")
    void nullInternalMap_throwsNPE() throws Exception {
        // GIVEN – a BeanDescription built with a non‑null map
        beanDescription = createBeanDescription(new HashMap<>());
        // Use reflection to set the private final field to null
        Field field = BeanDescription.class.getDeclaredField("propertyNameToAdder");
        field.setAccessible(true);
        field.set(beanDescription, null);
        // WHEN / THEN – NPE is expected
        assertThrows(NullPointerException.class, () -> beanDescription.getPropertyNameToAdder(), "Accessing a null internal map should raise NullPointerException");
    }
}