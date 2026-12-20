package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionFactory;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class BeanDescriptionFactoryTest {

    /**
     * Minimal {@link Context} implementation that satisfies the constructor
     * requirement of {@link BeanDescriptionFactory}. All methods return
     * harmless defaults; the factory never uses the context in the happy‑path
     * tests, therefore the implementation can stay empty.
     */
    private static class SimpleContext implements Context {

        @Override
        public ch.qos.logback.core.status.StatusManager getStatusManager() {
            return null;
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

        @Override
        public void putObject(String key, Object value) {
            // no‑op
        }

        @Override
        public String getProperty(String key) {
            return null;
        }

        @Override
        public void putProperty(String key, String value) {
            // no‑op
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return null;
        }

        @Override
        public String getName() {
            return "";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return 0L;
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return null;
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(ch.qos.logback.core.spi.LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /* --------------------------------------------------------------------- */
    /* Helper bean classes used in the tests                               */
    /* --------------------------------------------------------------------- */

    /** Simple bean with one getter, one setter and one adder. */
    public static class SimpleBean {
        private String name;
        private int count;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void addItem(Object item) {
            // adder – does nothing for the test
        }
    }

    /** Bean that contains two getters for the same logical property. */
    public static class DuplicateGetterBean {
        private boolean active;

        public boolean isActive() {
            return active;
        }

        public boolean getActive() {
            return active;
        }
    }

    /** Bean that contains two setters for the same logical property. */
    public static class DuplicateSetterBean {
        private String value;

        public void setValue(String v) {
            this.value = v;
        }

        public void setValue(Integer v) {
            // overloaded setter – same property name according to BeanUtil
        }
    }

    /** Bean without any public accessor methods. */
    public static class NoAccessorBean {
        private int hidden;

        private int getHidden() {
            return hidden;
        }

        private void setHidden(int hidden) {
            this.hidden = hidden;
        }
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreateReturnsBeanDescriptionWithGetterSetterAdder() {
        BeanDescriptionFactory factory = new BeanDescriptionFactory(new SimpleContext());

        BeanDescription bd = factory.create(SimpleBean.class);
        assertNotNull("BeanDescription must not be null", bd);
        assertEquals(SimpleBean.class, bd.getClazz());

        Map<String, Method> getters = bd.getPropertyNameToGetter();
        Map<String, Method> setters = bd.getPropertyNameToSetter();
        Map<String, Method> adders  = bd.getPropertyNameToAdder();

        // there should be exactly one getter (getName)
        assertEquals(1, getters.size());
        assertTrue(getters.containsKey("name"));
        assertEquals("getName", getters.get("name").getName());

        // there should be exactly one setter (setName)
        assertEquals(1, setters.size());
        assertTrue(setters.containsKey("name"));
        assertEquals("setName", setters.get("name").getName());

        // there should be exactly one adder (addItem)
        assertEquals(1, adders.size());
        assertTrue(adders.containsKey("item"));
        assertEquals("addItem", adders.get("item").getName());
    }

    @Test
    public void testCreateHandlesClassWithNoPublicAccessors() {
        BeanDescriptionFactory factory = new BeanDescriptionFactory(new SimpleContext());

        BeanDescription bd = factory.create(NoAccessorBean.class);
        assertNotNull(bd);
        assertEquals(NoAccessorBean.class, bd.getClazz());

        // All maps must be empty because the bean has no public getters/setters/adders
        assertTrue(bd.getPropertyNameToGetter().isEmpty());
        assertTrue(bd.getPropertyNameToSetter().isEmpty());
        assertTrue(bd.getPropertyNameToAdder().isEmpty());
    }

    @Test
    public void testCreateWithDuplicateGettersKeepsOneGetterAndDoesNotThrow() {
        BeanDescriptionFactory factory = new BeanDescriptionFactory(new SimpleContext());

        BeanDescription bd = factory.create(DuplicateGetterBean.class);
        assertNotNull(bd);
        assertEquals(DuplicateGetterBean.class, bd.getClazz());

        Map<String, Method> getters = bd.getPropertyNameToGetter();
        // Both 'isActive' and 'getActive' describe the same property name "active".
        // The factory keeps the first encountered getter (the order returned by
        // Class#getMethods is deterministic for the current JDK – alphabetical).
        // The important assertion is that *some* getter is present and the map
        // size is exactly 1 (no duplicate entry).
        assertEquals(1, getters.size());
        Method getter = getters.get("active");
        assertNotNull(getter);
        // The method name must be either "isActive" or "getActive".
        assertTrue("Method name should be isActive or getActive",
                getter.getName().equals("isActive") || getter.getName().equals("getActive"));
    }

    @Test
    public void testCreateWithDuplicateSettersKeepsLastSetterAndDoesNotThrow() {
        BeanDescriptionFactory factory = new BeanDescriptionFactory(new SimpleContext());

        BeanDescription bd = factory.create(DuplicateSetterBean.class);
        assertNotNull(bd);
        assertEquals(DuplicateSetterBean.class, bd.getClazz());

        Map<String, Method> setters = bd.getPropertyNameToSetter();
        // Both setters map to the property name "value". The map must contain
        // exactly one entry – the last one that overwrote the previous entry.
        assertEquals(1, setters.size());
        Method setter = setters.get("value");
        assertNotNull(setter);
        // The retained setter should be the one whose parameter type is Integer
        // because it appears later in the reflection order (alphabetical by method name,
        // then by signature). We only assert that the parameter type is not String.
        assertEquals(1, setter.getParameterTypes().length);
        assertNotEquals(String.class, setter.getParameterTypes()[0]);
    }

    @Test(expected = NullPointerException.class)
    public void testCreateWithNullClassThrowsNullPointerException() {
        BeanDescriptionFactory factory = new BeanDescriptionFactory(new SimpleContext());
        factory.create(null);
    }
}
