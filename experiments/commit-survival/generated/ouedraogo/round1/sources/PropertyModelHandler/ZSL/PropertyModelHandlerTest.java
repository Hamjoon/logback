package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelUtil;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

public class PropertyModelHandlerTest {

    /**
     * Minimal {@link Context} implementation that stores properties in a map.
     * All methods not required for the tests throw {@link UnsupportedOperationException}.
     */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();

        @Override
        public StatusManager getStatusManager() {
            return null;
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

        @Override
        public void putObject(String key, Object value) {
            // no‑op for tests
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
            return "SimpleContext";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public Object getConfigurationLock() {
            return new Object();
        }

        @Override
        public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public java.util.concurrent.ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public java.util.concurrent.ExecutorService getAlternateExecutorService() {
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

        // The remaining methods of the Context interface are not used by the tests.
        // They are left with default implementations that throw UnsupportedOperationException.
        @Override public Object getObject(String key, Class<?> clazz) { throw new UnsupportedOperationException(); }
        @Override public <T> T getObject(String key, Class<T> clazz) { throw new UnsupportedOperationException(); }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
    }

    /**
     * Subclass of {@link PropertyModelHandler} that captures error messages
     * instead of delegating to the real {@link ContextAwareBase} implementation.
     */
    private static class TestablePropertyModelHandler extends PropertyModelHandler {
        private final List<String> errors = new ArrayList<>();

        public TestablePropertyModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg + " : " + ex.getClass().getSimpleName() + " - " + ex.getMessage());
        }

        public List<String> getErrors() {
            return errors;
        }
    }

    // -------------------------------------------------------------------------
    // sanity‑check methods
    // -------------------------------------------------------------------------

    @Test
    public void testCheckFileAttributeSanity() {
        PropertyModel pm = new PropertyModel();
        pm.setFile("someFile.properties");
        pm.setName(null);
        pm.setValue(null);
        pm.setResource(null);
        PropertyModelHandler handler = new PropertyModelHandler(new SimpleContext());

        assertTrue(handler.checkFileAttributeSanity(pm));

        // file set together with name – should be false
        pm.setName("myProp");
        assertFalse(handler.checkFileAttributeSanity(pm));

        // file empty – should be false
        pm.setFile("");
        pm.setName(null);
        assertFalse(handler.checkFileAttributeSanity(pm));
    }

    @Test
    public void testCheckResourceAttributeSanity() {
        PropertyModel pm = new PropertyModel();
        pm.setResource("someResource.properties");
        pm.setFile(null);
        pm.setName(null);
        pm.setValue(null);
        PropertyModelHandler handler = new PropertyModelHandler(new SimpleContext());

        assertTrue(handler.checkResourceAttributeSanity(pm));

        // resource together with value – should be false
        pm.setValue("val");
        assertFalse(handler.checkResourceAttributeSanity(pm));

        // resource empty – false
        pm.setResource("");
        pm.setValue(null);
        assertFalse(handler.checkResourceAttributeSanity(pm));
    }

    @Test
    public void testCheckValueNameAttributesSanity() {
        PropertyModel pm = new PropertyModel();
        pm.setName("myKey");
        pm.setValue("myValue");
        pm.setFile(null);
        pm.setResource(null);
        PropertyModelHandler handler = new PropertyModelHandler(new SimpleContext());

        assertTrue(handler.checkValueNameAttributesSanity(pm));

        // missing name – false
        pm.setName(null);
        assertFalse(handler.checkValueNameAttributesSanity(pm));

        // extra file attribute – false
        pm.setName("myKey");
        pm.setFile("someFile");
        assertFalse(handler.checkValueNameAttributesSanity(pm));
    }

    // -------------------------------------------------------------------------
    // makeInstance & getSupportedModelClass
    // -------------------------------------------------------------------------

    @Test
    public void testMakeInstanceAndSupportedClass() {
        Context ctx = new SimpleContext();
        ModelHandlerBase instance = PropertyModelHandler.makeInstance(ctx, null);
        assertNotNull(instance);
        assertTrue(instance instanceof PropertyModelHandler);
        assertEquals(PropertyModel.class, ((PropertyModelHandler) instance).getSupportedModelClass());
    }

    // -------------------------------------------------------------------------
    // handle – file based loading
    // -------------------------------------------------------------------------

    @Test
    public void testHandleFileLoadsProperties() throws Exception {
        // create temporary properties file
        Path tmpFile = Files.createTempFile("testProps", ".properties");
        Files.write(tmpFile, Arrays.asList("foo=bar", "hello=world"));
        tmpFile.toFile().deleteOnExit();

        PropertyModel pm = new PropertyModel();
        pm.setFile(tmpFile.toAbsolutePath().toString());
        pm.setScopeStr("LOCAL"); // use LOCAL scope for simplicity

        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TestablePropertyModelHandler handler = new TestablePropertyModelHandler(ctx);

        handler.handle(mic, pm);

        // properties should be available via mic.getProperty
        assertEquals("bar", mic.getProperty("foo"));
        assertEquals("world", mic.getProperty("hello"));
        assertTrue(handler.getErrors().isEmpty());
    }

    @Test
    public void testHandleFileNotFoundReportsError() {
        PropertyModel pm = new PropertyModel();
        pm.setFile("/non/existing/file.properties");
        pm.setScopeStr("LOCAL");

        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TestablePropertyModelHandler handler = new TestablePropertyModelHandler(ctx);

        handler.handle(mic, pm);

        List<String> errors = handler.getErrors();
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Could not find properties file"));
    }

    // -------------------------------------------------------------------------
    // handle – resource based loading
    // -------------------------------------------------------------------------

    @Test
    public void testHandleResourceNotFoundReportsError() {
        PropertyModel pm = new PropertyModel();
        pm.setResource("nonexistent/resource.properties");
        pm.setScopeStr("LOCAL");

        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TestablePropertyModelHandler handler = new TestablePropertyModelHandler(ctx);

        handler.handle(mic, pm);

        List<String> errors = handler.getErrors();
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Could not find resource"));
    }

    // -------------------------------------------------------------------------
    // handle – name/value pair
    // -------------------------------------------------------------------------

    @Test
    public void testHandleValueNameSetsPropertyWithTrimAndSubstitution() {
        PropertyModel pm = new PropertyModel();
        pm.setName("my.prop");
        pm.setValue("  ${var}  "); // leading/trailing spaces + substitution token
        pm.setScopeStr("LOCAL");

        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // define substitution property
        mic.addSubstitutionProperty("var", "substitutedValue");

        TestablePropertyModelHandler handler = new TestablePropertyModelHandler(ctx);
        handler.handle(mic, pm);

        assertEquals("substitutedValue", mic.getProperty("my.prop"));
        assertTrue(handler.getErrors().isEmpty());
    }

    // -------------------------------------------------------------------------
    // handle – invalid attribute combination
    // -------------------------------------------------------------------------

    @Test
    public void testHandleInvalidAttributesReportsError() {
        PropertyModel pm = new PropertyModel(); // no attributes set
        pm.setScopeStr("LOCAL");

        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TestablePropertyModelHandler handler = new TestablePropertyModelHandler(ctx);

        handler.handle(mic, pm);

        List<String> errors = handler.getErrors();
        assertEquals(1, errors.size());
        assertEquals(PropertyModelHandler.INVALID_ATTRIBUTES, errors.get(0));
    }

    // -------------------------------------------------------------------------
    // direct loadAndSetProperties test
    // -------------------------------------------------------------------------

    @Test
    public void testLoadAndSetPropertiesDirectly() throws Exception {
        String content = "key1=val1\nkey2=val2";
        InputStream is = new ByteArrayInputStream(content.getBytes("UTF-8"));

        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        PropertyModelHandler handler = new PropertyModelHandler(ctx);

        // Use LOCAL scope
        handler.loadAndSetProperties(mic, is, Scope.LOCAL);

        assertEquals("val1", mic.getProperty("key1"));
        assertEquals("val2", mic.getProperty("key2"));
    }
}
