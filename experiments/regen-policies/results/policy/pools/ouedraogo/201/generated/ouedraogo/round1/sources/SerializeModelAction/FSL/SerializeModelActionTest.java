package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class SerializeModelActionTest {

    /**
     * A tiny concrete subclass that simply exposes the protected
     * {@code buildCurrentModel} method so that we can invoke it from the test
     * code without having to go through the whole {@code begin} life‑cycle.
     */
    private static class TestableSerializeModelAction extends SerializeModelAction {
        SerializeModelModel invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                                    String name,
                                                    AttributesImpl attrs) {
            // The method we are interested in is declared to return {@code Model},
            // but we know the concrete type is {@code SerializeModelModel}.
            return (SerializeModelModel) super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Helper that creates an {@link AttributesImpl} containing a single attribute
     * with the name defined in {@link Action#FILE_ATTRIBUTE}.
     */
    private static AttributesImpl attributesWithFile(String fileValue) {
        AttributesImpl attrs = new AttributesImpl();
        // The constant name is defined in the base class Action.
        // We use the literal string because the constant is public static.
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", fileValue);
        return attrs;
    }

    @Test
    public void buildCurrentModelReturnsSerializeModelModel() {
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        // We do not need a real SaxEventInterpretationContext for this test
        // because the method does not use it.
        SerializeModelModel model = action.invokeBuildCurrentModel(null, "serialize", new AttributesImpl());
        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of SerializeModelModel",
                model instanceof SerializeModelModel);
    }

    @Test
    public void fileAttributeIsCopiedCorrectly() {
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        String expectedFile = "/tmp/config.xml";
        AttributesImpl attrs = attributesWithFile(expectedFile);

        SerializeModelModel model = action.invokeBuildCurrentModel(null, "serialize", attrs);
        assertEquals("The file attribute should be stored unchanged",
                expectedFile, model.getFile());
    }

    @Test
    public void missingFileAttributeResultsInNullFile() {
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        // No FILE_ATTRIBUTE present at all
        AttributesImpl attrs = new AttributesImpl();
        SerializeModelModel model = action.invokeBuildCurrentModel(null, "serialize", attrs);
        assertNull("When the file attribute is absent, getFile() must return null", model.getFile());
    }

    @Test
    public void emptyFileAttributeIsHandled() {
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        AttributesImpl attrs = attributesWithFile("");
        SerializeModelModel model = action.invokeBuildCurrentModel(null, "serialize", attrs);
        assertEquals("Empty file attribute should be stored as an empty string",
                "", model.getFile());
    }

    @Test
    public void unrelatedAttributesAreIgnored() {
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        AttributesImpl attrs = new AttributesImpl();
        // Add an unrelated attribute – it should have no effect on the model.
        attrs.addAttribute("", "", "someOtherAttribute", "CDATA", "someValue");
        // Also add the proper FILE_ATTRIBUTE to verify that it still works.
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "myFile.xml");

        SerializeModelModel model = action.invokeBuildCurrentModel(null, "serialize", attrs);
        assertEquals("File attribute should still be set correctly",
                "myFile.xml", model.getFile());
        // No other state is exposed, but the test ensures the method does not
        // throw or modify unexpected parts of the model.
    }
}
