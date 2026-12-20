package ch.qos.logback.core.joran.action;

import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import static org.junit.Assert.*;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;

/**
 * Unit tests for {@link DefinePropertyAction}.
 *
 * The class under test does not expose any public API of its own – it
 * overrides the protected {@code buildCurrentModel} and
 * {@code validPreconditions} methods from {@link BaseModelAction}.
 *
 * To test those protected methods we create a tiny concrete subclass that
 * makes them public.  The tests focus on the behaviour of
 * {@code buildCurrentModel} because it is deterministic and does not rely
 * on the complex validation logic performed by {@code validPreconditions}.
 *
 * The test suite covers:
 * <ul>
 *   <li>Normal case – all expected attributes are present.</li>
 *   <li>Edge case – one or more attributes are missing (the method should
 *       simply store {@code null} values).</li>
 * </ul>
 *
 * No mocking frameworks are used; real objects from the public API are
 * instantiated directly.
 */
public class DefinePropertyActionTest {

    /**
     * A tiny concrete subclass exposing the protected methods of
     * {@link DefinePropertyAction} for testing purposes.
     */
    private static class TestableDefinePropertyAction extends DefinePropertyAction {
        /** expose {@code buildCurrentModel} as public */
        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext ic,
                                       String name,
                                       org.xml.sax.Attributes attributes) {
            return super.buildCurrentModel(ic, name, attributes);
        }

        /** expose {@code validPreconditions} as public – not used in current tests */
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext ic,
                                          String name,
                                          org.xml.sax.Attributes attributes) {
            return super.validPreconditions(ic, name, attributes);
        }
    }

    /**
     * Helper method to create a minimal {@link SaxEventInterpretationContext}
     * required by the {@code buildCurrentModel} call.  The context is not used
     * by the method under test, so we can safely pass {@code null} for the
     * {@link SaxEventInterpreter} argument.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // A dummy Context implementation – the concrete {@link Context} class
        // from logback is sufficient for the test.
        Context dummyContext = new ContextBase();
        // The second argument may be null because {@code DefinePropertyAction}
        // does not interact with the interpreter inside {@code buildCurrentModel}.
        return new SaxEventInterpretationContext(dummyContext, null);
    }

    @Test
    public void testBuildCurrentModel_AllAttributesPresent() {
        // Arrange
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyClass");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myProperty");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");

        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act
        Model model = action.buildCurrentModel(ic, "define", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be instance of DefineModel", model instanceof DefineModel);
        DefineModel defineModel = (DefineModel) model;

        assertEquals("Class name should be set from attribute",
                "com.example.MyClass", defineModel.getClassName());
        assertEquals("Name should be set from attribute",
                "myProperty", defineModel.getName());
        assertEquals("Scope string should be set from attribute",
                "context", defineModel.getScopeStr());
    }

    @Test
    public void testBuildCurrentModel_MissingAttributes() {
        // Arrange – only the CLASS attribute is supplied; NAME and SCOPE are omitted.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.OtherClass");

        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act
        Model model = action.buildCurrentModel(ic, "define", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be instance of DefineModel", model instanceof DefineModel);
        DefineModel defineModel = (DefineModel) model;

        assertEquals("Class name should be set from attribute",
                "com.example.OtherClass", defineModel.getClassName());

        // Missing attributes should result in null values
        assertNull("Name should be null when attribute is missing", defineModel.getName());
        assertNull("Scope string should be null when attribute is missing", defineModel.getScopeStr());
    }

    /**
     * Minimal concrete implementation of {@link Context} required for the
     * {@link SaxEventInterpretationContext} constructor.
     */
    private static class ContextBase extends ch.qos.logback.core.ContextBase {
        // No additional behaviour needed for the tests.
    }
}
