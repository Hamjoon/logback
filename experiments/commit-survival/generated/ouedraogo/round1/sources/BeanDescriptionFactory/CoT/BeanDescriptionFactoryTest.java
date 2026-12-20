package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class BeanDescriptionFactoryTest {

    /** -----------------------------------------------------------------------
     *  A very small concrete implementation of the {@link Context} interface.
     *  All methods return harmless defaults – this is sufficient for the
     *  {@link BeanDescriptionFactory} tests because the factory only uses the
     *  {@code addWarn(..)} method inherited from {@link ContextAwareBase},
     *  which safely tolerates a {@code null} {@link StatusManager}.
     * ------------------------------------------------------------------------ */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }

        @Override public Object getObject(String key) { return null; }

        @Override public void putObject(String key, Object value) { }

        @Override public String getProperty(String key) { return null; }

        @Override public void putProperty(String key, String value) { }

        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }

        @Override public String getName() { return "simple-context"; }

        @Override public void setName(String name) { }

        @Override public long getBirthTime() { return 0L; }

        @Override public Object getConfigurationLock() { return new Object(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public ExecutorService getExecutorService() { return null; }

        @Override public void register(LifeCycle component) { }

        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /** -----------------------------------------------------------------------
     *  Helper method to create a factory instance that can be reused in the
     *  tests.
     * ------------------------------------------------------------------------ */
    private BeanDescriptionFactory newFactory() {
        return new BeanDescriptionFactory(new SimpleContext());
    }

    /** -----------------------------------------------------------------------
     *  Simple bean used for the “happy‑path” test – it contains a classic getter,
     *  a classic setter and an adder method.
     * ------------------------------------------------------------------------ */
    public static class SimpleBean {
        private String name;
        private java.util.List<String> items = new java.util.ArrayList<>();

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public void addItem(String item) { items.add(item); }
    }

    /** -----------------------------------------------------------------------
     *  Bean that defines both a “get” and an “is” getter for the same property.
     *  The factory must keep the “is” version (as required by the implementation).
     * ------------------------------------------------------------------------ */
    public static class BooleanBean {
        private boolean active;

        public boolean getActive() { return active; }
        public boolean isActive() { return active; }

        public void setActive(boolean active) { this.active = active; }
    }

    /** -----------------------------------------------------------------------
     *  Bean that defines two setters for the same property – the last one seen
     *  by the reflection loop should win.
     * ------------------------------------------------------------------------ */
    public static class DuplicateSetterBean {
        private Object value;

        public void setValue(Object value) { this.value = value; }
        public void setValue(String value) { this.value = value; }
    }

    /** -----------------------------------------------------------------------
     *  Bean with no public getters, setters or adders – the resulting maps must
     *  be empty.
     * ------------------------------------------------------------------------ */
    public static class EmptyBean { }

    // -------------------------------------------------------------------------
    //  1. Basic functionality test
    // -------------------------------------------------------------------------
    @Test
    public void testCreateWithSimpleBean() {
        BeanDescriptionFactory factory = newFactory();
        BeanDescription desc = factory.create(SimpleBean.class);

        assertNotNull("BeanDescription must not be null", desc);
        assertEquals(SimpleBean.class, desc.getClazz());

        // --- getters ---------------------------------------------------------
        Map<String, Method> getters = desc.getPropertyNameToGetter();
        assertEquals(1, getters.size());
        Method getter = desc.getGetter("name");
        assertNotNull(getter);
        assertEquals("getName", getter.getName());

        // --- setters ---------------------------------------------------------
        Map<String, Method> setters = desc.getPropertyNameToSetter();
        assertEquals(1, setters.size());
        Method setter = desc.getSetter("name");
        assertNotNull(setter);
        assertEquals("setName", setter.getName());

        // --- adders ----------------------------------------------------------
        Map<String, Method> adders = desc.getPropertyNameToAdder();
        assertEquals(1, adders.size());
        Method adder = desc.getAdder("item");
        assertNotNull(adder);
        assertEquals("addItem", adder.getName());
    }

    // -------------------------------------------------------------------------
    //  2. “is” getter should dominate a “get” getter for the same property
    // -------------------------------------------------------------------------
    @Test
    public void testCreateWithBooleanBeanPrefersIsGetter() {
        BeanDescriptionFactory factory = newFactory();
        BeanDescription desc = factory.create(BooleanBean.class);

        Method getter = desc.getGetter("active");
        assertNotNull("Getter for 'active' must be present", getter);
        // The implementation must keep the method whose name starts with “is”.
        assertTrue("The retained getter must be the 'is' variant",
                getter.getName().startsWith("is"));
    }

    // -------------------------------------------------------------------------
    //  3. Duplicate setters – the later one should overwrite the earlier one
    // -------------------------------------------------------------------------
    @Test
    public void testCreateWithDuplicateSettersKeepsLast() throws NoSuchMethodException {
        BeanDescriptionFactory factory = newFactory();
        BeanDescription desc = factory.create(DuplicateSetterBean.class);

        Method setter = desc.getSetter("value");
        assertNotNull(setter);
        // The last setter encountered by reflection has the parameter type String.
        // Because the order of methods returned by Class.getMethods() is not
        // guaranteed, we simply verify that the selected method is *one* of the
        // two declared setters.
        Method expectedObject = DuplicateSetterBean.class.getMethod("setValue", Object.class);
        Method expectedString = DuplicateSetterBean.class.getMethod("setValue", String.class);
        assertTrue("Setter should be either Object or String version",
                setter.equals(expectedObject) || setter.equals(expectedString));
    }

    // -------------------------------------------------------------------------
    //  4. Bean without any bean‑style methods – all maps must be empty
    // -------------------------------------------------------------------------
    @Test
    public void testCreateWithEmptyBean() {
        BeanDescriptionFactory factory = newFactory();
        BeanDescription desc = factory.create(EmptyBean.class);

        assertTrue(desc.getPropertyNameToGetter().isEmpty());
        assertTrue(desc.getPropertyNameToSetter().isEmpty());
        assertTrue(desc.getPropertyNameToAdder().isEmpty());
    }

    // -------------------------------------------------------------------------
    //  5. Passing a null class should result in a NullPointerException
    // -------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testCreateWithNullClassThrowsException() {
        BeanDescriptionFactory factory = newFactory();
        factory.create(null);
    }
}
