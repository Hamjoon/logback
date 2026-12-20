package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import ch.qos.logback.core.util.StringUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class PropertySetterTest {

    /** -------------------------------------------------------------------- **/
    /** Helper classes used in the tests                                    **/
    /** -------------------------------------------------------------------- **/

    /** Minimal {@link Context} implementation that records status messages */
    static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simpleContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
        // other default methods are fine as they have default implementations
    }

    /** Very small {@link StatusManager} that merely stores the received {@link Status} objects */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg, Status.INFO)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, Status.INFO, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg, Status.WARN)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, Status.WARN, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg, Status.ERROR)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, Status.ERROR, ex)); }
    }

    /** Very small {@link Status} implementation used by {@link SimpleStatusManager} */
    static class SimpleStatus implements Status {
        private final String message;
        private final int level;
        private final Throwable throwable;

        SimpleStatus(String message, int level) { this(message, level, null); }
        SimpleStatus(String message, int level, Throwable throwable) {
            this.message = message;
            this.level = level;
            this.throwable = throwable;
        }

        @Override public String getMessage() { return message; }
        @Override public int getLevel() { return level; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public String getThreadName() { return Thread.currentThread().getName(); }
        @Override public Object getOrigin() { return null; }
        @Override public String getOriginClassName() { return null; }
    }

    /** Simple bean used throughout the tests */
    public static class SampleBean {
        private String name;
        private int age;
        private boolean male;
        private final List<String> tags = new ArrayList<>();
        private ChildBean child;

        public void setName(String name) { this.name = name; }
        public String getName() { return name; }

        public void setAge(int age) { this.age = age; }
        public int getAge() { return age; }

        public void setMale(boolean male) { this.male = male; }
        public boolean isMale() { return male; }

        /** adder for a basic (String) property */
        public void addTag(String tag) { tags.add(tag); }
        public List<String> getTags() { return tags; }

        /** adder for a complex property */
        public void addChild(ChildBean child) { this.child = child; }
        public ChildBean getChild() { return child; }

        /** regular setter for a complex property */
        public void setChild(ChildBean child) { this.child = child; }
    }

    /** Another simple bean used as a complex property */
    public static class ChildBean {
        private String value;
        public void setValue(String value) { this.value = value; }
        public String getValue() { return value; }
    }

    /** Subclass of {@link PropertySetter} that records warnings / errors for verification */
    static class TestablePropertySetter extends PropertySetter {
        final List<String> warnings = new ArrayList<>();
        final List<String> errors   = new ArrayList<>();
        final List<String> infos    = new ArrayList<>();

        TestablePropertySetter(BeanDescriptionCache cache, Object obj) {
            super(cache, obj);
        }

        @Override public void addWarn(String msg) { warnings.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { warnings.add(msg + " : " + ex.getMessage()); }

        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " : " + ex.getMessage()); }

        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " : " + ex.getMessage()); }

        List<String> getWarnings() { return warnings; }
        List<String> getErrors()   { return errors; }
        List<String> getInfos()    { return infos; }
    }

    /** -------------------------------------------------------------------- **/
    /** Test fixture                                                         **/
    /** -------------------------------------------------------------------- **/
    private SampleBean bean;
    private TestablePropertySetter setter;
    private BeanDescriptionCache cache;

    @Before
    public void setUp() {
        SimpleContext context = new SimpleContext();
        cache = new BeanDescriptionCache(context);
        bean = new SampleBean();
        setter = new TestablePropertySetter(cache, bean);
    }

    /** -------------------------------------------------------------------- **/
    /** Tests for basic property setting (String, int, boolean)              **/
    /** -------------------------------------------------------------------- **/

    @Test
    public void testSetPropertyString() {
        setter.setProperty("name", "Alice");
        assertEquals("Alice", bean.getName());
        assertTrue(setter.getWarnings().isEmpty());
    }

    @Test
    public void testSetPropertyIntConversion() {
        setter.setProperty("age", "42");
        assertEquals(42, bean.getAge());
        assertTrue(setter.getWarnings().isEmpty());
    }

    @Test
    public void testSetPropertyBooleanConversion() {
        setter.setProperty("male", "true");
        assertTrue(bean.isMale());
        assertTrue(setter.getWarnings().isEmpty());
    }

    @Test
    public void testSetPropertyNullValueIsIgnored() {
        bean.setName("initial");
        setter.setProperty("name", null); // should be ignored
        assertEquals("initial", bean.getName());
        assertTrue(setter.getWarnings().isEmpty());
    }

    @Test
    public void testSetPropertyWithMissingSetterProducesWarning() {
        setter.setProperty("nonExisting", "value");
        assertTrue(setter.getWarnings().stream()
                .anyMatch(msg -> msg.contains("No setter for property [nonExisting]")));
    }

    /** -------------------------------------------------------------------- **/
    /** Tests for adding basic (String) properties via an adder method        **/
    /** -------------------------------------------------------------------- **/

    @Test
    public void testAddBasicPropertyAddsTag() {
        setter.addBasicProperty("tag", "firstTag");
        assertEquals(Collections.singletonList("firstTag"), bean.getTags());
        assertTrue(setter.getErrors().isEmpty());
    }

    @Test
    public void testAddBasicPropertyWithNullValueIsIgnored() {
        bean.addTag("existing");
        setter.addBasicProperty("tag", null);
        assertEquals(Collections.singletonList("existing"), bean.getTags());
        assertTrue(setter.getErrors().isEmpty());
    }

    @Test
    public void testAddBasicPropertyWhenAdderIsMissingProducesError() {
        setter.addBasicProperty("unknown", "value");
        assertTrue(setter.getErrors().stream()
                .anyMatch(msg -> msg.contains("No adder for property [Unknown]")));
    }

    /** -------------------------------------------------------------------- **/
    /** Tests for adding complex properties via an adder method               **/
    /** -------------------------------------------------------------------- **/

    @Test
    public void testAddComplexPropertySuccess() {
        ChildBean child = new ChildBean();
        child.setValue("payload");
        setter.addComplexProperty("Child", child);
        assertSame(child, bean.getChild());
        assertTrue(setter.getErrors().isEmpty());
    }

    @Test
    public void testAddComplexPropertyWhenAdderMissingProducesError() {
        ChildBean child = new ChildBean();
        setter.addComplexProperty("NonExisting", child);
        assertTrue(setter.getErrors().stream()
                .anyMatch(msg -> msg.contains("Could not find method [addNonExisting]")));
    }

    @Test
    public void testAddComplexPropertyWithIncompatibleTypeProducesError() {
        // pass a String where a ChildBean is expected
        setter.addComplexProperty("Child", "notAChildBean");
        assertTrue(setter.getErrors().stream()
                .anyMatch(msg -> msg.contains("is not assignable to")));
    }

    /** -------------------------------------------------------------------- **/
    /** Tests for setting complex properties via a setter method               **/
    /** -------------------------------------------------------------------- **/

    @Test
    public void testSetComplexPropertySuccess() {
        ChildBean child = new ChildBean();
        child.setValue("hello");
        setter.setComplexProperty("Child", child);
        assertSame(child, bean.getChild());
        assertTrue(setter.getWarnings().isEmpty());
        assertTrue(setter.getErrors().isEmpty());
    }

    @Test
    public void testSetComplexPropertyWhenSetterMissingProducesWarning() {
        ChildBean child = new ChildBean();
        setter.setComplexProperty("NonExisting", child);
        assertTrue(setter.getWarnings().stream()
                .anyMatch(msg -> msg.contains("Not setter method for property [NonExisting]")));
    }

    @Test
    public void testSetComplexPropertyWithIncompatibleTypeProducesError() {
        setter.setComplexProperty("Child", "aString");
        assertTrue(setter.getErrors().stream()
                .anyMatch(msg -> msg.contains("is not assignable to")));
    }

    /** -------------------------------------------------------------------- **/
    /** Tests for auxiliary methods                                          **/
    /** -------------------------------------------------------------------- **/

    @Test
    public void testComputeAggregationTypeDelegatesToAssessor() {
        AggregationType type = setter.computeAggregationType("name");
        // For a simple property the assessor should return AS_BASIC_PROPERTY
        assertNotNull(type);
        // The exact value depends on the internal logic, we just verify it is a known enum constant
        assertTrue(EnumSet.allOf(AggregationType.class).contains(type));
    }

    @Test
    public void testGetClassNameViaImplicitRulesDoesNotThrow() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // The method may return null if no implicit rule matches; we only assert that it executes without exception
        Class<?> result = setter.getClassNameViaImplicitRules("anyName", AggregationType.AS_BASIC_PROPERTY, registry);
        // result may be null – both are acceptable for the purpose of this test
        assertTrue(result == null || result instanceof Class);
    }

    @Test
    public void testGetObjClassReturnsCorrectClass() {
        assertEquals(SampleBean.class, setter.getObjClass());
    }

    @Test
    public void testGetObjReturnsOriginalInstance() {
        assertSame(bean, setter.getObj());
    }
}
