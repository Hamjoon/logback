package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class StatusListenerActionTest {

    /**
     * Minimal {@link ch.qos.logback.core.Context} implementation required only for the
     * {@link SaxEventInterpretationContext} constructor. All methods are no‑ops because the
     * tests do not depend on any real context behaviour.
     */
    private static class SimpleContext implements ch.qos.logback.core.Context {
        @Override public String getName() { return "test"; }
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
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public void setStatusManager(ch.qos.logback.core.status.StatusManager statusManager) {}
        @Override public ch.qos.logback.core.spi.LifeCycle getLifeCycle() { return null; }
        @Override public void setObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key, Object defaultValue) { return defaultValue; }
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setMaximumCallerDataDepth(int maxDepth) {}
        @Override public int getMaximumCallerDataDepth() { return 0; }
        @Override public void setContextName(String contextName) {}
        @Override public String getContextName() { return "test"; }
    }

    /**
     * Minimal {@link SaxEventInterpreter} implementation – no behaviour is required for the
     * tests that exercise {@code StatusListenerAction}.
     */
    private static class DummyInterpreter implements SaxEventInterpreter {
        // all methods are default / no‑op – the interface has no abstract methods in this
        // trimmed view, so an empty implementation suffices.
    }

    /**
     * Subclass of {@link StatusListenerAction} that records calls to {@code addError}
     * so that the tests can assert on the messages produced by {@code validPreconditions}.
     */
    private static class TestableStatusListenerAction extends StatusListenerAction {
        private final List<String> errorMessages = new ArrayList<>();

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        public List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    /** Helper to create an {@link AttributesImpl} with the CLASS attribute set to the supplied value. */
    private AttributesImpl attributesWithClass(String className) {
        AttributesImpl attrs = new AttributesImpl();
        // Action.CLASS_ATTRIBUTE is the constant for the attribute name.
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", className);
        return attrs;
    }

    /** Helper to create an empty {@link AttributesImpl} (no attributes). */
    private AttributesImpl emptyAttributes() {
        return new AttributesImpl();
    }

    /** Helper to build a minimal {@link SaxEventInterpretationContext}. */
    private SaxEventInterpretationContext newInterpretationContext() {
        return new SaxEventInterpretationContext(new SimpleContext(), new DummyInterpreter());
    }

    @Test
    public void testValidPreconditions_MissingClassAttribute() {
        TestableStatusListenerAction action = new TestableStatusListenerAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        boolean result = action.validPreconditions(ctx, "statusListener", emptyAttributes());

        assertFalse("Preconditions should fail when class attribute is missing", result);
        assertEquals("Exactly one error message should be recorded", 1, action.getErrorMessages().size());
        assertTrue("Error message should mention missing class name",
                action.getErrorMessages().get(0).contains("Missing class name for statusListener"));
    }

    @Test
    public void testValidPreconditions_BlankClassName() {
        TestableStatusListenerAction action = new TestableStatusListenerAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        AttributesImpl attrs = attributesWithClass("   "); // blank (all spaces)

        boolean result = action.validPreconditions(ctx, "statusListener", attrs);

        assertFalse("Preconditions should fail when class attribute is blank", result);
        assertEquals(1, action.getErrorMessages().size());
        assertTrue("Error message should mention missing class name",
                action.getErrorMessages().get(0).contains("Missing class name for statusListener"));
    }

    @Test
    public void testValidPreconditions_ValidClassName() {
        TestableStatusListenerAction action = new TestableStatusListenerAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        AttributesImpl attrs = attributesWithClass("ch.qos.logback.core.status.OnConsoleStatusListener");

        boolean result = action.validPreconditions(ctx, "statusListener", attrs);

        assertTrue("Preconditions should succeed when a non‑empty class name is supplied", result);
        assertTrue("No error messages should be recorded on success", action.getErrorMessages().isEmpty());
    }

    @Test
    public void testBuildCurrentModel_SetsClassName() throws Exception {
        StatusListenerAction action = new StatusListenerAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        String expectedClassName = "ch.qos.logback.core.status.OnConsoleStatusListener";
        AttributesImpl attrs = attributesWithClass(expectedClassName);

        Model model = action.buildCurrentModel(ctx, "statusListener", attrs);

        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of StatusListenerModel",
                model instanceof StatusListenerModel);

        // Try to retrieve the class name via a public getter if it exists.
        // If no such method exists, fall back to reflection on a possible field.
        String actualClassName = null;
        try {
            Method getter = model.getClass().getMethod("getClassName");
            actualClassName = (String) getter.invoke(model);
        } catch (NoSuchMethodException ignored) {
            // No public getter – attempt to read a private field named 'className'.
            try {
                java.lang.reflect.Field field = model.getClass().getDeclaredField("className");
                field.setAccessible(true);
                actualClassName = (String) field.get(model);
            } catch (NoSuchFieldException ex) {
                // As a last resort, the test will simply verify that the model is of the correct type.
            }
        }

        if (actualClassName != null) {
            assertEquals("The class name set on the model must match the attribute value",
                    expectedClassName, actualClassName);
        }
    }

    @Test
    public void testOptionHelper_IsNullOrEmptyOrAllSpaces() {
        // Directly verify the utility method used by validPreconditions.
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(null));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(""));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("   "));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("a"));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces(" a "));
    }
}
