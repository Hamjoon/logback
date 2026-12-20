package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Unit tests for {@link BeanDescription}.
 */
public class BeanDescriptionTest {

    /**
     * Simple bean used only for obtaining {@link Method} objects via reflection.
     */
    public static class DummyBean {
        private String name;
        private int count;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getCount() { return count; }
        public void setCount(int count) { this.count = count; }

        public void addItem(String item) { /* no‑op */ }
        // a method that also starts with “add” but takes no arguments – still a valid adder for this test
        public void add() { /* no‑op */ }
    }

    /**
     * Helper that creates a {@link BeanDescription} instance populated with
     * getter, setter and adder methods of {@link DummyBean}.
     */
    private BeanDescription createBeanDescription() throws Exception {
        Map<String, Method> getters = new HashMap<>();
        Map<String, Method> setters = new HashMap<>();
        Map<String, Method> adders  = new HashMap<>();

        Method getName   = DummyBean.class.getMethod("getName");
        Method setName   = DummyBean.class.getMethod("setName", String.class);
        Method getCount  = DummyBean.class.getMethod("getCount");
        Method setCount  = DummyBean.class.getMethod("setCount", int.class);
        Method addItem   = DummyBean.class.getMethod("addItem", String.class);
        Method add       = DummyBean.class.getMethod("add");

        getters.put("name", getName);
        getters.put("count", getCount);

        setters.put("name", setName);
        setters.put("count", setCount);

        adders.put("item", addItem);
        adders.put("", add); // using empty string to test edge‑case keys

        // The constructor is protected, but the test class lives in the same package,
        // therefore it is accessible.
        return new BeanDescription(DummyBean.class,
                                   Collections.unmodifiableMap(getters),
                                   Collections.unmodifiableMap(setters),
                                   Collections.unmodifiableMap(adders));
    }

    // ------------------------------------------------------------------------
    //  Public method signatures of BeanDescription
    // ------------------------------------------------------------------------
    // public Class<?> getClazz()
    // public Map<String, Method> getPropertyNameToGetter()
    // public Map<String, Method> getPropertyNameToSetter()
    // public Method getGetter(String propertyName)
    // public Method getSetter(String propertyName)
    // public Map<String, Method> getPropertyNameToAdder()
    // public Method getAdder(String propertyName)

    @Test
    public void testGetClazzReturnsProvidedClass() throws Exception {
        BeanDescription bd = createBeanDescription();
        assertEquals(DummyBean.class, bd.getClazz());
    }

    @Test
    public void testGetGetterReturnsCorrectMethod() throws Exception {
        BeanDescription bd = createBeanDescription();
        Method m = bd.getGetter("name");
        assertNotNull(m);
        assertEquals("getName", m.getName());
        assertEquals(String.class, m.getReturnType());

        // verify a second getter
        Method m2 = bd.getGetter("count");
        assertNotNull(m2);
        assertEquals("getCount", m2.getName());
    }

    @Test
    public void testGetSetterReturnsCorrectMethod() throws Exception {
        BeanDescription bd = createBeanDescription();
        Method m = bd.getSetter("name");
        assertNotNull(m);
        assertEquals("setName", m.getName());
        assertEquals(void.class, m.getReturnType());

        Method m2 = bd.getSetter("count");
        assertNotNull(m2);
        assertEquals("setCount", m2.getName());
    }

    @Test
    public void testGetAdderReturnsCorrectMethod() throws Exception {
        BeanDescription bd = createBeanDescription();
        Method m = bd.getAdder("item");
        assertNotNull(m);
        assertEquals("addItem", m.getName());

        // edge case: empty string key
        Method emptyKey = bd.getAdder("");
        assertNotNull(emptyKey);
        assertEquals("add", emptyKey.getName());
    }

    @Test
    public void testGetNonExistingPropertyReturnsNull() throws Exception {
        BeanDescription bd = createBeanDescription();
        assertNull(bd.getGetter("nonExisting"));
        assertNull(bd.getSetter("nonExisting"));
        assertNull(bd.getAdder("nonExisting"));
    }

    @Test
    public void testNullPropertyNameReturnsNull() throws Exception {
        BeanDescription bd = createBeanDescription();
        assertNull(bd.getGetter(null));
        assertNull(bd.getSetter(null));
        assertNull(bd.getAdder(null));
    }

    @Test
    public void testReturnedMapsAreUnmodifiable() throws Exception {
        BeanDescription bd = createBeanDescription();

        try {
            bd.getPropertyNameToGetter().put("newProp", null);
            fail("Expected UnsupportedOperationException when modifying getter map");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        try {
            bd.getPropertyNameToSetter().remove("name");
            fail("Expected UnsupportedOperationException when modifying setter map");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        try {
            bd.getPropertyNameToAdder().clear();
            fail("Expected UnsupportedOperationException when clearing adder map");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testConstructorCopiesMapsIndependently() throws Exception {
        // Prepare mutable maps
        Map<String, Method> mutableGetters = new HashMap<>();
        Map<String, Method> mutableSetters = new HashMap<>();
        Map<String, Method> mutableAdders  = new HashMap<>();

        Method getName = DummyBean.class.getMethod("getName");
        Method setName = DummyBean.class.getMethod("setName", String.class);
        Method addItem = DummyBean.class.getMethod("addItem", String.class);

        mutableGetters.put("name", getName);
        mutableSetters.put("name", setName);
        mutableAdders.put("item", addItem);

        BeanDescription bd = new BeanDescription(DummyBean.class,
                                                  mutableGetters,
                                                  mutableSetters,
                                                  mutableAdders);

        // Mutate the original maps after construction
        mutableGetters.clear();
        mutableSetters.clear();
        mutableAdders.clear();

        // BeanDescription must retain the original entries
        assertEquals(1, bd.getPropertyNameToGetter().size());
        assertEquals(getName, bd.getGetter("name"));

        assertEquals(1, bd.getPropertyNameToSetter().size());
        assertEquals(setName, bd.getSetter("name"));

        assertEquals(1, bd.getPropertyNameToAdder().size());
        assertEquals(addItem, bd.getAdder("item"));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullClazzThrowsNPE() {
        new BeanDescription(null,
                            Collections.emptyMap(),
                            Collections.emptyMap(),
                            Collections.emptyMap());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullGetterMapThrowsNPE() {
        new BeanDescription(DummyBean.class,
                            null,
                            Collections.emptyMap(),
                            Collections.emptyMap());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullSetterMapThrowsNPE() {
        new BeanDescription(DummyBean.class,
                            Collections.emptyMap(),
                            null,
                            Collections.emptyMap());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullAdderMapThrowsNPE() {
        new BeanDescription(DummyBean.class,
                            Collections.emptyMap(),
                            Collections.emptyMap(),
                            null);
    }
}
