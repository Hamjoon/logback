package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.joran.action.BaseModelAction;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.Context;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SerializeModelActionTest {

    /**
     * Helper subclass that makes the protected {@code buildCurrentModel} method
     * publicly accessible for testing.
     */
    private static class TestableSerializeModelAction extends SerializeModelAction {
        public Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                            String name,
                                            Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}. The context is not
     * used by {@code SerializeModelAction#buildCurrentModel}, therefore a {@code null}
     * {@link Context} and {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}
     * are acceptable.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // Both arguments can be null because the method under test does not touch them.
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void buildCurrentModel_setsFileAttributeWhenPresent() {
        // Arrange
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "my-config.xml");

        // Act
        Model model = action.invokeBuildCurrentModel(createInterpretationContext(),
                                                     "serialize",
                                                     attrs);

        // Assert
        assertThat(model, instanceOf(SerializeModelModel.class));
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertEquals("my-config.xml", serializeModel.getFile());
    }

    @Test
    public void buildCurrentModel_returnsNullFileWhenAttributeMissing() {
        // Arrange
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        AttributesImpl attrs = new AttributesImpl(); // no attributes added

        // Act
        Model model = action.invokeBuildCurrentModel(createInterpretationContext(),
                                                     "serialize",
                                                     attrs);

        // Assert
        assertThat(model, instanceOf(SerializeModelModel.class));
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertNull(serializeModel.getFile());
    }

    @Test
    public void buildCurrentModel_handlesEmptyFileAttribute() {
        // Arrange
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", ""); // empty value

        // Act
        Model model = action.invokeBuildCurrentModel(createInterpretationContext(),
                                                     "serialize",
                                                     attrs);

        // Assert
        assertThat(model, instanceOf(SerializeModelModel.class));
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertEquals("", serializeModel.getFile());
    }

    @Test
    public void buildCurrentModel_isIndependentFromOriginalAttributes() {
        // Arrange
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "initial.xml");

        // Act
        Model model = action.invokeBuildCurrentModel(createInterpretationContext(),
                                                     "serialize",
                                                     attrs);
        // Change the attribute after the model has been built
        attrs.setValue(0, "changed.xml");

        // Assert
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        // The model must retain the value that was present at construction time.
        assertEquals("initial.xml", serializeModel.getFile());
    }

    @Test
    public void buildCurrentModel_ignoresOtherAttributes() {
        // Arrange
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        AttributesImpl attrs = new AttributesImpl();
        // Add a non‑FILE attribute
        attrs.addAttribute("", "", "other", "CDATA", "value");
        // Also add the FILE attribute
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "file.xml");

        // Act
        Model model = action.invokeBuildCurrentModel(createInterpretationContext(),
                                                     "serialize",
                                                     attrs);

        // Assert
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertEquals("file.xml", serializeModel.getFile());
        // No side effect from the extra attribute
        // (the SerializeModelModel does not expose a generic attribute map,
        //  so we just verify that the known property is correct)
    }
}
