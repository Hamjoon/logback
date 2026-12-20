package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class SequenceNumberGeneratorAction_buildCurrentModel_1_SBTest {

    /**
     * Subclass that exposes the protected {@code buildCurrentModel} method for testing.
     */
    private static class TestableSequenceNumberGeneratorAction extends SequenceNumberGeneratorAction {
        Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String name,
                                      Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        AttributesImpl attrs = new AttributesImpl();
        String expectedClassName = "com.example.MyGenerator";
        // The attribute name used by the action is defined in the action itself.
        attrs.addAttribute("", "", SequenceNumberGeneratorAction.CLASS_ATTRIBUTE,
                "CDATA", expectedClassName);

        TestableSequenceNumberGeneratorAction action = new TestableSequenceNumberGeneratorAction();

        // Act
        Model model = action.invokeBuildCurrentModel(mockContext, "anyName", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be a SequenceNumberGeneratorModel",
                model instanceof SequenceNumberGeneratorModel);

        SequenceNumberGeneratorModel sngModel = (SequenceNumberGeneratorModel) model;
        assertEquals("Class name should be set from the attribute",
                expectedClassName, sngModel.getClassName());
    }
}
