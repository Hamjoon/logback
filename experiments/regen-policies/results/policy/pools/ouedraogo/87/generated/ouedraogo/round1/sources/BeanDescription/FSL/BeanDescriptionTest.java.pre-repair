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
 * The tests verify:
 * <ul>
 *   <li>Correct storage and retrieval of the bean class.</li>
 *   <li>Correct exposure of the getter, setter and adder maps.</li>
 *   <li>Behaviour of {@code getGetter}, {@code getSetter} and {@code getAdder}
 *       for known and unknown property names (including {@code null}).</li>
 *   <li>That the maps returned by the BeanDescription are unmodifiable.</li>
 *   <li>That an empty BeanDescription can be created without errors.</li>
 * </ul>
 *
 * The test class resides in the same package as {@link BeanDescription},
 * therefore it can invoke the protected constructor directly.
 */
public class BeanDescriptionTest {

    /**
     * Simple bean used only for reflection. The methods are deliberately
     * public so that {@link Class#getMethod(String, Class...)} can locate them.
     */
    public static class SampleBean {
        public String getName() { return null; }
        public void setName(String name) { }
        public void addName(String name) { }

        public int getAge() { return 0; }
        public void setAge(int age) { }
        // No 'add' method for 'age' – used to test missing entries.
    }

    /**
     * Helper creates a BeanDescription populated with the reflective
     * {@link Method} objects of {@link SampleBean}.
     */
    private BeanDescription createBeanDescription() throws Exception {
        Map<String, Method> getterMap = new HashMap<>();
        Map<String, Method> setterMap = new HashMap<>();
        Map<String, Method> adderMap  = new HashMap<>();

        // Populate getter map
        getterMap.put("name", SampleBean.class.getMethod("getName"));
        getterMap.put("age",  SampleBean.class.getMethod("getAge"));

        // Populate setter map
        setterMap.put("name", SampleBean.class.getMethod("setName", String.class));
        setterMap.put("age",  SampleBean.class.getMethod("setAge", int.class));

        // Populate adder map (only 'name' has an adder)
        adderMap.put("name", SampleBean.class.getMethod("addName", String.class));

        // The constructor is protected but we are in the same package,
        // so we can invoke it directly.
        return new BeanDescription(SampleBean.class,
                getterMap, setterMap, adderMap);
    }

    @Test
    public void testConstructionAndBasicAccessors() throws Exception {
        BeanDescription bd = createBeanDescription();

        // clazz
        assertEquals(SampleBean.class, bd.getClazz());

        // maps themselves (should be unmodifiable wrappers)
        Map<String, Method> getters = bd.getPropertyNameToGetter();
        Map<String, Method> setters = bd.getPropertyNameToSetter();
        Map<String, Method> adders  = bd.getPropertyNameToAdder();

        // verify content
        assertThat(getters.keySet(), containsInAnyOrder("name", "age"));
        assertThat(setters.keySet(), containsInAnyOrder("name", "age"));
        assertThat(adders.keySet(), contains("name"));
        assertThat(adders.keySet(), not(hasItem("age")));

        // verify that the stored Method objects are the expected ones
        assertSame(SampleBean.class.getMethod("getName"), bd.getGetter("name"));
        assertSame(SampleBean.class.getMethod("getAge"),  bd.getGetter("age"));
        assertSame(SampleBean.class.getMethod("setName", String.class), bd.getSetter("name"));
        assertSame(SampleBean.class.getMethod("setAge", int.class),    bd.getSetter("age"));
        assertSame(SampleBean.class.getMethod("addName", String.class), bd.getAdder("name"));
        assertNull(bd.getAdder("age")); // no adder for 'age'
    }

    @Test
    public void testUnknownAndNullPropertyNamesReturnNull() throws Exception {
        BeanDescription bd = createBeanDescription();

        // unknown property name
        assertNull(bd.getGetter("unknown"));
        assertNull(bd.getSetter("unknown"));
        assertNull(bd.getAdder("unknown"));

        // explicit null property name (Map#get returns null when key is null)
        assertNull(bd.getGetter(null));
        assertNull(bd.getSetter(null));
        assertNull(bd.getAdder(null));
    }

    @Test
    public void testReturnedMapsAreUnmodifiable() throws Exception {
        BeanDescription bd = createBeanDescription();

        Map<String, Method> getters = bd.getPropertyNameToGetter();
        Map<String, Method> setters = bd.getPropertyNameToSetter();
        Map<String, Method> adders  = bd.getPropertyNameToAdder();

        // All attempts to modify the returned maps must throw UnsupportedOperationException
        try {
            getters.put("newProp", SampleBean.class.getMethod("getName"));
            fail("Expected UnsupportedOperationException when modifying getters map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            setters.remove("name");
            fail("Expected UnsupportedOperationException when removing from setters map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            adders.clear();
            fail("Expected UnsupportedOperationException when clearing adders map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testEmptyBeanDescription() throws Exception {
        // Build a BeanDescription with empty maps
        BeanDescription emptyBd = new BeanDescription(
                Object.class,
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptyMap());

        assertEquals(Object.class, emptyBd.getClazz());

        assertTrue(emptyBd.getPropertyNameToGetter().isEmpty());
        assertTrue(emptyBd.getPropertyNameToSetter().isEmpty());
        assertTrue(emptyBd.getPropertyNameToAdder().isEmpty());

        // Accessors for any property name should return null
        assertNull(emptyBd.getGetter("any"));
        assertNull(emptyBd.getSetter("any"));
        assertNull(emptyBd.getAdder("any"));
    }
}
