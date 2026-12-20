package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelUtil;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link PropertyModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>public API extraction</li>
 *   <li>basic functionality of each public method</li>
 *   <li>edge‑case and exception handling for {@code handle}</li>
 *   <li>validation helpers</li>
 * </ul>
 */
public class PropertyModelHandlerTest {

    /** -----------------------------------------------------------------------
     *  Helper classes – minimal implementations of Logback interfaces that are
     *  required to create a real {@link ModelInterpretationContext}.  They do **not**
     *  try to emulate the full behaviour of the library – only the parts used
     *  by {@link PropertyModelHandler}.
     *  ----------------------------------------------------------------------- */
    private static class SimpleStatusManager implements StatusManager {
        private final StringBuilder errors = new StringBuilder();

        @Override
        public void add(Status status) {
            if (status.getLevel() == Status.ERROR) {
                errors.append(status.getMessage()).append('\n');
            }
        }

        // The remaining methods of StatusManager are not needed for the tests.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, int i1) {}
        @Override public void remove(Status status) {}
        @Override public int getCount() { return 0; }
        @Override public int getCountByLevel(int level) { return 0; }
        @Override public boolean isEmpty() { return errors.length() == 0; }
        @Override public java.util.List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public java.util.List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public java.util.List<Status> getCopyOfStatusList(int i, int i1) { return Collections.emptyList(); }
        @Override public void add(Status status, int i, boolean b) {}
        @Override public void add(Status status, int i, int i1, boolean b) {}
        @Override public void addInfo(String msg, int i) {}
        @Override public void addInfo(String msg, Throwable ex, int i) {}
        @Override public void addWarn(String msg, int i) {}
        @Override public void addWarn(String msg, Throwable ex, int i) {}
        @Override public void addError(String msg, int i) {}
        @Override public void addError(String msg, Throwable ex, int i) {}

        String getCollectedErrors() {
            return errors.toString();
        }
    }

    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** -----------------------------------------------------------------------
     *  1.  PUBLIC METHOD LIST (extracted from PropertyModelHandler)
     *  ----------------------------------------------------------------------- */
    // public PropertyModelHandler(Context context)
    // public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
    // protected Class<PropertyModel> getSupportedModelClass()
    // public void handle(ModelInterpretationContext interpretationContext, Model model)
    // void loadAndSetProperties(ModelInterpretationContext mic, InputStream istream, Scope scope) throws IOException
    // boolean checkFileAttributeSanity(PropertyModel propertyModel)
    // boolean checkResourceAttributeSanity(PropertyModel propertyModel)
    // boolean checkValueNameAttributesSanity(PropertyModel propertyModel)

    /** -----------------------------------------------------------------------
     *  2.  BASIC TESTS FOR EACH PUBLIC METHOD
     *  ----------------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesInstance() {
        Context ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        assertNotNull(handler);
    }

    @Test
    public void testMakeInstanceReturnsHandler() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase instance = PropertyModelHandler.makeInstance(ctx, mic);
        assertTrue(instance instanceof PropertyModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        Context ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        assertEquals(PropertyModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testCheckFileAttributeSanityPositive() {
        PropertyModel pm = new PropertyModel();
        pm.setFile("someFile.properties");
        // name, value and resource are left null/empty
        PropertyModelHandler handler = new PropertyModelHandler(new SimpleContext());
        assertTrue(handler.checkFileAttributeSanity(pm));
    }

    @Test
    public void testCheckFileAttributeSanityNegativeWhenFileMissing() {
        PropertyModel pm = new PropertyModel();
        // file is null -> should be false
        PropertyModelHandler handler = new PropertyModelHandler(new SimpleContext());
        assertFalse(handler.checkFileAttributeSanity(pm));
    }

    @Test
    public void testCheckFileAttributeSanityNegativeWhenOtherAttrsSet() {
        PropertyModel pm = new PropertyModel();
        pm.setFile("someFile.properties");
        pm.setName("myName"); // illegal combination
        PropertyModelHandler handler = new PropertyModelHandler(new SimpleContext());
        assertFalse(handler.checkFileAttributeSanity(pm));
    }

    @Test
    public void testCheckResourceAttributeSanityPositive() {
        PropertyModel pm = new PropertyModel();
        pm.setResource("someResource.properties");
        PropertyModelHandler handler = new PropertyModelHandler(new SimpleContext());
        assertTrue(handler.checkResourceAttributeSanity(pm));
    }

    @Test
    public void testCheckResourceAttributeSanityNegativeWhenResourceMissing() {
        PropertyModel pm = new PropertyModel();
        PropertyModelHandler handler = new PropertyModelHandler(new SimpleContext());
        assertFalse(handler.checkResourceAttributeSanity(pm));
    }

    @Test
    public void testCheckResourceAttributeSanityNegativeWhenOtherAttrsSet() {
        PropertyModel pm = new PropertyModel();
        pm.setResource("someResource.properties");
        pm.setFile("file.properties");
        PropertyModelHandler handler = new PropertyModelHandler(new SimpleContext());
        assertFalse(handler.checkResourceAttributeSanity(pm));
    }

    @Test
    public void testCheckValueNameAttributesSanityPositive() {
        PropertyModel pm = new PropertyModel();
        pm.setName("myKey");
        pm.setValue("myValue");
        PropertyModelHandler handler = new PropertyModelHandler(new SimpleContext());
        assertTrue(handler.checkValueNameAttributesSanity(pm));
    }

    @Test
    public void testCheckValueNameAttributesSanityNegativeWhenNameMissing() {
        PropertyModel pm = new PropertyModel();
        pm.setValue("valueOnly");
        PropertyModelHandler handler = new PropertyModelHandler(new SimpleContext());
        assertFalse(handler.checkValueNameAttributesSanity(pm));
    }

    @Test
    public void testCheckValueNameAttributesSanityNegativeWhenFileOrResourceSet() {
        PropertyModel pm = new PropertyModel();
        pm.setName("k");
        pm.setValue("v");
        pm.setFile("file.properties");
        PropertyModelHandler handler = new PropertyModelHandler(new SimpleContext());
        assertFalse(handler.checkValueNameAttributesSanity(pm));
    }

    /** -----------------------------------------------------------------------
     *  3.  EDGE‑CASE & EXCEPTION TESTS FOR {@code handle}
     *  ----------------------------------------------------------------------- */

    @Test
    public void testHandleFileAttributeLoadsPropertiesSuccessfully() throws IOException {
        // 1) create a temporary properties file
        File tempFile = File.createTempFile("testProps", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("test.key = test.value\n");
        }

        // 2) configure PropertyModel
        PropertyModel pm = new PropertyModel();
        pm.setFile(tempFile.getAbsolutePath());
        pm.setScopeStr("LOCAL"); // any valid scope string

        // 3) prepare context & MIC
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // 4) invoke handler
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        handler.handle(mic, pm);

        // 5) verify that the property was injected into the MIC
        assertEquals("test.value", mic.getProperty("test.key"));
    }

    @Test
    public void testHandleFileAttributeFileNotFoundAddsError() throws IOException {
        // non‑existent file path
        String bogusPath = "nonexistent-" + System.nanoTime() + ".properties";

        PropertyModel pm = new PropertyModel();
        pm.setFile(bogusPath);
        pm.setScopeStr("LOCAL");

        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        PropertyModelHandler handler = new PropertyModelHandler(ctx);

        handler.handle(mic, pm);

        // No property should be set and an error message should be recorded
        assertNull(mic.getProperty("any.key"));
        assertTrue(((SimpleStatusManager) ctx.getStatusManager()).getCollectedErrors()
                .contains("Could not find properties file [" + bogusPath + "]."));
    }

    @Test
    public void testHandleValueNameSetsTrimmedProperty() {
        PropertyModel pm = new PropertyModel();
        pm.setName("  my.key  ");
        pm.setValue("  some value with spaces   ");
        pm.setScopeStr("LOCAL");

        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        PropertyModelHandler handler = new PropertyModelHandler(ctx);

        handler.handle(mic, pm);

        // name and value should be trimmed before being set
        assertEquals("some value with spaces", mic.getProperty("my.key"));
    }

    @Test
    public void testHandleInvalidAttributesResultsInError() {
        // All attributes missing – violates the contract
        PropertyModel pm = new PropertyModel();
        pm.setScopeStr("LOCAL");

        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        PropertyModelHandler handler = new PropertyModelHandler(ctx);

        handler.handle(mic, pm);

        // No property should appear
        assertTrue(mic.getCopyOfPropertyMap().isEmpty());

        // Verify that the generic INVALID_ATTRIBUTES message was logged
        assertTrue(((SimpleStatusManager) ctx.getStatusManager()).getCollectedErrors()
                .contains(PropertyModelHandler.INVALID_ATTRIBUTES));
    }

    /** -----------------------------------------------------------------------
     *  4.  DIRECT TESTS FOR loadAndSetProperties (exception propagation)
     *  ----------------------------------------------------------------------- */

    @Test
    public void testLoadAndSetPropertiesLoadsPropertiesIntoMic() throws Exception {
        // Prepare a Properties object and write it to a temporary file
        Properties props = new Properties();
        props.setProperty("alpha", "beta");
        File tempFile = File.createTempFile("props", ".properties");
        tempFile.deleteOnExit();
        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(tempFile)) {
            props.store(fos, "test");
        }

        // Open an InputStream on the file
        try (java.io.FileInputStream fis = new java.io.FileInputStream(tempFile)) {
            SimpleContext ctx = new SimpleContext();
            ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
            PropertyModelHandler handler = new PropertyModelHandler(ctx);
            // use LOCAL scope for simplicity
            handler.loadAndSetProperties(mic, fis, Scope.LOCAL);
            assertEquals("beta", mic.getProperty("alpha"));
        }
    }

    @Test(expected = IOException.class)
    public void testLoadAndSetPropertiesPropagatesIOException() throws Exception {
        // Supply a deliberately broken InputStream that throws on read()
        java.io.InputStream broken = new java.io.InputStream() {
            @Override public int read() throws IOException { throw new IOException("boom"); }
        };
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        // The method is declared to throw IOException, so the test expects it
        handler.loadAndSetProperties(mic, broken, Scope.LOCAL);
    }

    /** -----------------------------------------------------------------------
     *  5.  Additional sanity test for makeInstance static method signature
     *  ----------------------------------------------------------------------- */
    @Test
    public void testMakeInstanceSignatureMatchesSpecification() {
        // The method is static and returns ModelHandlerBase.
        // Compile‑time check is sufficient – we just call it.
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase mh = PropertyModelHandler.makeInstance(ctx, mic);
        assertNotNull(mh);
        assertEquals(PropertyModelHandler.class, mh.getClass());
    }
}
