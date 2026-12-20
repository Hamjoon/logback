package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Test suite for {@link BeanDescription}.
 *
 * <p>Public methods (including signatures) extracted from BeanDescription:</p>
 * <ul>
 *   <li>{@code public Class<?> getClazz()}</li>
 *   <li>{@code public Map<String, Method> getPropertyNameToGetter()}</li>
 *   <li>{@code public Map<String, Method> getPropertyNameToSetter()}</li>
 *   <li>{@code public Method getGetter(String propertyName)}</li>
 *   <li>{@code public Method getSetter(String propertyName)}</li>
 *   <li>{@code public Map<String, Method> getPropertyNameToAdder()}</li>
 *   <li>{@code public Method getAdder(String propertyName)}</li>
 * </ul>
 *
 * <p>The tests cover normal behaviour, edge cases (null arguments, missing
 * properties) and the immutability contract of the returned maps.</p>
 */
public class BeanDescriptionTest {

    /** Simple bean used to obtain {@link Method} objects for testing. */
    private static class DummyBean {
        private String name;
        private int count;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getCount() { return count; }
        public void setCount(int count) { this.count = count; }

        public void addItem(String item) { /* no‑op */ }
    }

    /** Helper to build a BeanDescription with preset maps. */
    private BeanDescription createBeanDescription(
            Map<String, Method> getters,
            Map<String, Method> setters,
            Map<String, Method> adders) {

        // The constructor is protected but we are in the same package,
        // therefore we can call it directly.
        return new BeanDescription(DummyBean.class,
                getters != null ? getters : Collections.emptyMap(),
                setters != null ? setters : Collections.emptyMap(),
                adders != null ? adders : Collections.emptyMap());
    }

    /** Builds the default maps containing all methods of {@link DummyBean}. */
    private BeanDescription createDefaultBeanDescription() throws NoSuchMethodException {
        Map<String, Method> getterMap = new HashMap<>();
        getterMap.put("name", DummyBean.class.getMethod("getName"));
        getterMap.put("count", DummyBean.class.getMethod("getCount"));

        Map<String, Method> setterMap = new HashMap<>();
        setterMap.put("name", DummyBean.class.getMethod("setName", String.class));
        setterMap.put("count", DummyBean.class.getMethod("setCount", int.class));

        Map<String, Method> adderMap = new HashMap<>();
        adderMap.put("item", DummyBean.class.getMethod("addItem", String.class));

        return createBeanDescription(getterMap, setterMap, adderMap);
    }

    /* --------------------------------------------------------------------- */
    /* Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetClazz_returnsProvidedClass() throws Exception {
        BeanDescription bd = createDefaultBeanDescription();
        assertEquals(DummyBean.class, bd.getClazz());
    }

    @Test
    public void testGetPropertyNameToGetter_returnsUnmodifiableMapWithCorrectEntries()
            throws Exception {
        BeanDescription bd = createDefaultBeanDescription();
        Map<String, Method> getters = bd.getPropertyNameToGetter();

        assertThat(getters.keySet(), containsInAnyOrder("name", "count"));
        assertEquals(DummyBean.class.getMethod("getName"), getters.get("name"));
        assertEquals(DummyBean.class.getMethod("getCount"), getters.get("count"));

        // immutability check
        try {
            getters.put("newProp", DummyBean.class.getMethod("getName"));
            fail("Expected UnsupportedOperationException when modifying getters map");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testGetPropertyNameToSetter_returnsUnmodifiableMapWithCorrectEntries()
            throws Exception {
        BeanDescription bd = createDefaultBeanDescription();
        Map<String, Method> setters = bd.getPropertyNameToSetter();

        assertThat(setters.keySet(), containsInAnyOrder("name", "count"));
        assertEquals(DummyBean.class.getMethod("setName", String.class), setters.get("name"));
        assertEquals(DummyBean.class.getMethod("setCount", int.class), setters.get("count"));

        // immutability check
        try {
            setters.remove("name");
            fail("Expected UnsupportedOperationException when modifying setters map");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testGetPropertyNameToAdder_returnsUnmodifiableMapWithCorrectEntries()
            throws Exception {
        BeanDescription bd = createDefaultBeanDescription();
        Map<String, Method> adders = bd.getPropertyNameToAdder();

        assertThat(adders.keySet(), contains("item"));
        assertEquals(DummyBean.class.getMethod("addItem", String.class), adders.get("item"));

        // immutability check
        try {
            adders.clear();
            fail("Expected UnsupportedOperationException when clearing adders map");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testGetGetter_returnsCorrectMethodOrNull() throws Exception {
        BeanDescription bd = createDefaultBeanDescription();

        Method nameGetter = bd.getGetter("name");
        assertNotNull(nameGetter);
        assertEquals("getName", nameGetter.getName());

        // non‑existent property
        assertNull(bd.getGetter("unknown"));
    }

    @Test
    public void testGetSetter_returnsCorrectMethodOrNull() throws Exception {
        BeanDescription bd = createDefaultBeanDescription();

        Method countSetter = bd.getSetter("count");
        assertNotNull(countSetter);
        assertEquals("setCount", countSetter.getName());

        // non‑existent property
        assertNull(bd.getSetter("missing"));
    }

    @Test
    public void testGetAdder_returnsCorrectMethodOrNull() throws Exception {
        BeanDescription bd = createDefaultBeanDescription();

        Method adder = bd.getAdder("item");
        assertNotNull(adder);
        assertEquals("addItem", adder.getName());

        // non‑existent property
        assertNull(bd.getAdder("nothing"));
    }

    /* --------------------------------------------------------------------- */
    /* Edge case & exception handling tests                                 */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullGetterMap_throwsNPE() {
        // The constructor uses Collections.unmodifiableMap which throws NPE
        // when the supplied map is null.
        createBeanDescription(null, new HashMap<>(), new HashMap<>());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullSetterMap_throwsNPE() {
        createBeanDescription(new HashMap<>(), null, new HashMap<>());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullAdderMap_throwsNPE() {
        createBeanDescription(new HashMap<>(), new HashMap<>(), null);
    }

    @Test
    public void testGetGetter_nullPropertyName_returnsNull() throws Exception {
        BeanDescription bd = createDefaultBeanDescription();
        assertNull(bd.getGetter(null));
    }

    @Test
    public void testGetSetter_nullPropertyName_returnsNull() throws Exception {
        BeanDescription bd = createDefaultBeanDescription();
        assertNull(bd.getSetter(null));
    }

    @Test
    public void testGetAdder_nullPropertyName_returnsNull() throws Exception {
        BeanDescription bd = createDefaultBeanDescription();
        assertNull(bd.getAdder(null));
    }

    @Test
    public void testEmptyMapsBehaviour() throws Exception {
        BeanDescription bd = createBeanDescription(
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptyMap());

        assertTrue(bd.getPropertyNameToGetter().isEmpty());
        assertTrue(bd.getPropertyNameToSetter().isEmpty());
        assertTrue(bd.getPropertyNameToAdder().isEmpty());

        assertNull(bd.getGetter("any"));
        assertNull(bd.getSetter("any"));
        assertNull(bd.getAdder("any"));
    }

    @Test
    public void testCaseSensitivityOfPropertyNames() throws Exception {
        // Build a map that contains a mixed‑case key.
        Map<String, Method> getterMap = new HashMap<>();
        getterMap.put("NaMe", DummyBean.class.getMethod("getName"));

        BeanDescription bd = createBeanDescription(getterMap,
                Collections.emptyMap(),
                Collections.emptyMap());

        // Exact match works
        assertNotNull(bd.getGetter("NaMe"));

        // Different case does not match (maps are case‑sensitive)
        assertNull(bd.getGetter("name"));
        assertNull(bd.getGetter("NAME"));
    }

    @Test
    public void testMapViewsAreUnmodifiableEvenWhenUnderlyingMapsAreMutable() throws Exception {
        Map<String, Method> mutableGetter = new HashMap<>();
        mutableGetter.put("first", DummyBean.class.getMethod("getName"));
        BeanDescription bd = createBeanDescription(mutableGetter,
                Collections.emptyMap(),
                Collections.emptyMap());

        // The returned map must be unmodifiable even though the original map
        // is still mutable.
        Map<String, Method> exposed = bd.getPropertyNameToGetter();
        try {
            exposed.put("second", DummyBean.class.getMethod("getCount"));
            fail("Expected UnsupportedOperationException on exposed map");
        } catch (UnsupportedOperationException expected) {
            // ok
        }

        // Verify that mutating the original map after construction does NOT affect the BeanDescription
        mutableGetter.put("second", DummyBean.class.getMethod("getCount"));
        assertNull(bd.getGetter("second"));
    }
}
