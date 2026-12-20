package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link SerializeModelAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal usage – the {@code file} attribute is present.</li>
 *   <li>Missing {@code file} attribute – the attribute is absent or its value is {@code null}.</li>
 *   <li>Null {@code Attributes} argument – should raise {@link NullPointerException}.</li>
 *   <li>Verification that the returned model is an instance of {@link SerializeModelModel}.</li>
 * </ul>
 *
 * Because {@code buildCurrentModel} is {@code protected}, a small concrete subclass
 * exposing the method is used inside the test suite.
 */
public class SerializeModelActionTest {

    /**
     * A thin wrapper that makes the protected {@code buildCurrentModel}
     * method visible for testing.
     */
    private static class TestableSerializeModelAction extends SerializeModelAction {
        Model exposeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String name,
                                      org.xml.sax.Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Helper to create a minimal {@link SaxEventInterpretationContext}.
     * The real {@code Context} and {@code SaxEventInterpreter} are not needed
     * for the behaviour under test, so {@code null} values are acceptable.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void buildCurrentModel_ShouldReturnSerializeModelModel_WithFileAttribute() {
        // Arrange
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "my-config.xml");

        // Act
        Model result = action.exposeBuildCurrentModel(ctx, "serialize", attrs);

        // Assert
        assertThat("Result must be a SerializeModelModel", result, instanceOf(SerializeModelModel.class));
        SerializeModelModel serializeModel = (SerializeModelModel) result;
        assertEquals("File attribute should be copied to the model", "my-config.xml", serializeModel.getFile());
    }

    @Test
    public void buildCurrentModel_ShouldReturnModel_WithMissingFileAttribute() {
        // Arrange
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // No FILE_ATTRIBUTE added
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "someOtherAttribute", "CDATA", "value");

        // Act
        Model result = action.exposeBuildCurrentModel(ctx, "serialize", attrs);

        // Assert
        assertThat(result, instanceOf(SerializeModelModel.class));
        SerializeModelModel serializeModel = (SerializeModelModel) result;
        assertNull("When FILE_ATTRIBUTE is absent, getFile() should return null", serializeModel.getFile());
    }

    @Test
    public void buildCurrentModel_ShouldReturnModel_WhenFileAttributeValueIsNull() {
        // Arrange
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Add FILE_ATTRIBUTE with a null value (SAX API returns null for missing value)
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", null);

        // Act
        Model result = action.exposeBuildCurrentModel(ctx, "serialize", attrs);

        // Assert
        assertThat(result, instanceOf(SerializeModelModel.class));
        SerializeModelModel serializeModel = (SerializeModelModel) result;
        assertNull("Null value for FILE_ATTRIBUTE should be stored as null", serializeModel.getFile());
    }

    @Test(expected = NullPointerException.class)
    public void buildCurrentModel_ShouldThrow_NullPointerException_WhenAttributesIsNull() {
        // Arrange
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Act – this must throw NPE because the implementation calls attributes.getValue(...)
        action.exposeBuildCurrentModel(ctx, "serialize", null);
    }
}
