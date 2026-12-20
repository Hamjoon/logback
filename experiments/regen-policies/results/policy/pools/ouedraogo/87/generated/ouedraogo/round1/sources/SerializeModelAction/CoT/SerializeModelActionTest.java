package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SerializeModelAction}.
 *
 * <p>
 * The class under test only overrides the {@code protected Model buildCurrentModel(...)} method.
 * All other public methods (begin, body, end) are inherited from {@link BaseModelAction}.
 * The tests therefore focus on:
 * <ul>
 *   <li>Correct creation of a {@link SerializeModelModel} instance.</li>
 *   <li>Proper handling of the {@code file} attribute (present, missing, empty, null).</li>
 *   <li>Behaviour of the inherited public methods when invoked with minimal, valid arguments.</li>
 *   <li>Edge‑case handling such as a {@code null} {@link Attributes} argument.</li>
 * </ul>
 * </p>
 */
public class SerializeModelActionTest {

    /**
     * Helper subclass that makes the protected {@code buildCurrentModel} method
     * accessible for testing.
     */
    private static class TestableSerializeModelAction extends SerializeModelAction {
        public Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                             String name,
                                             Attributes attrs) {
            // Directly call the protected method from the subclass.
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Minimal {@link Context} implementation required to instantiate a
     * {@link SaxEventInterpretationContext}. The real Logback {@code Context}
     * interface has many methods; for the purpose of these tests only the
     * methods declared in the interface are needed and can be left as no‑ops.
     */
    private static class SimpleContext implements ch.qos.logback.core.Context {
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public ch.qos.logback.core.spi.LifeCycle getLifeCycle() { return null; }
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public boolean isStarted() { return true; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public void setStatusManager(ch.qos.logback.core.status.StatusManager sm) {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setMaximumCallerDataDepth(int i) {}
        @Override public int getMaximumCallerDataDepth() { return 0; }
        @Override public void addTurboFilter(ch.qos.logback.core.spi.TurboFilter tf) {}
        @Override public java.util.List<ch.qos.logback.core.spi.TurboFilter> getTurboFilterList() { return java.util.Collections.emptyList(); }
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public java.util.Map<String, Object> getObjectMap() { return java.util.Collections.emptyMap(); }
    }

    /**
     * Helper method to create a {@link SaxEventInterpretationContext} with a
     * simple, non‑null {@link Context}. The {@link SaxEventInterpreter} argument
     * is not needed for the tests and can safely be {@code null}.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(new SimpleContext(), null);
    }

    // -----------------------------------------------------------------------
    // 1. Tests for the protected buildCurrentModel method (exposed via subclass)
    // -----------------------------------------------------------------------

    @Test
    public void testBuildCurrentModelCreatesSerializeModelModel() {
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        Attributes attrs = new AttributesImpl(); // no attributes at all
        Model model = action.invokeBuildCurrentModel(createInterpretationContext(),
                                                     "serialize",
                                                     attrs);

        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of SerializeModelModel",
                model instanceof SerializeModelModel);
    }

    @Test
    public void testBuildCurrentModelSetsFileAttributeWhenPresent() {
        TestableSerializeModelAction action = new TestableSerializeModelAction();

        AttributesImpl attrs = new AttributesImpl();
        String expectedFile = "target/serialized.xml";
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", expectedFile);

        Model model = action.invokeBuildCurrentModel(createInterpretationContext(),
                                                     "serialize",
                                                     attrs);

        assertTrue(model instanceof SerializeModelModel);
        SerializeModelModel smm = (SerializeModelModel) model;
        assertEquals("File attribute should be stored in the model",
                     expectedFile, smm.getFile());
    }

    @Test
    public void testBuildCurrentModelFileAttributeAbsentResultsInNull() {
        TestableSerializeModelAction action = new TestableSerializeModelAction();

        // AttributesImpl without FILE_ATTRIBUTE
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "someOtherAttr", "CDATA", "value");

        Model model = action.invokeBuildCurrentModel(createInterpretationContext(),
                                                     "serialize",
                                                     attrs);

        assertTrue(model instanceof SerializeModelModel);
        SerializeModelModel smm = (SerializeModelModel) model;
        assertNull("File should be null when FILE_ATTRIBUTE is missing", smm.getFile());
    }

    @Test
    public void testBuildCurrentModelFileAttributeEmptyString() {
        TestableSerializeModelAction action = new TestableSerializeModelAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "");

        Model model = action.invokeBuildCurrentModel(createInterpretationContext(),
                                                     "serialize",
                                                     attrs);

        assertTrue(model instanceof SerializeModelModel);
        SerializeModelModel smm = (SerializeModelModel) model;
        assertEquals("File attribute should be the empty string when provided as such",
                     "", smm.getFile());
    }

    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModelWithNullAttributesThrowsNPE() {
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        // Passing null should cause a NPE because the implementation calls
        // attributes.getValue(...)
        action.invokeBuildCurrentModel(createInterpretationContext(),
                                       "serialize",
                                       null);
    }

    @Test
    public void testBuildCurrentModelReturnsNewInstanceEachCall() {
        TestableSerializeModelAction action = new TestableSerializeModelAction();

        AttributesImpl attrs1 = new AttributesImpl();
        attrs1.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "file1.xml");

        AttributesImpl attrs2 = new AttributesImpl();
        attrs2.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "file2.xml");

        Model model1 = action.invokeBuildCurrentModel(createInterpretationContext(),
                                                      "serialize",
                                                      attrs1);
        Model model2 = action.invokeBuildCurrentModel(createInterpretationContext(),
                                                      "serialize",
                                                      attrs2);

        assertNotSame("Each invocation should produce a distinct Model instance", model1, model2);
        assertEquals("First model file should match first attribute",
                     "file1.xml", ((SerializeModelModel) model1).getFile());
        assertEquals("Second model file should match second attribute",
                     "file2.xml", ((SerializeModelModel) model2).getFile());
    }

    // -----------------------------------------------------------------------
    // 2. Tests for the public inherited methods (begin, body, end)
    // -----------------------------------------------------------------------

    @Test
    public void testBeginDoesNotThrowWhenPreconditionsPass() throws ActionException {
        SerializeModelAction action = new SerializeModelAction();

        // Build a minimal but valid Attributes instance containing the FILE attribute.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "someFile.xml");

        // The BaseModelAction implementation of begin may push the model onto the
        // context stack. We are only interested that no exception is thrown.
        action.begin(createInterpretationContext(), "serialize", attrs);
    }

    @Test
    public void testBodyIsNoOpAndDoesNotThrow() throws ActionException {
        SerializeModelAction action = new SerializeModelAction();
        // According to BaseModelAction, the default body implementation does nothing.
        action.body(createInterpretationContext(), "some body text");
    }

    @Test
    public void testEndDoesNotThrowWhenModelStackIsProperlyManaged() throws ActionException {
        SerializeModelAction action = new SerializeModelAction();

        // Simulate a normal lifecycle: begin -> end.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "file.xml");
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // begin should push a model onto the stack; end should pop it.
        action.begin(ctx, "serialize", attrs);
        // No exception expected on end.
        action.end(ctx, "serialize");
    }

    @Test(expected = ActionException.class)
    public void testBeginThrowsActionExceptionWhenPreconditionsFail() throws ActionException {
        // The BaseModelAction.validPreconditions method checks for a non‑null name
        // and that the element is allowed in the current context. We can force a
        // failure by passing a null name (which will trigger a NullPointerException
        // inside the base class that is wrapped as ActionException).
        SerializeModelAction action = new SerializeModelAction();
        AttributesImpl attrs = new AttributesImpl();
        action.begin(createInterpretationContext(), null, attrs);
    }
}
