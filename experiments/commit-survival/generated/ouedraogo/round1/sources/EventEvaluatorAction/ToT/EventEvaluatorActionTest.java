package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Unit tests for {@link EventEvaluatorAction}.
 *
 * The tests focus on the two protected methods that contain the core logic of the
 * action:
 *
 * <ul>
 *   <li>{@code validPreconditions(...)} – verifies that the {@code name} attribute
 *       is present (the real {@code PreconditionValidator} implementation checks this).</li>
 *   <li>{@code buildCurrentModel(...)} – creates an {@link EventEvaluatorModel} and
 *       populates its {@code className} and {@code name} properties from the XML
 *       attributes.</li>
 * </ul>
 *
 * Because the methods are protected we expose them through a small concrete subclass
 * defined inside the test class.  A minimal {@link Attributes} implementation
 * ( {@code SimpleAttributes}) is provided so that we do not need any external mocking
 * framework – the test uses only the public API declared in the problem statement.
 */
public class EventEvaluatorActionTest {

    /**
     * Simple concrete subclass that makes the protected methods of {@link EventEvaluatorAction}
     * public for testing purposes.
     */
    private static class TestableEventEvaluatorAction extends EventEvaluatorAction {
        public Model publicBuildCurrentModel(SaxEventInterpretationContext ctx,
                                             String name,
                                             Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }

        public boolean publicValidPreconditions(SaxEventInterpretationContext ctx,
                                                String name,
                                                Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    /**
     * Minimal {@link Attributes} implementation that stores a map of attribute names
     * to values.  Only the methods required by the action are implemented; the rest
     * return default values.
     */
    private static class SimpleAttributes implements Attributes {
        private final java.util.Map<String, String> map = new java.util.HashMap<>();

        public SimpleAttributes add(String qName, String value) {
            map.put(qName, value);
            return this;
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
            return (String) map.keySet().toArray()[index];
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            return (String) map.values().toArray()[index];
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            int i = 0;
            for (String key : map.keySet()) {
                if (key.equals(qName)) {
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
     * Helper to invoke {@code getClassName()} and {@code getName()} via reflection.
     * The concrete library defines these getters in {@code NamedComponentModel},
     * but they are not part of the public API supplied in the prompt.
     */
    private static String invokeGetter(Object target, String methodName) {
        try {
            Method m = target.getClass().getMethod(methodName);
            Object result = m.invoke(target);
            return result == null ? null : result.toString();
        } catch (Exception e) {
            fail("Unable to invoke getter " + methodName + ": " + e);
            return null; // unreachable
        }
    }

    /**
     * Creates a dummy {@link SaxEventInterpretationContext}.  The constructor requires a
     * {@link Context} and a {@link SaxEventInterpreter}; both can be {@code null} for the
     * purpose of these tests because the methods under test never touch the context.
     */
    private static SaxEventInterpretationContext createDummyContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    // -------------------------------------------------------------------------
    // Tests for buildCurrentModel
    // -------------------------------------------------------------------------

    @Test
    public void buildCurrentModel_populatesClassNameAndName_whenAttributesPresent() {
        // Arrange
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();
        SimpleAttributes attrs = new SimpleAttributes()
                .add(Action.CLASS_ATTRIBUTE, "com.example.MyEvaluator")
                .add(Action.NAME_ATTRIBUTE, "myEvaluator");

        // Act
        Model model = action.publicBuildCurrentModel(createDummyContext(),
                                                     "eventEvaluator",
                                                     attrs);

        // Assert
        assertTrue("Returned model should be an EventEvaluatorModel",
                model instanceof EventEvaluatorModel);

        // Verify the properties via reflection (they are defined in the superclass)
        String className = invokeGetter(model, "getClassName");
        String name = invokeGetter(model, "getName");

        assertEquals("com.example.MyEvaluator", className);
        assertEquals("myEvaluator", name);
    }

    @Test
    public void buildCurrentModel_handlesMissingAttributes_gracefully() {
        // Arrange
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();
        SimpleAttributes attrs = new SimpleAttributes(); // no attributes at all

        // Act
        Model model = action.publicBuildCurrentModel(createDummyContext(),
                                                     "eventEvaluator",
                                                     attrs);

        // Assert
        assertTrue(model instanceof EventEvaluatorModel);
        // Both getters should return null when the attribute is absent
        assertNull(invokeGetter(model, "getClassName"));
        assertNull(invokeGetter(model, "getName"));
    }

    // -------------------------------------------------------------------------
    // Tests for validPreconditions
    // -------------------------------------------------------------------------

    @Test
    public void validPreconditions_returnsTrue_whenNameAttributePresent() {
        // Arrange
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();
        SimpleAttributes attrs = new SimpleAttributes()
                .add(Action.NAME_ATTRIBUTE, "someName"); // only the required name attribute

        // Act
        boolean result = action.publicValidPreconditions(createDummyContext(),
                                                          "eventEvaluator",
                                                          attrs);

        // Assert
        assertTrue("Preconditions should be valid when the name attribute is present", result);
    }

    @Test
    public void validPreconditions_returnsFalse_whenNameAttributeMissing() {
        // Arrange
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();
        SimpleAttributes attrs = new SimpleAttributes(); // no name attribute

        // Act
        boolean result = action.publicValidPreconditions(createDummyContext(),
                                                          "eventEvaluator",
                                                          attrs);

        // Assert
        assertFalse("Preconditions should be invalid when the name attribute is missing", result);
    }

    @Test
    public void validPreconditions_ignoresIrrelevantAttributes() {
        // Arrange
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();
        SimpleAttributes attrs = new SimpleAttributes()
                .add(Action.NAME_ATTRIBUTE, "validName")
                .add("someOtherAttribute", "value");

        // Act
        boolean result = action.publicValidPreconditions(createDummyContext(),
                                                          "eventEvaluator",
                                                          attrs);

        // Assert
        assertTrue("Presence of additional attributes must not affect validity", result);
    }
}
