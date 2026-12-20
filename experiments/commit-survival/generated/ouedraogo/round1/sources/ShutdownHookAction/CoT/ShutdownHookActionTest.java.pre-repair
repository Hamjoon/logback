package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ShutdownHookActionTest {

    /** -----------------------------------------------------------------------
     *  Helper classes – lightweight concrete implementations of library interfaces
     *  ---------------------------------------------------------------------*/

    /** Minimal {@link Context} implementation – no behaviour required for the tests. */
    private static class StubContext implements Context {
        // all methods are optional for the current test suite; we leave them empty.
    }

    /** Minimal {@link SaxEventInterpreter} implementation – no behaviour required. */
    private static class StubSaxEventInterpreter implements SaxEventInterpreter {
        // nothing to implement for the current tests
    }

    /** Simple {@link Attributes} implementation backed by a map. */
    private static class StubAttributes implements Attributes {
        private final Map<String, String> map = new HashMap<>();

        void setValue(String qName, String value) {
            map.put(qName, value);
        }

        @Override
        public int getLength() {
            return map.size();
        }

        @Override
        public String getURI(int index) {
            return "";
        }

        @Override
        public String getLocalName(int index) {
            return "";
        }

        @Override
        public String getQName(int index) {
            int i = 0;
            for (String key : map.keySet()) {
                if (i == index) return key;
                i++;
            }
            return null;
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            return map.get(getQName(index));
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            int i = 0;
            for (String key : map.keySet()) {
                if (key.equals(qName)) return i;
                i++;
            }
            return -1;
        }

        @Override
        public String getType(String uri, String localName) {
            return "CDATA";
        }

        @Override
        public String getType(String qName) {
            return "CDATA";
        }

        @Override
        public String getValue(String uri, String localName) {
            return null;
        }

        @Override
        public String getValue(String qName) {
            return map.get(qName);
        }
    }

    /** -----------------------------------------------------------------------
     *  A concrete subclass exposing the protected methods of {@link ShutdownHookAction}
     *  for direct unit testing.
     *  ---------------------------------------------------------------------*/
    private static class TestableShutdownHookAction extends ShutdownHookAction {
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext ic, String name, Attributes attributes) {
            return super.validPreconditions(ic, name, attributes);
        }

        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext ic, String name, Attributes attributes) {
            return super.buildCurrentModel(ic, name, attributes);
        }
    }

    /** -----------------------------------------------------------------------
     *  1. PUBLIC METHOD LIST (including inherited public methods)
     *  ---------------------------------------------------------------------*
     *
     *  From BaseModelAction (public):
     *   - void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException
     *   - void body(SaxEventInterpretationContext, String) throws ActionException
     *   - void end(SaxEventInterpretationContext, String) throws ActionException
     *
     *  From ShutdownHookAction (protected overrides, exercised via the subclass above):
     *   - boolean validPreconditions(SaxEventInterpretationContext, String, Attributes)
     *   - Model buildCurrentModel(SaxEventInterpretationContext, String, Attributes)
     *
     */

    /** -----------------------------------------------------------------------
     *  2. BASIC TESTS – happy‑path verification
     *  ---------------------------------------------------------------------*/

    @Test
    public void testValidPreconditionsAlwaysTrue() {
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretContextFactory().create();
        StubAttributes attrs = new StubAttributes();
        attrs.setValue(Action.CLASS_ATTRIBUTE, "some.Class");

        assertTrue("validPreconditions should always return true", action.validPreconditions(ctx, "shutdownHook", attrs));
    }

    @Test
    public void testValidPreconditionsWithNullAttributes() {
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretContextFactory().create();

        // passing null for attributes – the method does not dereference it
        assertTrue("validPreconditions must return true even when attributes are null",
                action.validPreconditions(ctx, "shutdownHook", null));
    }

    @Test
    public void testBuildCurrentModelCreatesShutdownHookModelWithClassName() throws Exception {
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretContextFactory().create();

        StubAttributes attrs = new StubAttributes();
        String expectedClassName = "com.example.MyShutdownHook";
        attrs.setValue(Action.CLASS_ATTRIBUTE, expectedClassName);

        Model model = action.buildCurrentModel(ctx, "shutdownHook", attrs);
        assertNotNull("Model returned by buildCurrentModel must not be null", model);
        assertThat("Model must be an instance of ShutdownHookModel", model, instanceOf(ShutdownHookModel.class));

        // Use reflection to verify that the className property was set correctly
        java.lang.reflect.Field classNameField = model.getClass().getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        Object actual = classNameField.get(model);
        assertEquals("Class name should be stored in the model", expectedClassName, actual);
    }

    @Test
    public void testBuildCurrentModelHandlesMissingClassAttribute() throws Exception {
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretContextFactory().create();

        StubAttributes attrs = new StubAttributes(); // no CLASS_ATTRIBUTE set

        Model model = action.buildCurrentModel(ctx, "shutdownHook", attrs);
        assertNotNull("Model must still be created when CLASS_ATTRIBUTE is missing", model);
        assertThat(model, instanceOf(ShutdownHookModel.class));

        // The internal className field should be null
        java.lang.reflect.Field classNameField = model.getClass().getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        Object actual = classNameField.get(model);
        assertNull("className should be null when attribute is absent", actual);
    }

    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModelThrowsNPEWhenAttributesIsNull() {
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretContextFactory().create();

        // attributes == null -> NPE expected because the method calls attributes.getValue(...)
        action.buildCurrentModel(ctx, "shutdownHook", null);
    }

    /** -----------------------------------------------------------------------
     *  3. EDGE‑CASE / EXCEPTION TESTS – behaviour under unusual inputs
     *  ---------------------------------------------------------------------*/

    @Test
    public void testBuildCurrentModelWithEmptyClassName() throws Exception {
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretContextFactory().create();

        StubAttributes attrs = new StubAttributes();
        attrs.setValue(Action.CLASS_ATTRIBUTE, ""); // empty string

        Model model = action.buildCurrentModel(ctx, "shutdownHook", attrs);
        assertNotNull(model);
        assertThat(model, instanceOf(ShutdownHookModel.class));

        java.lang.reflect.Field classNameField = model.getClass().getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        Object actual = classNameField.get(model);
        assertEquals("Empty class name should be stored as empty string", "", actual);
    }

    @Test
    public void testBuildCurrentModelWithWhitespaceClassName() throws Exception {
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretContextFactory().create();

        StubAttributes attrs = new StubAttributes();
        String whitespace = "   ";
        attrs.setValue(Action.CLASS_ATTRIBUTE, whitespace);

        Model model = action.buildCurrentModel(ctx, "shutdownHook", attrs);
        assertNotNull(model);
        assertThat(model, instanceOf(ShutdownHookModel.class));

        java.lang.reflect.Field classNameField = model.getClass().getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        Object actual = classNameField.get(model);
        assertEquals("Whitespace class name should be stored as‑is", whitespace, actual);
    }

    /** -----------------------------------------------------------------------
     *  4. INTEGRATION‑STYLE TEST – exercising the public `begin` method
     *  ---------------------------------------------------------------------*/

    @Test
    public void testBeginPushesShutdownHookModelOntoContextStack() throws ActionException, Exception {
        ShutdownHookAction action = new ShutdownHookAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretContextFactory().create();

        StubAttributes attrs = new StubAttributes();
        String className = "org.example.Hook";
        attrs.setValue(Action.CLASS_ATTRIBUTE, className);

        // Ensure the model stack is initially empty
        assertTrue("Model stack should be empty before begin()", ctx.isModelStackEmpty());

        // Invoke the public API
        action.begin(ctx, "shutdownHook", attrs);

        // After begin, a model must be on the stack
        assertFalse("Model stack should contain a model after begin()", ctx.isModelStackEmpty());

        Model top = ctx.peekModel();
        assertNotNull("Top model on stack must not be null", top);
        assertThat(top, instanceOf(ShutdownHookModel.class));

        // Verify that the stored class name matches the attribute value
        java.lang.reflect.Field classNameField = top.getClass().getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        Object actual = classNameField.get(top);
        assertEquals("Class name stored in model must match attribute value", className, actual);
    }

    /** -----------------------------------------------------------------------
     *  Helper factory to create a ready‑to‑use {@link SaxEventInterpretationContext}
     *  ---------------------------------------------------------------------*/
    private static class SaxEventInterpretContextFactory {
        SaxEventInterpretationContext create() {
            Context ctx = new StubContext();
            SaxEventInterpreter interpreter = new StubSaxEventInterpreter();
            return new SaxEventInterpretationContext(ctx, interpreter);
        }
    }
}
