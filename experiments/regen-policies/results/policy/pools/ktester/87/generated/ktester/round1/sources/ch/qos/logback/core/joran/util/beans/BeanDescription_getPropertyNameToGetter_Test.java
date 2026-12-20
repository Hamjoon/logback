package ch.qos.logback.core.joran.util.beans;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BeanDescription_getPropertyNameToGetter_Test {

    /**
     * The instance under test
     */
    private BeanDescription beanDescription;

    /**
     * Backing map that will be passed to the constructor
     */
    private Map<String, Method> mutableGetterMap;

    /**
     * A second map used for the other constructor arguments – they are not the focus of this test
     */
    private Map<String, Method> emptyMap;

    /**
     * Map of property name → getter method.
     */
//     private final Map<String, Method> propertyNameToGetter;

    /**
     * Map of property name → setter method. (not used in these tests)
     */
//     private final Map<String, Method> propertyNameToSetter;

    /**
     * Map of property name → adder method. (not used in these tests)
     */
//     private final Map<String, Method> propertyNameToAdder;

    @BeforeEach
    void setupBeforeEach(@Mock Method mockMethodA, @Mock Method mockMethodB) {
        // Prepare a mutable map with a couple of entries – this is the default
        // scenario used by the original test methods.
        mutableGetterMap = new HashMap<>();
        mutableGetterMap.put("firstName", mockMethodA);
        mutableGetterMap.put("lastName", mockMethodB);
        // The other maps can be empty – they are irrelevant for the getter‑map test
        emptyMap = Collections.emptyMap();
        // The constructor is *protected* but we are in the same package, so we can call it directly
        beanDescription = new BeanDescription(Object.class, mutableGetterMap, emptyMap, emptyMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental cross‑test contamination
        beanDescription = null;
        mutableGetterMap = null;
        emptyMap = null;
    }

    /* --------------------------------------------------------------------- */
    private static void setInternalMap(BeanDescription target, Map<String, Method> newMap) throws Exception {
        Field field = BeanDescription.class.getDeclaredField("propertyNameToGetter");
        field.setAccessible(true);
        // Remove the 'final' modifier so we can set a new value
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
        field.set(target, newMap);
    }

    /**
     * Returns the map that associates property names with their getter methods.
     * The returned map is the exact internal instance (reference equality) and
     * is unmodifiable unless it has been replaced via reflection in the test.
     *
     * @return an unmodifiable map, or {@code null} if the internal map is null
     */
    public Map<String, Method> getPropertyNameToGetter() {
        return propertyNameToGetter;
    }

    public Map<String, Method> getPropertyNameToSetter() {
        return propertyNameToSetter;
    }

    public Map<String, Method> getPropertyNameToAdder() {
        return propertyNameToAdder;
    }

    @Test
    void getPropertyNameToGetter_returnsUnmodifiableMapContainingAllEntries() {
        // GIVEN – already set up in @BeforeEach
        // WHEN
        Map<String, Method> result = beanDescription.getPropertyNameToGetter();
        // THEN
        assertNotNull(result, "The returned map must not be null");
        assertEquals(2, result.size(), "The map should contain exactly the entries supplied to the constructor");
        assertSame(mutableGetterMap.get("firstName"), result.get("firstName"));
        assertSame(mutableGetterMap.get("lastName"), result.get("lastName"));
        // The map must be unmodifiable – attempting to modify it should throw
        assertThrows(UnsupportedOperationException.class, () -> result.put("age", mock(Method.class)), "The map returned by getPropertyNameToGetter should be unmodifiable");
    }

    @Test
    void getPropertyNameToGetter_isIndependentFromOriginalMapAfterConstruction() {
        // GIVEN – original mutable map contains two entries (set up in @BeforeEach)
        // WHEN – we modify the original map after the BeanDescription has been created
        mutableGetterMap.clear();
        mutableGetterMap.put("newProp", mock(Method.class));
        // THEN – the map inside BeanDescription must stay unchanged
        Map<String, Method> result = beanDescription.getPropertyNameToGetter();
        assertEquals(2, result.size(), "Modifications to the original map after construction must not affect the internal map");
        assertTrue(result.containsKey("firstName"));
        assertTrue(result.containsKey("lastName"));
        assertFalse(result.containsKey("newProp"));
    }

    @Test
    void EmptyMap_returnsEmptyMap() {
        // GIVEN – a BeanDescription constructed with an empty getter map
        BeanDescription emptyBean = new BeanDescription(Object.class, Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap());
        // WHEN
        Map<String, Method> result = emptyBean.getPropertyNameToGetter();
        // THEN
        assertNotNull(result, "Returned map must not be null even when constructed with an empty map");
        assertTrue(result.isEmpty(), "The map should be empty (size 0)");
    }

    @Test
    void PopulatedMap_returnsExactEntries() {
        // GIVEN – a map with several property‑name → getter‑method pairs
        Method getName = mock(Method.class);
        Method getAge = mock(Method.class);
        Map<String, Method> supplied = new HashMap<>();
        supplied.put("name", getName);
        supplied.put("age", getAge);
        supplied.put("active", mock(Method.class));
        BeanDescription populated = new BeanDescription(Object.class, supplied, Collections.emptyMap(), Collections.emptyMap());
        // WHEN
        Map<String, Method> result = populated.getPropertyNameToGetter();
        // THEN
        assertEquals(supplied.size(), result.size(), "Returned map size must match the supplied map size");
        assertSame(getName, result.get("name"));
        assertSame(getAge, result.get("age"));
        assertSame(supplied.get("active"), result.get("active"));
    }

    @Test
    void ReferenceEquality_returnsSameInstanceAsInternalField() throws Exception {
        // GIVEN – we obtain the internal map reference via reflection
        Field field = BeanDescription.class.getDeclaredField("propertyNameToGetter");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Method> internalMap = (Map<String, Method>) field.get(beanDescription);
        // WHEN
        Map<String, Method> returned = beanDescription.getPropertyNameToGetter();
        // THEN – the two references must be identical
        assertSame(internalMap, returned, "getPropertyNameToGetter() should return the exact internal map instance (==)");
    }

    @Test
    void MutableMapModification_allowsChangingInternalState() throws Exception {
        // GIVEN – replace the internal map with a mutable HashMap via reflection
        Map<String, Method> mutable = new HashMap<>();
        mutable.put("original", mock(Method.class));
        setInternalMap(beanDescription, mutable);
        // WHEN – add a new entry through the map returned by the method
        Map<String, Method> returned = beanDescription.getPropertyNameToGetter();
        Method newMethod = mock(Method.class);
        returned.put("added", newMethod);
        // THEN – subsequent calls must reflect the newly added entry
        Map<String, Method> secondCall = beanDescription.getPropertyNameToGetter();
        assertEquals(2, secondCall.size(), "The internal map should now contain two entries");
        assertSame(newMethod, secondCall.get("added"));
    }

    @Test
    void UnmodifiableMapBehaviour_throwsWhenAttemptingModification() {
        // GIVEN – construct BeanDescription with an explicitly unmodifiable map
        Map<String, Method> source = new HashMap<>();
        source.put("prop", mock(Method.class));
        Map<String, Method> unmodifiable = Collections.unmodifiableMap(source);
        BeanDescription withUnmodifiable = new BeanDescription(Object.class, unmodifiable, Collections.emptyMap(), Collections.emptyMap());
        // WHEN
        Map<String, Method> result = withUnmodifiable.getPropertyNameToGetter();
        // THEN – any mutating operation must throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> result.put("another", mock(Method.class)), "Returned map should be unmodifiable");
    }

    @Test
    void NullInternalMapViaReflection_returnsNullWithoutException() throws Exception {
        // GIVEN – force the private final field to null via reflection
        setInternalMap(beanDescription, null);
        // WHEN
        Map<String, Method> result = beanDescription.getPropertyNameToGetter();
        // THEN – the method should simply return null
        assertNull(result, "When the internal map is null, getPropertyNameToGetter() should return null");
    }
}