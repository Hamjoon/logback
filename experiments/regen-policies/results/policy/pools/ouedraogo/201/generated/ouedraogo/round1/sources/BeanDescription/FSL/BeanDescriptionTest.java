package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Unit tests for {@link BeanDescription}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct exposure of the bean class.</li>
 *   <li>Retrieval of getter, setter and adder {@link Method}s by property name.</li>
 *   <li>Behaviour when a property name is unknown (null is returned).</li>
 *   <li>That the maps returned by the descriptor are unmodifiable.</li>
 *   <li>That the descriptor reflects changes made to the original mutable maps
 *       (because it wraps them with {@code Collections.unmodifiableMap}).</li>
 * </ul>
 */
public class BeanDescriptionTest {

    /** Simple bean used to obtain reflective {@link Method}s for the tests. */
    public static class SampleBean {
        private String name;
        private int age;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        /** “adder” method – not a typical JavaBeans method but part of Logback’s convention. */
        public void addTag(String tag) { /* no‑op */ }

        /** Another adder with a different property name. */
        public void addListener(Object listener) { /* no‑op */ }
    }

    /**
     * Helper to build a {@link BeanDescription} for {@link SampleBean}
     * using the supplied mutable maps.
     */
    private BeanDescription createDescription(Map<String, Method> getters,
                                               Map<String, Method> setters,
                                               Map<String, Method> adders) throws Exception {
        return new BeanDescription(SampleBean.class, getters, setters, adders);
    }

    @Test
    public void testGetClazz() throws Exception {
        BeanDescription bd = createDescription(new HashMap<>(), new HashMap<>(), new HashMap<>());
        assertSame("Bean class should be SampleBean.class", SampleBean.class, bd.getClazz());
    }

    @Test
    public void testGetterSetterAdderRetrieval() throws Exception {
        // Populate the maps with reflective Method objects.
        Method getName = SampleBean.class.getMethod("getName");
        Method setName = SampleBean.class.getMethod("setName", String.class);
        Method addTag = SampleBean.class.getMethod("addTag", String.class);

        Map<String, Method> getters = new HashMap<>();
        getters.put("name", getName);
        Map<String, Method> setters = new HashMap<>();
        setters.put("name", setName);
        Map<String, Method> adders = new HashMap<>();
        adders.put("tag", addTag);

        BeanDescription bd = createDescription(getters, setters, adders);

        // Direct map access
        assertEquals("Getter map should contain one entry", 1, bd.getPropertyNameToGetter().size());
        assertSame(getName, bd.getPropertyNameToGetter().get("name"));

        assertEquals("Setter map should contain one entry", 1, bd.getPropertyNameToSetter().size());
        assertSame(setName, bd.getPropertyNameToSetter().get("name"));

        assertEquals("Adder map should contain one entry", 1, bd.getPropertyNameToAdder().size());
        assertSame(addTag, bd.getPropertyNameToAdder().get("tag"));

        // Convenience lookup methods
        assertSame("getGetter should return the same Method object", getName, bd.getGetter("name"));
        assertSame("getSetter should return the same Method object", setName, bd.getSetter("name"));
        assertSame("getAdder should return the same Method object", addTag, bd.getAdder("tag"));
    }

    @Test
    public void testUnknownPropertyReturnsNull() throws Exception {
        BeanDescription bd = createDescription(new HashMap<>(), new HashMap<>(), new HashMap<>());
        assertNull("Getter for unknown property must be null", bd.getGetter("doesNotExist"));
        assertNull("Setter for unknown property must be null", bd.getSetter("doesNotExist"));
        assertNull("Adder for unknown property must be null", bd.getAdder("doesNotExist"));
    }

    @Test
    public void testReturnedMapsAreUnmodifiable() throws Exception {
        Method getAge = SampleBean.class.getMethod("getAge");
        Method setAge = SampleBean.class.getMethod("setAge", int.class);
        Method addListener = SampleBean.class.getMethod("addListener", Object.class);

        Map<String, Method> getters = new HashMap<>();
        getters.put("age", getAge);
        Map<String, Method> setters = new HashMap<>();
        setters.put("age", setAge);
        Map<String, Method> adders = new HashMap<>();
        adders.put("listener", addListener);

        BeanDescription bd = createDescription(getters, setters, adders);

        // The maps returned by the descriptor must throw UnsupportedOperationException on modification.
        assertThrows(UnsupportedOperationException.class, () -> bd.getPropertyNameToGetter().put("new", getAge));
        assertThrows(UnsupportedOperationException.class, () -> bd.getPropertyNameToSetter().remove("age"));
        assertThrows(UnsupportedOperationException.class, () -> bd.getPropertyNameToAdder().clear());

        // Ensure that the original mutable maps are still modifiable (they are not the same instance).
        getters.put("newProp", getAge);
        assertTrue("Original map should accept new entries", getters.containsKey("newProp"));
    }

    @Test
    public void testOriginalMapModificationIsReflected() throws Exception {
        // Build initial maps with a single entry.
        Method getName = SampleBean.class.getMethod("getName");
        Map<String, Method> getters = new HashMap<>();
        getters.put("name", getName);

        BeanDescription bd = createDescription(getters, new HashMap<>(), new HashMap<>());

        // Verify initial state.
        assertSame(getName, bd.getGetter("name"));

        // Mutate the original map after the BeanDescription has been created.
        Method setName = SampleBean.class.getMethod("setName", String.class);
        getters.put("nameSetter", setName); // new key
        getters.put("name", setName);       // replace existing entry

        // Because BeanDescription wraps the original map with Collections.unmodifiableMap,
        // the changes are visible through the descriptor.
        assertSame("After mutation the getter for 'name' should reflect the new method",
                setName, bd.getGetter("name"));
        assertSame("New entry added to original map must be visible through descriptor",
                setName, bd.getPropertyNameToGetter().get("nameSetter"));
    }

    @Test
    public void testMultipleProperties() throws Exception {
        // Prepare a richer set of methods.
        Method getName = SampleBean.class.getMethod("getName");
        Method setName = SampleBean.class.getMethod("setName", String.class);
        Method getAge = SampleBean.class.getMethod("getAge");
        Method setAge = SampleBean.class.getMethod("setAge", int.class);
        Method addTag = SampleBean.class.getMethod("addTag", String.class);
        Method addListener = SampleBean.class.getMethod("addListener", Object.class);

        Map<String, Method> getters = new HashMap<>();
        getters.put("name", getName);
        getters.put("age", getAge);

        Map<String, Method> setters = new HashMap<>();
        setters.put("name", setName);
        setters.put("age", setAge);

        Map<String, Method> adders = new HashMap<>();
        adders.put("tag", addTag);
        adders.put("listener", addListener);

        BeanDescription bd = createDescription(getters, setters, adders);

        // Validate each lookup individually.
        assertSame(getName, bd.getGetter("name"));
        assertSame(getAge, bd.getGetter("age"));
        assertSame(setName, bd.getSetter("name"));
        assertSame(setAge, bd.getSetter("age"));
        assertSame(addTag, bd.getAdder("tag"));
        assertSame(addListener, bd.getAdder("listener"));

        // Ensure that the maps contain exactly the expected keys.
        assertThat(bd.getPropertyNameToGetter().keySet(), containsInAnyOrder("name", "age"));
        assertThat(bd.getPropertyNameToSetter().keySet(), containsInAnyOrder("name", "age"));
        assertThat(bd.getPropertyNameToAdder().keySet(), containsInAnyOrder("tag", "listener"));
    }
}
