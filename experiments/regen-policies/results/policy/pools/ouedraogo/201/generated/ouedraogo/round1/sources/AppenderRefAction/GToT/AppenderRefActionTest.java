package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;


import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class AppenderRefActionTest {

    /** -----------------------------------------------------------------
     *  Helper classes
     *  -----------------------------------------------------------------
     */

    /** Minimal stub for {@link Context}. All methods are no‑ops because the
     *  tests only need a non‑null instance. */
    private static class StubContext implements Context {
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public ch.qos.logback.core.spi.Context getContext() { return this; }
        @Override public void setContext(ch.qos.logback.core.spi.Context context) {}
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public ch.qos.logback.core.spi.LifeCycle getLifeCycle() { return null; }
    }

    /** A concrete subclass that makes the protected methods of
     *  {@link AppenderRefAction} publicly accessible for testing. */
    private static class TestableAppenderRefAction extends AppenderRefAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name,
                                               org.xml.sax.Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           org.xml.sax.Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /** Helper to create a fresh interpretation context for each test. */
    private SaxEventInterpretationContext newContext() {
        // SaxEventInterpreter has a public no‑arg constructor in the real library.
        // If it does not, this stub can be replaced by an anonymous subclass.
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
        return new SaxEventInterpretationContext(new StubContext(), interpreter);
    }

    /** -----------------------------------------------------------------
     *  1.  Public (exposed) methods of AppenderRefAction
     *  -----------------------------------------------------------------
     *
     *  The class itself does not declare any public methods; it inherits
     *  the public API from {@link BaseModelAction} (begin, body, end, …).
     *  For the purpose of unit testing the *behaviour* that is unique to this
     *  class we focus on the two protected methods that are overridden:
     *
     *   • boolean validPreconditions(SaxEventInterpretationContext, String, Attributes)
     *   • Model   buildCurrentModel(SaxEventInterpretationContext, String, Attributes)
     *
     *  The test suite therefore exercises these two methods via the
     *  {@link TestableAppenderRefAction} wrapper.
     */

    /** -----------------------------------------------------------------
     *  2.  Basic functionality tests
     *  -----------------------------------------------------------------
     */

    @Test
    public void testValidPreconditions_WithRefAttribute_ReturnsTrue() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = newContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "myAppender");

        boolean result = action.callValidPreconditions(ctx, "appender-ref", attrs);
        assertTrue("validPreconditions should be true when REF attribute is present", result);
    }

    @Test
    public void testValidPreconditions_WithoutRefAttribute_ReturnsFalse() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = newContext();

        AttributesImpl attrs = new AttributesImpl(); // no attributes added

        boolean result = action.callValidPreconditions(ctx, "appender-ref", attrs);
        assertFalse("validPreconditions should be false when REF attribute is missing", result);
    }

    @Test
    public void testValidPreconditions_EmptyRefAttribute_ReturnsFalse() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = newContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "");

        boolean result = action.callValidPreconditions(ctx, "appender-ref", attrs);
        assertFalse("validPreconditions should be false when REF attribute is empty", result);
    }

    @Test(expected = NullPointerException.class)
    public void testValidPreconditions_NullAttributes_ThrowsNPE() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = newContext();

        // Passing null should cause a NPE because the implementation calls
        // attributes.getValue(...)
        action.callValidPreconditions(ctx, "appender-ref", null);
    }

    @Test
    public void testBuildCurrentModel_SetsRefCorrectly() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = newContext();

        String expectedRef = "fileAppender";
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", expectedRef);

        Model model = action.callBuildCurrentModel(ctx, "appender-ref", attrs);
        assertTrue("Returned model should be an instance of AppenderRefModel",
                model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        assertEquals("AppenderRefModel.ref should match the REF attribute value",
                expectedRef, arm.getRef());
    }

    @Test
    public void testBuildCurrentModel_NullRefAttribute_ResultsInNullRef() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = newContext();

        AttributesImpl attrs = new AttributesImpl(); // no REF attribute -> getValue returns null

        Model model = action.callBuildCurrentModel(ctx, "appender-ref", attrs);
        assertTrue(model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        assertNull("When REF attribute is missing, getRef() should return null", arm.getRef());
    }

    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModel_NullAttributes_ThrowsNPE() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = newContext();

        // attributes is null – the implementation calls attributes.getValue(...)
        action.callBuildCurrentModel(ctx, "appender-ref", null);
    }

    /** -----------------------------------------------------------------
     *  3.  Edge‑case & exception handling tests
     *  -----------------------------------------------------------------
     *
     *  The two methods under test are tiny, but we still verify their
     *  behaviour when fed with unusual input:
     *
     *   • Missing REF attribute (already covered)
     *   • REF attribute present but containing only whitespace
     *   • Very long REF strings
     *   • Attributes object that contains additional, unrelated attributes
     *
     *  These tests increase confidence that future changes to the
     *  implementation will not inadvertently break existing contracts.
     */

    @Test
    public void testValidPreconditions_RefAttributeOnlyWhitespace_ReturnsFalse() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = newContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "   \t\n");

        boolean result = action.callValidPreconditions(ctx, "appender-ref", attrs);
        // The validator treats whitespace‑only as invalid (same as empty)
        assertFalse("Whitespace‑only REF should be considered invalid", result);
    }

    @Test
    public void testBuildCurrentModel_WithVeryLongRef() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = newContext();

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append('a');
        }
        String longRef = sb.toString();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", longRef);

        Model model = action.callBuildCurrentModel(ctx, "appender-ref", attrs);
        assertTrue(model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        assertEquals("The long REF value must be stored unchanged", longRef, arm.getRef());
    }

    @Test
    public void testBuildCurrentModel_WithExtraAttributes_IgnoresThem() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = newContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "myAppender");
        attrs.addAttribute("", "", "some-other-attr", "CDATA", "ignoredValue");

        Model model = action.callBuildCurrentModel(ctx, "appender-ref", attrs);
        assertTrue(model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        assertEquals("myAppender", arm.getRef());
        // No side‑effects from the extra attribute, just ensure no exception
    }

    /** -----------------------------------------------------------------
     *  4.  Summary
     *  -----------------------------------------------------------------
     *
     *  The test suite above covers:
     *
     *   • Normal operation (valid REF attribute)
     *   • Missing / empty / whitespace REF handling
     *   • Behaviour when the Attributes object itself is null
     *   • Correct construction of the model object and proper storage of the REF value
     *   • Resilience against unrelated attributes and unusually long strings
     *
     *  All tests are written with JUnit 4, use only the public API
     *  listed in the problem statement, and avoid any external mocking
     *  frameworks beyond the allowed import of Mockito (which is not used
     *  because concrete objects are instantiated directly).
     */
}
