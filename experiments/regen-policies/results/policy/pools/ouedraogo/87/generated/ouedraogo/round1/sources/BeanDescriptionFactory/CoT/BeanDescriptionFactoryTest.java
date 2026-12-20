package ch.qos.logback.core.joran.util.beans;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 tests for {@link BeanDescriptionFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal bean introspection (getter / setter / adder detection)</li>
 *   <li>handling of duplicate getters, setters and adders (warnings are emitted)</li>
 *   <li>edge cases such as a {@code null} argument and classes without bean methods</li>
 * </ul>
 *
 * The factory is package‑private, therefore the test class resides in the same package
 * to be able to invoke the constructor.
 */
public class BeanDescriptionFactoryTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes used by the tests                                      */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation that records warnings. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    /** Simple {@link StatusManager} that stores every {@link Status} it receives. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        // The remaining methods are not needed for the tests; provide no‑op implementations.
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public void add(Status status, int i) { }
        @Override public void add(Status status, int i, Throwable throwable) { }
        @Override public void addInfo(Status status) { }
        @Override public void addWarn(Status status) { }
        @Override public void addError(Status status) { }
        @Override public void addAll(java.util.Collection<Status> coll) { }
        @Override public void addAll(java.util.Collection<Status> coll, int i) { }
        @Override public void clear() { }
        @Override public java.util.List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public java.util.List<Status> getStatusList() { return statuses; }
        @Override public void addListener(ch.qos.logback.core.spi.StatusListener listener) { }
        @Override public void removeListener(ch.qos.logback.core.spi.StatusListener listener) { }
        @Override public void onReset(ch.qos.logback.core.spi.StatusManager sm) { }
    }

    /** Simple bean with a getter, a setter and an adder. */
    public static class SimpleBean {
        private String name;
        private final java.util.List<String> items = new java.util.ArrayList<>();

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public void addItem(String item) { items.add(item); }
    }

    /** Bean that defines two getters for the same property (isXxx and getXxx). */
    public static class DuplicateGetterBean {
        private boolean active;

        public boolean isActive() { return active; }
        public boolean getActive() { return active; }   // non‑standard duplicate
        public void setActive(boolean active) { this.active = active; }
    }

    /** Bean with two setters for the same property. */
    public static class DuplicateSetterBean {
        private String value;

        public void setValue(String v) { this.value = v; }
        public void setValue(Object v) { this.value = v == null ? null : v.toString(); }
        public String getValue() { return value; }
    }

    /** Bean with two adders for the same property. */
    public static class DuplicateAdderBean {
        public void addListener(String s) { }
        public void addListener(Integer i) { }   // duplicate adder
    }

    /** Bean that does not expose any bean‑style methods. */
    public static class NoBeanMethods {
        private void hidden() { }
        public static void staticMethod() { }
    }

    /* --------------------------------------------------------------------- */
    /* Test fixture                                                          */
    /* --------------------------------------------------------------------- */

    private SimpleContext context;
    private BeanDescriptionFactory factory;

    @Before
    public void setUp() {
        context = new SimpleContext();
        // BeanDescriptionFactory constructor is package‑private → accessible here.
        factory = new BeanDescriptionFactory(context);
    }

    /* --------------------------------------------------------------------- */
    /* 1. Basic functionality test                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreate_WithSimpleBean_ShouldPopulateMaps() {
        BeanDescription bd = factory.create(SimpleBean.class);

        assertNotNull(bd);
        assertEquals(SimpleBean.class, bd.getClazz());

        Map<String, Method> getters = bd.getPropertyNameToGetter();
        Map<String, Method> setters = bd.getPropertyNameToSetter();
        Map<String, Method> adders  = bd.getPropertyNameToAdder();

        // one getter for "name"
        assertEquals(1, getters.size());
        assertTrue(getters.containsKey("name"));
        assertEquals("getName", getters.get("name").getName());

        // one setter for "name"
        assertEquals(1, setters.size());
        assertTrue(setters.containsKey("name"));
        assertEquals("setName", setters.get("name").getName());

        // one adder for "item"
        assertEquals(1, adders.size());
        assertTrue(adders.containsKey("item"));
        assertEquals("addItem", adders.get("item").getName());

        // No warnings should have been emitted
        assertTrue(((SimpleStatusManager) context.getStatusManager()).getStatusList().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* 2. Duplicate getter handling                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreate_WithDuplicateGetter_ShouldKeepIsGetterAndWarn() {
        BeanDescription bd = factory.create(DuplicateGetterBean.class);

        Map<String, Method> getters = bd.getPropertyNameToGetter();
        assertEquals(1, getters.size());
        Method getter = getters.get("active");
        assertNotNull(getter);
        // The factory keeps the original "isActive" getter
        assertEquals("isActive", getter.getName());

        // Verify that a warning was recorded
        List<Status> warnings = ((SimpleStatusManager) context.getStatusManager()).getStatusList();
        assertEquals(1, warnings.size());
        // The warning message contains the class name and property name
        assertTrue(warnings.get(0).toString().contains("DuplicateGetterBean"));
        assertTrue(warnings.get(0).toString().contains("active"));
    }

    /* --------------------------------------------------------------------- */
    /* 3. Duplicate setter handling                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreate_WithDuplicateSetter_ShouldOverrideAndWarn() {
        BeanDescription bd = factory.create(DuplicateSetterBean.class);

        Map<String, Method> setters = bd.getPropertyNameToSetter();
        assertEquals(1, setters.size());
        Method setter = setters.get("value");
        assertNotNull(setter);
        // The later method (setValue(Object)) overwrites the previous entry
        assertEquals("setValue", setter.getName());
        assertEquals(Object.class, setter.getParameterTypes()[0]);

        List<Status> warnings = ((SimpleStatusManager) context.getStatusManager()).getStatusList();
        assertEquals(1, warnings.size());
        assertTrue(warnings.get(0).toString().contains("DuplicateSetterBean"));
        assertTrue(warnings.get(0).toString().contains("value"));
    }

    /* --------------------------------------------------------------------- */
    /* 4. Duplicate adder handling                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreate_WithDuplicateAdder_ShouldOverrideAndWarn() {
        BeanDescription bd = factory.create(DuplicateAdderBean.class);

        Map<String, Method> adders = bd.getPropertyNameToAdder();
        assertEquals(1, adders.size());
        Method adder = adders.get("listener");
        assertNotNull(adder);
        // The later adder (addListener(Integer)) overwrites the previous entry
        assertEquals("addListener", adder.getName());
        assertEquals(Integer.class, adder.getParameterTypes()[0]);

        List<Status> warnings = ((SimpleStatusManager) context.getStatusManager()).getStatusList();
        assertEquals(1, warnings.size());
        assertTrue(warnings.get(0).toString().contains("DuplicateAdderBean"));
        assertTrue(warnings.get(0).toString().contains("listener"));
    }

    /* --------------------------------------------------------------------- */
    /* 5. Class without bean methods                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreate_WithNoBeanMethods_ShouldReturnEmptyMaps() {
        BeanDescription bd = factory.create(NoBeanMethods.class);
        assertTrue(bd.getPropertyNameToGetter().isEmpty());
        assertTrue(bd.getPropertyNameToSetter().isEmpty());
        assertTrue(bd.getPropertyNameToAdder().isEmpty());

        // No warnings because there are simply no bean‑style methods
        assertTrue(((SimpleStatusManager) context.getStatusManager()).getStatusList().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* 6. Null argument edge case                                              */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testCreate_WithNullClass_ShouldThrowNPE() {
        factory.create(null);
    }
}
