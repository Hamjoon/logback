package ch.qos.logback.core.joran.util.beans;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.*;

public class BeanDescriptionTest {

    /**
     * Simple bean used for reflection based method extraction.
     */
    public static class SampleBean {
        private String name;
        private final List<String> items = new ArrayList<>();

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void addItem(String item) {
            items.add(item);
        }

        // not a property method – should be ignored by BeanDescription
        public void unrelatedMethod() {}
    }

    private Method getterMethod;
    private Method setterMethod;
    private Method adderMethod;

    private Map<String, Method> mutableGetterMap;
    private Map<String, Method> mutableSetterMap;
    private Map<String, Method> mutableAdderMap;

    private BeanDescription beanDescription;

    @Before
    public void setUp() throws Exception {
        // Obtain Method instances via reflection
        getterMethod = SampleBean.class.getMethod("getName");
        setterMethod = SampleBean.class.getMethod("setName", String.class);
        adderMethod = SampleBean.class.getMethod("addItem", String.class);

        // Populate mutable maps that will be supplied to the constructor
        mutableGetterMap = new HashMap<>();
        mutableGetterMap.put("name", getterMethod);

        mutableSetterMap = new HashMap<>();
        mutableSetterMap.put("name", setterMethod);

        mutableAdderMap = new HashMap<>();
        mutableAdderMap.put("item", adderMethod);

        // Create the BeanDescription instance (protected ctor is accessible because we are in the same package)
        beanDescription = new BeanDescription(SampleBean.class,
                mutableGetterMap,
                mutableSetterMap,
                mutableAdderMap);
    }

    @Test
    public void testBasicAccessors() {
        // Class reference
        assertEquals("Bean class should be SampleBean", SampleBean.class, beanDescription.getClazz());

        // Direct map getters
        Map<String, Method> getterMap = beanDescription.getPropertyNameToGetter();
        Map<String, Method> setterMap = beanDescription.getPropertyNameToSetter();
        Map<String, Method> adderMap = beanDescription.getPropertyNameToAdder();

        assertNotNull(getterMap);
        assertNotNull(setterMap);
        assertNotNull(adderMap);

        // Content verification
        assertEquals("Getter map should contain exactly one entry", 1, getterMap.size());
        assertSame("Getter method should match reflected method", getterMethod, getterMap.get("name"));

        assertEquals("Setter map should contain exactly one entry", 1, setterMap.size());
        assertSame("Setter method should match reflected method", setterMethod, setterMap.get("name"));

        assertEquals("Adder map should contain exactly one entry", 1, adderMap.size());
        assertSame("Adder method should match reflected method", adderMethod, adderMap.get("item"));

        // Convenience methods
        assertSame("getGetter should return the same Method object", getterMethod,
                beanDescription.getGetter("name"));
        assertSame("getSetter should return the same Method object", setterMethod,
                beanDescription.getSetter("name"));
        assertSame("getAdder should return the same Method object", adderMethod,
                beanDescription.getAdder("item"));
    }

    @Test
    public void testMissingPropertyReturnsNull() {
        assertNull("Non‑existent getter should return null", beanDescription.getGetter("unknown"));
        assertNull("Non‑existent setter should return null", beanDescription.getSetter("unknown"));
        assertNull("Non‑existent adder should return null", beanDescription.getAdder("unknown"));
    }

    @Test
    public void testMapsAreUnmodifiable() {
        // The maps returned by BeanDescription must be unmodifiable
        Map<String, Method> getterMap = beanDescription.getPropertyNameToGetter();
        Map<String, Method> setterMap = beanDescription.getPropertyNameToSetter();
        Map<String, Method> adderMap = beanDescription.getPropertyNameToAdder();

        assertTrue("Getter map should be unmodifiable",
                getterMap instanceof java.util.Collections.UnmodifiableMap);
        assertTrue("Setter map should be unmodifiable",
                setterMap instanceof java.util.Collections.UnmodifiableMap);
        assertTrue("Adder map should be unmodifiable",
                adderMap instanceof java.util.Collections.UnmodifiableMap);

        // Attempt mutations and expect UnsupportedOperationException
        try {
            getterMap.put("newProp", getterMethod);
            fail("Expected UnsupportedOperationException when modifying getter map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            setterMap.remove("name");
            fail("Expected UnsupportedOperationException when modifying setter map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            adderMap.clear();
            fail("Expected UnsupportedOperationException when clearing adder map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testOriginalMapsCanBeModifiedIndependently() {
        // Modify the original mutable maps after BeanDescription construction
        mutableGetterMap.put("another", getterMethod);
        mutableSetterMap.put("another", setterMethod);
        mutableAdderMap.put("another", adderMethod);

        // BeanDescription must retain the original snapshot (unmodifiable copies)
        assertNull("BeanDescription should not see changes made to original getter map",
                beanDescription.getGetter("another"));
        assertNull("BeanDescription should not see changes made to original setter map",
                beanDescription.getSetter("another"));
        assertNull("BeanDescription should not see changes made to original adder map",
                beanDescription.getAdder("another"));
    }

    @Test
    public void testEmptyMapsBehaviour() {
        BeanDescription emptyDesc = new BeanDescription(Object.class,
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptyMap());

        assertEquals("Class should be Object", Object.class, emptyDesc.getClazz());

        // All lookups must return null
        assertNull(emptyDesc.getGetter("any"));
        assertNull(emptyDesc.getSetter("any"));
        assertNull(emptyDesc.getAdder("any"));

        // Returned maps must be unmodifiable and empty
        assertTrue(emptyDesc.getPropertyNameToGetter().isEmpty());
        assertTrue(emptyDesc.getPropertyNameToSetter().isEmpty());
        assertTrue(emptyDesc.getPropertyNameToAdder().isEmpty());

        try {
            emptyDesc.getPropertyNameToGetter().put("x", getterMethod);
            fail("Expected UnsupportedOperationException on empty getter map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
