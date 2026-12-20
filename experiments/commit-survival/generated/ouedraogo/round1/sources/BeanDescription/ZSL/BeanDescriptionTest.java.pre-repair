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
 * Comprehensive unit tests for {@link BeanDescription}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with valid maps.</li>
 *   <li>Correct exposure of class, getter, setter and adder maps.</li>
 *   <li>Immutability of the exposed maps.</li>
 *   <li>Behaviour when requesting a non‑existent or {@code null} property name.</li>
 *   <li>Independence from the original mutable maps supplied to the constructor.</li>
 * </ul>
 */
public class BeanDescriptionTest {

    /**
     * Simple bean used for reflection in the tests.
     */
    public static class SampleBean {
        private String name;
        private int count;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }

        // "adder" style method – not a typical JavaBean method but part of BeanDescription semantics.
        public void addTag(String tag) {
            // no‑op for testing
        }
    }

    /**
     * Helper to retrieve a public method from {@link SampleBean} by name and parameter types.
     */
    private Method getMethod(String name, Class<?>... paramTypes) throws NoSuchMethodException {
        return SampleBean.class.getMethod(name, paramTypes);
    }

    /**
     * Builds a BeanDescription instance populated with getter, setter and adder methods
     * derived from {@link SampleBean}.
     */
    private BeanDescription createDescription() throws Exception {
        Map<String, Method> getters = new HashMap<>();
        Map<String, Method> setters = new HashMap<>();
        Map<String, Method> adders = new HashMap<>();

        // Populate getters
        getters.put("name", getMethod("getName"));
        getters.put("count", getMethod("getCount"));

        // Populate setters
        setters.put("name", getMethod("setName", String.class));
        setters.put("count", getMethod("setCount", int.class));

        // Populate adder (property name derived from method name after "add")
        adders.put("tag", getMethod("addTag", String.class));

        // Use the protected constructor – allowed because test resides in the same package.
        return new BeanDescription(SampleBean.class,
                Collections.unmodifiableMap(getters),
                Collections.unmodifiableMap(setters),
                Collections.unmodifiableMap(adders));
    }

    @Test
    public void testGetClazz() throws Exception {
        BeanDescription bd = createDescription();
        assertEquals("Bean class should be SampleBean", SampleBean.class, bd.getClazz());
    }

    @Test
    public void testGetterAndSetterRetrieval() throws Exception {
        BeanDescription bd = createDescription();

        // Positive look‑ups
        Method nameGetter = bd.getGetter("name");
        Method nameSetter = bd.getSetter("name");
        assertNotNull(nameGetter);
        assertNotNull(nameSetter);
        assertEquals("getName", nameGetter.getName());
        assertEquals("setName", nameSetter.getName());

        Method countGetter = bd.getGetter("count");
        Method countSetter = bd.getSetter("count");
        assertNotNull(countGetter);
        assertNotNull(countSetter);
        assertEquals("getCount", countGetter.getName());
        assertEquals("setCount", countSetter.getName());

        // Negative look‑ups – property does not exist
        assertNull("Getter for unknown property should be null", bd.getGetter("unknown"));
        assertNull("Setter for unknown property should be null", bd.getSetter("unknown"));
    }

    @Test
    public void testAdderRetrieval() throws Exception {
        BeanDescription bd = createDescription();

        Method tagAdder = bd.getAdder("tag");
        assertNotNull(tagAdder);
        assertEquals("addTag", tagAdder.getName());

        // No adder for a property that only has getter/setter
        assertNull("Adder for non‑adder property should be null", bd.getAdder("name"));
    }

    @Test
    public void testPropertyMapsAreUnmodifiable() throws Exception {
        BeanDescription bd = createDescription();

        // The maps returned by the getters must be unmodifiable.
        Map<String, Method> getterMap = bd.getPropertyNameToGetter();
        Map<String, Method> setterMap = bd.getPropertyNameToSetter();
        Map<String, Method> adderMap  = bd.getPropertyNameToAdder();

        // Verify content via Hamcrest matchers
        assertThat(getterMap.keySet(), containsInAnyOrder("name", "count"));
        assertThat(setterMap.keySet(), containsInAnyOrder("name", "count"));
        assertThat(adderMap.keySet(), contains("tag"));

        // Attempt modifications and expect UnsupportedOperationException
        try {
            getterMap.put("newProp", getMethod("getName"));
            fail("Getter map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            setterMap.remove("name");
            fail("Setter map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            adderMap.clear();
            fail("Adder map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testOriginalMapsDoNotAffectBeanDescription() throws Exception {
        // Create mutable maps first
        Map<String, Method> mutableGetters = new HashMap<>();
        mutableGetters.put("name", getMethod("getName"));

        Map<String, Method> mutableSetters = new HashMap<>();
        mutableSetters.put("name", getMethod("setName", String.class));

        Map<String, Method> mutableAdders = new HashMap<>();
        mutableAdders.put("tag", getMethod("addTag", String.class));

        // Build BeanDescription with the mutable maps (the constructor will wrap them)
        BeanDescription bd = new BeanDescription(SampleBean.class,
                mutableGetters,
                mutableSetters,
                mutableAdders);

        // Mutate the original maps after construction
        mutableGetters.put("count", getMethod("getCount"));
        mutableSetters.put("count", getMethod("setCount", int.class));
        mutableAdders.clear();

        // The BeanDescription should NOT reflect those later changes.
        assertNull("BeanDescription should not see new getter added after construction",
                bd.getGetter("count"));
        assertNull("BeanDescription should not see new setter added after construction",
                bd.getSetter("count"));
        assertNull("BeanDescription should retain original adder despite clearing original map",
                bd.getAdder("tag"));
    }

    @Test
    public void testNullPropertyNameHandling() throws Exception {
        BeanDescription bd = createDescription();

        // The internal maps are standard HashMap implementations, so passing null should
        // trigger a NullPointerException from Map#get.
        try {
            bd.getGetter(null);
            fail("Calling getGetter with null should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }

        try {
            bd.getSetter(null);
            fail("Calling getSetter with null should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }

        try {
            bd.getAdder(null);
            fail("Calling getAdder with null should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testMapsReturnedAreExactInstances() throws Exception {
        // Build description with known map instances
        Map<String, Method> getters = new HashMap<>();
        getters.put("name", getMethod("getName"));
        Map<String, Method> setters = new HashMap<>();
        setters.put("name", getMethod("setName", String.class));
        Map<String, Method> adders = new HashMap<>();
        adders.put("tag", getMethod("addTag", String.class));

        BeanDescription bd = new BeanDescription(SampleBean.class,
                getters,
                setters,
                adders);

        // The returned maps should be unmodifiable wrappers, not the original mutable instances.
        assertNotSame("Returned getter map should not be the original mutable map",
                getters, bd.getPropertyNameToGetter());
        assertNotSame("Returned setter map should not be the original mutable map",
                setters, bd.getPropertyNameToSetter());
        assertNotSame("Returned adder map should not be the original mutable map",
                adders, bd.getPropertyNameToAdder());

        // However, they must contain the same entries.
        assertEquals(getters, bd.getPropertyNameToGetter());
        assertEquals(setters, bd.getPropertyNameToSetter());
        assertEquals(adders, bd.getPropertyNameToAdder());
    }
}
