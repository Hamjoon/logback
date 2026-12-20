package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ParamAction}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Correct handling of pre‑conditions when required attributes are present or absent.</li>
 *   <li>Generation of the expected deprecation warnings.</li>
 *   <li>Proper construction of the {@link ParamModel} with the supplied {@code name} and {@code value} attributes.</li>
 *   <li>Edge cases such as empty strings and {@code null} attribute values.</li>
 * </ul>
 *
 * <p>No external mocking frameworks are used – only concrete classes that belong to the
 * supplied API are instantiated.  A tiny {@code TestableParamAction} subclass is provided
 * to expose the protected {@code validPreconditions} method and to capture warning messages
 * emitted via {@code addWarn}.</p>
 */
public class ParamActionTest {

    /** Simple {@link Context} implementation that does nothing but satisfy the constructor requirements. */
    private static class SimpleContext implements ch.qos.logback.core.Context {
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatusListener(ch.qos.logback.core.status.StatusListener sl) {}
        @Override public void removeStatusListener(ch.qos.logback.core.status.StatusListener sl) {}
        @Override public void reset() {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
    }

    /** Minimal stub for {@link SaxEventInterpreter} – its behaviour is irrelevant for the tests. */
    private static class DummySaxEventInterpreter implements ch.qos.logback.core.joran.spi.SaxEventInterpreter {
        // No methods are required for the current test suite.
    }

    /**
     * Subclass of {@link ParamAction} that:
     * <ul>
     *   <li>captures warning messages emitted via {@code addWarn}</li>
     *   <li>exposes the protected {@code validPreconditions} method through a public wrapper</li>
     * </ul>
     */
    private static class TestableParamAction extends ParamAction {
        private final List<String> capturedWarnings = new ArrayList<>();

        @Override
        protected void addWarn(String msg) {
            capturedWarnings.add(msg);
        }

        /** Public façade for the protected {@code validPreconditions}. */
        public boolean invokeValidPreconditions(SaxEventInterpretationContext ctx,
                                                String elementName,
                                                Attributes attrs) {
            return super.validPreconditions(ctx, elementName, attrs);
        }

        public List<String> getCapturedWarnings() {
            return capturedWarnings;
        }
    }

    /** Helper to create an {@link Attributes} instance with the given name/value pair. */
    private static Attributes attrs(String nameValue, String valueValue) {
        AttributesImpl a = new AttributesImpl();
        if (nameValue != null) {
            a.addAttribute("", Action.NAME_ATTRIBUTE, Action.NAME_ATTRIBUTE, "CDATA", nameValue);
        }
        if (valueValue != null) {
            a.addAttribute("", Action.VALUE_ATTRIBUTE, Action.VALUE_ATTRIBUTE, "CDATA", valueValue);
        }
        return a;
    }

    /** Builds a fresh {@link SaxEventInterpretationContext} for each test. */
    private static SaxEventInterpretationContext newInterpretationContext() {
        return new SaxEventInterpretationContext(new SimpleContext(), new DummySaxEventInterpreter());
    }

    // -------------------------------------------------------------------------
    //  Test cases for validPreconditions()
    // -------------------------------------------------------------------------

    @Test
    public void validPreconditions_WithBothAttributes_ReturnsTrueAndLogsWarnings() {
        TestableParamAction action = new TestableParamAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        Attributes attributes = attrs("myName", "myValue");
        boolean result = action.invokeValidPreconditions(ctx, "param", attributes);

        assertTrue("Pre‑conditions should be satisfied when both attributes are present", result);
        List<String> warnings = action.getCapturedWarnings();
        assertEquals("Exactly two deprecation warnings are expected", 2, warnings.size());
        assertThat("First warning must contain the deprecation notice",
                warnings.get(0), org.hamcrest.Matchers.containsString("<param> element is deprecated"));
        assertThat("Second warning must contain the URL from CoreConstants",
                warnings.get(1), org.hamcrest.Matchers.containsString(CoreConstants.CODES_URL));
    }

    @Test
    public void validPreconditions_MissingNameAttribute_ReturnsFalseAndLogsWarnings() {
        TestableParamAction action = new TestableParamAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // name attribute omitted, value present
        Attributes attributes = attrs(null, "someValue");
        boolean result = action.invokeValidPreconditions(ctx, "param", attributes);

        assertFalse("Pre‑conditions must fail when the name attribute is missing", result);
        List<String> warnings = action.getCapturedWarnings();
        // The deprecation warnings are still emitted even when validation fails
        assertEquals("Two deprecation warnings should still be emitted", 2, warnings.size());
    }

    @Test
    public void validPreconditions_MissingValueAttribute_ReturnsFalseAndLogsWarnings() {
        TestableParamAction action = new TestableParamAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // value attribute omitted, name present
        Attributes attributes = attrs("onlyName", null);
        boolean result = action.invokeValidPreconditions(ctx, "param", attributes);

        assertFalse("Pre‑conditions must fail when the value attribute is missing", result);
        List<String> warnings = action.getCapturedWarnings();
        assertEquals("Two deprecation warnings should still be emitted", 2, warnings.size());
    }

    @Test
    public void validPreconditions_EmptyStringAttributes_AreTreatedAsPresent() {
        TestableParamAction action = new TestableParamAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // Both attributes present but empty
        Attributes attributes = attrs("", "");
        boolean result = action.invokeValidPreconditions(ctx, "param", attributes);

        assertTrue("Empty strings are still valid attribute values for the validator", result);
        assertEquals("Deprecation warnings must still be recorded", 2, action.getCapturedWarnings().size());
    }

    // -------------------------------------------------------------------------
    //  Test cases for buildCurrentModel()
    // -------------------------------------------------------------------------

    @Test
    public void buildCurrentModel_CreatesParamModelWithCorrectValues() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        Attributes attributes = attrs("myParam", "myValue");
        Model model = action.buildCurrentModel(ctx, "param", attributes);

        assertNotNull("The returned model must not be null", model);
        assertTrue("The model must be an instance of ParamModel", model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;
        assertEquals("ParamModel name must match the supplied attribute",
                "myParam", paramModel.getName());
        assertEquals("ParamModel value must match the supplied attribute",
                "myValue", paramModel.getValue());
    }

    @Test
    public void buildCurrentModel_WithNullAttributes_ResultsInNullFields() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // Attributes object with no entries (both values will be null)
        Attributes attributes = new AttributesImpl();
        Model model = action.buildCurrentModel(ctx, "param", attributes);

        assertNotNull("Model should still be created even when attributes are empty", model);
        assertTrue("Model should be a ParamModel", model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;
        assertNull("Name should be null when not provided", paramModel.getName());
        assertNull("Value should be null when not provided", paramModel.getValue());
    }

    @Test
    public void buildCurrentModel_DoesNotInteractWithContext() {
        // This test ensures that buildCurrentModel does not have side‑effects on the context.
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // Populate the context with a property to verify it stays unchanged.
        ctx.addSubstitutionProperty("key", "original");

        Attributes attributes = attrs("a", "b");
        Model model = action.buildCurrentModel(ctx, "param", attributes);

        assertEquals("Context property must remain unchanged after model creation",
                "original", ctx.getProperty("key"));
        assertNotNull("Model must still be created", model);
    }
}
