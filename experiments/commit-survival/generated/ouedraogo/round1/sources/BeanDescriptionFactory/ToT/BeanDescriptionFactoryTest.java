package ch.qos.logback.core.joran.util.beans;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class BeanDescriptionFactoryTest {

    /** Simple stub implementation of {@link Context}. Only the methods required for the test are implemented. */
    private static class StubContext implements Context {
        private final Map<String, Object> objects = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * Subclass of {@link BeanDescriptionFactory} that captures warning messages
     * emitted via {@link ContextAwareBase#addWarn(String)}.
     */
    private static class RecordingBeanDescriptionFactory extends BeanDescriptionFactory {
        private final List<String> warnings = new ArrayList<>();

        RecordingBeanDescriptionFactory(Context context) {
            super(context);
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        List<String> getWarnings() {
            return warnings;
        }
    }

    /** ------------------------------------------------------------
     *  1. Simple bean with one getter, one setter and one adder.
     *  ------------------------------------------------------------ */
    public static class SimpleBean {
        private String name;
        private List<String> items = new ArrayList<>();

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public void addItem(String item) { items.add(item); }
    }

    @Test
    public void testCreateSimpleBean() {
        RecordingBeanDescriptionFactory factory = new RecordingBeanDescriptionFactory(new StubContext());
        BeanDescription bd = factory.create(SimpleBean.class);

        // Verify that maps contain exactly one entry each
        assertEquals(1, bd.getPropertyNameToGetter().size());
        assertEquals(1, bd.getPropertyNameToSetter().size());
        assertEquals(1, bd.getPropertyNameToAdder().size());

        Method getter = bd.getGetter("name");
        Method setter = bd.getSetter("name");
        Method adder = bd.getAdder("item"); // property name derived from "addItem"

        assertNotNull(getter);
        assertNotNull(setter);
        assertNotNull(adder);

        assertEquals("getName", getter.getName());
        assertEquals("setName", setter.getName());
        assertEquals("addItem", adder.getName());

        // No warnings should be emitted for a well‑behaved bean
        assertTrue(factory.getWarnings().isEmpty());
    }

    /** ------------------------------------------------------------
     *  2. Bean with both an "is" getter and a "get" getter for the same property.
     *  The factory should keep the "is" version and emit a warning.
     *  ------------------------------------------------------------ */
    public static class BooleanPropertyBean {
        private boolean active;

        public boolean isActive() { return active; }
        public boolean getActive() { return active; } // duplicate getter
        public void setActive(boolean active) { this.active = active; }
    }

    @Test
    public void testMultipleGettersPrefersIsGetter() {
        RecordingBeanDescriptionFactory factory = new RecordingBeanDescriptionFactory(new StubContext());
        BeanDescription bd = factory.create(BooleanPropertyBean.class);

        // The getter stored must be the "isActive" method
        Method getter = bd.getGetter("active");
        assertNotNull(getter);
        assertEquals("isActive", getter.getName());

        // Exactly one warning about duplicate getters
        List<String> warnings = factory.getWarnings();
        assertEquals(1, warnings.size());
        assertTrue(warnings.get(0).contains("multiple getters"));
        assertTrue(warnings.get(0).contains("active"));
    }

    /** ------------------------------------------------------------
     *  3. Bean with two different setter signatures for the same property.
     *  The later setter should overwrite the first and a warning must be recorded.
     *  ------------------------------------------------------------ */
    public static class DuplicateSetterBean {
        private int value;

        public void setValue(int v) { this.value = v; }
        public void setValue(Integer v) { this.value = v; } // duplicate setter
        public int getValue() { return value; }
    }

    @Test
    public void testMultipleSettersWarning() throws NoSuchMethodException {
        RecordingBeanDescriptionFactory factory = new RecordingBeanDescriptionFactory(new StubContext());
        BeanDescription bd = factory.create(DuplicateSetterBean.class);

        // The stored setter should be the second one (Integer parameter)
        Method setter = bd.getSetter("value");
        assertNotNull(setter);
        assertEquals(Integer.class, setter.getParameterTypes()[0]);

        // Verify warning
        List<String> warnings = factory.getWarnings();
        assertEquals(1, warnings.size());
        assertTrue(warnings.get(0).contains("multiple setters"));
        assertTrue(warnings.get(0).contains("value"));
    }

    /** ------------------------------------------------------------
     *  4. Bean with two adder methods for the same property.
     *  The later adder overwrites the former and a warning is emitted.
     *  ------------------------------------------------------------ */
    public static class DuplicateAdderBean {
        private List<String> items = new ArrayList<>();

        public void addItem(String s) { items.add(s); }
        public void addItem(Object o) { items.add(o.toString()); } // duplicate adder
    }

    @Test
    public void testMultipleAddersWarning() {
        RecordingBeanDescriptionFactory factory = new RecordingBeanDescriptionFactory(new StubContext());
        BeanDescription bd = factory.create(DuplicateAdderBean.class);

        Method adder = bd.getAdder("item");
        assertNotNull(adder);
        // The second adder takes Object, therefore its parameter type is Object
        assertEquals(Object.class, adder.getParameterTypes()[0]);

        List<String> warnings = factory.getWarnings();
        assertEquals(1, warnings.size());
        assertTrue(warnings.get(0).contains("multiple adders"));
        assertTrue(warnings.get(0).contains("item"));
    }

    /** ------------------------------------------------------------
     *  5. Generic class that generates a bridge method. The bridge must be ignored.
     *  ------------------------------------------------------------ */
    public static class GenericBean<T> {
        public T getValue() { return null; }
        public void setValue(T v) {}
    }

    public static class StringBean extends GenericBean<String> {
        // No extra methods – the compiler will generate a bridge for getValue()
    }

    @Test
    public void testBridgeMethodIsIgnored() {
        RecordingBeanDescriptionFactory factory = new RecordingBeanDescriptionFactory(new StubContext());
        BeanDescription bd = factory.create(StringBean.class);

        // Only one getter for property "value" should be present
        Method getter = bd.getGetter("value");
        assertNotNull(getter);
        assertEquals("getValue", getter.getName());

        // No warnings about duplicate getters caused by the bridge method
        assertTrue(factory.getWarnings().isEmpty());
    }

    /** ------------------------------------------------------------
     *  6. Passing a null class should result in a NullPointerException.
     *  ------------------------------------------------------------ */
    @Test(expected = NullPointerException.class)
    public void testCreateWithNullClassThrowsNPE() {
        RecordingBeanDescriptionFactory factory = new RecordingBeanDescriptionFactory(new StubContext());
        factory.create(null);
    }
}
