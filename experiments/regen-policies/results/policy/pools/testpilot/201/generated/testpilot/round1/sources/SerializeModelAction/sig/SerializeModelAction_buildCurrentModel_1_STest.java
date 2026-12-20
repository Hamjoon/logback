package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class SerializeModelAction_buildCurrentModel_1_STest {

    /**
     * Subclass that exposes the protected {@code buildCurrentModel} method as a public one
     * so that it can be invoked from the test.
     */
    private static class TestableSerializeModelAction extends SerializeModelAction {
        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        Mockito.when(attrs.getValue("file")).thenReturn("myfile.xml");
        Mockito.when(attrs.getValue("append")).thenReturn("true");
        Mockito.when(attrs.getValue("immediateFlush")).thenReturn("false");
        Mockito.when(attrs.getValue("prudent")).thenReturn("true");

        // Act
        Model model = action.callBuildCurrentModel(ctx, "testName", attrs);

        // Assert
        assertTrue("Returned model should be a SerializeModelModel", model instanceof SerializeModelModel);
        SerializeModelModel serializeModel = (SerializeModelModel) model;

        assertEquals("testName", serializeModel.getName());
        assertEquals("myfile.xml", serializeModel.getFile());
        assertTrue("append attribute should be true", serializeModel.isAppend());
        assertFalse("immediateFlush attribute should be false", serializeModel.isImmediateFlush());
        assertTrue("prudent attribute should be true", serializeModel.isPrudent());
    }
}
