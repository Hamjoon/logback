package ch.qos.logback.core.joran.action;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

/**
 * Tests for {@link SerializeModelAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}.
 */
public class SerializeModelAction_buildCurrentModel_1_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange – mock the Attributes that will be supplied to the action
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("file")).thenReturn("target/serialized-model.xml");
        Mockito.when(attrs.getValue("append")).thenReturn("true");
        Mockito.when(attrs.getValue("immediateFlush")).thenReturn("false");

        // A dummy interpretation context – the method does not use it for the current logic
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // The action under test
        SerializeModelAction action = new SerializeModelAction();

        // Act – invoke the protected method (accessible because the test class is in the same package)
        Model model = action.buildCurrentModel(ctx, "myModel", attrs);

        // Assert – the returned model must be a SerializeModelModel with the expected properties
        assertTrue("Returned model should be an instance of SerializeModelModel",
                model instanceof SerializeModelModel);
        SerializeModelModel serializeModel = (SerializeModelModel) model;

        // name
        assertEquals("Model name should be set from the supplied argument",
                "myModel", serializeModel.getName());

        // file attribute
        assertEquals("File attribute should be transferred to the model",
                "target/serialized-model.xml", serializeModel.getFile());

        // append attribute – should be parsed as Boolean.TRUE
        assertTrue("Append attribute should be true when the string 'true' is supplied",
                Boolean.TRUE.equals(serializeModel.getAppend()));

        // immediateFlush attribute – should be parsed as Boolean.FALSE
        assertFalse("ImmediateFlush attribute should be false when the string 'false' is supplied",
                Boolean.TRUE.equals(serializeModel.getImmediateFlush()));
    }
}
