package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.action.SerializeModelAction;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SerializeModelAction}.
 *
 * The tests focus on the {@code buildCurrentModel} method because it is the only
 * behaviour that {@code SerializeModelAction} adds on top of {@code BaseModelAction}.
 *
 * A tiny {@link Attributes} implementation is provided so that the tests stay
 * self‑contained and do not rely on external libraries (e.g. {@code AttributesImpl}).
 */
public class SerializeModelActionTest {

    /**
     * Minimal {@link Attributes} implementation that stores a map of qualified
     * names to values. Only the methods used by {@code SerializeModelAction}
     * are fully implemented; the rest return harmless defaults.
     */
    private static class SimpleAttributes implements Attributes {

        private final List<String> qNames = new ArrayList<>();
        private final List<String> values = new ArrayList<>();
        private final Map<String, String> map = new HashMap<>();

        /** Adds an attribute (qualified name / value). */
        void addAttribute(String qName, String value) {
            qNames.add(qName);
            values.add(value);
            map.put(qName, value);
        }

        @Override
        public int getLength() {
            return qNames.size();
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
            return qNames.get(index);
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            return values.get(index);
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            return qNames.indexOf(qName);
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
     * Helper subclass that exposes the protected {@code buildCurrentModel}
     * method for direct testing.
     */
    private static class TestableSerializeModelAction extends SerializeModelAction {
        Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String name,
                                      Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Creates a {@link SaxEventInterpretationContext} with a {@code null}
     * {@link ch.qos.logback.core.Context} and {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}.
     * The real implementation of these collaborators is not required for the
     * behaviour under test.
     */
    private SaxEventInterpretationContext createContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void buildCurrentModelShouldCreateSerializeModelModel() {
        // Arrange
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.addAttribute(Action.FILE_ATTRIBUTE, "my-config.xml");
        SaxEventInterpretationContext ctx = createContext();

        // Act
        Model model = action.invokeBuildCurrentModel(ctx, "serialize", attrs);

        // Assert
        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of SerializeModelModel",
                model instanceof SerializeModelModel);

        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertEquals("File attribute must be transferred correctly",
                "my-config.xml", serializeModel.getFile());
    }

    @Test
    public void buildCurrentModelShouldHandleMissingFileAttributeGracefully() {
        // Arrange
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        SimpleAttributes attrs = new SimpleAttributes(); // no FILE_ATTRIBUTE entry
        SaxEventInterpretationContext ctx = createContext();

        // Act
        Model model = action.invokeBuildCurrentModel(ctx, "serialize", attrs);

        // Assert
        assertNotNull("Model must not be null even when file attribute is missing", model);
        assertTrue(model instanceof SerializeModelModel);
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertNull("File should be null when the attribute is absent",
                serializeModel.getFile());
    }

    @Test
    public void buildCurrentModelProducesDistinctInstancesOnEachCall() {
        // Arrange
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        SimpleAttributes attrs1 = new SimpleAttributes();
        attrs1.addAttribute(Action.FILE_ATTRIBUTE, "first.xml");
        SimpleAttributes attrs2 = new SimpleAttributes();
        attrs2.addAttribute(Action.FILE_ATTRIBUTE, "second.xml");
        SaxEventInterpretationContext ctx = createContext();

        // Act
        Model model1 = action.invokeBuildCurrentModel(ctx, "serialize", attrs1);
        Model model2 = action.invokeBuildCurrentModel(ctx, "serialize", attrs2);

        // Assert
        assertNotSame("Each call must return a new model instance", model1, model2);
        SerializeModelModel m1 = (SerializeModelModel) model1;
        SerializeModelModel m2 = (SerializeModelModel) model2;
        assertEquals("first.xml", m1.getFile());
        assertEquals("second.xml", m2.getFile());
    }

    @Test
    public void serializeModelModelDefaultsAreUnchangedWhenOnlyFileIsSet() {
        // Arrange
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.addAttribute(Action.FILE_ATTRIBUTE, "only-file.xml");
        SaxEventInterpretationContext ctx = createContext();

        // Act
        SerializeModelModel model = (SerializeModelModel) action.invokeBuildCurrentModel(ctx, "serialize", attrs);

        // Assert
        assertNull("Tag should be null by default", model.getTag());
        assertEquals("Line number should be default (0)", 0, model.getLineNumber());
        assertTrue("Sub‑model list should be empty initially", model.getSubModels().isEmpty());
        assertNull("Body text should be null initially", model.getBodyText());
    }
}
