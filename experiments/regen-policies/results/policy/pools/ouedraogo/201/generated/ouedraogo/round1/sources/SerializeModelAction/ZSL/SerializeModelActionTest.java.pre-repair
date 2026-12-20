package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SerializeModelActionTest {

    /**
     * Helper method to create an {@link Attributes} instance containing a single
     * attribute with the given name and value.
     */
    private Attributes createAttributes(String name, String value) {
        AttributesImpl attrs = new AttributesImpl();
        // The namespace URI, local name and qName are not used by SerializeModelAction,
        // only the attribute name (as a qName) matters.
        attrs.addAttribute("", "", name, "CDATA", value);
        return attrs;
    }

    @Test
    public void buildCurrentModel_ShouldSetFileAttribute_WhenPresent() {
        // Arrange
        SerializeModelAction action = new SerializeModelAction();
        Attributes attrs = createAttributes(Action.FILE_ATTRIBUTE, "myConfig.xml");

        // Act
        Model model = action.buildCurrentModel(null, "serialize", attrs);

        // Assert
        assertNotNull("Model must not be null", model);
        assertTrue("Model must be instance of SerializeModelModel",
                model instanceof SerializeModelModel);
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertEquals("File attribute should be copied to model",
                "myConfig.xml", serializeModel.getFile());
        // No other side‑effects are expected
        assertNull("Tag should be null by default", serializeModel.getTag());
    }

    @Test
    public void buildCurrentModel_ShouldLeaveFileNull_WhenAttributeMissing() {
        // Arrange
        SerializeModelAction action = new SerializeModelAction();
        // Create empty attribute set (no FILE_ATTRIBUTE)
        Attributes attrs = new AttributesImpl();

        // Act
        Model model = action.buildCurrentModel(null, "serialize", attrs);

        // Assert
        assertNotNull("Model must not be null", model);
        assertTrue(model instanceof SerializeModelModel);
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertNull("File should be null when attribute is missing", serializeModel.getFile());
    }

    @Test
    public void buildCurrentModel_ShouldCreateDistinctInstances_OnMultipleCalls() {
        // Arrange
        SerializeModelAction action = new SerializeModelAction();
        Attributes attrs = createAttributes(Action.FILE_ATTRIBUTE, "first.xml");

        // Act
        Model first = action.buildCurrentModel(null, "serialize", attrs);
        Model second = action.buildCurrentModel(null, "serialize", attrs);

        // Assert
        assertNotSame("Each invocation must produce a new model instance", first, second);
        assertEquals("Both models should have the same file value",
                ((SerializeModelModel) first).getFile(),
                ((SerializeModelModel) second).getFile());
    }

    @Test
    public void buildCurrentModel_ShouldHandleEmptyFileAttribute() {
        // Arrange
        SerializeModelAction action = new SerializeModelAction();
        Attributes attrs = createAttributes(Action.FILE_ATTRIBUTE, "");

        // Act
        Model model = action.buildCurrentModel(null, "serialize", attrs);
        SerializeModelModel serializeModel = (SerializeModelModel) model;

        // Assert
        assertEquals("Empty file attribute should be stored as empty string",
                "", serializeModel.getFile());
    }

    @Test
    public void buildCurrentModel_ShouldIgnoreUnrelatedAttributes() {
        // Arrange
        SerializeModelAction action = new SerializeModelAction();
        AttributesImpl attrs = new AttributesImpl();
        // Add an unrelated attribute
        attrs.addAttribute("", "", "unrelated", "CDATA", "value");
        // Also add the proper FILE_ATTRIBUTE
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "config.xml");

        // Act
        Model model = action.buildCurrentModel(null, "serialize", attrs);
        SerializeModelModel serializeModel = (SerializeModelModel) model;

        // Assert
        assertEquals("Only the FILE_ATTRIBUTE should affect the model",
                "config.xml", serializeModel.getFile());
    }

    /**
     * Verify that the protected method can be called from within the same package
     * without throwing any unexpected exceptions when a null interpretation context
     * is supplied (the implementation does not use the context).
     */
    @Test
    public void buildCurrentModel_ShouldNotThrowWhenInterpretationContextIsNull() {
        // Arrange
        SerializeModelAction action = new SerializeModelAction();
        Attributes attrs = createAttributes(Action.FILE_ATTRIBUTE, "nullContext.xml");

        // Act & Assert
        try {
            Model model = action.buildCurrentModel(null, "serialize", attrs);
            assertNotNull("Model should still be created even with null context", model);
            assertEquals("config file should be set correctly",
                    "nullContext.xml", ((SerializeModelModel) model).getFile());
        } catch (Exception e) {
            fail("Exception should not be thrown when interpretationContext is null: " + e);
        }
    }
}
