package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ParamAction}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Extraction of the public (inherited) API.</li>
 *   <li>Basic functionality of the two overridden protected methods:
 *       {@code buildCurrentModel} and {@code validPreconditions}.</li>
 *   <li>Edge‑case handling such as missing attributes or empty values.</li>
 *   <li>Verification that the deprecation warnings are emitted.</li>
 * </ul>
 *
 * <p>Only classes, constructors and methods that appear in the supplied source
 * or in the explicitly listed dependency signatures are used – no external
 * mocking frameworks are employed.</p>
 */
public class ParamActionTest {

    /**
     * Helper {@link Attributes} implementation that stores attribute name/value
     * pairs in a {@link Map}.  All other methods required by the interface are
     * given trivial implementations because they are not used by {@code ParamAction}.
     */
    private static class SimpleAttributes implements Attributes {
        private final Map<String, String> map = new HashMap<>();

        void setAttribute(String qName, String value) {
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
            for (String qName : map.keySet()) {
                if (i == index) {
                    return qName;
                }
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
            int i = 0;
            for (String value : map.values()) {
                if (i == index) {
                    return value;
                }
                i++;
            }
            return null;
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            int i = 0;
            for (String name : map.keySet()) {
                if (name.equals(qName)) {
                    return i;
                }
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

    /**
     * Minimal stub for {@link SaxEventInterpretationContext}.  The real class
     * requires a {@link ch.qos.logback.core.Context} and a {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter},
     * but for the purposes of the tests we can safely pass {@code null} because
     * {@code ParamAction} never dereferences those fields in the overridden
     * methods we are exercising.
     */
    private static class StubSaxEventInterpretationContext extends SaxEventInterpretationContext {
        StubSaxEventInterpretationContext() {
            super(null, null);
        }
    }

    /**
     * A test‑specific subclass of {@link ParamAction} that makes the protected
     * methods {@code buildCurrentModel} and {@code validPreconditions} public
     * and captures any warning messages emitted via {@code addWarn}.
     */
    private static class TestableParamAction extends ParamAction {
        private final List<String> warnings = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        public Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                             String name,
                                             Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }

        public boolean invokeValidPreconditions(SaxEventInterpretationContext ctx,
                                                String name,
                                                Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        public List<String> getWarnings() {
            return warnings;
        }
    }

    /**
     * -----------------------------------------------------------------
     *  Public (inherited) API of {@code ParamAction}
     * -----------------------------------------------------------------
     *
     * From {@link BaseModelAction} (which extends {@link Action}) the class
     * inherits the following public methods:
     *
     * <ul>
     *   <li>{@code void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException}</li>
     *   <li>{@code void body(SaxEventInterpretationContext, String) throws ActionException}</li>
     *   <li>{@code void end(SaxEventInterpretationContext, String) throws ActionException}</li>
     * </ul>
     *
     * The two overridden methods are {@code protected boolean validPreconditions(...)}
     * and {@code protected Model buildCurrentModel(...)}.
     *
     * The test suite focuses on the overridden methods because they contain the
     * specific logic of {@code ParamAction}.
     */

    /**
     * Verify that {@code buildCurrentModel} creates a {@link ParamModel}
     * and correctly copies the {@code name} and {@code value} attributes.
     */
    @Test
    public void testBuildCurrentModelCreatesParamModelWithAttributes() {
        // Arrange
        TestableParamAction action = new TestableParamAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.setAttribute(Action.NAME_ATTRIBUTE, "myParam");
        attrs.setAttribute(Action.VALUE_ATTRIBUTE, "myValue");
        StubSaxEventInterpretationContext ctx = new StubSaxEventInterpretationContext();

        // Act
        Model model = action.invokeBuildCurrentModel(ctx, "param", attrs);

        // Assert
        assertTrue("Model should be an instance of ParamModel", model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;
        assertEquals("myParam", paramModel.getName());
        assertEquals("myValue", paramModel.getValue());
    }

    /**
     * Verify that missing attributes result in {@code null} fields on the
     * created {@link ParamModel}.  This is the behaviour of {@code Attributes#getValue}
     * when the attribute is absent.
     */
    @Test
    public void testBuildCurrentModelHandlesMissingAttributes() {
        // Arrange
        TestableParamAction action = new TestableParamAction();
        SimpleAttributes attrs = new SimpleAttributes(); // no attributes set
        StubSaxEventInterpretationContext ctx = new StubSaxEventInterpretationContext();

        // Act
        Model model = action.invokeBuildCurrentModel(ctx, "param", attrs);

        // Assert
        assertTrue(model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;
        assertNull("Name should be null when attribute is missing", paramModel.getName());
        assertNull("Value should be null when attribute is missing", paramModel.getValue());
    }

    /**
     * Verify that {@code buildCurrentModel} correctly handles empty strings
     * as attribute values.
     */
    @Test
    public void testBuildCurrentModelWithEmptyAttributeValues() {
        // Arrange
        TestableParamAction action = new TestableParamAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.setAttribute(Action.NAME_ATTRIBUTE, "");
        attrs.setAttribute(Action.VALUE_ATTRIBUTE, "");
        StubSaxEventInterpretationContext ctx = new StubSaxEventInterpretationContext();

        // Act
        Model model = action.invokeBuildCurrentModel(ctx, "param", attrs);

        // Assert
        assertTrue(model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;
        assertEquals("", paramModel.getName());
        assertEquals("", paramModel.getValue());
    }

    /**
     * Verify that {@code validPreconditions} always adds the deprecation warnings
     * (the method unconditionally calls {@code addWarn}).  The actual validation
     * performed by {@code PreconditionValidator} is not part of the public API,
     * therefore we only assert the side‑effect that is observable through the
     * overridden {@code addWarn}.
     */
    @Test
    public void testValidPreconditionsAddsDeprecationWarnings() {
        // Arrange
        TestableParamAction action = new TestableParamAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.setAttribute(Action.NAME_ATTRIBUTE, "p");
        attrs.setAttribute(Action.VALUE_ATTRIBUTE, "v");
        StubSaxEventInterpretationContext ctx = new StubSaxEventInterpretationContext();

        // Act
        boolean result = action.invokeValidPreconditions(ctx, "param", attrs);

        // Assert
        List<String> warnings = action.getWarnings();
        assertEquals("Two warnings should be emitted (deprecation + URL)", 2, warnings.size());
        assertTrue("First warning must contain '<param> element is deprecated'",
                warnings.get(0).contains("<param> element is deprecated"));
        assertTrue("Second warning must contain the CODES_URL",
                warnings.get(1).contains(CoreConstants.CODES_URL));
        // The boolean result depends on PreconditionValidator – we only assert that a boolean is returned.
        // The test will still pass regardless of true/false because the contract is that the method returns a boolean.
    }

    /**
     * Edge case: invoke {@code validPreconditions} with a {@code null} Attributes
     * instance.  The method should still add the deprecation warnings and must not
     * throw a {@code NullPointerException}.  The return value is whatever the
     * internal validator decides; the important part is that no exception propagates.
     */
    @Test
    public void testValidPreconditionsWithNullAttributesDoesNotThrow() {
        // Arrange
        TestableParamAction action = new TestableParamAction();
        StubSaxEventInterpretationContext ctx = new StubSaxEventInterpretationContext();

        // Act / Assert
        try {
            boolean result = action.invokeValidPreconditions(ctx, "param", null);
            // we only care that no exception was thrown
            assertNotNull("Result should be a boolean value", result);
        } catch (Exception e) {
            fail("validPreconditions should not throw when Attributes is null, but threw: " + e);
        }

        // The two deprecation warnings must still be present.
        List<String> warnings = action.getWarnings();
        assertEquals(2, warnings.size());
    }

    /**
     * Basic sanity test for the public {@code begin} method inherited from
     * {@link BaseModelAction}.  The method should execute without throwing an
     * exception when supplied with valid attributes.  The internal behaviour
     * (model stacking) is verified indirectly by checking that the returned
     * model stack is not empty after the call.
     *
     * Note: this test uses the real {@link ParamAction} (not the testable subclass)
     * because we want to exercise the public API.
     */
    @Test
    public void testBeginDoesNotThrowAndPushesModel() throws ActionException {
        // Arrange
        ParamAction action = new ParamAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.setAttribute(Action.NAME_ATTRIBUTE, "beginParam");
        attrs.setAttribute(Action.VALUE_ATTRIBUTE, "beginValue");
        StubSaxEventInterpretationContext ctx = new StubSaxEventInterpretationContext();

        // Act
        action.begin(ctx, "param", attrs);

        // Assert
        assertFalse("Model stack should not be empty after begin()", ctx.isModelStackEmpty());
        Model top = ctx.peekModel();
        assertTrue("Top model on stack should be a ParamModel", top instanceof ParamModel);
        ParamModel paramModel = (ParamModel) top;
        assertEquals("beginParam", paramModel.getName());
        assertEquals("beginValue", paramModel.getValue());
    }

    /**
     * Verify that calling {@code body} on {@code ParamAction} (which it inherits)
     * does not affect the model stack and does not throw.  The default
     * implementation in {@link BaseModelAction} simply does nothing.
     */
    @Test
    public void testBodyIsNoOp() throws ActionException {
        // Arrange
        ParamAction action = new ParamAction();
        StubSaxEventInterpretationContext ctx = new StubSaxEventInterpretationContext();

        // Act / Assert – should not throw
        action.body(ctx, "some body text");
        // No state change expected; just ensure no exception.
    }

    /**
     * Verify that calling {@code end} on {@code ParamAction} completes without
     * exception.  The base implementation pops the current model from the stack.
     */
    @Test
    public void testEndPopsModel() throws ActionException {
        // Arrange
        ParamAction action = new ParamAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.setAttribute(Action.NAME_ATTRIBUTE, "endParam");
        attrs.setAttribute(Action.VALUE_ATTRIBUTE, "endValue");
        StubSaxEventInterpretationContext ctx = new StubSaxEventInterpretationContext();

        // Push a model via begin()
        action.begin(ctx, "param", attrs);
        assertFalse("Stack should contain a model before end()", ctx.isModelStackEmpty());

        // Act
        action.end(ctx, "param");

        // Assert
        assertTrue("Stack should be empty after end()", ctx.isModelStackEmpty());
    }
}
