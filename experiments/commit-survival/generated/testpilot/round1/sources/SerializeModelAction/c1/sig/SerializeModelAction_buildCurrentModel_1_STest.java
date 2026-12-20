package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link SerializeModelAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}.
 * The method is {@code protected}, therefore we expose it through an anonymous subclass.
 */
public class SerializeModelAction_buildCurrentModel_1_STest {

    @Test
    public void testBuildCurrentModel() {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Mock the interpretation context – it is not used by the method
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // Mock the SAX Attributes and define the values we expect the action to read
        Attributes mockAttrs = Mockito.mock(Attributes.class);
        Mockito.when(mockAttrs.getValue("file")).thenReturn("logs/app.log");
        Mockito.when(mockAttrs.getValue("append")).thenReturn("true");
        Mockito.when(mockAttrs.getValue("immediateFlush")).thenReturn("false");
        Mockito.when(mockAttrs.getValue("prudent")).thenReturn("true");

        // Create an instance of SerializeModelAction that makes the protected method public
        SerializeModelAction action = new SerializeModelAction() {
            public Model exposeBuildCurrentModel(SaxEventInterpretationContext ic,
                                                 String name,
                                                 Attributes attrs) {
                return super.buildCurrentModel(ic, name, attrs);
            }
        };

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        Model result = ((SerializeModelAction) action)
                .exposeBuildCurrentModel(mockContext, "myModel", mockAttrs);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // The returned model must be a SerializeModelModel
        assertThat(result, instanceOf(SerializeModelModel.class));

        SerializeModelModel smModel = (SerializeModelModel) result;

        // Verify that the name supplied to the method is stored
        assertEquals("myModel", smModel.getName());

        // Verify that each attribute has been transferred correctly
        assertEquals("logs/app.log", smModel.getFile());
        assertTrue("append should be true", smModel.isAppend());
        assertFalse("immediateFlush should be false", smModel.isImmediateFlush());
        assertTrue("prudent should be true", smModel.isPrudent());
    }
}
