package ch.qos.logback.core.joran.util.beans;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BeanDescriptionFactoryTest {

    /** -----------------------------------------------------------------------
     *  Minimal stub implementations of Logback interfaces required for the tests.
     *  ----------------------------------------------------------------------- */
    private static class DummyStatus implements Status {
        private final String message;

        DummyStatus(String message) {
            this.message = message;
        }

        @Override public String getMessage() { return message; }
        @Override public int getLevel() { return 0; }
        @Override public long getTimestamp() { return 0L; }
        @Override public Throwable getThrowable() { return null; }
        @Override public void setThrowable(Throwable t) {}
        @Override public void addThrowable(Throwable t) {}
        @Override public List<Throwable> getThrowableList() { return Collections.emptyList(); }
        @Override public void setOrigin(Object origin) {}
        @Override public Object getOrigin() { return null; }
        @Override public void setDate(long date) {}
        @Override public long getDate() { return 0L; }
        @Override public void setLevel(int level) {}
        @Override public void setTimeStamp(long timeStamp) {}
        @Override public long getTimeStamp() { return 0L; }
        @Override public void setMessage(String message) {}
    }

    private static class DummyStatusManager implements StatusManager {
        private final List<String> warnings = new ArrayList<>();

        @Override public void add(Status status) { /* no‑op */ }

        @Override public void addInfo(Status status) { /* no‑op */ }

        @Override public void addInfo(String msg) { /* no‑op */ }

        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }

        @Override public void addWarn(Status status) { /* no‑op */ }

        @Override public void addWarn(String msg) { warnings.add(msg); }

        @Override public void addWarn(String msg, Throwable ex) { warnings.add(msg); }

        @Override public void addError(Status status) { /* no‑op */ }

        @Override public void addError(String msg) { /* no‑op */ }

        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }

        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }

        @Override public List<Status> getCopyOfStatusList(int level) { return Collections.emptyList(); }

        @Override public int getLevel() { return 0; }

        @Override public void setLevel(int level) { }

        public List<String> getWarnings() {
            return warnings;
        }
    }

    private static class DummyContext implements Context {
        private final DummyStatusManager statusManager = new DummyStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return null; }

        @Override public void putObject(String key, Object value) { }

        @Override public String getProperty(String key) { return null; }

        @Override public void putProperty(String key, String value) { }

        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }

        @Override public String getName() { return "dummy"; }

        @Override public void setName(String name) { }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }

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

    /** -----------------------------------------------------------------------
     *  A testable subclass that records every warning emitted by the factory.
     *  ----------------------------------------------------------------------- */
    private static class TestableBeanDescriptionFactory extends BeanDescriptionFactory {
        private final List<String> warnings = new ArrayList<>();

        TestableBeanDescriptionFactory(Context context) {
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

    /** -----------------------------------------------------------------------
     *  Helper bean classes used in the various test cases.
     *  ----------------------------------------------------------------------- */

    /** Simple bean with a getter, a setter and an adder. */
    public static class SimpleBean {
        private String name;
        private final List<String> items = new ArrayList<>();

        public String getName() { return name; }

        public void setName(String name) { this.name = name; }

        public void addItem(String item) { items.add(item); }

        public List<String> getItems() { return items; }
    }

    /** Bean that defines both an "is" and a "get" getter for the same property. */
    public static class BooleanBean {
        private boolean active;

        public boolean isActive() { return active; }

        public boolean getActive() { return active; }

        public void setActive(boolean active) { this.active = active; }
    }

    /** Bean that deliberately defines two setters for the same logical property. */
    public static class DuplicateSetterBean {
        private String value;

        public void setValue(String value) { this.value = value; }

        // second setter with a different parameter type
        public void setValue(Integer value) { this.value = value == null ? null : value.toString(); }

        public String getValue() { return value; }
    }

    /** Bean that deliberately defines two adders for the same logical property. */
    public static class DuplicateAdderBean {
        private final List<String> elements = new ArrayList<>();

        public void addElement(String e) { elements.add(e); }

        public void addElement(Integer i) { elements.add(i.toString()); }

        public List<String> getElements() { return elements; }
    }

    /** Superclass with a getter returning Object (covariant return example). */
    public static class SuperBean {
        public Object getObject() { return new Object(); }
    }

    /** Subclass that overrides the getter with a covariant return type (String). */
    public static class SubBean extends SuperBean {
        @Override
        public String getObject() { return "covariant"; }
    }

    /** -----------------------------------------------------------------------
     *  Test 1 – typical usage: a bean with a single getter, setter and adder.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testCreateSimpleBean() {
        DummyContext ctx = new DummyContext();
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory(ctx);

        BeanDescription bd = factory.create(SimpleBean.class);

        // Verify class reference
        assertEquals(SimpleBean.class, bd.getClazz());

        // Verify getter map
        Method getter = bd.getGetter("name");
        assertNotNull(getter);
        assertEquals("getName", getter.getName());

        // Verify setter map
        Method setter = bd.getSetter("name");
        assertNotNull(setter);
        assertEquals("setName", setter.getName());

        // Verify adder map
        Method adder = bd.getAdder("item");
        assertNotNull(adder);
        assertEquals("addItem", adder.getName());

        // No warnings expected
        assertTrue(factory.getWarnings().isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  Test 2 – multiple getters for the same property: "is" getter should win.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testMultipleGettersPreferIsGetter() {
        DummyContext ctx = new DummyContext();
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory(ctx);

        BeanDescription bd = factory.create(BooleanBean.class);

        Method getter = bd.getGetter("active");
        assertNotNull(getter);
        // The "isActive" method must be the one stored
        assertEquals("isActive", getter.getName());

        // Exactly one warning about duplicate getters
        List<String> warnings = factory.getWarnings();
        assertThat(warnings, hasSize(1));
        assertThat(warnings.get(0), containsString("multiple getters"));
        assertThat(warnings.get(0), containsString("BooleanBean"));
    }

    /** -----------------------------------------------------------------------
     *  Test 3 – duplicate setters produce a warning and the later setter wins.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testDuplicateSettersWarning() {
        DummyContext ctx = new DummyContext();
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory(ctx);

        BeanDescription bd = factory.create(DuplicateSetterBean.class);

        Method setter = bd.getSetter("value");
        assertNotNull(setter);
        // The second setter (Integer) should overwrite the first one (String)
        assertEquals("setValue", setter.getName());
        assertEquals(Integer.class, setter.getParameterTypes()[0]);

        List<String> warnings = factory.getWarnings();
        assertThat(warnings, hasSize(1));
        assertThat(warnings.get(0), containsString("multiple setters"));
        assertThat(warnings.get(0), containsString("DuplicateSetterBean"));
    }

    /** -----------------------------------------------------------------------
     *  Test 4 – duplicate adders produce a warning and the later adder wins.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testDuplicateAddersWarning() {
        DummyContext ctx = new DummyContext();
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory(ctx);

        BeanDescription bd = factory.create(DuplicateAdderBean.class);

        Method adder = bd.getAdder("element");
        assertNotNull(adder);
        // The second adder (Integer) should be stored
        assertEquals("addElement", adder.getName());
        assertEquals(Integer.class, adder.getParameterTypes()[0]);

        List<String> warnings = factory.getWarnings();
        assertThat(warnings, hasSize(1));
        assertThat(warnings.get(0), containsString("multiple adders"));
        assertThat(warnings.get(0), containsString("DuplicateAdderBean"));
    }

    /** -----------------------------------------------------------------------
     *  Test 5 – bridge methods (generated for covariant returns) are ignored.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testBridgeMethodIsIgnored() {
        DummyContext ctx = new DummyContext();
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory(ctx);

        BeanDescription bd = factory.create(SubBean.class);

        // The property name derived from "getObject" is "object"
        Method getter = bd.getGetter("object");
        assertNotNull(getter);
        // The method we keep must be the overriding one (return type String)
        assertEquals("getObject", getter.getName());
        assertEquals(String.class, getter.getReturnType());

        // No warnings – bridge method should have been filtered out silently
        assertTrue(factory.getWarnings().isEmpty());
    }
}
