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
 *   <li>Construction with typical data.</li>
 *   <li>Correct exposure of the underlying class.</li>
 *   <li>Retrieval of getter / setter / adder methods.</li>
 *   <li>Behaviour of the unmodifiable maps returned by the getters.</li>
 *   <li>Edge cases such as missing properties and {@code null} property names.</li>
 *   <li>Interaction with the original mutable maps supplied to the constructor.</li>
 * </ul>
 *
 * No external libraries (apart from JUnit, Hamcrest and the classes shown) are used.
 */
public class BeanDescriptionTest {

    /** Simple bean used solely for reflection‑based method lookup. */
    public static class SampleBean {
        private String name;
        private int count;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getCount() { return count; }
        public void setCount(int count) { this.count = count; }

        // “adder” style method – not a typical JavaBeans pattern but required by BeanDescription.
        public void addListener(Object listener) { /* no‑op */ }
    }

    /** Helper that creates a populated {@link BeanDescription} for {@link SampleBean}. */
    private BeanDescription createDescription() throws NoSuchMethodException {
        Map<String, Method> getters = new HashMap<>();
        Map<String, Method> setters = new HashMap<>();
        Map<String, Method> adders  = new HashMap<>();

        // Populate getter map
        getters.put("name", SampleBean.class.getMethod("getName"));
        getters.put("count", SampleBean.class.getMethod("getCount"));

        // Populate setter map
        setters.put("name", SampleBean.class.getMethod("setName", String.class));
        setters.put("count", SampleBean.class.getMethod("setCount", int.class));

        // Populate adder map
        adders.put("listener", SampleBean.class.getMethod("addListener", Object.class));

        // The constructor is protected, but the test resides in the same package,
        // therefore we can call it directly.
        return new BeanDescription(SampleBean.class,
                                   Collections.unmodifiableMap(getters),
                                   Collections.unmodifiableMap(setters),
                                   Collections.unmodifiableMap(adders));
    }

    @Test
    public void testGetClazzReturnsSuppliedClass() throws Exception {
        BeanDescription bd = createDescription();
        assertSame("The clazz returned should be the same as supplied to the constructor",
                   SampleBean.class, bd.getClazz());
    }

    @Test
    public void testGetterRetrieval() throws Exception {
        BeanDescription bd = createDescription();

        Method nameGetter = bd.getGetter("name");
        assertNotNull("Getter for property 'name' must be present", nameGetter);
        assertEquals("Getter method name must match", "getName", nameGetter.getName());

        Method missing = bd.getGetter("nonexistent");
        assertNull("Getter for unknown property should be null", missing);
    }

    @Test
    public void testSetterRetrieval() throws Exception {
        BeanDescription bd = createDescription();

        Method countSetter = bd.getSetter("count");
        assertNotNull("Setter for property 'count' must be present", countSetter);
        assertEquals("Setter method name must match", "setCount", countSetter.getName());

        Method missing = bd.getSetter("unknown");
        assertNull("Setter for unknown property should be null", missing);
    }

    @Test
    public void testAdderRetrieval() throws Exception {
        BeanDescription bd = createDescription();

        Method listenerAdder = bd.getAdder("listener");
        assertNotNull("Adder for property 'listener' must be present", listenerAdder);
        assertEquals("Adder method name must match", "addListener", listenerAdder.getName());

        Method missing = bd.getAdder("nothing");
        assertNull("Adder for unknown property should be null", missing);
    }

    @Test
    public void testUnmodifiableGetterMap() throws Exception {
        BeanDescription bd = createDescription();

        Map<String, Method> getterMap = bd.getPropertyNameToGetter();
        assertThat(getterMap.keySet(), containsInAnyOrder("name", "count"));

        // Attempt to modify – should throw UnsupportedOperationException
        try {
            getterMap.put("newProp", SampleBean.class.getMethod("getName"));
            fail("Expected UnsupportedOperationException when modifying getter map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testUnmodifiableSetterMap() throws Exception {
        BeanDescription bd = createDescription();

        Map<String, Method> setterMap = bd.getPropertyNameToSetter();
        assertThat(setterMap.keySet(), containsInAnyOrder("name", "count"));

        try {
            setterMap.remove("name");
            fail("Expected UnsupportedOperationException when removing from setter map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testUnmodifiableAdderMap() throws Exception {
        BeanDescription bd = createDescription();

        Map<String, Method> adderMap = bd.getPropertyNameToAdder();
        assertThat(adderMap.keySet(), contains("listener"));

        try {
            adderMap.clear();
            fail("Expected UnsupportedOperationException when clearing adder map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testNullPropertyNameReturnsNull() throws Exception {
        BeanDescription bd = createDescription();

        assertNull("Getter with null property name should return null", bd.getGetter(null));
        assertNull("Setter with null property name should return null", bd.getSetter(null));
        assertNull("Adder with null property name should return null", bd.getAdder(null));
    }

    @Test
    public void testOriginalMutableMapsImpactAfterConstruction() throws Exception {
        // Build mutable maps first
        Map<String, Method> mutableGetters = new HashMap<>();
        mutableGetters.put("name", SampleBean.class.getMethod("getName"));

        Map<String, Method> mutableSetters = new HashMap<>();
        mutableSetters.put("name", SampleBean.class.getMethod("setName", String.class));

        Map<String, Method> mutableAdders = new HashMap<>();
        mutableAdders.put("listener", SampleBean.class.getMethod("addListener", Object.class));

        // Pass mutable maps directly (the constructor wraps them with unmodifiableMap)
        BeanDescription bd = new BeanDescription(SampleBean.class,
                                                  mutableGetters,
                                                  mutableSetters,
                                                  mutableAdders);

        // Verify initial state
        assertNotNull(bd.getGetter("name"));
        assertNotNull(bd.getSetter("name"));
        assertNotNull(bd.getAdder("listener"));

        // Mutate the original maps after construction
        mutableGetters.put("count", SampleBean.class.getMethod("getCount"));
        mutableSetters.put("count", SampleBean.class.getMethod("setCount", int.class));
        mutableAdders.remove("listener");

        // Because BeanDescription holds *unmodifiable views* of the original maps,
        // the changes are reflected.
        assertNotNull("Getter added after construction should be visible", bd.getGetter("count"));
        assertNotNull("Setter added after construction should be visible", bd.getSetter("count"));
        assertNull("Adder removed after construction should disappear", bd.getAdder("listener"));
    }

    @Test
    public void testEmptyMapsBehaviour() throws Exception {
        BeanDescription bd = new BeanDescription(SampleBean.class,
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptyMap());

        assertTrue("Getter map should be empty", bd.getPropertyNameToGetter().isEmpty());
        assertTrue("Setter map should be empty", bd.getPropertyNameToSetter().isEmpty());
        assertTrue("Adder map should be empty", bd.getPropertyNameToAdder().isEmpty());

        assertNull("Any getter request should return null", bd.getGetter("any"));
        assertNull("Any setter request should return null", bd.getSetter("any"));
        assertNull("Any adder request should return null", bd.getAdder("any"));
    }
}
