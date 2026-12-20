package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class BeanDescriptionTest {

    /** --------------------------------------------------------------------
     *  Helper bean used only for reflection in the tests.
     *  -------------------------------------------------------------------- */
    public static class DummyBean {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void addItem(String item) {
            // no‑op
        }
    }

    /** --------------------------------------------------------------------
     *  Subclass that exposes the protected constructor of BeanDescription.
     *  -------------------------------------------------------------------- */
    public static class TestableBeanDescription extends BeanDescription {
        public TestableBeanDescription(Class<?> clazz,
                                       Map<String, Method> getterMap,
                                       Map<String, Method> setterMap,
                                       Map<String, Method> adderMap) {
            super(clazz, getterMap, setterMap, adderMap);
        }
    }

    /** --------------------------------------------------------------------
     *  1. List of public methods (extracted from BeanDescription)
     *  --------------------------------------------------------------------
     *  public Class<?> getClazz()
     *  public Map<String, Method> getPropertyNameToGetter()
     *  public Map<String, Method> getPropertyNameToSetter()
     *  public Method getGetter(String propertyName)
     *  public Method getSetter(String propertyName)
     *  public Map<String, Method> getPropertyNameToAdder()
     *  public Method getAdder(String propertyName)
     *  -------------------------------------------------------------------- */

    /** --------------------------------------------------------------------
     *  Helper to build a BeanDescription instance with populated maps.
     *  -------------------------------------------------------------------- */
    private TestableBeanDescription createDescription() throws Exception {
        Map<String, Method> getters = new HashMap<>();
        Map<String, Method> setters = new HashMap<>();
        Map<String, Method> adders = new HashMap<>();

        Method getName = DummyBean.class.getMethod("getName");
        Method setName = DummyBean.class.getMethod("setName", String.class);
        Method addItem = DummyBean.class.getMethod("addItem", String.class);

        getters.put("name", getName);
        setters.put("name", setName);
        adders.put("item", addItem);

        return new TestableBeanDescription(DummyBean.class,
                getters, setters, adders);
    }

    /** --------------------------------------------------------------------
     *  Basic functionality tests for each public accessor.
     *  -------------------------------------------------------------------- */
    @Test
    public void testGetClazz() throws Exception {
        BeanDescription bd = createDescription();
        assertEquals(DummyBean.class, bd.getClazz());
    }

    @Test
    public void testGetPropertyNameToGetter() throws Exception {
        BeanDescription bd = createDescription();
        Map<String, Method> map = bd.getPropertyNameToGetter();
        assertNotNull(map);
        assertTrue(map.containsKey("name"));
        assertEquals(DummyBean.class.getMethod("getName"), map.get("name"));
    }

    @Test
    public void testGetPropertyNameToSetter() throws Exception {
        BeanDescription bd = createDescription();
        Map<String, Method> map = bd.getPropertyNameToSetter();
        assertNotNull(map);
        assertTrue(map.containsKey("name"));
        assertEquals(DummyBean.class.getMethod("setName", String.class), map.get("name"));
    }

    @Test
    public void testGetGetterByName() throws Exception {
        BeanDescription bd = createDescription();
        Method getter = bd.getGetter("name");
        assertNotNull(getter);
        assertEquals("getName", getter.getName());
    }

    @Test
    public void testGetSetterByName() throws Exception {
        BeanDescription bd = createDescription();
        Method setter = bd.getSetter("name");
        assertNotNull(setter);
        assertEquals("setName", setter.getName());
    }

    @Test
    public void testGetPropertyNameToAdder() throws Exception {
        BeanDescription bd = createDescription();
        Map<String, Method> map = bd.getPropertyNameToAdder();
        assertNotNull(map);
        assertTrue(map.containsKey("item"));
        assertEquals(DummyBean.class.getMethod("addItem", String.class), map.get("item"));
    }

    @Test
    public void testGetAdderByName() throws Exception {
        BeanDescription bd = createDescription();
        Method adder = bd.getAdder("item");
        assertNotNull(adder);
        assertEquals("addItem", adder.getName());
    }

    /** --------------------------------------------------------------------
     *  Edge‑case / exception handling tests.
     *  -------------------------------------------------------------------- */

    @Test
    public void testGetterWithUnknownPropertyReturnsNull() throws Exception {
        BeanDescription bd = createDescription();
        assertNull(bd.getGetter("unknown"));
    }

    @Test
    public void testSetterWithUnknownPropertyReturnsNull() throws Exception {
        BeanDescription bd = createDescription();
        assertNull(bd.getSetter("unknown"));
    }

    @Test
    public void testAdderWithUnknownPropertyReturnsNull() throws Exception {
        BeanDescription bd = createDescription();
        assertNull(bd.getAdder("unknown"));
    }

    @Test
    public void testGetterWithNullPropertyReturnsNull() throws Exception {
        BeanDescription bd = createDescription();
        assertNull(bd.getGetter(null));
    }

    @Test
    public void testSetterWithNullPropertyReturnsNull() throws Exception {
        BeanDescription bd = createDescription();
        assertNull(bd.getSetter(null));
    }

    @Test
    public void testAdderWithNullPropertyReturnsNull() throws Exception {
        BeanDescription bd = createDescription();
        assertNull(bd.getAdder(null));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetterMapIsUnmodifiable() throws Exception {
        BeanDescription bd = createDescription();
        bd.getPropertyNameToGetter().put("newProp", DummyBean.class.getMethod("getName"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSetterMapIsUnmodifiable() throws Exception {
        BeanDescription bd = createDescription();
        bd.getPropertyNameToSetter().put("newProp", DummyBean.class.getMethod("setName", String.class));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAdderMapIsUnmodifiable() throws Exception {
        BeanDescription bd = createDescription();
        bd.getPropertyNameToAdder().put("newProp", DummyBean.class.getMethod("addItem", String.class));
    }

    @Test
    public void testEmptyMapsBehaviour() throws Exception {
        // Build a description with empty maps
        BeanDescription emptyBd = new TestableBeanDescription(DummyBean.class,
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptyMap());

        assertTrue(emptyBd.getPropertyNameToGetter().isEmpty());
        assertTrue(emptyBd.getPropertyNameToSetter().isEmpty());
        assertTrue(emptyBd.getPropertyNameToAdder().isEmpty());

        assertNull(emptyBd.getGetter("any"));
        assertNull(emptyBd.getSetter("any"));
        assertNull(emptyBd.getAdder("any"));
    }
}
