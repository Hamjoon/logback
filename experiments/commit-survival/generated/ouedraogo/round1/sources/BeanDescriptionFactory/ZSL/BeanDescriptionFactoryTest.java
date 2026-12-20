package ch.qos.logback.core.joran.util.beans;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class BeanDescriptionFactoryTest {

    /**
     * Simple {@link Context} implementation required only to satisfy the
     * {@link BeanDescriptionFactory} constructor.  All methods are either no‑ops
     * or throw {@link UnsupportedOperationException} because the tests never
     * use them.
     */
    private static class DummyContext implements Context {
        @Override public StatusManager getStatusManager() { return new DummyStatusManager(); }
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { throw new UnsupportedOperationException(); }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
        @Override public void register(LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /**
     * Minimal {@link StatusManager} – only the {@code add} method is required.
     */
    private static class DummyStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        // The rest of the API is not needed for the current tests.
    }

    /**
     * Subclass of {@link BeanDescriptionFactory} that captures warning messages
     * emitted via {@code addWarn(String)} so that the tests can assert on them.
     */
    private static class TestableBeanDescriptionFactory extends BeanDescriptionFactory {
        private final List<String> warnings = new ArrayList<>();

        TestableBeanDescriptionFactory() {
            super(new DummyContext());
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        List<String> getWarnings() {
            return warnings;
        }
    }

    /* --------------------------------------------------------------------- */
    /* Helper bean classes used by the individual test cases                */
    /* --------------------------------------------------------------------- */

    public static class SimpleBean {
        private String name;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    public static class BooleanBean {
        private boolean active;

        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
    }

    public static class ListBean {
        private final List<String> items = new ArrayList<>();

        public List<String> getItems() { return items; }
        public void addItem(String item) { items.add(item); }
    }

    public static class DuplicateSetterBean {
        public void setValue(String v) { /* no‑op */ }
        public void setValue(Integer v) { /* no‑op */ }
    }

    public static class DuplicateAdderBean {
        public void addThing(String s) { /* no‑op */ }
        public void addThing(Integer i) { /* no‑op */ }
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetterAndSetterMapping() {
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory();
        BeanDescription bd = factory.create(SimpleBean.class);

        Map<String, Method> getters = bd.getPropertyNameToGetter();
        Map<String, Method> setters = bd.getPropertyNameToSetter();

        assertEquals("Exactly one getter expected", 1, getters.size());
        assertEquals("Exactly one setter expected", 1, setters.size());

        assertTrue("Getter map must contain property 'name'", getters.containsKey("name"));
        assertTrue("Setter map must contain property 'name'", setters.containsKey("name"));

        assertEquals("Getter method name mismatch", "getName", getters.get("name").getName());
        assertEquals("Setter method name mismatch", "setName", setters.get("name").getName());
    }

    @Test
    public void testBooleanGetterIsRecognised() {
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory();
        BeanDescription bd = factory.create(BooleanBean.class);

        Map<String, Method> getters = bd.getPropertyNameToGetter();
        Map<String, Method> setters = bd.getPropertyNameToSetter();

        assertEquals(1, getters.size());
        assertEquals(1, setters.size());

        assertTrue(getters.containsKey("active"));
        assertTrue(setters.containsKey("active"));

        assertEquals("isActive", getters.get("active").getName());
        assertEquals("setActive", setters.get("active").getName());
    }

    @Test
    public void testAdderDetection() {
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory();
        BeanDescription bd = factory.create(ListBean.class);

        Map<String, Method> getters = bd.getPropertyNameToGetter();
        Map<String, Method> adders  = bd.getPropertyNameToAdder();

        assertEquals(1, getters.size());
        assertEquals(1, adders.size());

        assertTrue(getters.containsKey("items"));
        assertTrue(adders.containsKey("item")); // property name derived from "addItem"

        assertEquals("getItems", getters.get("items").getName());
        assertEquals("addItem",  adders.get("item").getName());
    }

    @Test
    public void testDuplicateSetterProducesWarning() {
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory();
        BeanDescription bd = factory.create(DuplicateSetterBean.class);

        // The duplicate detection should have generated exactly one warning.
        List<String> warnings = factory.getWarnings();
        assertEquals("One warning expected for duplicate setters", 1, warnings.size());

        String expectedMessage = String.format(
                "Class '%s' contains multiple setters for the same property '%s'.",
                DuplicateSetterBean.class.getCanonicalName(),
                "value");
        assertEquals(expectedMessage, warnings.get(0));
    }

    @Test
    public void testDuplicateAdderProducesWarning() {
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory();
        BeanDescription bd = factory.create(DuplicateAdderBean.class);

        List<String> warnings = factory.getWarnings();
        assertEquals("One warning expected for duplicate adders", 1, warnings.size());

        String expectedMessage = String.format(
                "Class '%s' contains multiple adders for the same property '%s'.",
                DuplicateAdderBean.class.getCanonicalName(),
                "thing");
        assertEquals(expectedMessage, warnings.get(0));
    }
}
