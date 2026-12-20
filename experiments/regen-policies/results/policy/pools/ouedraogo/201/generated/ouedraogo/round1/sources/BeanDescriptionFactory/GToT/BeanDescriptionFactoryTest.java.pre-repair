package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class BeanDescriptionFactoryTest {

    /* -----------------------------------------------------------
     *  Helper classes used only by the tests
     * ----------------------------------------------------------- */

    /** Minimal {@link Context} implementation – only the methods required
     *  for the factory are implemented.  All other methods return {@code null}
     *  or sensible defaults. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objects = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Simple {@link StatusManager} that records the messages of the
     *  {@link Status} objects it receives.  This is only used when a test
     *  wishes to inspect the messages added via {@code addInfo},
     *  {@code addWarn} or {@code addError}. */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }

        // The remaining API methods are not needed for these tests.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, ch.qos.logback.core.spi.FilterReply filterReply) {}
        @Override public List<Status> getCopyOfStatusList(int maxSize) { return getCopyOfStatusList(); }
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(Status status) {}
        @Override public void addError(Status status) {}
    }

    /** Subclass of {@link BeanDescriptionFactory} that captures calls to
     *  {@code addWarn}.  This allows the tests to verify that the factory
     *  emits the expected warning messages when duplicate accessor methods are
     *  detected. */
    private static class TestableBeanDescriptionFactory extends BeanDescriptionFactory {
        private final List<String> warnings = new ArrayList<>();

        TestableBeanDescriptionFactory(Context context) {
            super(context);
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
            // also forward to the normal implementation so that any internal
            // handling (e.g. status manager) still works.
            super.addWarn(msg);
        }

        List<String> getWarnings() {
            return warnings;
        }
    }

    /* -----------------------------------------------------------
     *  Sample bean classes used in the tests
     * ----------------------------------------------------------- */

    /** Simple bean with a standard getter, setter and adder. */
    public static class SimpleBean {
        private String name;
        private int count;
        private List<String> items = new ArrayList<>();

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getCount() { return count; }
        public void setCount(int count) { this.count = count; }

        public void addItem(String item) { items.add(item); }
    }

    /** Bean that defines two getters for the same logical property
     *  (one using the “is” prefix). */
    public static class DuplicateGetterBean {
        private boolean active;

        public boolean isActive() { return active; }
        public boolean getActive() { return active; } // duplicate for same property
    }

    /** Bean that defines two setters for the same property (different parameter types). */
    public static class DuplicateSetterBean {
        private Integer value;

        public void setValue(Integer v) { this.value = v; }
        public void setValue(int v) { this.value = v; } // duplicate for same property
    }

    /** Bean that defines two adder methods for the same logical property. */
    public static class DuplicateAdderBean {
        private List<String> children = new ArrayList<>();

        public void addChild(String child) { children.add(child); }
        public void addChild(Object child) { children.add(String.valueOf(child)); } // duplicate adder
    }

    /* -----------------------------------------------------------
     *  1.  Public method list (for documentation)
     * ----------------------------------------------------------- *
     *
     *  public BeanDescription create(Class<?> clazz)
     *
     * ----------------------------------------------------------- */

    /* -----------------------------------------------------------
     *  2.  Basic functionality tests
     * ----------------------------------------------------------- */

    @Test
    public void testCreateReturnsBeanDescriptionWithCorrectAccessors() {
        Context ctx = new SimpleContext();
        BeanDescriptionFactory factory = new BeanDescriptionFactory(ctx);
        BeanDescription bd = factory.create(SimpleBean.class);

        assertNotNull("BeanDescription must not be null", bd);
        assertEquals(SimpleBean.class, bd.getClazz());

        Map<String, Method> getters = bd.getPropertyNameToGetter();
        Map<String, Method> setters = bd.getPropertyNameToSetter();
        Map<String, Method> adders = bd.getPropertyNameToAdder();

        // Expected property names according to BeanUtil conventions
        assertTrue("Getter for 'name' should be present", getters.containsKey("name"));
        assertTrue("Getter for 'count' should be present", getters.containsKey("count"));
        assertTrue("Setter for 'name' should be present", setters.containsKey("name"));
        assertTrue("Setter for 'count' should be present", setters.containsKey("count"));
        assertTrue("Adder for 'item' should be present", adders.containsKey("item"));

        // Verify that the stored Method objects actually belong to SimpleBean
        assertEquals("getName", getters.get("name").getName());
        assertEquals("setName", setters.get("name").getName());
        assertEquals("addItem", adders.get("item").getName());
    }

    /* -----------------------------------------------------------
     *  3.  Edge‑case / warning tests
     * ----------------------------------------------------------- */

    @Test
    public void testDuplicateGetterProducesWarningAndKeepsIsGetter() {
        Context ctx = new SimpleContext();
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory(ctx);
        BeanDescription bd = factory.create(DuplicateGetterBean.class);

        // The map should contain only one entry for the property "active"
        Map<String, Method> getters = bd.getPropertyNameToGetter();
        assertEquals(1, getters.size());
        Method getter = getters.get("active");
        assertNotNull(getter);
        // According to the factory logic, the original "isActive" should be kept
        assertEquals("isActive", getter.getName());

        // Verify that a warning was recorded
        List<String> warnings = factory.getWarnings();
        assertEquals(1, warnings.size());
        assertTrue(warnings.get(0).contains("multiple getters for the same property 'active'"));
    }

    @Test
    public void testDuplicateSetterProducesWarning() {
        Context ctx = new SimpleContext();
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory(ctx);
        BeanDescription bd = factory.create(DuplicateSetterBean.class);

        Map<String, Method> setters = bd.getPropertyNameToSetter();
        assertEquals(1, setters.size());
        Method setter = setters.get("value");
        assertNotNull(setter);
        // The last setter encountered wins – in this case it's setValue(int)
        assertEquals("setValue", setter.getName());
        assertEquals(int.class, setter.getParameterTypes()[0]);

        List<String> warnings = factory.getWarnings();
        assertEquals(1, warnings.size());
        assertTrue(warnings.get(0).contains("multiple setters for the same property 'value'"));
    }

    @Test
    public void testDuplicateAdderProducesWarning() {
        Context ctx = new SimpleContext();
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory(ctx);
        BeanDescription bd = factory.create(DuplicateAdderBean.class);

        Map<String, Method> adders = bd.getPropertyNameToAdder();
        assertEquals(1, adders.size());
        Method adder = adders.get("child");
        assertNotNull(adder);
        // The second adder (Object) overwrites the first one
        assertEquals("addChild", adder.getName());
        assertEquals(Object.class, adder.getParameterTypes()[0]);

        List<String> warnings = factory.getWarnings();
        assertEquals(1, warnings.size());
        assertTrue(warnings.get(0).contains("multiple adders for the same property 'child'"));
    }

    /* -----------------------------------------------------------
     *  4.  Additional sanity checks (bridge methods are ignored)
     * ----------------------------------------------------------- */

    /**
     * Generic interface that causes the compiler to generate a bridge method.
     * The bridge method should be ignored by {@link BeanDescriptionFactory#create}.
     */
    public interface GenericInterface<T> {
        T getValue();
        void setValue(T value);
    }

    public static class BridgeMethodBean implements GenericInterface<String> {
        private String value;

        @Override
        public String getValue() { return value; }

        @Override
        public void setValue(String value) { this.value = value; }
    }

    @Test
    public void testBridgeMethodsAreIgnored() {
        Context ctx = new SimpleContext();
        BeanDescriptionFactory factory = new BeanDescriptionFactory(ctx);
        BeanDescription bd = factory.create(BridgeMethodBean.class);

        // The property name derived from the generic getter/setter is "value"
        Map<String, Method> getters = bd.getPropertyNameToGetter();
        Map<String, Method> setters = bd.getPropertyNameToSetter();

        assertEquals(1, getters.size());
        assertEquals(1, setters.size());

        Method getter = getters.get("value");
        Method setter = setters.get("value");
        assertNotNull(getter);
        assertNotNull(setter);
        // The declared methods (not bridge) should be present
        assertEquals("getValue", getter.getName());
        assertEquals("setValue", setter.getName());
    }
}
