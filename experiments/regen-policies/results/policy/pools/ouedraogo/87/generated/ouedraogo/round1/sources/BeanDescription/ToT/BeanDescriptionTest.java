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
 * Comprehensive JUnit‑4 test suite for {@link BeanDescription}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct storage and retrieval of the bean class.</li>
 *   <li>Presence and immutability of the getter, setter and adder maps.</li>
 *   <li>Lookup of existing and non‑existing property names.</li>
 *   <li>Behaviour when the maps are empty.</li>
 *   <li>Edge‑case handling (null property name, attempts to modify the unmodifiable maps).</li>
 * </ul>
 *
 * No external mocking frameworks are used; real {@link Method} instances are obtained
 * via reflection on a simple inner {@code SampleBean} class.
 */
public class BeanDescriptionTest {

    /** Simple bean used only for reflection‑based method lookup. */
    public static class SampleBean {
        private String name;
        private int count;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getCount() { return count; }
        public void setCount(int count) { this.count = count; }

        public void addListener(String listener) { /* no‑op */ }
    }

    /** Helper creates a BeanDescription instance populated from {@link SampleBean}. */
    private BeanDescription createDescription() throws Exception {
        Map<String, Method> getters = new HashMap<>();
        Map<String, Method> setters = new HashMap<>();
        Map<String, Method> adders  = new HashMap<>();

        // Populate getter map
        getters.put("name", SampleBean.class.getMethod("getName"));
        getters.put("count", SampleBean.class.getMethod("getCount"));

        // Populate setter map
        setters.put("name", SampleBean.class.getMethod("setName", String.class));
        setters.put("count", SampleBean.class.getMethod("setCount", int.class));

        // Populate adder map (method name without “add” prefix)
        adders.put("listener", SampleBean.class.getMethod("addListener", String.class));

        // BeanDescription constructor is protected, but the test class lives in the same package,
        // therefore it is directly accessible.
        return new BeanDescription(SampleBean.class,
                                   getters,
                                   setters,
                                   adders);
    }

    @Test
    public void testGetClazz_returnsSuppliedClass() throws Exception {
        BeanDescription bd = createDescription();
        assertSame("The stored class should be SampleBean", SampleBean.class, bd.getClazz());
    }

    @Test
    public void testGetPropertyNameToGetter_isUnmodifiableAndContainsAllGetters() throws Exception {
        BeanDescription bd = createDescription();
        Map<String, Method> getterMap = bd.getPropertyNameToGetter();

        // Verify content
        assertThat(getterMap.keySet(), containsInAnyOrder("name", "count"));
        assertEquals("getName method expected",
                     SampleBean.class.getMethod("getName"),
                     getterMap.get("name"));
        assertEquals("getCount method expected",
                     SampleBean.class.getMethod("getCount"),
                     getterMap.get("count"));

        // Verify immutability
        try {
            getterMap.put("newProp", SampleBean.class.getMethod("getName"));
            fail("Expected UnsupportedOperationException when modifying getter map");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetGetter_returnsCorrectMethodOrNull() throws Exception {
        BeanDescription bd = createDescription();

        // Existing property
        Method nameGetter = bd.getGetter("name");
        assertNotNull("Getter for 'name' should not be null", nameGetter);
        assertEquals("getName method expected", SampleBean.class.getMethod("getName"), nameGetter);

        // Non‑existing property
        assertNull("Getter for unknown property should be null", bd.getGetter("unknown"));
    }

    @Test
    public void testGetPropertyNameToSetter_isUnmodifiableAndContainsAllSetters() throws Exception {
        BeanDescription bd = createDescription();
        Map<String, Method> setterMap = bd.getPropertyNameToSetter();

        // Verify content
        assertThat(setterMap.keySet(), containsInAnyOrder("name", "count"));
        assertEquals("setName method expected",
                     SampleBean.class.getMethod("setName", String.class),
                     setterMap.get("name"));
        assertEquals("setCount method expected",
                     SampleBean.class.getMethod("setCount", int.class),
                     setterMap.get("count"));

        // Verify immutability
        try {
            setterMap.remove("name");
            fail("Expected UnsupportedOperationException when modifying setter map");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetSetter_returnsCorrectMethodOrNull() throws Exception {
        BeanDescription bd = createDescription();

        // Existing property
        Method countSetter = bd.getSetter("count");
        assertNotNull("Setter for 'count' should not be null", countSetter);
        assertEquals("setCount method expected",
                     SampleBean.class.getMethod("setCount", int.class),
                     countSetter);

        // Non‑existing property
        assertNull("Setter for unknown property should be null", bd.getSetter("bogus"));
    }

    @Test
    public void testGetPropertyNameToAdder_isUnmodifiableAndContainsAllAdders() throws Exception {
        BeanDescription bd = createDescription();
        Map<String, Method> adderMap = bd.getPropertyNameToAdder();

        // Verify content
        assertThat(adderMap.keySet(), contains("listener"));
        assertEquals("addListener method expected",
                     SampleBean.class.getMethod("addListener", String.class),
                     adderMap.get("listener"));

        // Verify immutability
        try {
            adderMap.clear();
            fail("Expected UnsupportedOperationException when clearing adder map");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetAdder_returnsCorrectMethodOrNull() throws Exception {
        BeanDescription bd = createDescription();

        // Existing adder
        Method listenerAdder = bd.getAdder("listener");
        assertNotNull("Adder for 'listener' should not be null", listenerAdder);
        assertEquals("addListener method expected",
                     SampleBean.class.getMethod("addListener", String.class),
                     listenerAdder);

        // Non‑existing adder
        assertNull("Adder for unknown property should be null", bd.getAdder("missing"));
    }

    @Test
    public void testEmptyMapsBehaviour() throws Exception {
        // Build a description with empty maps – useful for edge‑case validation.
        BeanDescription emptyBd = new BeanDescription(SampleBean.class,
                                                       Collections.emptyMap(),
                                                       Collections.emptyMap(),
                                                       Collections.emptyMap());

        assertTrue("Getter map should be empty", emptyBd.getPropertyNameToGetter().isEmpty());
        assertTrue("Setter map should be empty", emptyBd.getPropertyNameToSetter().isEmpty());
        assertTrue("Adder map should be empty", emptyBd.getPropertyNameToAdder().isEmpty());

        assertNull("Any getter lookup must return null", emptyBd.getGetter("any"));
        assertNull("Any setter lookup must return null", emptyBd.getSetter("any"));
        assertNull("Any adder lookup must return null", emptyBd.getAdder("any"));
    }

    @Test
    public void testNullPropertyNameReturnsNullFromLookupMethods() throws Exception {
        BeanDescription bd = createDescription();

        // According to Map#get(null) contract, a null key is allowed if the map permits it.
        // Our maps are built without a null key, so the result must be null.
        assertNull("Getter with null property name should be null", bd.getGetter(null));
        assertNull("Setter with null property name should be null", bd.getSetter(null));
        assertNull("Adder with null property name should be null", bd.getAdder(null));
    }
}
