package ch.qos.logback.core.joran.util.beans;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class BeanDescriptionFactoryTest {

    /**
     * Minimal {@link Context} implementation required only to satisfy the
     * constructor of {@link BeanDescriptionFactory}.  All methods that are not
     * needed for the tests throw {@link UnsupportedOperationException}.
     */
    private static class DummyContext implements Context {
        @Override public StatusManager getStatusManager() { return new DummyStatusManager(); }
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { throw new UnsupportedOperationException(); }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { throw new UnsupportedOperationException(); }
        @Override public String getName() { throw new UnsupportedOperationException(); }
        @Override public void setName(String name) { throw new UnsupportedOperationException(); }
        @Override public long getBirthTime() { throw new UnsupportedOperationException(); }
        @Override public Object getConfigurationLock() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /**
     * Minimal {@link StatusManager} implementation – it simply stores the
     * {@link Status} objects that are added.  This allows the test to inspect
     * messages that were logged via {@code addWarn}.
     */
    private static class DummyStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public void addInfo(String msg) { /* not needed */ }
        @Override public void addInfo(String msg, Throwable ex) { /* not needed */ }
        @Override public void addWarn(String msg) { /* not needed */ }
        @Override public void addWarn(String msg, Throwable ex) { /* not needed */ }
        @Override public void addError(String msg) { /* not needed */ }
        @Override public void addError(String msg, Throwable ex) { /* not needed */ }
        @Override public void add(Status status, ch.qos.logback.core.spi.ContextAware origin) { add(status); }
        @Override public java.util.List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
    }

    /**
     * Sub‑class of {@link BeanDescriptionFactory} that captures calls to
     * {@code addWarn}.  The captured messages are later examined by the tests.
     */
    private static class TestableBeanDescriptionFactory extends BeanDescriptionFactory {
        private final List<String> warnings = new ArrayList<>();

        TestableBeanDescriptionFactory(Context ctx) {
            super(ctx);
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
            super.addWarn(msg);
        }

        List<String> getWarnings() {
            return warnings;
        }
    }

    // -----------------------------------------------------------------------
    // Helper bean classes used by the tests
    // -----------------------------------------------------------------------

    /** Simple bean with a single getter, setter and adder. */
    public static class SimpleBean {
        private String name;
        private java.util.List<String> items = new java.util.ArrayList<>();

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public void addItem(String item) { items.add(item); }
    }

    /** Bean that deliberately defines duplicate setters and adders for the same property. */
    public static class DuplicateBean {
        // two setters for property "value"
        public void setValue(String v) { /* ... */ }
        public void setValue(Integer v) { /* ... */ }

        // two adders for property "item"
        public void addItem(String i) { /* ... */ }
        public void addItem(Object i) { /* ... */ }

        // a normal getter to keep the bean valid
        public String getValue() { return "dummy"; }
    }

    /** Bean that contains a boolean “is” getter together with a regular getter for the same property. */
    public static class BooleanGetterBean {
        private boolean active;

        public boolean isActive() { return active; }
        public Boolean getActive() { return active; }   // duplicate getter for property “active”

        public void setActive(boolean active) { this.active = active; }
    }

    // -----------------------------------------------------------------------
    // Test cases
    // -----------------------------------------------------------------------

    @Test
    public void testSimpleBeanDescription() {
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory(new DummyContext());
        BeanDescription bd = factory.create(SimpleBean.class);

        // class reference
        assertEquals(SimpleBean.class, bd.getClazz());

        // getters
        Map<String, Method> getters = bd.getPropertyNameToGetter();
        assertEquals(1, getters.size());
        Method getter = getters.get("name");
        assertNotNull(getter);
        assertEquals("getName", getter.getName());
        assertSame(getter, bd.getGetter("name"));

        // setters
        Map<String, Method> setters = bd.getPropertyNameToSetter();
        assertEquals(1, setters.size());
        Method setter = setters.get("name");
        assertNotNull(setter);
        assertEquals("setName", setter.getName());
        assertSame(setter, bd.getSetter("name"));

        // adders
        Map<String, Method> adders = bd.getPropertyNameToAdder();
        assertEquals(1, adders.size());
        Method adder = adders.get("item");
        assertNotNull(adder);
        assertEquals("addItem", adder.getName());
        assertSame(adder, bd.getAdder("item"));

        // no warnings should have been emitted
        assertTrue(factory.getWarnings().isEmpty());
    }

    @Test
    public void testDuplicateSettersAndAddersProduceWarnings() {
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory(new DummyContext());
        BeanDescription bd = factory.create(DuplicateBean.class);

        // there should be exactly one entry per property, the last encountered method wins
        Map<String, Method> setters = bd.getPropertyNameToSetter();
        assertEquals(1, setters.size());
        Method setter = setters.get("value");
        assertNotNull(setter);
        // The method that ends up in the map is the one that was put last during iteration.
        // Because the order of Class.getMethods() is deterministic for the JDK (alphabetical),
        // we can assert that the setter with the Integer parameter is the one kept.
        assertEquals("setValue", setter.getName());
        assertEquals(Integer.class, setter.getParameterTypes()[0]);

        Map<String, Method> adders = bd.getPropertyNameToAdder();
        assertEquals(1, adders.size());
        Method adder = adders.get("item");
        assertNotNull(adder);
        // The adder that takes Object is expected to be the last one.
        assertEquals("addItem", adder.getName());
        assertEquals(Object.class, adder.getParameterTypes()[0]);

        // Two warnings: one for duplicate setters, one for duplicate adders
        List<String> warnings = factory.getWarnings();
        assertEquals(2, warnings.size());
        assertTrue(warnings.stream().anyMatch(m -> m.contains("multiple setters for the same property 'value'")));
        assertTrue(warnings.stream().anyMatch(m -> m.contains("multiple adders for the same property 'item'")));
    }

    @Test
    public void testBooleanIsGetterIsPreferredOverRegularGetter() {
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory(new DummyContext());
        BeanDescription bd = factory.create(BooleanGetterBean.class);

        Map<String, Method> getters = bd.getPropertyNameToGetter();
        assertEquals(1, getters.size());

        Method getter = getters.get("active");
        assertNotNull(getter);
        // According to BeanDescriptionFactory logic, if an "is" getter exists together with a "get"
        // getter, the "is" version should win.
        assertEquals("isActive", getter.getName());

        // No warning about duplicate getters should be emitted because the factory resolves the conflict silently.
        assertTrue(factory.getWarnings().isEmpty());
    }

    @Test
    public void testNullContextDoesNotBreakFactory() {
        // The factory accepts a null context – it simply stores a null reference.
        // No status manager is needed for this test.
        BeanDescriptionFactory factory = new BeanDescriptionFactory(null);
        BeanDescription bd = factory.create(SimpleBean.class);
        assertNotNull(bd);
        // Verify that a normal bean is still described correctly.
        assertEquals("getName", bd.getGetter("name").getName());
    }
}
