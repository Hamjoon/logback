package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SerializeModelActionTest {

    /**
     * Minimal {@link Attributes} implementation that stores a map of attribute name → value.
     */
    private static class SimpleAttributes implements Attributes {
        private final Map<String, String> map = new HashMap<>();

        void put(String name, String value) {
            map.put(name, value);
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
            // Not needed for the tests – return the key at the given index
            int i = 0;
            for (String key : map.keySet()) {
                if (i == index) {
                    return key;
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
            return map.get(getQName(index));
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
     * Helper subclass that makes the protected {@code buildCurrentModel} method public
     * so that it can be exercised directly from the test.
     */
    private static class TestableSerializeModelAction extends SerializeModelAction {
        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                       String name,
                                       Attributes attributes) {
            return super.buildCurrentModel(interpretationContext, name, attributes);
        }
    }

    @Test
    public void testBuildCurrentModelWithFileAttribute() throws Exception {
        // Arrange
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.put(Action.FILE_ATTRIBUTE, "target/logback.xml");

        TestableSerializeModelAction action = new TestableSerializeModelAction();

        // The SaxEventInterpretationContext is required by the method signature but is not used
        // by the implementation of SerializeModelAction. We can safely pass a minimal instance.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new Context(),
                new SaxEventInterpreter() { /* no behaviour needed for this test */ });

        // Act
        Model model = action.buildCurrentModel(ctx, "serialize", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of SerializeModelModel",
                model instanceof SerializeModelModel);
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertEquals("File attribute should be set correctly",
                "target/logback.xml", serializeModel.getFile());
    }

    @Test
    public void testBuildCurrentModelWithoutFileAttribute() throws Exception {
        // Arrange – an empty attribute set (no FILE_ATTRIBUTE present)
        SimpleAttributes attrs = new SimpleAttributes();

        TestableSerializeModelAction action = new TestableSerializeModelAction();

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new Context(),
                new SaxEventInterpreter() { /* no behaviour needed */ });

        // Act
        Model model = action.buildCurrentModel(ctx, "serialize", attrs);

        // Assert
        assertNotNull("Model should not be null even when file attribute is missing", model);
        assertTrue("Model should be a SerializeModelModel", model instanceof SerializeModelModel);
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        // The implementation uses attributes.getValue(FILE_ATTRIBUTE) which returns null when missing
        assertNull("File property should be null when attribute is absent", serializeModel.getFile());
    }

    @Test
    public void testBuildCurrentModelReturnsDistinctInstances() throws Exception {
        // Arrange
        SimpleAttributes attrs1 = new SimpleAttributes();
        attrs1.put(Action.FILE_ATTRIBUTE, "file1.xml");

        SimpleAttributes attrs2 = new SimpleAttributes();
        attrs2.put(Action.FILE_ATTRIBUTE, "file2.xml");

        TestableSerializeModelAction action = new TestableSerializeModelAction();

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new Context(),
                new SaxEventInterpreter() { /* no behaviour needed */ });

        // Act
        Model model1 = action.buildCurrentModel(ctx, "serialize", attrs1);
        Model model2 = action.buildCurrentModel(ctx, "serialize", attrs2);

        // Assert
        assertNotSame("Each invocation should create a new model instance", model1, model2);
        assertEquals("First model should keep its own file value",
                "file1.xml", ((SerializeModelModel) model1).getFile());
        assertEquals("Second model should keep its own file value",
                "file2.xml", ((SerializeModelModel) model2).getFile());
    }
}
