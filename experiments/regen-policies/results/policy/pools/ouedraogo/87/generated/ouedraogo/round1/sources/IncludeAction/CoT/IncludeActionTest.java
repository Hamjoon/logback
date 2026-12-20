package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.Model;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.List;
import java.util.Stack;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link IncludeAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API methods {@code begin(...)} and {@code end(...)}.</li>
 *   <li>Correct population of {@link IncludeModel} from XML attributes.</li>
 *   <li>Interaction with {@link SaxEventInterpretationContext} model stack.</li>
 *   <li>Edge‑cases such as missing attributes, absent parent model and the {@code inError} flag.</li>
 * </ul>
 */
public class IncludeActionTest {

    private IncludeAction action;
    private TestContext context;
    private SaxEventInterpretationContext seic;

    /**
     * Minimal {@link Context} implementation required for the tests.
     */
    private static class TestContext implements Context {

        @Override public String getName() { return "test"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) { /* no‑op */ }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addLifeCycleListener(ch.qos.logback.core.spi.LifeCycleListener listener) { /* no‑op */ }
        @Override public void removeLifeCycleListener(ch.qos.logback.core.spi.LifeCycleListener listener) { /* no‑op */ }
        @Override public List<ch.qos.logback.core.spi.LifeCycleListener> getLifeCycleListeners() { return null; }
        @Override public void start() { /* no‑op */ }
        @Override public void stop() { /* no‑op */ }
        @Override public boolean isStarted() { return true; }
        @Override public void register(Object key, Object value) { /* no‑op */ }
        @Override public Object getObject(String key) { return null; }
        @Override public Object getObject(String key, Object defaultValue) { return defaultValue; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public void removeObject(String key) { /* no‑op */ }
        @Override public java.util.Map<String, Object> getCopyOfPropertyMap() { return null; }
        @Override public void reset() { /* no‑op */ }
        @Override public void putProperty(String key, String value) { /* no‑op */ }
        @Override public String getProperty(String key) { return null; }
        @Override public String getProperty(String key, String defaultValue) { return defaultValue; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMapAsString() { return null; }
        @Override public void addInstanceListener(Object listener) { /* no‑op */ }
        @Override public void removeInstanceListener(Object listener) { /* no‑op */ }
        @Override public java.util.Collection<Object> getInstanceListeners() { return null; }
    }

    /**
     * Minimal {@link SaxEventInterpreter} implementation – the tests do not need any
     * interpreter behaviour, therefore an empty subclass is sufficient.
     */
    private static class DummyInterpreter extends SaxEventInterpreter {
        // No additional behaviour required for the current test suite.
    }

    @Before
    public void setUp() {
        action = new IncludeAction();
        context = new TestContext();
        seic = new SaxEventInterpretationContext(context, new DummyInterpreter());
    }

    /**
     * Helper that creates an {@link AttributesImpl} populated with the supplied
     * attribute values. Null values are omitted (to simulate missing attributes).
     */
    private AttributesImpl makeAttributes(String file, String url, String resource, String optional) {
        AttributesImpl attrs = new AttributesImpl();
        if (file != null) {
            attrs.addAttribute("", IncludeAction.FILE_ATTR, IncludeAction.FILE_ATTR, "CDATA", file);
        }
        if (url != null) {
            attrs.addAttribute("", IncludeAction.URL_ATTR, IncludeAction.URL_ATTR, "CDATA", url);
        }
        if (resource != null) {
            attrs.addAttribute("", IncludeAction.RESOURCE_ATTR, IncludeAction.RESOURCE_ATTR, "CDATA", resource);
        }
        if (optional != null) {
            attrs.addAttribute("", IncludeAction.OPTIONAL_ATTR, IncludeAction.OPTIONAL_ATTR, "CDATA", optional);
        }
        return attrs;
    }

    @Test
    public void testBegin_PopulatesIncludeModelAndPushesIt() throws ActionException {
        AttributesImpl attrs = makeAttributes("myFile.xml", "http://example.com/conf.xml",
                "myResource", "true");

        action.begin(seic, "include", attrs);

        // The IncludeModel should be on top of the stack
        Model top = seic.peekModel();
        assertTrue("Top of stack must be an IncludeModel", top instanceof IncludeModel);
        IncludeModel includeModel = (IncludeModel) top;

        // Verify that each attribute has been transferred correctly
        assertEquals("myFile.xml", includeModel.getFile());
        assertEquals("http://example.com/conf.xml", includeModel.getUrl());
        assertEquals("myResource", includeModel.getResource());
        assertEquals("true", includeModel.getOptional());

        // The tag name and line number are also set
        assertEquals("include", includeModel.getTag());
        assertTrue("Line number should be non‑negative", includeModel.getLineNumber() >= 0);
    }

    @Test
    public void testBegin_WithMissingAttributes_LeavesFieldsNull() throws ActionException {
        // Only the optional attribute is supplied; file, url and resource are omitted
        AttributesImpl attrs = makeAttributes(null, null, null, "false");

        action.begin(seic, "include", attrs);
        IncludeModel includeModel = (IncludeModel) seic.peekModel();

        assertNull("File attribute should be null when not supplied", includeModel.getFile());
        assertNull("URL attribute should be null when not supplied", includeModel.getUrl());
        assertNull("Resource attribute should be null when not supplied", includeModel.getResource());
        assertEquals("false", includeModel.getOptional());
    }

    @Test
    public void testEnd_WithParent_AddsSubModelAndPopsStack() throws ActionException {
        // Prepare a parent model and push it before calling begin()
        Model parent = new Model() { };
        seic.pushModel(parent);

        AttributesImpl attrs = makeAttributes("file.xml", null, null, null);
        action.begin(seic, "include", attrs);

        // At this point the stack contains: [parent, includeModel]
        assertEquals(2, seic.getCopyOfModelStack().size());

        // Call end()
        action.end(seic, "include");

        // The include model should have been added to the parent
        List<Model> subModels = parent.getSubModels();
        assertEquals(1, subModels.size());
        assertSame("Parent's sub‑model must be the IncludeModel created in begin()", 
                action.includeModel, subModels.get(0));

        // The stack must have been popped back to only the parent model
        assertEquals(1, seic.getCopyOfModelStack().size());
        assertSame(parent, seic.peekModel());
    }

    @Test
    public void testEnd_WithoutParent_DoesNotPopOrAdd() throws ActionException {
        // No parent is pushed – the stack will contain only the IncludeModel after begin()
        AttributesImpl attrs = makeAttributes(null, null, null, null);
        action.begin(seic, "include", attrs);

        // Verify initial stack size
        assertEquals(1, seic.getCopyOfModelStack().size());

        // Call end()
        action.end(seic, "include");

        // Stack size must remain unchanged
        assertEquals(1, seic.getCopyOfModelStack().size());

        // Since there is no parent, the IncludeModel should not be attached anywhere
        // (the only way to verify this is that the parentModel field stays null)
        assertNull("parentModel should be null when no parent was present", action.parentModel);
    }

    @Test
    public void testEnd_WhenInErrorFlagIsTrue_SkipsProcessing() throws ActionException {
        // Push a parent model so we can detect whether pop/add would have happened
        Model parent = new Model() { };
        seic.pushModel(parent);

        AttributesImpl attrs = makeAttributes("file.xml", null, null, null);
        action.begin(seic, "include", attrs);

        // Simulate an error condition
        action.inError = true;

        // Capture stack size before calling end()
        int sizeBefore = seic.getCopyOfModelStack().size();

        action.end(seic, "include");

        // Stack size must be unchanged because the method should return early
        assertEquals(sizeBefore, seic.getCopyOfModelStack().size());

        // Parent must not have received the include model as a sub‑model
        assertTrue("Parent should have no sub‑models when inError is true", parent.getSubModels().isEmpty());
    }

    @Test
    public void testEnd_ModelStackCorruption_LogsWarningButContinues() throws ActionException {
        // Create a mismatched stack situation: push a dummy model, then begin()
        Model dummy = new Model() { };
        seic.pushModel(dummy); // this will become parentModel
        // Push another dummy so the top of the stack is NOT the IncludeModel after begin()
        Model stray = new Model() { };
        seic.pushModel(stray);

        // Now begin – it will push IncludeModel on top, making the stack:
        // [dummy, stray, includeModel]
        AttributesImpl attrs = makeAttributes(null, null, null, null);
        action.begin(seic, "include", attrs);

        // Manually pop the includeModel to simulate corruption
        seic.popModel(); // now top is stray, not includeModel

        // Run end – it should detect the mismatch and issue warnings via addWarn()
        // Since addWarn writes to the internal status manager, we simply verify that
        // no exception is thrown and the method returns gracefully.
        action.end(seic, "include");

        // The stack should remain unchanged (still contains dummy and stray)
        Stack<Model> stackCopy = seic.getCopyOfModelStack();
        assertEquals(2, stackCopy.size());
        assertSame(stray, stackCopy.peek());
    }
}
