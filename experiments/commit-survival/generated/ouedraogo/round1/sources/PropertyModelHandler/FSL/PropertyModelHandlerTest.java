package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelUtil;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.Status;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

import static org.junit.Assert.*;

public class PropertyModelHandlerTest {

    /** Simple {@link Context} implementation that stores properties in a map. */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    /** Minimal {@link StatusManager} that records statuses in a list (not used directly, but required by the API). */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        // The remaining methods are not needed for the tests – provide no‑op implementations.
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public void add(Status status, int i) { }
        @Override public void add(Status status, int i, int i1) { }
        @Override public void add(Status status, int i, boolean b) { }
        @Override public void add(Status status, int i, int i1, boolean b) { }
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1) { }
        @Override public void add(Status status, int i, boolean b, boolean b1) { }
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1, boolean b2) { }
        @Override public void add(Status status, int i, boolean b, boolean b1, boolean b2) { }
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1, boolean b2, boolean b3) { }
        @Override public void add(Status status, int i, boolean b, boolean b1, boolean b2, boolean b3) { }
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1, boolean b2, boolean b3, boolean b4) { }
        @Override public void add(Status status, int i, boolean b, boolean b1, boolean b2, boolean b3, boolean b4) { }
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5) { }
        @Override public void add(Status status, int i, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5) { }
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6) { }
        @Override public void add(Status status, int i, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6) { }
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7) { }
        @Override public void add(Status status, int i, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7) { }
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8) { }
        @Override public void add(Status status, int i, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8) { }
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9) { }
        @Override public void add(Status status, int i, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9) { }
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10) { }
        @Override public void add(Status status, int i, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10) { }
        @Override public void add(Status status) { }
        @Override public void addInfo(Status status) { }
        @Override public void addInfo(Status status, int i) { }
        @Override public void addWarn(Status status) { }
        @Override public void addWarn(Status status, int i) { }
        @Override public void addError(Status status) { }
        @Override public void addError(Status status, int i) { }
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11) { }
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10) { }
        @Override public void add(Status status, int i, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10) { }
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9) { }
        @Override public void add(Status status, int i, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9) { }
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8) { }
        @Override public void add(Status status, int i, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8) { }
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7) { }
        @Override public void add(Status status, int i, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7) { }
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6) { }
        @Override public void add(Status status, int i, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6) { }
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5) { }
        @Override public void add(Status status, int i, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5) { }
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1, boolean b2, boolean b3, boolean b4) { }
        @Override public void add(Status status, int i, boolean b, boolean b1, boolean b2, boolean b3, boolean b4) { }
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1, boolean b2, boolean b3) { }
        @Override public void add(Status status, int i, boolean b, boolean b1, boolean b2, boolean b3) { }
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1, boolean b2) { }
        @Override public void add(Status status, int i, boolean b, boolean b1, boolean b2) { }
        @Override public void add(Status status, int i, int i1, boolean b, boolean b1) { }
        @Override public void add(Status status, int i, boolean b, boolean b1) { }
        @Override public void add(Status status, int i, int i1, boolean b) { }
        @Override public void add(Status status, int i, boolean b) { }
        @Override public void add(Status status, int i, int i1) { }
        @Override public void add(Status status, int i) { }
        @Override public void add(Status status, boolean b) { }
        @Override public void add(Status status, boolean b, boolean b1) { }
        @Override public void add(Status status, boolean b, boolean b1, boolean b2) { }
        @Override public void add(Status status, boolean b, boolean b1, boolean b2, boolean b3) { }
        @Override public void add(Status status, boolean b, boolean b1, boolean b2, boolean b3, boolean b4) { }
        @Override public void add(Status status, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5) { }
        @Override public void add(Status status, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6) { }
        @Override public void add(Status status, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7) { }
        @Override public void add(Status status, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8) { }
        @Override public void add(Status status, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9) { }
        @Override public void add(Status status, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10) { }
        @Override public void add(Status status, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11) { }
        @Override public void add(Status status, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12) { }
        @Override public void add(Status status, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13) { }
        @Override public void add(Status status, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14) { }
    }

    /** Subclass of {@link PropertyModelHandler} that records error messages instead of delegating to a StatusManager. */
    private static class TestablePropertyModelHandler extends PropertyModelHandler {
        private final List<String> errorMessages = new ArrayList<>();

        public TestablePropertyModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " | " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }

        public List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    /** Helper to create a temporary properties file with a single key/value pair. */
    private File createTempPropertiesFile(String key, String value) throws IOException {
        File temp = File.createTempFile("propTest", ".properties");
        temp.deleteOnExit();
        try (FileWriter writer = new FileWriter(temp)) {
            writer.write(key + "=" + value + System.lineSeparator());
        }
        return temp;
    }

    @Test
    public void testCheckFileAttributeSanityTrue() {
        PropertyModel pm = new PropertyModel();
        pm.setFile("someFile.properties");
        pm.setName(null);
        pm.setValue(null);
        pm.setResource(null);

        TestablePropertyModelHandler handler = new TestablePropertyModelHandler(new SimpleContext());
        assertTrue(handler.checkFileAttributeSanity(pm));
    }

    @Test
    public void testCheckFileAttributeSanityFalseWhenOtherAttrsPresent() {
        PropertyModel pm = new PropertyModel();
        pm.setFile("someFile.properties");
        pm.setName("name"); // other attribute present -> should be false
        pm.setValue(null);
        pm.setResource(null);

        TestablePropertyModelHandler handler = new TestablePropertyModelHandler(new SimpleContext());
        assertFalse(handler.checkFileAttributeSanity(pm));
    }

    @Test
    public void testCheckResourceAttributeSanityTrue() {
        PropertyModel pm = new PropertyModel();
        pm.setResource("someResource");
        pm.setFile(null);
        pm.setName(null);
        pm.setValue(null);

        TestablePropertyModelHandler handler = new TestablePropertyModelHandler(new SimpleContext());
        assertTrue(handler.checkResourceAttributeSanity(pm));
    }

    @Test
    public void testCheckResourceAttributeSanityFalseWhenFilePresent() {
        PropertyModel pm = new PropertyModel();
        pm.setResource("someResource");
        pm.setFile("file.properties"); // illegal combination
        pm.setName(null);
        pm.setValue(null);

        TestablePropertyModelHandler handler = new TestablePropertyModelHandler(new SimpleContext());
        assertFalse(handler.checkResourceAttributeSanity(pm));
    }

    @Test
    public void testCheckValueNameAttributesSanityTrue() {
        PropertyModel pm = new PropertyModel();
        pm.setName("myKey");
        pm.setValue("myValue");
        pm.setFile(null);
        pm.setResource(null);

        TestablePropertyModelHandler handler = new TestablePropertyModelHandler(new SimpleContext());
        assertTrue(handler.checkValueNameAttributesSanity(pm));
    }

    @Test
    public void testCheckValueNameAttributesSanityFalseWhenMissingName() {
        PropertyModel pm = new PropertyModel();
        pm.setName(null);
        pm.setValue("val");
        pm.setFile(null);
        pm.setResource(null);

        TestablePropertyModelHandler handler = new TestablePropertyModelHandler(new SimpleContext());
        assertFalse(handler.checkValueNameAttributesSanity(pm));
    }

    @Test
    public void testHandleFileSuccess() throws Exception {
        // create a temporary properties file
        File propFile = createTempPropertiesFile("myKey", "myValue");

        PropertyModel pm = new PropertyModel();
        pm.setFile(propFile.getAbsolutePath());
        pm.setScopeStr("LOCAL"); // use a known scope
        // ensure other attributes are empty
        pm.setName(null);
        pm.setValue(null);
        pm.setResource(null);

        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());
        TestablePropertyModelHandler handler = new TestablePropertyModelHandler(new SimpleContext());

        handler.handle(mic, pm);

        // property should be visible in the interpretation context
        assertEquals("myValue", mic.getProperty("myKey"));
        // no errors should have been recorded
        assertTrue(handler.getErrorMessages().isEmpty());
    }

    @Test
    public void testHandleFileNotFound() throws Exception {
        PropertyModel pm = new PropertyModel();
        pm.setFile("/non/existent/file.properties");
        pm.setScopeStr("LOCAL");
        pm.setName(null);
        pm.setValue(null);
        pm.setResource(null);

        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());
        TestablePropertyModelHandler handler = new TestablePropertyModelHandler(new SimpleContext());

        handler.handle(mic, pm);

        List<String> errors = handler.getErrorMessages();
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Could not find properties file"));
    }

    @Test
    public void testHandleResourceNotFound() throws Exception {
        PropertyModel pm = new PropertyModel();
        pm.setResource("nonexistent.resource");
        pm.setScopeStr("LOCAL");
        pm.setFile(null);
        pm.setName(null);
        pm.setValue(null);

        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());
        TestablePropertyModelHandler handler = new TestablePropertyModelHandler(new SimpleContext());

        handler.handle(mic, pm);

        List<String> errors = handler.getErrorMessages();
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Could not find resource"));
    }

    @Test
    public void testHandleValueNameSuccessAndTrim() throws Exception {
        PropertyModel pm = new PropertyModel();
        pm.setName("trimKey");
        pm.setValue("   spaced value   ");
        pm.setScopeStr("LOCAL");
        pm.setFile(null);
        pm.setResource(null);

        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());
        TestablePropertyModelHandler handler = new TestablePropertyModelHandler(new SimpleContext());

        handler.handle(mic, pm);

        // value must be trimmed
        assertEquals("spaced value", mic.getProperty("trimKey"));
        assertTrue(handler.getErrorMessages().isEmpty());
    }

    @Test
    public void testHandleInvalidAttributes() throws Exception {
        PropertyModel pm = new PropertyModel(); // leave all attributes null/empty
        pm.setScopeStr("LOCAL");

        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());
        TestablePropertyModelHandler handler = new TestablePropertyModelHandler(new SimpleContext());

        handler.handle(mic, pm);

        List<String> errors = handler.getErrorMessages();
        assertEquals(1, errors.size());
        assertEquals(PropertyModelHandler.INVALID_ATTRIBUTES, errors.get(0));
    }

    @Test
    public void testLoadAndSetPropertiesDirectly() throws Exception {
        // Prepare a properties stream
        Properties props = new Properties();
        props.setProperty("directKey", "directValue");
        // Write to temp file to obtain an InputStream
        File temp = createTempPropertiesFile("directKey", "directValue");
        try (java.io.FileInputStream fis = new java.io.FileInputStream(temp)) {
            ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());
            TestablePropertyModelHandler handler = new TestablePropertyModelHandler(new SimpleContext());
            handler.loadAndSetProperties(mic, fis, Scope.LOCAL);
            assertEquals("directValue", mic.getProperty("directKey"));
        }
    }
}
