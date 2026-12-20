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
 * JUnit4 test suite for {@link BeanDescription}.
 *
 * The tests cover:
 * <ul>
 *   <li>Basic construction and accessor methods.</li>
 *   <li>Behaviour of the unmodifiable maps returned by the getters.</li>
 *   <li>Lookup of existing and non‑existing properties.</li>
 *   <li>Edge cases such as {@code null} arguments and {@code null} property names.</li>
 *   <li>Verification that the internal state is immutable after construction.</li>
 * </ul>
 */
public class BeanDescriptionTest {

    /**
     * Simple bean used only for reflection in the tests.
     */
    public static class DummyBean {
        private String name;
        private int value;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }

        public void addItem(String item) {
            // no‑op for testing
        }
    }

    /**
     * Helper that builds a {@link BeanDescription} instance populated with
     * the reflective {@link Method} objects of {@link DummyBean}.
     */
    private BeanDescription createBeanDescription() throws Exception {
        Map<String, Method> getterMap = new HashMap<>();
        Map<String, Method> setterMap = new HashMap<>();
        Map<String, Method> adderMap = new HashMap<>();

        // Populate getter map
        getterMap.put("name", DummyBean.class.getMethod("getName"));
        getterMap.put("value", DummyBean.class.getMethod("getValue"));

        // Populate setter map
        setterMap.put("name", DummyBean.class.getMethod("setName", String.class));
        setterMap.put("value", DummyBean.class.getMethod("setValue", int.class));

        // Populate adder map
        adderMap.put("item", DummyBean.class.getMethod("addItem", String.class));

        // Use the protected constructor (test class is in the same package)
        return new BeanDescription(DummyBean.class, getterMap, setterMap, adderMap);
    }

    /** --------------------------------------------------------------------- *
     *  1. Basic construction and normal accessor behaviour
     * --------------------------------------------------------------------- */
    @Test
    public void testConstructionAndBasicAccessors() throws Exception {
        BeanDescription bd = createBeanDescription();

        // class reference
        assertEquals(DummyBean.class, bd.getClazz());

        // maps are unmodifiable copies – check content
        Map<String, Method> getters = bd.getPropertyNameToGetter();
        Map<String, Method> setters = bd.getPropertyNameToSetter();
        Map<String, Method> adders = bd.getPropertyNameToAdder();

        assertThat(getters.keySet(), containsInAnyOrder("name", "value"));
        assertThat(setters.keySet(), containsInAnyOrder("name", "value"));
        assertThat(adders.keySet(), contains("item"));

        // individual look‑ups
        assertEquals(DummyBean.class.getMethod("getName"), bd.getGetter("name"));
        assertEquals(DummyBean.class.getMethod("setName", String.class), bd.getSetter("name"));
        assertEquals(DummyBean.class.getMethod("addItem", String.class), bd.getAdder("item"));
    }

    /** --------------------------------------------------------------------- *
     *  2. Unmodifiable map contracts
     * --------------------------------------------------------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetterMapIsUnmodifiable() throws Exception {
        BeanDescription bd = createBeanDescription();
        bd.getPropertyNameToGetter().put("newProp", DummyBean.class.getMethod("getName"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSetterMapIsUnmodifiable() throws Exception {
        BeanDescription bd = createBeanDescription();
        bd.getPropertyNameToSetter().remove("name");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAdderMapIsUnmodifiable() throws Exception {
        BeanDescription bd = createBeanDescription();
        bd.getPropertyNameToAdder().clear();
    }

    /** --------------------------------------------------------------------- *
     *  3. Lookup of non‑existing or null property names
     * --------------------------------------------------------------------- */
    @Test
    public void testLookupNonExistingPropertyReturnsNull() throws Exception {
        BeanDescription bd = createBeanDescription();

        assertNull("Getter for unknown property should be null", bd.getGetter("unknown"));
        assertNull("Setter for unknown property should be null", bd.getSetter("unknown"));
        assertNull("Adder for unknown property should be null", bd.getAdder("unknown"));
    }

    @Test
    public void testLookupWithNullPropertyNameReturnsNull() throws Exception {
        BeanDescription bd = createBeanDescription();

        // Map#get(null) is allowed and returns null when no null key exists
        assertNull(bd.getGetter(null));
        assertNull(bd.getSetter(null));
        assertNull(bd.getAdder(null));
    }

    /** --------------------------------------------------------------------- *
     *  4. Edge cases with constructor arguments
     * --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullClazz() {
        new BeanDescription(null,
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptyMap());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullGetterMap() {
        new BeanDescription(DummyBean.class,
                null,
                Collections.emptyMap(),
                Collections.emptyMap());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullSetterMap() {
        new BeanDescription(DummyBean.class,
                Collections.emptyMap(),
                null,
                Collections.emptyMap());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullAdderMap() {
        new BeanDescription(DummyBean.class,
                Collections.emptyMap(),
                Collections.emptyMap(),
                null);
    }

    /** --------------------------------------------------------------------- *
     *  5. Verify that the internal maps are truly immutable (defensive copy)
     * --------------------------------------------------------------------- */
    @Test
    public void testInternalMapsAreDefensiveCopies() throws Exception {
        // Build mutable maps first
        Map<String, Method> mutableGetters = new HashMap<>();
        mutableGetters.put("name", DummyBean.class.getMethod("getName"));

        Map<String, Method> mutableSetters = new HashMap<>();
        mutableSetters.put("name", DummyBean.class.getMethod("setName", String.class));

        Map<String, Method> mutableAdders = new HashMap<>();
        mutableAdders.put("item", DummyBean.class.getMethod("addItem", String.class));

        BeanDescription bd = new BeanDescription(DummyBean.class,
                mutableGetters,
                mutableSetters,
                mutableAdders);

        // Mutate the original maps after construction – the BeanDescription should NOT see the changes
        mutableGetters.put("value", DummyBean.class.getMethod("getValue"));
        mutableSetters.put("value", DummyBean.class.getMethod("setValue", int.class));
        mutableAdders.clear();

        // Verify that BeanDescription still only knows about the original entries
        assertThat(bd.getPropertyNameToGetter().keySet(), not(hasItem("value")));
        assertThat(bd.getPropertyNameToSetter().keySet(), not(hasItem("value")));
        assertThat(bd.getPropertyNameToAdder().keySet(), hasItem("item"));
    }
}
