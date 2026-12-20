package ch.qos.logback.core.joran.util.beans;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class BeanDescriptionFactoryTest {

    /** --------------------------------------------------------------------
     *  Minimal stub implementations of the Logback interfaces required to
     *  instantiate BeanDescriptionFactory.  They do **not** perform any real
     *  work – they only satisfy the contract needed by the tests.
     *  ----------------------------------------------------------------- */
    private static class DummyStatus implements Status {
        private final String message;
        DummyStatus(String message) { this.message = message; }
        @Override public String getMessage() { return message; }
        @Override public int getLevel() { return 0; }
        @Override public Throwable getThrowable() { return null; }
        @Override public long getTimestamp() { return 0; }
    }

    private static class DummyStatusManager implements StatusManager {
        final List<Status> statuses = new ArrayList<>();
        @Override public void add(Status status) { statuses.add(status); }
        @Override public void addInfo(String msg) { statuses.add(new DummyStatus(msg)); }
        @Override public void addInfo(String msg, Throwable ex) { statuses.add(new DummyStatus(msg)); }
        @Override public void addWarn(String msg) { statuses.add(new DummyStatus(msg)); }
        @Override public void addWarn(String msg, Throwable ex) { statuses.add(new DummyStatus(msg)); }
        @Override public void addError(String msg) { statuses.add(new DummyStatus(msg)); }
        @Override public void addError(String msg, Throwable ex) { statuses.add(new DummyStatus(msg)); }
        @Override public void add(Status status) { statuses.add(status); }
        @Override public void addInfo(Status status) { statuses.add(status); }
        @Override public void addWarn(Status status) { statuses.add(status); }
        @Override public void addError(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
    }

    private static class DummyContext implements Context {
        private final DummyStatusManager statusManager = new DummyStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** --------------------------------------------------------------------
     *  Helper beans used by the test cases.
     *  ----------------------------------------------------------------- */

    // Simple bean with one getter, one setter and one adder.
    public static class SimpleBean {
        private String name;
        private java.util.List<String> items = new java.util.ArrayList<>();

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public void addItem(String item) { items.add(item); }
    }

    // Bean that defines both an “is” getter and a regular “get” getter for the same
    // property.  According to BeanDescriptionFactory the “is” variant must win.
    public static class MultiGetterBean {
        public boolean isActive() { return true; }
        public boolean getActive() { return false; }
    }

    // Bean that defines two setters with the same property name but different
    // argument types.  The factory should keep the last one it encounters and issue
    // a warning (the warning is stored in the DummyStatusManager).
    public static class MultiSetterBean {
        public void setValue(String v) {}
        public void setValue(Integer v) {}
    }

    // Bean that defines two adders for the same property.
    public static class MultiAdderBean {
        public void addChild(Object o) {}
        public void addChild(String s) {}
    }

    // Generic bean that triggers the creation of a bridge method.  The bridge
    // must be ignored by BeanDescriptionFactory.
    public static class GenericBean<T> {
        public T getValue() { return null; }
        public void setValue(T v) {}
    }

    /** --------------------------------------------------------------------
     *  Actual test methods.
     *  ----------------------------------------------------------------- */

    @Test
    public void testSimpleBeanDescription() {
        BeanDescriptionFactory factory = new BeanDescriptionFactory(new DummyContext());
        BeanDescription bd = factory.create(SimpleBean.class);

        // class stored correctly
        assertEquals(SimpleBean.class, bd.getClazz());

        // getters
        Map<String, Method> getters = bd.getPropertyNameToGetter();
        assertEquals(1, getters.size());
        assertTrue(getters.containsKey("name"));
        assertEquals("getName", getters.get("name").getName());

        // setters
        Map<String, Method> setters = bd.getPropertyNameToSetter();
        assertEquals(1, setters.size());
        assertTrue(setters.containsKey("name"));
        assertEquals("setName", setters.get("name").getName());

        // adders
        Map<String, Method> adders = bd.getPropertyNameToAdder();
        assertEquals(1, adders.size());
        assertTrue(adders.containsKey("item"));
        assertEquals("addItem", adders.get("item").getName());
    }

    @Test
    public void testMultipleGettersPrefersIsGetter() {
        BeanDescriptionFactory factory = new BeanDescriptionFactory(new DummyContext());
        BeanDescription bd = factory.create(MultiGetterBean.class);

        Map<String, Method> getters = bd.getPropertyNameToGetter();
        assertEquals(1, getters.size());
        Method getter = getters.get("active");
        assertNotNull(getter);
        // The “is” version must be retained.
        assertEquals("isActive", getter.getName());

        // Verify that a warning has been recorded.
        DummyStatusManager sm = (DummyStatusManager) ((DummyContext) factory.getContext()).getStatusManager();
        boolean warningFound = sm.statuses.stream()
                .anyMatch(s -> s.getMessage().contains("multiple getters"));
        assertTrue("Expected a warning about multiple getters", warningFound);
    }

    @Test
    public void testMultipleSettersKeepsOneAndWarns() {
        BeanDescriptionFactory factory = new BeanDescriptionFactory(new DummyContext());
        BeanDescription bd = factory.create(MultiSetterBean.class);

        Map<String, Method> setters = bd.getPropertyNameToSetter();
        assertEquals(1, setters.size());
        Method setter = setters.get("value");
        assertNotNull(setter);
        // The method name must be “setValue” – we only care that there is a single entry.
        assertEquals("setValue", setter.getName());

        // Check that a warning about multiple setters was emitted.
        DummyStatusManager sm = (DummyStatusManager) ((DummyContext) factory.getContext()).getStatusManager();
        boolean warningFound = sm.statuses.stream()
                .anyMatch(s -> s.getMessage().contains("multiple setters"));
        assertTrue("Expected a warning about multiple setters", warningFound);
    }

    @Test
    public void testMultipleAddersKeepsOneAndWarns() {
        BeanDescriptionFactory factory = new BeanDescriptionFactory(new DummyContext());
        BeanDescription bd = factory.create(MultiAdderBean.class);

        Map<String, Method> adders = bd.getPropertyNameToAdder();
        assertEquals(1, adders.size());
        Method adder = adders.get("child");
        assertNotNull(adder);
        assertEquals("addChild", adder.getName());

        // Verify warning for duplicate adders.
        DummyStatusManager sm = (DummyStatusManager) ((DummyContext) factory.getContext()).getStatusManager();
        boolean warningFound = sm.statuses.stream()
                .anyMatch(s -> s.getMessage().contains("multiple adders"));
        assertTrue("Expected a warning about multiple adders", warningFound);
    }

    @Test
    public void testBridgeMethodsAreIgnored() {
        BeanDescriptionFactory factory = new BeanDescriptionFactory(new DummyContext());
        BeanDescription bd = factory.create(GenericBean.class);

        // The generic bean should expose exactly one getter and one setter.
        Map<String, Method> getters = bd.getPropertyNameToGetter();
        Map<String, Method> setters = bd.getPropertyNameToSetter();

        assertEquals(1, getters.size());
        assertEquals(1, setters.size());

        Method getter = getters.get("value");
        Method setter = setters.get("value");

        assertNotNull(getter);
        assertNotNull(setter);
        // The retained methods must NOT be bridge methods.
        assertFalse("Getter should not be a bridge method", getter.isBridge());
        assertFalse("Setter should not be a bridge method", setter.isBridge());
    }

    @Test
    public void testNullContextDoesNotThrow() {
        // The factory constructor is package‑private; we can still call it from the same
        // package (the test resides in the same package).  Passing a null context must
        // not cause a NullPointerException when creating a BeanDescription.
        BeanDescriptionFactory factory = new BeanDescriptionFactory(null);
        BeanDescription bd = factory.create(SimpleBean.class);
        assertNotNull(bd);
        // The warning mechanism will simply be a no‑op because there is no context.
        assertTrue(bd.getPropertyNameToGetter().containsKey("name"));
    }
}
