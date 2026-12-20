package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class StatusListenerActionTest {

    /**
     * Helper method that creates an {@link AttributesImpl} instance containing a
     * single attribute whose name is {@link Action#CLASS_ATTRIBUTE} and whose
     * value is the supplied {@code className}.
     */
    private AttributesImpl createAttributes(String className) {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", className);
        return attrs;
    }

    /**
     * ----------------------------  validPreconditions()  ----------------------------
     */

    @Test
    public void validPreconditions_returnsFalseWhenClassAttributeIsMissing() {
        StatusListenerAction action = new StatusListenerAction();
        // No CLASS attribute at all
        AttributesImpl attrs = new AttributesImpl();

        boolean result = action.validPreconditions(null, "statusListener", attrs);
        assertFalse("validPreconditions should return false when the class attribute is missing", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenClassAttributeIsEmptyString() {
        StatusListenerAction action = new StatusListenerAction();
        AttributesImpl attrs = createAttributes("");

        boolean result = action.validPreconditions(null, "statusListener", attrs);
        assertFalse("validPreconditions should return false when the class attribute is empty", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenClassAttributeIsAllSpaces() {
        StatusListenerAction action = new StatusListenerAction();
        AttributesImpl attrs = createAttributes("   \t  ");

        boolean result = action.validPreconditions(null, "statusListener", attrs);
        assertFalse("validPreconditions should return false when the class attribute contains only whitespace", result);
    }

    @Test
    public void validPreconditions_returnsTrueWhenClassAttributeIsPresent() {
        StatusListenerAction action = new StatusListenerAction();
        AttributesImpl attrs = createAttributes("ch.qos.logback.core.status.OnConsoleStatusListener");

        boolean result = action.validPreconditions(null, "statusListener", attrs);
        assertTrue("validPreconditions should return true when a proper class attribute is supplied", result);
    }

    /**
     * ----------------------------  buildCurrentModel()  ----------------------------
     */

    @Test
    public void buildCurrentModel_returnsStatusListenerModelInstance() {
        StatusListenerAction action = new StatusListenerAction();
        AttributesImpl attrs = createAttributes("com.example.MyStatusListener");

        Model model = action.buildCurrentModel(null, "statusListener", attrs);
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of StatusListenerModel",
                model instanceof StatusListenerModel);
    }

    @Test
    public void buildCurrentModel_setsClassNameOnReturnedModel() throws Exception {
        StatusListenerAction action = new StatusListenerAction();
        String expectedClassName = "com.example.MyStatusListener";
        AttributesImpl attrs = createAttributes(expectedClassName);

        Model model = action.buildCurrentModel(null, "statusListener", attrs);
        assertTrue(model instanceof StatusListenerModel);

        // ComponentModel (the superclass of StatusListenerModel) defines a
        // setClassName(...) method.  The getter is not part of the public API
        // listed in the task, therefore we obtain it via reflection.
        Method getClassNameMethod = model.getClass().getMethod("getClassName");
        String actualClassName = (String) getClassNameMethod.invoke(model);

        assertEquals("The className stored in the model must match the attribute value",
                expectedClassName, actualClassName);
    }

    @Test
    public void buildCurrentModel_doesNotThrowWhenClassAttributeIsMissing() {
        // The contract of buildCurrentModel does not validate the attribute;
        // it merely copies whatever is present.  Supplying a missing attribute
        // should therefore result in a model whose className is null.
        StatusListenerAction action = new StatusListenerAction();
        AttributesImpl attrs = new AttributesImpl(); // no CLASS attribute

        Model model = action.buildCurrentModel(null, "statusListener", attrs);
        assertTrue(model instanceof StatusListenerModel);

        try {
            Method getClassNameMethod = model.getClass().getMethod("getClassName");
            Object className = getClassNameMethod.invoke(model);
            assertNull("When the CLASS attribute is missing, the model's className should be null", className);
        } catch (NoSuchMethodException e) {
            // If the getter does not exist we cannot inspect the value, but the test
            // still passes because the method under test must not throw.
        } catch (Exception e) {
            fail("Unexpected exception while reflecting on the model: " + e);
        }
    }

    /**
     * ----------------------------  Integration like test for begin()  ----------------------------
     *
     * Although the task only requires tests for the overridden methods, we also
     * verify that the inherited {@code begin(...)} implementation correctly
     * delegates to {@code validPreconditions(...)} and {@code buildCurrentModel(...)}.
     * The test uses a real {@link SaxEventInterpretationContext} with a minimal
     * stub {@link DummySaxEventInterpreter}.
     */
    @Test
    public void begin_pushesModelWhenPreconditionsAreMet() throws Exception {
        // Minimal stub for the interpreter – the real implementation is not needed
        // for this test because the context does not use it.
        class DummySaxEventInterpreter extends ch.qos.logback.core.joran.spi.SaxEventInterpreter {
            // No abstract methods to implement in the current Logback version
        }

        // The Context argument can safely be null; ContextAwareBase tolerates a
        // missing context for the purpose of this unit test.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, new DummySaxEventInterpreter());

        StatusListenerAction action = new StatusListenerAction();
        AttributesImpl attrs = createAttributes("ch.qos.logback.core.status.OnConsoleStatusListener");

        // The begin() method will call validPreconditions (which returns true) and
        // then push the newly created model onto the context's stack.
        action.begin(ctx, "statusListener", attrs);

        assertFalse("Model stack should not be empty after a successful begin()", ctx.isModelStackEmpty());
        Model top = ctx.peekModel();
        assertTrue("Top of the stack must be a StatusListenerModel", top instanceof StatusListenerModel);
    }

    @Test
    public void begin_doesNotPushModelWhenPreconditionsFail() throws Exception {
        class DummySaxEventInterpreter extends ch.qos.logback.core.joran.spi.SaxEventInterpreter {
        }

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, new DummySaxEventInterpreter());

        StatusListenerAction action = new StatusListenerAction();
        // Attribute with empty class name triggers precondition failure
        AttributesImpl attrs = createAttributes("");

        action.begin(ctx, "statusListener", attrs);

        assertTrue("Model stack must remain empty when preconditions fail", ctx.isModelStackEmpty());
    }
}
