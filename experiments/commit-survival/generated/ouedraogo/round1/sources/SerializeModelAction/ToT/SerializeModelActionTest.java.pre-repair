package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class SerializeModelActionTest {

    /**
     * Helper subclass that makes the protected {@code buildCurrentModel}
     * method visible for testing.
     */
    private static class TestableSerializeModelAction extends SerializeModelAction {
        Model invokeBuild(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @Test
    public void testBuildCurrentModelSetsFileAttribute() {
        // Arrange
        TestableSerializeModelAction action = new TestableSerializeModelAction();

        // The constant FILE_ATTRIBUTE is defined in the Action base class.
        String fileName = "target/logs/config.xml";

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", fileName);

        // Act
        Model model = action.invokeBuild(null, "serialize", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of SerializeModelModel",
                model instanceof SerializeModelModel);
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertEquals("File attribute should be transferred to the model",
                fileName, serializeModel.getFile());
    }

    @Test
    public void testBuildCurrentModelMissingFileAttribute() {
        // Arrange
        TestableSerializeModelAction action = new TestableSerializeModelAction();

        // No FILE_ATTRIBUTE is added to the attribute list.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "someOtherAttribute", "CDATA", "value");

        // Act
        Model model = action.invokeBuild(null, "serialize", attrs);

        // Assert
        assertNotNull("Model should still be created even if FILE attribute is missing",
                model);
        assertTrue("Model should be an instance of SerializeModelModel",
                model instanceof SerializeModelModel);
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertNull("File property should be null when FILE attribute is absent",
                serializeModel.getFile());
    }

    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModelNullAttributesThrowsNPE() {
        // Arrange
        TestableSerializeModelAction action = new TestableSerializeModelAction();

        // Act
        action.invokeBuild(null, "serialize", null);

        // Exception is expected – no further assertions.
    }
}
