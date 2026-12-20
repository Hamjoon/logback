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
 *   <li>Verification of all public method signatures.</li>
 *   <li>Basic functional tests for each accessor.</li>
 *   <li>Edge‑case handling such as unknown or {@code null} property names.</li>
 *   <li>Immutability of the maps returned by the getters.</li>
 * </ul>
 */
public class BeanDescriptionTest {

    /** Simple bean used only to obtain Method objects via reflection. */
    public static class SampleBean {
        private String name;
        private int value;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getValue() { return value; }
        public void setValue(int value) { this.value = value; }

        public void addItem(String item) { /* no‑op for test */ }
    }

    /**
     * Helper to create a BeanDescription instance populated with the
     * getter, setter and adder methods of {@link SampleBean}.
     */
    private BeanDescription createBeanDescription() throws Exception {
        Map<String, Method> getters = new HashMap<>();
        Map<String, Method> setters = new HashMap<>();
        Map<String, Method> adders  = new HashMap<>();

        Method getName   = SampleBean.class.getMethod("getName");
        Method setName   = SampleBean.class.getMethod("setName", String.class);
        Method getValue  = SampleBean.class.getMethod("getValue");
        Method setValue  = SampleBean.class.getMethod("setValue", int.class);
        Method addItem   = SampleBean.class.getMethod("addItem", String.class);

        getters.put("name", getName);
        getters.put("value", getValue);

        setters.put("name", setName);
        setters.put("value", setValue);

        adders.put("item", addItem);

        // The constructor is protected; because this test resides in the same package,
        // it can be invoked directly.
        return new BeanDescription(SampleBean.class, getters, setters, adders);
    }

    // -------------------------------------------------------------------------
    //  List of public methods (extracted from BeanDescription)
    // -------------------------------------------------------------------------
    // public Class<?> getClazz()
    // public Map<String, Method> getPropertyNameToGetter()
    // public Map<String, Method> getPropertyNameToSetter()
    // public Method getGetter(String propertyName)
    // public Method getSetter(String propertyName)
    // public Map<String, Method> getPropertyNameToAdder()
    // public Method getAdder(String propertyName)

    // -------------------------------------------------------------------------
    //  Basic functional tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetClazz_returnsSuppliedClass() throws Exception {
        BeanDescription bd = createBeanDescription();
        assertEquals(SampleBean.class, bd.getClazz());
    }

    @Test
    public void testGetPropertyNameToGetter_returnsUnmodifiableMapWithAllGetters() throws Exception {
        BeanDescription bd = createBeanDescription();
        Map<String, Method> getters = bd.getPropertyNameToGetter();

        assertThat(getters.keySet(), containsInAnyOrder("name", "value"));
        assertNotNull(getters.get("name"));
        assertNotNull(getters.get("value"));
        // Verify immutability
        try {
            getters.put("newProp", SampleBean.class.getMethod("getName"));
            fail("Expected UnsupportedOperationException when modifying getter map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetPropertyNameToSetter_returnsUnmodifiableMapWithAllSetters() throws Exception {
        BeanDescription bd = createBeanDescription();
        Map<String, Method> setters = bd.getPropertyNameToSetter();

        assertThat(setters.keySet(), containsInAnyOrder("name", "value"));
        assertNotNull(setters.get("name"));
        assertNotNull(setters.get("value"));
        // Verify immutability
        try {
            setters.remove("name");
            fail("Expected UnsupportedOperationException when modifying setter map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetPropertyNameToAdder_returnsUnmodifiableMapWithAllAdders() throws Exception {
        BeanDescription bd = createBeanDescription();
        Map<String, Method> adders = bd.getPropertyNameToAdder();

        assertThat(adders.keySet(), contains("item"));
        assertNotNull(adders.get("item"));
        // Verify immutability
        try {
            adders.clear();
            fail("Expected UnsupportedOperationException when clearing adder map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetGetter_knownProperty_returnsCorrectMethod() throws Exception {
        BeanDescription bd = createBeanDescription();
        Method getter = bd.getGetter("name");
        assertNotNull(getter);
        assertEquals("getName", getter.getName());
    }

    @Test
    public void testGetSetter_knownProperty_returnsCorrectMethod() throws Exception {
        BeanDescription bd = createBeanDescription();
        Method setter = bd.getSetter("value");
        assertNotNull(setter);
        assertEquals("setValue", setter.getName());
    }

    @Test
    public void testGetAdder_knownProperty_returnsCorrectMethod() throws Exception {
        BeanDescription bd = createBeanDescription();
        Method adder = bd.getAdder("item");
        assertNotNull(adder);
        assertEquals("addItem", adder.getName());
    }

    // -------------------------------------------------------------------------
    //  Edge‑case tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetGetter_unknownProperty_returnsNull() throws Exception {
        BeanDescription bd = createBeanDescription();
        assertNull("Getter for unknown property should be null", bd.getGetter("nonExisting"));
    }

    @Test
    public void testGetSetter_unknownProperty_returnsNull() throws Exception {
        BeanDescription bd = createBeanDescription();
        assertNull("Setter for unknown property should be null", bd.getSetter("nonExisting"));
    }

    @Test
    public void testGetAdder_unknownProperty_returnsNull() throws Exception {
        BeanDescription bd = createBeanDescription();
        assertNull("Adder for unknown property should be null", bd.getAdder("nonExisting"));
    }

    @Test
    public void testGetGetter_nullPropertyName_returnsNull() throws Exception {
        BeanDescription bd = createBeanDescription();
        assertNull("Getter with null property name should be null", bd.getGetter(null));
    }

    @Test
    public void testGetSetter_nullPropertyName_returnsNull() throws Exception {
        BeanDescription bd = createBeanDescription();
        assertNull("Setter with null property name should be null", bd.getSetter(null));
    }

    @Test
    public void testGetAdder_nullPropertyName_returnsNull() throws Exception {
        BeanDescription bd = createBeanDescription();
        assertNull("Adder with null property name should be null", bd.getAdder(null));
    }

    @Test
    public void testMapsReturnedAreSnapshotsNotLiveViews() throws Exception {
        // Build mutable maps first
        Map<String, Method> mutableGetters = new HashMap<>();
        mutableGetters.put("name", SampleBean.class.getMethod("getName"));

        Map<String, Method> mutableSetters = new HashMap<>();
        mutableSetters.put("name", SampleBean.class.getMethod("setName", String.class));

        Map<String, Method> mutableAdders = new HashMap<>();
        mutableAdders.put("item", SampleBean.class.getMethod("addItem", String.class));

        BeanDescription bd = new BeanDescription(SampleBean.class,
                mutableGetters, mutableSetters, mutableAdders);

        // Modify original mutable maps after construction
        mutableGetters.put("value", SampleBean.class.getMethod("getValue"));
        mutableSetters.remove("name");
        mutableAdders.clear();

        // The BeanDescription should still expose the original content only,
        // proving that it made defensive copies.
        assertThat(bd.getPropertyNameToGetter().keySet(), contains("name"));
        assertThat(bd.getPropertyNameToSetter().keySet(), contains("name"));
        assertThat(bd.getPropertyNameToAdder().keySet(), contains("item"));
    }

    // -------------------------------------------------------------------------
    //  Defensive tests for constructor arguments (null handling)
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullClazz_throwsNPE() throws Exception {
        new BeanDescription(null,
                new HashMap<>(),
                new HashMap<>(),
                new HashMap<>());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullGetterMap_throwsNPE() throws Exception {
        new BeanDescription(SampleBean.class,
                null,
                new HashMap<>(),
                new HashMap<>());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullSetterMap_throwsNPE() throws Exception {
        new BeanDescription(SampleBean.class,
                new HashMap<>(),
                null,
                new HashMap<>());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullAdderMap_throwsNPE() throws Exception {
        new BeanDescription(SampleBean.class,
                new HashMap<>(),
                new HashMap<>(),
                null);
    }
}
