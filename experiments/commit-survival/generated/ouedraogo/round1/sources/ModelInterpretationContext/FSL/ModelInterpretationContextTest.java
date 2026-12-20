package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class ModelInterpretationContextTest {

    // -----------------------------------------------------------------
    // Simple stub implementations required for the tests
    // -----------------------------------------------------------------

    /** Minimal {@link Context} implementation used only for the tests. */
    private static class SimpleContext implements Context {

        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private String name = "simple";

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public Object getObject(String key) {
            return objects.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objects.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return properties.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            properties.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(properties);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public long getBirthTime() {
            return 0L;
        }

        @Override
        public Object getConfigurationLock() {
            return new Object();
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
        public void register(ch.qos.logback.core.spi.LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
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
        public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {
            // no‑op
        }

        @Override
        public void setContext(Context context) {
            // not needed for this stub
        }

        @Override
        public Context getContext() {
            return this;
        }

        @Override
        public void addStatus(Status status) {
            statusManager.add(status);
        }

        @Override
        public void addInfo(String msg) {
            statusManager.add(new SimpleStatus(Status.INFO, msg));
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            statusManager.add(new SimpleStatus(Status.INFO, msg, ex));
        }

        @Override
        public void addWarn(String msg) {
            statusManager.add(new SimpleStatus(Status.WARN, msg));
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            statusManager.add(new SimpleStatus(Status.WARN, msg, ex));
        }

        @Override
        public void addError(String msg) {
            statusManager.add(new SimpleStatus(Status.ERROR, msg));
        }

        @Override
        public void addError(String msg, Throwable ex) {
            statusManager.add(new SimpleStatus(Status.ERROR, msg, ex));
        }
    }

    /** Very small {@link StatusManager} that just records statuses. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        public List<Status> getStatuses() {
            return Collections.unmodifiableList(statuses);
        }
    }

    /** Minimal {@link Status} implementation. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;

        SimpleStatus(int level, String message) {
            this(level, message, null);
        }

        SimpleStatus(int level, String message, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return level; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public String getOrigin() { return null; }
        @Override public ch.qos.logback.core.spi.ContextAware getOriginContextAware() { return null; }
    }

    /** A dummy {@link Appender} implementation – only the methods required by the
     *  tests are provided. */
    private static class DummyAppender<E> implements Appender<E>, ContextAware, ch.qos.logback.core.spi.FilterAttachable<E> {
        private String name;
        private Context context;

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public void doAppend(E event) {}
        // LifeCycle methods
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        // FilterAttachable methods (no‑op)
        @Override public void addFilter(ch.qos.logback.core.filter.Filter<E> newFilter) {}
        @Override public void clearAllFilters() {}
        @Override public java.util.List<ch.qos.logback.core.filter.Filter<E>> getCopyOfAttachedFiltersList() { return Collections.emptyList(); }
        @Override public boolean isAttached(ch.qos.logback.core.filter.Filter<E> filter) { return false; }
        @Override public void detachAndStopAllFilters() {}
    }

    // -----------------------------------------------------------------
    // Actual test cases
    // -----------------------------------------------------------------

    @Test
    public void testConstructorInitialisesStacksAndMaps() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        assertNotNull(mic.getObjectStack());
        assertTrue(mic.isObjectStackEmpty());
        assertNotNull(mic.getObjectMap());
        assertTrue(mic.getObjectMap().isEmpty());
        assertNotNull(mic.getProperty("any")); // should delegate to context (null)
    }

    @Test
    public void testCreateAppenderBagsPopulatesObjectMap() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.createAppenderBags();

        Map<String, Object> map = mic.getObjectMap();
        assertTrue(map.containsKey(JoranConstants.APPENDER_BAG));
        assertTrue(map.containsKey(JoranConstants.APPENDER_REF_BAG));

        Object appenderBag = map.get(JoranConstants.APPENDER_BAG);
        Object appenderRefBag = map.get(JoranConstants.APPENDER_REF_BAG);

        assertTrue(appenderBag instanceof Map);
        assertTrue(appenderRefBag instanceof Map);
    }

    @Test
    public void testTopModelGetterAndSetter() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();
        mic.setTopModel(model);
        assertSame(model, mic.getTopModel());
    }

    @Test
    public void testModelStackOperations() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model m1 = new Model();
        Model m2 = new Model();

        assertTrue(mic.isModelStackEmpty());

        mic.pushModel(m1);
        assertFalse(mic.isModelStackEmpty());
        assertSame(m1, mic.peekModel());

        mic.pushModel(m2);
        assertSame(m2, mic.peekModel());

        assertSame(m2, mic.popModel());
        assertSame(m1, mic.peekModel());

        assertSame(m1, mic.popModel());
        assertTrue(mic.isModelStackEmpty());
    }

    @Test
    public void testObjectStackOperations() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        String o1 = "first";
        Integer o2 = 42;

        assertTrue(mic.isObjectStackEmpty());

        mic.pushObject(o1);
        assertFalse(mic.isObjectStackEmpty());
        assertEquals(o1, mic.peekObject());
        assertEquals(o1, mic.getObject(0));

        mic.pushObject(o2);
        assertEquals(o2, mic.peekObject());
        assertEquals(o1, mic.getObject(0));
        assertEquals(o2, mic.getObject(1));

        assertEquals(o2, mic.popObject());
        assertEquals(o1, mic.peekObject());

        assertEquals(o1, mic.popObject());
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testConfiguratorHintGetterSetter() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Object hint = new Object();
        mic.setConfiguratorHint(hint);
        assertSame(hint, mic.getConfiguratorHint());
    }

    @Test
    public void testBeanDescriptionCacheIsCreated() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        assertNotNull(mic.getBeanDescriptionCache());
    }

    @Test
    public void testSubstNormalAndNull() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("myKey", "myValue");
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // normal substitution
        String result = mic.subst("${myKey}");
        assertEquals("myValue", result);

        // null input
        assertNull(mic.subst(null));
    }

    @Test
    public void testAddSubstitutionPropertyAndGetProperty() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // property not yet present – should be delegated to context (null)
        assertNull(mic.getProperty("p1"));

        // add via addSubstitutionProperty (trims spaces)
        mic.addSubstitutionProperty("p1", "  value1  ");
        assertEquals("value1", mic.getProperty("p1"));

        // overwrite existing key
        mic.addSubstitutionProperty("p1", "newValue");
        assertEquals("newValue", mic.getProperty("p1"));

        // null key or value are ignored
        mic.addSubstitutionProperty(null, "x");
        mic.addSubstitutionProperty("x", null);
        // still only one entry
        assertEquals(1, mic.getCopyOfPropertyMap().size());
    }

    @Test
    public void testAddSubstitutionProperties() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        Properties props = new Properties();
        props.setProperty("k1", "v1");
        props.setProperty("k2", "  v2  "); // spaces will be trimmed

        mic.addSubstitutionProperties(props);
        Map<String, String> copy = mic.getCopyOfPropertyMap();

        assertEquals("v1", copy.get("k1"));
        assertEquals("v2", copy.get("k2"));
        assertEquals(2, copy.size());
    }

    @Test
    public void testDefaultNestedComponentRegistryIsAccessible() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefaultNestedComponentRegistry registry = mic.getDefaultNestedComponentRegistry();
        assertNotNull(registry);
        // The registry is empty by default; we just verify that calling a method does not throw.
        assertNull(registry.findDefaultComponentTypeByTag("nonexistent"));
    }

    @Test
    public void testDependencyDefinitionWorkflow() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        Model depender1 = new Model();
        Model depender2 = new Model();

        DependencyDefinition dd1 = new DependencyDefinition(depender1, "A");
        DependencyDefinition dd2 = new DependencyDefinition(depender1, "B");
        DependencyDefinition dd3 = new DependencyDefinition(depender2, "A");

        mic.addDependencyDefinition(dd1);
        mic.addDependencyDefinition(dd2);
        mic.addDependencyDefinition(dd3);

        // verify list is unmodifiable
        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        assertEquals(3, list.size());
        try {
            list.add(dd1);
            fail("Should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // ok
        }

        // getDependeeNamesForModel
        List<String> dependeesForDepender1 = mic.getDependeeNamesForModel(depender1);
        assertThat(dependeesForDepender1, org.hamcrest.Matchers.containsInAnyOrder("A", "B"));

        // hasDependers
        assertTrue(mic.hasDependers("A"));
        assertTrue(mic.hasDependers("B"));
        assertFalse(mic.hasDependers("C"));
    }

    @Test
    public void testHasDependersWithInvalidArgument() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // the method creates an IllegalArgumentException but does not throw it.
        // We only need to ensure no NPE is thrown.
        assertFalse(mic.hasDependers(null));
        assertFalse(mic.hasDependers(""));
        assertFalse(mic.hasDependers("   "));
    }

    @Test
    public void testMarkStartAndIsNamedDependeeStarted() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        String name = "myDependee";

        assertFalse(mic.isNamedDependeeStarted(name));
        mic.markStartOfNamedDependee(name);
        assertTrue(mic.isNamedDependeeStarted(name));
    }

    @Test
    public void testPropertyRetrievalFallsBackToContext() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("ctxKey", "ctxValue");
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // no entry in mic's own map
        assertEquals("ctxValue", mic.getProperty("ctxKey"));
        // now add a mic‑specific property – it should shadow the context one
        mic.addSubstitutionProperty("ctxKey", "micValue");
        assertEquals("micValue", mic.getProperty("ctxKey"));
    }

    @Test
    public void testImportMapBehaviour() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        mic.addImport("List", "java.util.List");
        mic.addImport("Map", "java.util.Map");

        // known stem
        assertEquals("java.util.List", mic.getImport("List"));
        // unknown stem – should return the stem itself
        assertEquals("Set", mic.getImport("Set"));
        // null stem
        assertNull(mic.getImport(null));

        Map<String, String> copy = mic.getImportMapCopy();
        assertEquals(2, copy.size());
        assertEquals("java.util.List", copy.get("List"));
        assertEquals("java.util.Map", copy.get("Map"));
        // ensure the returned map is a copy (modifying it does not affect the original)
        copy.put("New", "value");
        assertNull(mic.getImport("New"));
    }
}
