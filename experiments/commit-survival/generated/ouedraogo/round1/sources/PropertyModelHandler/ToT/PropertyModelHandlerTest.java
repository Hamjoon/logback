package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelUtil;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link PropertyModelHandler}.
 *
 * <p>The tests exercise every public method and each logical branch inside
 * {@link PropertyModelHandler#handle(ModelInterpretationContext, Model)}.
 * No external mocking frameworks are used – all required collaborators are
 * simple in‑memory test doubles that implement the library interfaces.</p>
 */
public class PropertyModelHandlerTest {

    /** Minimal {@link Context} implementation used by the tests. */
    private static class SimpleContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return null; }

        @Override public void putObject(String key, Object value) { /* no‑op */ }

        @Override public String getProperty(String key) { return propertyMap.get(key); }

        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        @Override public String getName() { return "simple-context"; }

        @Override public void setName(String name) { /* no‑op */ }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public Object getConfigurationLock() { return new Object(); }

        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }

        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }

        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Very small {@link StatusManager} that just records messages for later inspection. */
    private static class SimpleStatusManager extends StatusManager {
        private final List<Status> errors = new ArrayList<>();

        @Override public void add(Status status) {
            if (status.getEffectiveLevel() == Status.ERROR) {
                errors.add(status);
            }
        }

        // The remaining abstract methods are not needed for our tests.
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public void add(Status status, int maxSize) { /* no‑op */ }
        @Override public List<Status> getCopyOfStatusList() { return Collections.unmodifiableList(errors); }
        @Override public List<Status> getCopyOfStatusList(int maxSize) { return Collections.unmodifiableList(errors); }
        @Override public List<Status> getCopyOfStatusList(int maxSize, boolean filter) { return Collections.unmodifiableList(errors); }
        @Override public void add(Status status, int maxSize, boolean filter) { /* no‑op */ }
        @Override public void add(Status status, int maxSize, boolean filter, boolean reset) { /* no‑op */ }
        @Override public void add(Status status, boolean reset) { /* no‑op */ }
        @Override public void reset() { errors.clear(); }
    }

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private PropertyModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        handler = new PropertyModelHandler(context);
    }

    @After
    public void tearDown() {
        // nothing to clean up – temporary files are removed by the tests themselves
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for the simple helper methods                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMakeInstance() {
        ModelHandlerBase instance = PropertyModelHandler.makeInstance(context, mic);
        assertNotNull(instance);
        assertTrue(instance instanceof PropertyModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        assertEquals(PropertyModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testCheckFileAttributeSanity_true() {
        PropertyModel pm = new PropertyModel();
        pm.setFile("someFile.properties");
        // name, value and resource must be null / empty
        pm.setName(null);
        pm.setValue(null);
        pm.setResource(null);
        assertTrue(handler.checkFileAttributeSanity(pm));
    }

    @Test
    public void testCheckFileAttributeSanity_falseWhenOtherAttrsSet() {
        PropertyModel pm = new PropertyModel();
        pm.setFile("someFile.properties");
        pm.setName("myName"); // illegal combination
        assertFalse(handler.checkFileAttributeSanity(pm));
    }

    @Test
    public void testCheckResourceAttributeSanity_true() {
        PropertyModel pm = new PropertyModel();
        pm.setResource("someResource");
        pm.setFile(null);
        pm.setName(null);
        pm.setValue(null);
        assertTrue(handler.checkResourceAttributeSanity(pm));
    }

    @Test
    public void testCheckResourceAttributeSanity_falseWhenFileSet() {
        PropertyModel pm = new PropertyModel();
        pm.setResource("someResource");
        pm.setFile("file.properties");
        assertFalse(handler.checkResourceAttributeSanity(pm));
    }

    @Test
    public void testCheckValueNameAttributesSanity_true() {
        PropertyModel pm = new PropertyModel();
        pm.setName("myKey");
        pm.setValue("  myValue  "); // leading/trailing spaces are allowed – they will be trimmed
        pm.setFile(null);
        pm.setResource(null);
        assertTrue(handler.checkValueNameAttributesSanity(pm));
    }

    @Test
    public void testCheckValueNameAttributesSanity_falseWhenMissingName() {
        PropertyModel pm = new PropertyModel();
        pm.setValue("val");
        pm.setFile(null);
        pm.setResource(null);
        assertFalse(handler.checkValueNameAttributesSanity(pm));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for the {@code handle} method – file branch                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHandle_fileAttributeLoadsProperties() throws Exception {
        // 1️⃣ create a temporary properties file
        File tmp = File.createTempFile("prop", ".properties");
        tmp.deleteOnExit();
        try (Writer w = new FileWriter(tmp)) {
            w.write("myKey = myValue\n");
            w.write("anotherKey=anotherValue");
        }

        // 2️⃣ configure the model
        PropertyModel pm = new PropertyModel();
        pm.setFile(tmp.getAbsolutePath());                // file attribute
        pm.setScopeStr("LOCAL");                          // scope – any value works
        // name/value/resource must be empty for the file branch
        pm.setName(null);
        pm.setValue(null);
        pm.setResource(null);

        // 3️⃣ invoke the handler
        handler.handle(mic, pm);

        // 4️⃣ verify that the properties are now visible inside the MIC
        assertEquals("myValue", mic.getProperty("myKey"));
        assertEquals("anotherValue", mic.getProperty("anotherKey"));
    }

    @Test
    public void testHandle_fileAttribute_fileNotFound() throws Exception {
        PropertyModel pm = new PropertyModel();
        pm.setFile("non‑existent‑file‑xyz.properties");
        pm.setScopeStr("LOCAL");
        pm.setName(null);
        pm.setValue(null);
        pm.setResource(null);

        // No exception should be thrown; the handler records an error internally.
        handler.handle(mic, pm);
        // The property map must stay empty.
        assertTrue(mic.getCopyOfPropertyMap().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for the {@code handle} method – resource branch                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHandle_resourceAttributeLoadsProperties() throws Exception {
        // Create a temporary properties file and make it reachable as a class‑loader resource.
        // The simplest way inside a unit test is to place it under the test‑resources folder,
        // but because we must not rely on external files we copy it to a location that the
        // system class loader can find: the same package as this test class.
        String resourceName = "testResource.properties";
        URL target = this.getClass().getResource(".");
        File resourceFile = new File(target.getPath(), resourceName);
        try (Writer w = new FileWriter(resourceFile)) {
            w.write("resKey=resValue");
        }
        resourceFile.deleteOnExit();

        PropertyModel pm = new PropertyModel();
        pm.setResource(resourceName);                     // resource name (relative to classpath)
        pm.setScopeStr("LOCAL");
        pm.setName(null);
        pm.setValue(null);
        pm.setFile(null);

        handler.handle(mic, pm);

        assertEquals("resValue", mic.getProperty("resKey"));
    }

    @Test
    public void testHandle_resourceAttribute_notFound() throws Exception {
        PropertyModel pm = new PropertyModel();
        pm.setResource("completely.nonexistent.resource");
        pm.setScopeStr("LOCAL");
        pm.setName(null);
        pm.setValue(null);
        pm.setFile(null);

        handler.handle(mic, pm);
        assertTrue(mic.getCopyOfPropertyMap().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for the {@code handle} method – name/value branch               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHandle_nameAndValueSetsProperty_trimmed() throws Exception {
        PropertyModel pm = new PropertyModel();
        pm.setName("my.prop");
        pm.setValue("   spaced value   ");   // leading/trailing spaces must be trimmed
        pm.setScopeStr("LOCAL");
        pm.setFile(null);
        pm.setResource(null);

        handler.handle(mic, pm);

        assertEquals("spaced value", mic.getProperty("my.prop"));
    }

    @Test
    public void testHandle_invalidAttributes_reportsError() throws Exception {
        PropertyModel pm = new PropertyModel(); // all attributes left null -> invalid
        pm.setScopeStr("LOCAL");

        handler.handle(mic, pm);
        // No property should be added.
        assertTrue(mic.getCopyOfPropertyMap().isEmpty());
        // The context's status manager should contain at least one error.
        List<Status> errors = ((SimpleStatusManager) context.getStatusManager()).getCopyOfStatusList();
        assertFalse("Expected an error status to be recorded", errors.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  Direct tests for the private helper {@code loadAndSetProperties}      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLoadAndSetProperties() throws Exception {
        // Prepare a properties stream
        String props = "k1=v1\nk2=v2";
        InputStream is = new ByteArrayInputStream(props.getBytes("UTF‑8"));

        // The method is package‑private, so we can call it directly from the test class.
        handler.loadAndSetProperties(mic, is, Scope.LOCAL);

        assertEquals("v1", mic.getProperty("k1"));
        assertEquals("v2", mic.getProperty("k2"));
    }

}
