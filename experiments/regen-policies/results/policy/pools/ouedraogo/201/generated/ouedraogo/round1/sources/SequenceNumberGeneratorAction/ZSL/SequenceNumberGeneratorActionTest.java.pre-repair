package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SequenceNumberGeneratorAction}.
 *
 * The tests exercise the two protected methods that contain the
 * business logic of the action:
 *
 * <ul>
 *   <li>{@code buildCurrentModel}</li>
 *   <li>{@code validPreconditions}</li>
 * </ul>
 *
 * Because the methods are protected we expose them via a small
 * concrete subclass that adds public delegating methods.
 *
 * The {@link Attributes} argument is supplied by a tiny in‑memory
 * implementation that stores attribute name/value pairs in a map.
 *
 * No external mocking frameworks are used – only real objects that
 * can be constructed with the public APIs listed in the specification.
 */
public class SequenceNumberGeneratorActionTest {

    /**
     * Simple {@link Attributes} implementation backed by a {@link Map}.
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
            List<String> keys = new ArrayList<>(map.keySet());
            return keys.get(index);
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            List<String> values = new ArrayList<>(map.values());
            return values.get(index);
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
     * Concrete subclass exposing the protected methods of the action.
     */
    private static class TestableSequenceNumberGeneratorAction extends SequenceNumberGeneratorAction {
        Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                    String name,
                                    Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }

        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                       String name,
                                       Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    /**
     * Helper to create a minimal {@link SaxEventInterpretationContext}.
     *
     * The constructor of {@code SaxEventInterpretationContext} requires a
     * {@code Context} and a {@code SaxEventInterpreter}. Neither of those
     * types are needed for the logic we are testing, therefore we safely
     * pass {@code null} for both arguments – the action does not dereference
     * them in the exercised code paths.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void buildCurrentModelCreatesSequenceNumberGeneratorModel() {
        // Arrange
        TestableSequenceNumberGeneratorAction action = new TestableSequenceNumberGeneratorAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.setAttribute(Action.CLASS_ATTRIBUTE, "com.example.MyGenerator");
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Act
        Model model = action.callBuildCurrentModel(ctx, "sequenceNumberGenerator", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of SequenceNumberGeneratorModel",
                model instanceof SequenceNumberGeneratorModel);
    }

    @Test
    public void validPreconditionsReturnsTrueWhenClassAttributeIsPresent() {
        // Arrange
        TestableSequenceNumberGeneratorAction action = new TestableSequenceNumberGeneratorAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.setAttribute(Action.CLASS_ATTRIBUTE, "com.example.MyGenerator");
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Act
        boolean result = action.callValidPreconditions(ctx, "sequenceNumberGenerator", attrs);

        // Assert
        assertTrue("validPreconditions should return true when CLASS attribute is supplied", result);
    }

    @Test
    public void validPreconditionsReturnsFalseWhenClassAttributeIsMissing() {
        // Arrange
        TestableSequenceNumberGeneratorAction action = new TestableSequenceNumberGeneratorAction();
        SimpleAttributes attrs = new SimpleAttributes(); // no CLASS_ATTRIBUTE set
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Act
        boolean result = action.callValidPreconditions(ctx, "sequenceNumberGenerator", attrs);

        // Assert
        assertFalse("validPreconditions should return false when CLASS attribute is absent", result);
    }
}
