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
 * Unit tests for {@link BeanDescription}.
 *
 * The tests cover:
 * <ul>
 *   <li>correct exposure of the underlying class</li>
 *   <li>correct storage and retrieval of getter, setter and adder methods</li>
 *   <li>behaviour when an unknown property name is requested (null is returned)</li>
 *   <li>immutability of the maps returned by the BeanDescription</li>
 * </ul>
 */
public class BeanDescriptionTest {

    /**
     * Simple bean used for reflection look‑ups in the tests.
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

        // “adder” method – not a typical JavaBeans method but part of BeanDescription’s contract
        public void addTag(String tag) {
            // no‑op for testing
        }
    }

    /**
     * Helper method that creates a {@link BeanDescription} instance populated with
     * the reflective {@link Method}s of {@link SampleBean}.
     */
    private BeanDescription createBeanDescription() throws Exception {
        Map<String, Method> getters = new HashMap<>();
        Map<String, Method> setters = new HashMap<>();
        Map<String, Method> adders = new HashMap<>();

        // Populate getter map
        getters.put("name", SampleBean.class.getMethod("getName"));
        getters.put("count", SampleBean.class.getMethod("getCount"));

        // Populate setter map
        setters.put("name", SampleBean.class.getMethod("setName", String.class));
        setters.put("count", SampleBean.class.getMethod("setCount", int.class));

        // Populate adder map
        adders.put("tag", SampleBean.class.getMethod("addTag", String.class));

        // The constructor is protected, but we are in the same package, so we can invoke it directly.
        return new BeanDescription(SampleBean.class,
                getters,
                setters,
                adders);
    }

    @Test
    public void testGetClazzReturnsCorrectClass() throws Exception {
        BeanDescription bd = createBeanDescription();
        assertSame("The clazz returned should be SampleBean.class", SampleBean.class, bd.getClazz());
    }

    @Test
    public void testGetGetterReturnsCorrectMethod() throws Exception {
        BeanDescription bd = createBeanDescription();

        Method nameGetter = bd.getGetter("name");
        assertNotNull("Getter for 'name' should not be null", nameGetter);
        assertEquals("Getter for 'name' should be getName()", "getName", nameGetter.getName());

        Method countGetter = bd.getGetter("count");
        assertNotNull(countGetter);
        assertEquals("getCount", countGetter.getName());
    }

    @Test
    public void testGetSetterReturnsCorrectMethod() throws Exception {
        BeanDescription bd = createBeanDescription();

        Method nameSetter = bd.getSetter("name");
        assertNotNull(nameSetter);
        assertEquals("setName", nameSetter.getName());

        Method countSetter = bd.getSetter("count");
        assertNotNull(countSetter);
        assertEquals("setCount", countSetter.getName());
    }

    @Test
    public void testGetAdderReturnsCorrectMethod() throws Exception {
        BeanDescription bd = createBeanDescription();

        Method tagAdder = bd.getAdder("tag");
        assertNotNull(tagAdder);
        assertEquals("addTag", tagAdder.getName());
    }

    @Test
    public void testGettersReturnNullForUnknownProperty() throws Exception {
        BeanDescription bd = createBeanDescription();

        assertNull("Getter for unknown property should be null", bd.getGetter("unknown"));
        assertNull("Setter for unknown property should be null", bd.getSetter("unknown"));
        assertNull("Adder for unknown property should be null", bd.getAdder("unknown"));
    }

    @Test
    public void testReturnedMapsAreUnmodifiable() throws Exception {
        BeanDescription bd = createBeanDescription();

        Map<String, Method> getterMap = bd.getPropertyNameToGetter();
        Map<String, Method> setterMap = bd.getPropertyNameToSetter();
        Map<String, Method> adderMap = bd.getPropertyNameToAdder();

        // Verify the maps contain the expected entries
        assertThat(getterMap.keySet(), containsInAnyOrder("name", "count"));
        assertThat(setterMap.keySet(), containsInAnyOrder("name", "count"));
        assertThat(adderMap.keySet(), contains("tag"));

        // Attempt to modify each map and expect UnsupportedOperationException
        try {
            getterMap.put("newProp", SampleBean.class.getMethod("getName"));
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
    public void testMapsAreImmutableSnapshots() throws Exception {
        // Build mutable maps first
        Map<String, Method> mutableGetters = new HashMap<>();
        mutableGetters.put("name", SampleBean.class.getMethod("getName"));
        Map<String, Method> mutableSetters = new HashMap<>();
        mutableSetters.put("name", SampleBean.class.getMethod("setName", String.class));
        Map<String, Method> mutableAdders = new HashMap<>();
        mutableAdders.put("tag", SampleBean.class.getMethod("addTag", String.class));

        // Create BeanDescription
        BeanDescription bd = new BeanDescription(SampleBean.class,
                mutableGetters,
                mutableSetters,
                mutableAdders);

        // Mutate the original maps after construction
        mutableGetters.put("count", SampleBean.class.getMethod("getCount"));
        mutableSetters.put("count", SampleBean.class.getMethod("setCount", int.class));
        mutableAdders.put("extra", SampleBean.class.getMethod("addTag", String.class)); // same method, different key

        // The BeanDescription should NOT reflect these later changes
        assertNull("BeanDescription should not contain 'count' getter added later", bd.getGetter("count"));
        assertNull("BeanDescription should not contain 'count' setter added later", bd.getSetter("count"));
        assertNull("BeanDescription should not contain 'extra' adder added later", bd.getAdder("extra"));
    }
}
