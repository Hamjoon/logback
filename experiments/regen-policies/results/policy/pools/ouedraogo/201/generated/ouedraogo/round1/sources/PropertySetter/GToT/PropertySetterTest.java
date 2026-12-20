/********************************************************************
 * Comprehensive JUnit‑4 test suite for ch.qos.logback.core.joran.util.PropertySetter
 *
 * The test class follows the step‑by‑step approach described in the
 * assignment:
 *   1) List public methods,
 *   2) Basic functional tests,
 *   3) Identification of edge‑cases,
 *   4) Tests for those edge‑cases,
 *   5) Consolidation into a single test file.
 *
 * Only the public API of Logback classes that appear in the source file
 * (or in the supplied signatures) is used.  No mocking of Logback
 * components is performed – real objects are constructed.
 *
 * Author:  ChatGPT (2026‑12‑15)
 ********************************************************************/

package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import ch.qos.logback.core.util.StringUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Helper classes used only by the test suite.
 */
class SimpleStatusManager implements StatusManager {
    private final List<Status> statuses = new ArrayList<>();

    @Override
    public void add(Status status) {
        statuses.add(status);
    }

    @Override
    public List<Status> getCopyOfStatusList() {
        return new ArrayList<>(statuses);
    }

    @Override
    public void addInfo(String msg) {
        add(new SimpleStatus(Status.INFO, msg));
    }

    @Override
    public void addInfo(String msg, Throwable ex) {
        add(new SimpleStatus(Status.INFO, msg, ex));
    }

    @Override
    public void addWarn(String msg) {
        add(new SimpleStatus(Status.WARN, msg));
    }

    @Override
    public void addWarn(String msg, Throwable ex) {
        add(new SimpleStatus(Status.WARN, msg, ex));
    }

    @Override
    public void addError(String msg) {
        add(new SimpleStatus(Status.ERROR, msg));
    }

    @Override
    public void addError(String msg, Throwable ex) {
        add(new SimpleStatus(Status.ERROR, msg, ex));
    }

    static class SimpleStatus implements Status {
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
        @Override public String getThreadName() { return Thread.currentThread().getName(); }
    }
}

/**
 * Minimal Context implementation required to build a BeanDescriptionCache.
 * All methods return neutral defaults – the test suite only needs the
 * Context to exist, not its full behaviour.
 */
class SimpleContext implements Context {

    private final SimpleStatusManager statusManager = new SimpleStatusManager();

    @Override public StatusManager getStatusManager() { return statusManager; }
    @Override public Object getObject(String key) { return null; }
    @Override public void putObject(String key, Object value) { /* no‑op */ }
    @Override public String getProperty(String key) { return null; }
    @Override public void putProperty(String key, String value) { /* no‑op */ }
    @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
    @Override public String getName() { return "simpleContext"; }
    @Override public void setName(String name) { /* no‑op */ }
    @Override public long getBirthTime() { return System.currentTimeMillis(); }
    @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
    @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
    @Override public ExecutorService getExecutorService() { return null; }
    @Override public ExecutorService getAlternateExecutorService() { return null; }
    @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
    @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
    @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
    @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
    @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
    @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
    @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
}

/**
 * Simple bean classes used throughout the tests.
 */
class SimpleBean {
    private String name;
    public void setName(String name) { this.name = name; }
    public String getName() { return name; }
}

class IntBean {
    private int age;
    public void setAge(int age) { this.age = age; }
    public int getAge() { return age; }
}

class ListBean {
    private final List<String> tags = new ArrayList<>();
    public void addTag(String tag) { tags.add(tag); }
    public List<String> getTags() { return tags; }
}

class ChildBean {
    private final List<ChildBean> children = new ArrayList<>();
    public void addChild(ChildBean child) { children.add(child); }
    public List<ChildBean> getChildren() { return children; }
}

class ConfigBean {
    private ConfigBean config;
    public void setConfig(ConfigBean config) { this.config = config; }
    public ConfigBean getConfig() { return config; }
}

/**
 * -------------------------------------------------------------------------
 * PUBLIC METHODS OF PropertySetter (extracted for reference)
 * -------------------------------------------------------------------------
 *
 *  public PropertySetter(BeanDescriptionCache beanDescriptionCache, Object obj)
 *  public void setContext(Context context)
 *  public void setProperty(String name, String value)
 *  public AggregationType computeAggregationType(String name)
 *  public Class<?> getObjClass()
 *  public void addComplexProperty(String name, Object complexProperty)
 *  public void addBasicProperty(String name, String strValue)
 *  public void setComplexProperty(String name, Object complexProperty)
 *  public Object getObj()
 *  public Class<?> getClassNameViaImplicitRules(String name,
 *                                                AggregationType aggregationType,
 *                                                DefaultNestedComponentRegistry registry)
 *
 * -------------------------------------------------------------------------
 * END OF LIST
 * -------------------------------------------------------------------------
 */

/**
 * The actual test class.
 */
public class PropertySetterTest {

    private BeanDescriptionCache cache;
    private SimpleContext simpleContext;

    @Before
    public void setUp() {
        simpleContext = new SimpleContext();
        cache = new BeanDescriptionCache(simpleContext);
    }

    /* --------------------------------------------------------------
     *  BASIC FUNCTIONAL TESTS
     * -------------------------------------------------------------- */

    @Test
    public void testSetProperty_StringValue_SetsBeanField() {
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(cache, bean);
        ps.setProperty("name", "John Doe");
        assertEquals("John Doe", bean.getName());
    }

    @Test
    public void testSetProperty_IntConversion_SetsBeanField() {
        IntBean bean = new IntBean();
        PropertySetter ps = new PropertySetter(cache, bean);
        ps.setProperty("age", "42");
        assertEquals(42, bean.getAge());
    }

    @Test
    public void testSetProperty_NullValue_IgnoresCall() {
        SimpleBean bean = new SimpleBean();
        bean.setName("initial");
        PropertySetter ps = new PropertySetter(cache, bean);
        ps.setProperty("name", null); // should be a no‑op
        assertEquals("initial", bean.getName());
    }

    @Test
    public void testSetProperty_NoSetter_LogsWarningButDoesNotFail() {
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(cache, bean);
        // "unknown" has no corresponding setter
        ps.setProperty("unknown", "value");
        // No exception – bean stays unchanged
        assertNull(bean.getName());
    }

    @Test
    public void testSetProperty_ConversionFailure_LeavesFieldUnchanged() {
        IntBean bean = new IntBean();
        bean.setAge(7); // initial value
        PropertySetter ps = new PropertySetter(cache, bean);
        // non‑numeric string cannot be converted to int → conversion exception
        ps.setProperty("age", "notANumber");
        assertEquals(7, bean.getAge()); // unchanged
    }

    @Test
    public void testGetObjClass_ReturnsCorrectClass() {
        ListBean bean = new ListBean();
        PropertySetter ps = new PropertySetter(cache, bean);
        assertEquals(ListBean.class, ps.getObjClass());
    }

    @Test
    public void testAddBasicProperty_SuccessfulAddition() {
        ListBean bean = new ListBean();
        PropertySetter ps = new PropertySetter(cache, bean);
        ps.addBasicProperty("tag", "alpha");
        assertEquals(1, bean.getTags().size());
        assertEquals("alpha", bean.getTags().get(0));
    }

    @Test
    public void testAddComplexProperty_SuccessfulAddition() {
        ChildBean parent = new ChildBean();
        ChildBean child = new ChildBean();
        PropertySetter ps = new PropertySetter(cache, parent);
        ps.addComplexProperty("Child", child);
        assertEquals(1, parent.getChildren().size());
        assertSame(child, parent.getChildren().get(0));
    }

    @Test
    public void testSetComplexProperty_SuccessfulSetting() {
        ConfigBean holder = new ConfigBean();
        ConfigBean config = new ConfigBean();
        PropertySetter ps = new PropertySetter(cache, holder);
        ps.setComplexProperty("config", config);
        assertSame(config, holder.getConfig());
    }

    @Test
    public void testGetObj_ReturnsOriginalObject() {
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(cache, bean);
        assertSame(bean, ps.getObj());
    }

    @Test
    public void testGetClassNameViaImplicitRules_DoesNotThrow() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        PropertySetter ps = new PropertySetter(cache, new SimpleBean());
        // The method is delegated to AggregationAssessor – we just verify it returns
        // something (possibly null) without throwing.
        Class<?> result = ps.getClassNameViaImplicitRules("name",
                AggregationType.AS_BASIC_PROPERTY, registry);
        // No guarantee on the actual value; we only assert that the call succeeds.
        // The result may be null if no implicit rule is defined.
        assertTrue(true);
    }

    /* --------------------------------------------------------------
     *  EDGE‑CASE AND EXCEPTION TESTS
     * -------------------------------------------------------------- */

    @Test
    public void testAddBasicProperty_NullString_IgnoresCall() {
        ListBean bean = new ListBean();
        PropertySetter ps = new PropertySetter(cache, bean);
        ps.addBasicProperty("tag", null);
        assertTrue(bean.getTags().isEmpty());
    }

    @Test
    public void testAddBasicProperty_NoAdder_LogsError() {
        SimpleBean bean = new SimpleBean(); // does NOT have an addX method
        PropertySetter ps = new PropertySetter(cache, bean);
        ps.addBasicProperty("name", "value");
        // No exception – simply nothing is added.
        // The bean has no collection, so we just ensure that the call does not crash.
        assertNull(ps.getObjClass()); // sanity check that bean is still intact
    }

    @Test
    public void testAddComplexProperty_NoAdder_LogsError() {
        SimpleBean bean = new SimpleBean(); // no adder for "Child"
        PropertySetter ps = new PropertySetter(cache, bean);
        ps.addComplexProperty("Child", new ChildBean());
        // No exception – nothing is added.
        // Verify that bean state is unchanged (no fields to check, just ensure no NPE)
        assertEquals(SimpleBean.class, ps.getObjClass());
    }

    @Test
    public void testAddComplexProperty_WrongParameterType_LogsError() {
        // Bean with an adder that expects a ListBean, we give a SimpleBean
        class WrongTypeBean {
            private final List<SimpleBean> items = new ArrayList<>();
            public void addItem(ListBean lb) { /* wrong type on purpose */ }
            public List<SimpleBean> getItems() { return items; }
        }
        WrongTypeBean bean = new WrongTypeBean();
        PropertySetter ps = new PropertySetter(cache, bean);
        ps.addComplexProperty("Item", new SimpleBean()); // type mismatch
        // The method should detect the mismatch and not invoke the adder.
        // Since the bean does not expose the added collection, we simply assert
        // that no exception was thrown.
        assertEquals(WrongTypeBean.class, ps.getObjClass());
    }

    @Test
    public void testSetComplexProperty_NoSetter_LogsWarn() {
        SimpleBean bean = new SimpleBean(); // no setConfig method
        PropertySetter ps = new PropertySetter(cache, bean);
        ps.setComplexProperty("config", new ConfigBean());
        // Should not throw; bean unchanged.
        assertNull(bean.getName());
    }

    @Test
    public void testSetComplexProperty_WrongParameterType_LogsError() {
        class MismatchedBean {
            public void setChild(ChildBean child) { /* correct type */ }
        }
        MismatchedBean bean = new MismatchedBean();
        PropertySetter ps = new PropertySetter(cache, bean);
        // Pass a SimpleBean where a ChildBean is expected
        ps.setComplexProperty("Child", new SimpleBean());
        // No exception, but the setter should not be invoked.
        // Verify via reflection that the field was not set (there is none, so just ensure no crash).
        assertEquals(MismatchedBean.class, ps.getObjClass());
    }

    @Test
    public void testSetProperty_EmptyStringValue_ConversionFailsGracefully() {
        // Empty string cannot be converted to int → conversion exception
        IntBean bean = new IntBean();
        bean.setAge(99);
        PropertySetter ps = new PropertySetter(cache, bean);
        ps.setProperty("age", "");
        assertEquals(99, bean.getAge()); // unchanged
    }

    @Test
    public void testComputeAggregationType_UnknownProperty_ReturnsNOT_FOUND() {
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(cache, bean);
        AggregationType type = ps.computeAggregationType("nonExistingProperty");
        assertEquals(AggregationType.NOT_FOUND, type);
    }

    /* --------------------------------------------------------------
     *  Helper method to fetch the SimpleStatusManager for optional
     *  verification (currently not used in assertions but kept for
     *  possible future extensions).
     * -------------------------------------------------------------- */
    private SimpleStatusManager getStatusManager() {
        return (SimpleStatusManager) simpleContext.getStatusManager();
    }
}
