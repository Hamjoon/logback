package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEventRecorder;


import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.net.*;
import java.util.*;

import org.junit.*;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.*;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.*;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;

/**
 * Unit tests for {@link IncludeAction}. The tests exercise
 * <ul>
 *   <li>attribute validation logic</li>
 *   <li>conversion helpers (URL, file, resource)</li>
 *   <li>stream acquisition and watch‑list registration</li>
 *   <li>model handling performed in {@code end()}</li>
 * </ul>
 * No external mocking frameworks are used – all required collaborators are
 * instantiated directly or via simple test‑specific stubs.
 */
public class IncludeActionTest {

    /** Simple {@link Context} implementation that supplies a no‑op {@link StatusManager}. */
    private static class DummyContext implements Context {
        private final StatusManager sm = new DummyStatusManager();

        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void reset() {}
        @Override public void addStatus(Status status) { sm.add(status); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public List<Status> getStatusManagerList() { return Collections.emptyList(); }
        @Override public StatusManager getStatusManager() { return sm; }
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void setObject(String key, Object value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public void setProperty(String key, String value) {}
        @Override public void setProperty(String key, String value, boolean overwrite) {}
        @Override public void putPropertyIfAbsent(String key, String value) {}
        @Override public void setCopyOfPropertyMap(Map<String, String> propertyMap) {}
        @Override public void addInstanceListener(Object listener) {}
        @Override public void removeInstanceListener(Object listener) {}
        @Override public List<Object> getInstanceListenerList() { return Collections.emptyList(); }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public void setName(String name) {}
        @Override public void setContextBase(ContextBase contextBase) {}
        @Override public ContextBase getContextBase() { return null; }
        @Override public void setContextBase(LoggerContext loggerContext) {}
    }

    /** Very small {@link StatusManager} that just records messages for later inspection. */
    private static class DummyStatusManager implements StatusManager {
        final List<String> messages = new ArrayList<>();

        @Override public void add(Status status) { messages.add(status.getMessage()); }
        @Override public void add(Status status, int i) { add(status); }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public void onReset(LoggerContext loggerContext) {}
        @Override public void onReset(LoggerContext loggerContext, List<StatusListener> list) {}
        @Override public void reset() {}
        @Override public void addListener(StatusListener listener) {}
        @Override public void removeListener(StatusListener listener) {}
        @Override public List<StatusListener> getCopyOfListenersList() { return Collections.emptyList(); }
        @Override public void addInfo(String msg) { messages.add("INFO: " + msg); }
        @Override public void addInfo(String msg, Throwable ex) { messages.add("INFO: " + msg); }
        @Override public void addWarn(String msg) { messages.add("WARN: " + msg); }
        @Override public void addWarn(String msg, Throwable ex) { messages.add("WARN: " + msg); }
        @Override public void addError(String msg) { messages.add("ERROR: " + msg); }
        @Override public void addError(String msg, Throwable ex) { messages.add("ERROR: " + msg); }
        @Override public void addStatusListener(StatusListener listener) {}
        @Override public void removeStatusListener(StatusListener listener) {}
        @Override public void clear() {}
        @Override public void addInfo(String msg, Throwable t, int i) {}
        @Override public void addWarn(String msg, Throwable t, int i) {}
        @Override public void addError(String msg, Throwable t, int i) {}
        @Override public void addInfo(String msg, Throwable t, String s) {}
        @Override public void addWarn(String msg, Throwable t, String s) {}
        @Override public void addError(String msg, Throwable t, String s) {}
        @Override public void addInfo(String msg, Throwable t, String s, String s1) {}
        @Override public void addWarn(String msg, Throwable t, String s, String s1) {}
        @Override public void addError(String msg, Throwable t, String s, String s1) {}
        @Override public void addInfo(String msg, Throwable t, String s, String s1, String s2) {}
        @Override public void addWarn(String msg, Throwable t, String s, String s1, String s2) {}
        @Override public void addError(String msg, Throwable t, String s, String s1, String s2) {}
    }

    /** Minimal {@link SaxEventInterpreter} whose {@code getEventPlayer()} returns a stub that accepts events. */
    private static class DummySaxEventInterpreter implements SaxEventInterpreter {
        private final DummyEventPlayer player = new DummyEventPlayer();

        @Override public void interpret(SaxEvent event) throws JoranException {}
        @Override public void setInterpretationContext(SaxEventInterpretationContext ic) {}
        @Override public SaxEventInterpretationContext getInterpretationContext() { return null; }
        @Override public EventPlayer getEventPlayer() { return player; }
        @Override public void setEventPlayer(EventPlayer eventPlayer) {}
        @Override public void addModel(Model model) {}
        @Override public void setCurrentModel(Model model) {}
        @Override public Model getCurrentModel() { return null; }
        @Override public void pushModel(Model model) {}
        @Override public Model popModel() { return null; }
        @Override public void setModelStack(Stack<Model> modelStack) {}
        @Override public Stack<Model> getModelStack() { return null; }
        @Override public void setModel(Stack<Model> modelStack) {}
        @Override public void setSaxEventRecorder(SaxEventRecorder recorder) {}
        @Override public void setErrorCount(int count) {}
        @Override public int getErrorCount() { return 0; }
    }

    /** Stub for the {@link EventPlayer} used by the dummy interpreter. */
    private static class DummyEventPlayer implements EventPlayer {
        final List<List<SaxEvent>> received = new ArrayList<>();

        @Override public void addEventsDynamically(List<SaxEvent> events, int offset) {
            // store the events for verification – the real implementation would insert them.
            received.add(new ArrayList<>(events));
        }
        @Override public void addEvent(SaxEvent e) {}
        @Override public void addEvent(SaxEvent e, int offset) {}
    }

    private IncludeAction action;
    private DummyContext context;
    private SaxEventInterpretationContext ec;

    @Before
    public void setUp() {
        context = new DummyContext();
        DummySaxEventInterpreter interpreter = new DummySaxEventInterpreter();
        ec = new SaxEventInterpretationContext(context, interpreter);
        action = new IncludeAction();
        action.setContext(context);
    }

    /* --------------------------------------------------------------------- */
    /* Helper to invoke private methods via reflection                      */
    private static Object invokePrivate(Object target, String name, Class<?>[] paramTypes, Object... args)
            throws Exception {
        java.lang.reflect.Method m = target.getClass().getDeclaredMethod(name, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /* --------------------------------------------------------------------- */
    @Test
    public void testCheckAttributes_NoAttribute_ReturnsFalse() throws Exception {
        AttributesImpl attrs = new AttributesImpl(); // empty
        boolean result = (boolean) invokePrivate(action, "checkAttributes",
                new Class[]{Attributes.class}, attrs);
        assertFalse(result);
        // an error message should have been recorded
        assertThat(((DummyStatusManager) context.getStatusManager()).messages,
                hasItem(containsString("One of \"path\", \"resource\" or \"url\" attributes must be set.")));
    }

    @Test
    public void testCheckAttributes_TwoAttributes_ReturnsFalse() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "file", "CDATA", "a.txt");
        attrs.addAttribute("", "", "url", "CDATA", "http://example.com");
        boolean result = (boolean) invokePrivate(action, "checkAttributes",
                new Class[]{Attributes.class}, attrs);
        assertFalse(result);
        assertThat(((DummyStatusManager) context.getStatusManager()).messages,
                hasItem(containsString("Only one of \"file\", \"url\" or \"resource\" attributes should be set.")));
    }

    @Test
    public void testCheckAttributes_ExactlyOne_ReturnsTrue() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "resource", "CDATA", "my/resource.txt");
        boolean result = (boolean) invokePrivate(action, "checkAttributes",
                new Class[]{Attributes.class}, attrs);
        assertTrue(result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    public void testAttributeToURL_ValidAndInvalid() throws Exception {
        // valid URL
        URL url = action.attributeToURL("http://www.example.com");
        assertNotNull(url);
        assertEquals("http", url.getProtocol());

        // invalid URL – should return null and log an error
        URL bad = action.attributeToURL("ht tp://bad url");
        assertNull(bad);
        assertThat(((DummyStatusManager) context.getStatusManager()).messages,
                hasItem(containsString("URL [ht tp://bad url] is not well formed.")));
    }

    @Test
    public void testOpenURL_SuccessAndFailure() throws Exception {
        // success – create a temporary file and obtain its URL
        File tmp = File.createTempFile("incact-test", ".txt");
        tmp.deleteOnExit();
        try (Writer w = new FileWriter(tmp)) {
            w.write("hello");
        }
        URL fileUrl = tmp.toURI().toURL();
        InputStream is = action.openURL(fileUrl);
        assertNotNull(is);
        is.close();

        // failure – point to a non‑existent file; optional flag set to true suppresses warning
        java.lang.reflect.Field optField = IncludeAction.class.getDeclaredField("optional");
        optField.setAccessible(true);
        optField.set(action, true); // make it optional

        URL missingUrl = new File(tmp.getParentFile(), "does-not-exist-" + System.nanoTime()).toURI().toURL();
        InputStream missing = action.openURL(missingUrl);
        assertNull(missing);
        // no warning should have been added because optional == true
        assertThat(((DummyStatusManager) context.getStatusManager()).messages,
                not(hasItem(containsString("Failed to open"))));
    }

    @Test
    public void testResourceAsURL_ExistingAndMissing() throws Exception {
        // Existing resource – use a class that is guaranteed to be on the classpath
        String existing = IncludeAction.class.getName().replace('.', '/') + ".class";
        URL resUrl = action.resourceAsURL(existing);
        assertNotNull(resUrl);

        // Missing resource – optional flag true to avoid warning
        java.lang.reflect.Field optField = IncludeAction.class.getDeclaredField("optional");
        optField.setAccessible(true);
        optField.set(action, true);
        URL missing = action.resourceAsURL("some/unknown/resource.xyz");
        assertNull(missing);
    }

    @Test
    public void testFilePathAsURL() throws Exception {
        File tmp = File.createTempFile("incact-file", ".txt");
        tmp.deleteOnExit();
        URL url = action.filePathAsURL(tmp.getAbsolutePath());
        assertNotNull(url);
        assertEquals("file", url.getProtocol());
    }

    @Test
    public void testGetInputURL_FileAttribute() throws Exception {
        File tmp = File.createTempFile("incact-geturl", ".txt");
        tmp.deleteOnExit();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "file", "CDATA", tmp.getAbsolutePath());

        URL result = (URL) invokePrivate(action, "getInputURL",
                new Class[]{SaxEventInterpretationContext.class, Attributes.class}, ec, attrs);
        assertNotNull(result);
        assertEquals("file", result.getProtocol());

        // verify that attributeInUse was set to the substituted value
        java.lang.reflect.Field attrField = IncludeAction.class.getDeclaredField("attributeInUse");
        attrField.setAccessible(true);
        String attrInUse = (String) attrField.get(action);
        assertEquals(tmp.getAbsolutePath(), attrInUse);
    }

    @Test
    public void testGetInputStream_RegistersWatchList() throws Exception {
        File tmp = File.createTempFile("incact-stream", ".txt");
        tmp.deleteOnExit();
        try (Writer w = new FileWriter(tmp)) {
            w.write("content");
        }

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "file", "CDATA", tmp.getAbsolutePath());

        InputStream is = action.getInputStream(ec, attrs);
        assertNotNull(is);
        // read a byte to be sure the stream is functional
        assertTrue(is.read() != -1);
        is.close();

        // The static watch‑list util should now have a main watch URL set to the file URL.
        URL watched = ConfigurationWatchListUtil.getMainWatchURL(context);
        assertNotNull(watched);
        assertEquals(tmp.getAbsolutePath(), new File(watched.getPath()).getAbsolutePath());
    }

    @Test
    public void testEnd_WithParentModelAddsSubModel() throws Exception {
        // Prepare parent and include models and push them onto the context stack
        Model parent = new Model() {};
        IncludeModel include = new IncludeModel();
        // make the include model the top of the stack
        ec.pushModel(parent);
        ec.pushModel(include);

        // inject the models into the action (they are private, use reflection)
        java.lang.reflect.Field parentField = IncludeAction.class.getDeclaredField("parentModel");
        java.lang.reflect.Field includeField = IncludeAction.class.getDeclaredField("includeModel");
        parentField.setAccessible(true);
        includeField.setAccessible(true);
        parentField.set(action, parent);
        includeField.set(action, include);

        // invoke end()
        action.end(ec, "included");

        // after end(), the include model should have been added as a sub‑model of parent
        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasItem((Model) include));

        // the include model must have been popped from the stack
        assertEquals(parent, ec.peekModel());
    }

    @Test
    public void testEnd_WithMismatchedModelLogsWarning() throws Exception {
        // push a different model on the stack (not the includeModel)
        Model other = new Model() {};
        ec.pushModel(other);

        // set includeModel to a new instance that is NOT on the stack
        IncludeModel include = new IncludeModel();
        java.lang.reflect.Field includeField = IncludeAction.class.getDeclaredField("includeModel");
        includeField.setAccessible(true);
        includeField.set(action, include);

        // ensure optional flag is false so warning is recorded
        java.lang.reflect.Field optField = IncludeAction.class.getDeclaredField("optional");
        optField.setAccessible(true);
        optField.set(action, false);

        action.end(ec, "included");

        // warning should have been added to the status manager
        assertThat(((DummyStatusManager) context.getStatusManager()).messages,
                hasItem(containsString("The object at the of the stack is not the model")));
    }

    @Test
    public void testCreateModelForAlternateUse_PushesIncludeModel() throws Exception {
        // Attributes with file attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "file", "CDATA", "/tmp/doesnotmatter");

        // invoke the private method
        invokePrivate(action, "createModelForAlternateUse",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class, String.class},
                ec, "included", attrs, null);

        // After invocation the top of the model stack must be an IncludeModel
        Model top = ec.peekModel();
        assertTrue(top instanceof IncludeModel);
        IncludeModel inc = (IncludeModel) top;
        assertEquals("/tmp/doesnotmatter", inc.getFile());
        assertEquals("included", inc.getTag());
        // optional attribute should be stored as string (null in this case)
        assertNull(inc.getOptional());
    }

    @Test
    public void testTrimHeadAndTail_RemovesIncludedTags() throws Exception {
        // Build a recorder with a fake event list containing <included> at both ends
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        // Using reflection to set the internal list
        List<SaxEvent> list = new ArrayList<>();
        // first event – <included>
        SaxEvent first = new SaxEvent() {
            public final String namespaceURI = "";
            public final String localName = "";
            public final String qName = JoranConstants.INCLUDED_TAG;
            public final Locator locator = null;
            public String getLocalName() { return localName; }
            public Locator getLocator() { return locator; }
            public String getNamespaceURI() { return namespaceURI; }
            public String getQName() { return qName; }
        };
        // middle event – something else
        SaxEvent middle = new SaxEvent() {
            public final String namespaceURI = "";
            public final String localName = "";
            public final String qName = "other";
            public final Locator locator = null;
            public String getLocalName() { return localName; }
            public Locator getLocator() { return locator; }
            public String getNamespaceURI() { return namespaceURI; }
            public String getQName() { return qName; }
        };
        // last event – </included>
        SaxEvent last = new SaxEvent() {
            public final String namespaceURI = "";
            public final String localName = "";
            public final String qName = JoranConstants.INCLUDED_TAG;
            public final Locator locator = null;
            public String getLocalName() { return localName; }
            public Locator getLocator() { return locator; }
            public String getNamespaceURI() { return namespaceURI; }
            public String getQName() { return qName; }
        };
        list.add(first);
        list.add(middle);
        list.add(last);

        // inject the list into the recorder via reflection
        java.lang.reflect.Field listField = SaxEventRecorder.class.getDeclaredField("saxEventList");
        listField.setAccessible(true);
        listField.set(recorder, list);

        // invoke trimHeadAndTail
        invokePrivate(action, "trimHeadAndTail", new Class[]{SaxEventRecorder.class}, recorder);

        List<SaxEvent> after = (List<SaxEvent>) listField.get(recorder);
        assertEquals(1, after.size());
        assertEquals("other", after.get(0).getQName());
    }
}
