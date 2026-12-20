package ch.qos.logback.core.joran.util.beans;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BeanDescriptionFactoryTest {

    /* -------------------------------------------------------------
     * Helper classes – minimal implementations of the library interfaces
     * ------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – all operations are no‑ops
     *  except those required by {@link ContextAwareBase}. */
    private static class DummyContext implements Context {

        @Override public StatusManager getStatusManager() { return new DummyStatusManager(); }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    /** Minimal {@link StatusManager} – records added {@link Status} messages. */
    private static class DummyStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        // The remaining methods of the real interface are not needed for the tests.
        @Override public List<Status> getCopyOfStatusList() { return Collections.unmodifiableList(statuses); }
        @Override public int getCount() { return statuses.size(); }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public void add(Status status, int i) { statuses.add(status); }
        @Override public void add(Status status, long timestamp) { statuses.add(status); }
    }

    /** Subclass of {@link BeanDescriptionFactory} that records all warning messages. */
    private static class TestBeanDescriptionFactory extends BeanDescriptionFactory {
        private final List<String> warnings = new ArrayList<>();

        TestBeanDescriptionFactory(Context context) {
            super(context);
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

    /* -------------------------------------------------------------
     * Test fixtures – classes with various bean‑like signatures
     * ------------------------------------------------------------- */

    /** Simple bean with a getter, setter, adder and a boolean “is” getter. */
    public static class SimpleBean {
        private int foo;
        private boolean active;

        public int getFoo() { return foo; }
        public void setFoo(int foo) { this.foo = foo; }
        public void addBar(String bar) { /* no‑op */ }
        public boolean isActive() { return active; }
    }

    /** Bean exposing two getters for the same logical property (“ready”). */
    public static class MultiGetterBean {
        public boolean isReady() { return true; }
        public boolean getReady() { return true; }
    }

    /** Bean exposing two overloaded setters for the same logical property (“value”). */
    public static class MultiSetterBean {
        public void setValue(String v) { }
        public void setValue(Integer v) { }
    }

    /** Generic bean – compiler creates bridge methods that must be ignored. */
    public static class GenericBean<T> {
        private T item;
        public T getItem() { return item; }
        public void setItem(T item) { this.item = item; }
    }

    /** Bean without any public getters, setters or adders. */
    public static class EmptyBean { }

    /* -------------------------------------------------------------
     * Actual test cases
     * ------------------------------------------------------------- */

    @Test
    public void testCreateDetectsAllKindsOfProperties() {
        TestBeanDescriptionFactory factory = new TestBeanDescriptionFactory(new DummyContext());
        BeanDescription desc = factory.create(SimpleBean.class);

        // getters
        Method fooGetter = desc.getGetter("foo");
        assertNotNull("Getter for 'foo' should be detected", fooGetter);
        assertEquals("getFoo", fooGetter.getName());

        Method activeGetter = desc.getGetter("active");
        assertNotNull("Boolean 'is' getter for 'active' should be detected", activeGetter);
        assertEquals("isActive", activeGetter.getName());

        // setters
        Method fooSetter = desc.getSetter("foo");
        assertNotNull("Setter for 'foo' should be detected", fooSetter);
        assertEquals("setFoo", fooSetter.getName());

        // adders
        Method barAdder = desc.getAdder("bar");
        assertNotNull("Adder for 'bar' should be detected", barAdder);
        assertEquals("addBar", barAdder.getName());

        // no warnings expected
        assertTrue("No warnings should be emitted for a well‑formed bean", factory.getWarnings().isEmpty());
    }

    @Test
    public void testMultipleGettersProduceWarningAndPreferIsGetter() {
        TestBeanDescriptionFactory factory = new TestBeanDescriptionFactory(new DummyContext());
        BeanDescription desc = factory.create(MultiGetterBean.class);

        List<String> warnings = factory.getWarnings();
        assertThat("Exactly one warning about multiple getters is expected",
                warnings, hasSize(1));
        assertThat(warnings.get(0),
                containsString("multiple getters for the same property 'ready'"));

        // The getter stored must be the one that starts with “is”
        Method getter = desc.getGetter("ready");
        assertNotNull(getter);
        assertEquals("isReady", getter.getName());
    }

    @Test
    public void testMultipleSettersProduceWarning() {
        TestBeanDescriptionFactory factory = new TestBeanDescriptionFactory(new DummyContext());
        BeanDescription desc = factory.create(MultiSetterBean.class);

        List<String> warnings = factory.getWarnings();
        assertThat("Exactly one warning about multiple setters is expected",
                warnings, hasSize(1));
        assertThat(warnings.get(0),
                containsString("multiple setters for the same property 'value'"));

        // The last setter wins (as per HashMap.put semantics)
        Method setter = desc.getSetter("value");
        assertNotNull(setter);
        // The method name is still "setValue" – we cannot distinguish overloads via name only
        assertEquals("setValue", setter.getName());
    }

    @Test
    public void testBridgeMethodsAreIgnored() {
        TestBeanDescriptionFactory factory = new TestBeanDescriptionFactory(new DummyContext());
        BeanDescription desc = factory.create(GenericBean.class);

        // The class is generic; the compiler creates bridge methods.
        // We expect exactly one getter and one setter for property "item".
        Map<String, Method> getters = desc.getPropertyNameToGetter();
        Map<String, Method> setters = desc.getPropertyNameToSetter();

        assertThat("Exactly one getter should be present", getters.keySet(), containsInAnyOrder("item"));
        assertThat("Exactly one setter should be present", setters.keySet(), containsInAnyOrder("item"));

        // Ensure the method objects correspond to the non‑bridge declarations
        Method getter = getters.get("item");
        assertFalse("Getter must not be a bridge method", getter.isBridge());

        Method setter = setters.get("item");
        assertFalse("Setter must not be a bridge method", setter.isBridge());

        // No warnings expected
        assertTrue("No warnings should be emitted for bridge‑method handling", factory.getWarnings().isEmpty());
    }

    @Test
    public void testEmptyClassYieldsEmptyDescription() {
        TestBeanDescriptionFactory factory = new TestBeanDescriptionFactory(new DummyContext());
        BeanDescription desc = factory.create(EmptyBean.class);

        assertTrue("Getter map should be empty", desc.getPropertyNameToGetter().isEmpty());
        assertTrue("Setter map should be empty", desc.getPropertyNameToSetter().isEmpty());
        assertTrue("Adder map should be empty", desc.getPropertyNameToAdder().isEmpty());
        assertTrue("No warnings should be emitted for a class without properties", factory.getWarnings().isEmpty());
    }
}
