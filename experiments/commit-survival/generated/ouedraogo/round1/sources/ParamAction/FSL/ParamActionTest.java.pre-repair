package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ParamAction}.
 *
 * The tests focus on the two protected methods that contain the
 * actual logic of the class:
 *
 * <ul>
 *   <li>{@link ParamAction#validPreconditions(SaxEventInterpretationContext, String, org.xml.sax.Attributes)}</li>
 *   <li>{@link ParamAction#buildCurrentModel(SaxEventInterpretationContext, String, org.xml.sax.Attributes)}</li>
 * </ul>
 *
 * Because {@code validPreconditions} uses {@code addWarn} (inherited
 * from {@link ContextAwareBase}) we subclass {@link ParamAction}
 * to capture the warning messages without needing a real
 * {@link Context} or {@link StatusManager}.
 *
 * The tests deliberately avoid any mocking of Logback classes
 * (as required) and use only the public API that is provided in the
 * description.
 */
public class ParamActionTest {

    /**
     * Simple {@link Context} implementation required only to satisfy the
     * constructor of {@link SaxEventInterpretationContext}.  All methods are
     * no‑ops because the tests do not depend on any context behaviour.
     */
    private static class DummyContext implements Context {
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void reset() {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public void setStatusManager(ch.qos.logback.core.status.StatusManager sm) {}
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public void setObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key, Object defaultValue) { return defaultValue; }
        @Override public void register(Object obj) {}
        @Override public void deregister(Object obj) {}
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public List<ch.qos.logback.core.spi.LifeCycleListener> getLifeCycleListeners() { return null; }
    }

    /**
     * Subclass of {@link ParamAction} that records every warning
     * message passed to {@code addWarn}.  This allows the test to
     * verify that the expected deprecation warnings are emitted.
     */
    private static class TestableParamAction extends ParamAction {
        private final List<String> warnings = new ArrayList<>();

        @Override
        protected void addWarn(String msg) {
            warnings.add(msg);
        }

        @Override
        protected void addWarn(String msg, Throwable ex) {
            warnings.add(msg + " (exception: " + ex + ")");
        }

        List<String> getWarnings() {
            return warnings;
        }
    }

    /**
     * Helper method to create a {@link SaxEventInterpretationContext}
     * with a dummy {@link Context} and a {@code null} interpreter.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(new DummyContext(), null);
    }

    /**
     * Helper to build an {@link AttributesImpl} containing the standard
     * {@code name} and {@code value} attributes used by {@link ParamAction}.
     */
    private AttributesImpl createAttributes(String nameValue, String valueValue) {
        AttributesImpl attrs = new AttributesImpl();
        // Action.NAME_ATTRIBUTE and Action.VALUE_ATTRIBUTE are the public constants
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", nameValue);
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", valueValue);
        return attrs;
    }

    // -----------------------------------------------------------------
    // Tests for validPreconditions()
    // -----------------------------------------------------------------

    @Test
    public void validPreconditions_WithBothAttributes_ReturnsTrueAndAddsWarnings() throws Exception {
        TestableParamAction action = new TestableParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = createAttributes("myName", "myValue");

        boolean result = action.validPreconditions(ctx, "param", attrs);

        assertTrue("Preconditions should be satisfied when both name and value are present", result);
        List<String> warnings = action.getWarnings();
        assertEquals("Two deprecation warnings are expected", 2, warnings.size());
        assertTrue("First warning must contain the deprecation notice",
                warnings.get(0).contains("<param> element is deprecated"));
        assertTrue("Second warning must contain the URL from CoreConstants",
                warnings.get(1).contains(CoreConstants.CODES_URL));
    }

    @Test
    public void validPreconditions_MissingNameAttribute_ReturnsFalseAndAddsWarnings() throws Exception {
        TestableParamAction action = new TestableParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        // name attribute is null (empty string) – the validator should mark it invalid
        AttributesImpl attrs = createAttributes(null, "someValue");

        boolean result = action.validPreconditions(ctx, "param", attrs);

        assertFalse("Preconditions should fail when the name attribute is missing", result);
        // Warnings are still emitted because they are added before the validity check
        assertEquals("Two warnings must still be emitted even on failure", 2, action.getWarnings().size());
    }

    @Test
    public void validPreconditions_MissingValueAttribute_ReturnsFalseAndAddsWarnings() throws Exception {
        TestableParamAction action = new TestableParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = createAttributes("someName", null);

        boolean result = action.validPreconditions(ctx, "param", attrs);

        assertFalse("Preconditions should fail when the value attribute is missing", result);
        assertEquals("Two warnings must still be emitted even on failure", 2, action.getWarnings().size());
    }

    // -----------------------------------------------------------------
    // Tests for buildCurrentModel()
    // -----------------------------------------------------------------

    @Test
    public void buildCurrentModel_SetsNameAndValueCorrectly() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = createAttributes("loggerName", "INFO");

        Model model = action.buildCurrentModel(ctx, "param", attrs);

        assertNotNull("Model must not be null", model);
        assertTrue("Model must be an instance of ParamModel", model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;

        // Verify the value via the public getter
        assertEquals("Value must be set from the attribute", "INFO", paramModel.getValue());

        // The name is defined in NamedModel (super‑class of ParamModel).  The
        // public API of NamedModel is not listed, therefore we use reflection
        // to read the protected field \"name\".
        java.lang.reflect.Field nameField = paramModel.getClass().getSuperclass().getDeclaredField("name");
        nameField.setAccessible(true);
        String nameValue = (String) nameField.get(paramModel);
        assertEquals("Name must be set from the attribute", "loggerName", nameValue);
    }

    @Test
    public void buildCurrentModel_WithMissingAttributes_ProducesNullFields() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        // Both attributes are absent (null)
        AttributesImpl attrs = createAttributes(null, null);

        Model model = action.buildCurrentModel(ctx, "param", attrs);

        assertNotNull("Model must be created even when attributes are missing", model);
        assertTrue("Model must be a ParamModel", model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;

        assertNull("Value should be null when the attribute is missing", paramModel.getValue());

        // Use reflection again to check the name field
        java.lang.reflect.Field nameField = paramModel.getClass().getSuperclass().getDeclaredField("name");
        nameField.setAccessible(true);
        Object nameValue = nameField.get(paramModel);
        assertNull("Name should be null when the attribute is missing", nameValue);
    }

    @Test
    public void buildCurrentModel_EmptyStrings_ArePreserved() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = createAttributes("", "");

        Model model = action.buildCurrentModel(ctx, "param", attrs);

        assertTrue("Result must be ParamModel", model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;

        assertEquals("Empty string value must be preserved", "", paramModel.getValue());

        java.lang.reflect.Field nameField = paramModel.getClass().getSuperclass().getDeclaredField("name");
        nameField.setAccessible(true);
        String nameValue = (String) nameField.get(paramModel);
        assertEquals("Empty string name must be preserved", "", nameValue);
    }
}
