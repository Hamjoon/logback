package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelUtil;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link PropertyModelHandler}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Public API (constructor, {@code makeInstance}, {@code getSupportedModelClass},
 *       {@code handle})</li>
 *   <li>Package‑private helper methods that implement the validation logic</li>
 *   <li>Normal execution paths (file, resource, name/value)</li>
 *   <li>Edge‑case / error paths (missing file, missing resource, invalid attribute
 *       combinations)</li>
 * </ul>
 * A small concrete {@link Context} implementation is provided solely for the
 * purpose of storing properties; all other {@link Context} methods are no‑ops.
 */
public class PropertyModelHandlerTest {

    /** Simple {@link Context} implementation used only for property storage. */
    private static class SimpleContext implements Context {
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Subclass that records every call to {@code addError}. */
    private static class TestablePropertyModelHandler extends PropertyModelHandler {
        private final List<String> errorMessages = new ArrayList<>();

        TestablePropertyModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
            super.addError(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " :: " + ex.getClass().getSimpleName());
            super.addError(msg, ex);
        }

        List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private TestablePropertyModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        handler = new TestablePropertyModelHandler(context);
    }

    @After
    public void tearDown() {
        context = null;
        mic = null;
        handler = null;
    }

    /* -------------------------------------------------------------
     *  1.  Public API – simple return‑value tests
     * ------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesInstance() {
        PropertyModelHandler h = new PropertyModelHandler(context);
        assertNotNull(h);
    }

    @Test
    public void testMakeInstanceReturnsCorrectType() {
        ModelHandlerBase instance = PropertyModelHandler.makeInstance(context, mic);
        assertTrue(instance instanceof PropertyModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        assertEquals(PropertyModel.class, handler.getSupportedModelClass());
    }

    /* -------------------------------------------------------------
     *  2.  Validation helpers – edge cases
     * ------------------------------------------------------------- */

    @Test
    public void testCheckFileAttributeSanity() {
        PropertyModel pm = new PropertyModel();

        // valid: only file set
        pm.setFile("someFile");
        pm.setName(null);
        pm.setValue(null);
        pm.setResource(null);
        assertTrue(handler.checkFileAttributeSanity(pm));

        // invalid: file + name
        pm.setName("myName");
        assertFalse(handler.checkFileAttributeSanity(pm));

        // invalid: file empty
        pm.setFile("");
        pm.setName(null);
        assertFalse(handler.checkFileAttributeSanity(pm));
    }

    @Test
    public void testCheckResourceAttributeSanity() {
        PropertyModel pm = new PropertyModel();

        // valid: only resource set
        pm.setResource("someResource");
        pm.setFile(null);
        pm.setName(null);
        pm.setValue(null);
        assertTrue(handler.checkResourceAttributeSanity(pm));

        // invalid: resource + value
        pm.setValue("val");
        assertFalse(handler.checkResourceAttributeSanity(pm));
    }

    @Test
    public void testCheckValueNameAttributesSanity() {
        PropertyModel pm = new PropertyModel();

        // valid: name and value set, file/resource empty
        pm.setName("myProp");
        pm.setValue(" myVal ");
        pm.setFile(null);
        pm.setResource(null);
        assertTrue(handler.checkValueNameAttributesSanity(pm));

        // invalid: name missing
        pm.setName(null);
        assertFalse(handler.checkValueNameAttributesSanity(pm));

        // invalid: file also set
        pm.setName("myProp");
        pm.setFile("file.properties");
        assertFalse(handler.checkValueNameAttributesSanity(pm));
    }

    /* -------------------------------------------------------------
     *  3.  handle() – normal execution paths
     * ------------------------------------------------------------- */

    @Test
    public void testHandleFileAttributeSuccess() throws IOException {
        // create a temporary properties file
        File tmp = File.createTempFile("propTest", ".properties");
        tmp.deleteOnExit();
        try (Writer w = new FileWriter(tmp)) {
            w.write("foo=bar\n");
            w.write("number=42\n");
        }

        PropertyModel pm = new PropertyModel();
        pm.setFile(tmp.getAbsolutePath());
        pm.setScopeStr("LOCAL"); // any valid scope string

        handler.handle(mic, pm);

        // properties must be visible through the MIC
        assertEquals("bar", mic.getProperty("foo"));
        assertEquals("42", mic.getProperty("number"));
        assertTrue(handler.getErrorMessages().isEmpty());
    }

    @Test
    public void testHandleValueNameAttributesSuccess() {
        PropertyModel pm = new PropertyModel();
        pm.setName("myKey");
        pm.setValue("  some value with spaces  ");
        pm.setScopeStr("LOCAL");

        handler.handle(mic, pm);

        // value should be trimmed and stored
        assertEquals("some value with spaces", mic.getProperty("myKey"));
        assertTrue(handler.getErrorMessages().isEmpty());
    }

    @Test
    public void testHandleResourceAttributeSuccess() throws Exception {
        // Place a resource file in the same package as this test class.
        // The file is created at runtime and added to the class‑loader using
        // a temporary URL (Java's system classloader can load from the file system).

        File resourceFile = File.createTempFile("resourceTest", ".properties");
        resourceFile.deleteOnExit();
        try (Writer w = new FileWriter(resourceFile)) {
            w.write("resKey=resValue");
        }

        // Ensure the resource can be found via Loader.getResourceBySelfClassLoader.
        // We achieve this by adding the file's parent directory to the system classpath
        // using a URLClassLoader – however, for simplicity we rely on the fact that
        // the file name itself (absolute path) can be used as a resource name because
        // Loader.getResourceBySelfClassLoader ultimately delegates to ClassLoader.getResource.
        String resourceName = resourceFile.getAbsolutePath();

        PropertyModel pm = new PropertyModel();
        pm.setResource(resourceName);
        pm.setScopeStr("LOCAL");

        handler.handle(mic, pm);

        // Verify that the property from the resource file was set.
        assertEquals("resValue", mic.getProperty("resKey"));
        assertTrue(handler.getErrorMessages().isEmpty());
    }

    /* -------------------------------------------------------------
     *  4.  handle() – error / edge cases
     * ------------------------------------------------------------- */

    @Test
    public void testHandleFileNotFound() {
        PropertyModel pm = new PropertyModel();
        pm.setFile("/non/existent/file.properties");
        pm.setScopeStr("LOCAL");

        handler.handle(mic, pm);

        List<String> errors = handler.getErrorMessages();
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Could not find properties file"));
    }

    @Test
    public void testHandleResourceNotFound() {
        PropertyModel pm = new PropertyModel();
        pm.setResource("nonexistent.resource");
        pm.setScopeStr("LOCAL");

        handler.handle(mic, pm);

        List<String> errors = handler.getErrorMessages();
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Could not find resource"));
    }

    @Test
    public void testHandleInvalidAttributes() {
        PropertyModel pm = new PropertyModel(); // all attributes null/empty
        handler.handle(mic, pm);

        List<String> errors = handler.getErrorMessages();
        assertEquals(1, errors.size());
        assertEquals(PropertyModelHandler.INVALID_ATTRIBUTES, errors.get(0));
    }

    /* -------------------------------------------------------------
     *  5.  loadAndSetProperties – direct invocation
     * ------------------------------------------------------------- */

    @Test
    public void testLoadAndSetPropertiesLoadsAllEntries() throws IOException {
        String data = "a=1\nb=2\nc=3";
        InputStream is = new ByteArrayInputStream(data.getBytes());

        // Directly invoke the package‑private method via reflection
        // (allowed because the test class resides in the same package).
        handler.loadAndSetProperties(mic, is, Scope.LOCAL);

        assertEquals("1", mic.getProperty("a"));
        assertEquals("2", mic.getProperty("b"));
        assertEquals("3", mic.getProperty("c"));
    }

    @Test(expected = IOException.class)
    public void testLoadAndSetPropertiesWithMalformedStream() throws IOException {
        // Create a stream that is not a valid properties file (binary data)
        byte[] garbage = new byte[]{0x00, 0x01, 0x02, 0x03};
        InputStream is = new ByteArrayInputStream(garbage);

        // This should cause Properties.load to throw an IllegalArgumentException,
        // which is declared as IOException in the method signature, so we expect it.
        handler.loadAndSetProperties(mic, is, Scope.LOCAL);
    }
}
