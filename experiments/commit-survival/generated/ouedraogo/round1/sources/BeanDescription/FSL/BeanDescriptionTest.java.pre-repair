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
 */
public class BeanDescriptionTest {

    /**
     * Simple bean used for reflection based tests.
     */
    public static class SampleBean {
        private String name;
        private int value;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void addName(String name) {
            // "adder" example – does nothing
        }

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }

        // No adder for "value"
    }

    /**
     * Helper method that builds a BeanDescription instance with the supplied maps.
     */
    private BeanDescription buildBeanDescription(Map<String, Method> getters,
                                                  Map<String, Method> setters,
                                                  Map<String, Method> adders) {
        // The constructor is protected but we are in the same package, so we can call it directly.
        return new BeanDescription(SampleBean.class, getters, setters, adders);
    }

    @Test
    public void testGetClazz() throws Exception {
        BeanDescription bd = buildBeanDescription(Collections.emptyMap(),
                                                  Collections.emptyMap(),
                                                  Collections.emptyMap());
        assertEquals(SampleBean.class, bd.getClazz());
    }

    @Test
    public void testGetterSetterAdderRetrieval() throws Exception {
        Method getName = SampleBean.class.getMethod("getName");
        Method setName = SampleBean.class.getMethod("setName", String.class);
        Method addName = SampleBean.class.getMethod("addName", String.class);

        Method getValue = SampleBean.class.getMethod("getValue");
        Method setValue = SampleBean.class.getMethod("setValue", int.class);

        Map<String, Method> getters = new HashMap<>();
        getters.put("name", getName);
        getters.put("value", getValue);

        Map<String, Method> setters = new HashMap<>();
        setters.put("name", setName);
        setters.put("value", setValue);

        Map<String, Method> adders = new HashMap<>();
        adders.put("name", addName); // only "name" has an adder

        BeanDescription bd = buildBeanDescription(getters, setters, adders);

        // getters
        assertSame(getName, bd.getGetter("name"));
        assertSame(getValue, bd.getGetter("value"));
        assertNull(bd.getGetter("unknown"));

        // setters
        assertSame(setName, bd.getSetter("name"));
        assertSame(setValue, bd.getSetter("value"));
        assertNull(bd.getSetter("unknown"));

        // adders
        assertSame(addName, bd.getAdder("name"));
        assertNull(bd.getAdder("value")); // no adder for "value"
        assertNull(bd.getAdder("unknown"));
    }

    @Test
    public void testUnmodifiableMaps() throws Exception {
        Method getName = SampleBean.class.getMethod("getName");
        Method setName = SampleBean.class.getMethod("setName", String.class);
        Method addName = SampleBean.class.getMethod("addName", String.class);

        Map<String, Method> getters = new HashMap<>();
        getters.put("name", getName);

        Map<String, Method> setters = new HashMap<>();
        setters.put("name", setName);

        Map<String, Method> adders = new HashMap<>();
        adders.put("name", addName);

        BeanDescription bd = buildBeanDescription(getters, setters, adders);

        // The returned maps must be unmodifiable
        assertThat(bd.getPropertyNameToGetter().keySet(), contains("name"));
        assertThat(bd.getPropertyNameToSetter().keySet(), contains("name"));
        assertThat(bd.getPropertyNameToAdder().keySet(), contains("name"));

        // Attempting to modify should throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> bd.getPropertyNameToGetter().put("foo", null));
        assertThrows(UnsupportedOperationException.class, () -> bd.getPropertyNameToSetter().remove("name"));
        assertThrows(UnsupportedOperationException.class, () -> bd.getPropertyNameToAdder().clear());
    }

    @Test
    public void testOriginalMapIsolation() throws Exception {
        Method getName = SampleBean.class.getMethod("getName");
        Method setName = SampleBean.class.getMethod("setName", String.class);
        Method addName = SampleBean.class.getMethod("addName", String.class);

        Map<String, Method> mutableGetters = new HashMap<>();
        mutableGetters.put("name", getName);

        Map<String, Method> mutableSetters = new HashMap<>();
        mutableSetters.put("name", setName);

        Map<String, Method> mutableAdders = new HashMap<>();
        mutableAdders.put("name", addName);

        BeanDescription bd = buildBeanDescription(mutableGetters, mutableSetters, mutableAdders);

        // Change the original mutable maps after construction
        mutableGetters.clear();
        mutableSetters.clear();
        mutableAdders.clear();

        // BeanDescription must retain the original entries (defensive copy + unmodifiable wrapper)
        assertEquals(1, bd.getPropertyNameToGetter().size());
        assertEquals(1, bd.getPropertyNameToSetter().size());
        assertEquals(1, bd.getPropertyNameToAdder().size());

        assertSame(getName, bd.getGetter("name"));
        assertSame(setName, bd.getSetter("name"));
        assertSame(addName, bd.getAdder("name"));
    }

    @Test
    public void testNullPropertyNameHandling() throws Exception {
        Method getName = SampleBean.class.getMethod("getName");
        Map<String, Method> getters = new HashMap<>();
        getters.put("name", getName);

        BeanDescription bd = buildBeanDescription(getters,
                                                  Collections.emptyMap(),
                                                  Collections.emptyMap());

        // Passing null to map look‑ups should simply return null (no NPE)
        assertNull(bd.getGetter(null));
        assertNull(bd.getSetter(null));
        assertNull(bd.getAdder(null));
    }
}
