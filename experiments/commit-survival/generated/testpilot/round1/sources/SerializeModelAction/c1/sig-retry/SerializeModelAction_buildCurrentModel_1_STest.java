package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Unit test for {@link SerializeModelAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}.
 * The method is {@code protected}, therefore we expose it through a concrete subclass.
 */
public class SerializeModelAction_buildCurrentModel_1_STest {

    /**
     * Concrete subclass that makes the protected {@code buildCurrentModel} method public.
     */
    private static class TestableSerializeModelAction extends SerializeModelAction {
        public Model exposeBuildCurrentModel(SaxEventInterpretationContext ic,
                                             String name,
                                             Attributes attrs) {
            return super.buildCurrentModel(ic, name, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() throws Exception {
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

        // Create an instance of the testable action
        TestableSerializeModelAction action = new TestableSerializeModelAction();

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        Model result = action.exposeBuildCurrentModel(mockContext, "myModel", mockAttrs);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // The returned model must be a SerializeModelModel
        assertThat(result, instanceOf(SerializeModelModel.class));

        SerializeModelModel smModel = (SerializeModelModel) result;

        // Use reflection to read the (possibly package‑private) fields
        Field nameField = SerializeModelModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        assertEquals("myModel", nameField.get(smModel));

        Field fileField = SerializeModelModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        assertEquals("logs/app.log", fileField.get(smModel));

        Field appendField = SerializeModelModel.class.getDeclaredField("append");
        appendField.setAccessible(true);
        assertEquals(true, appendField.get(smModel));

        Field immediateFlushField = SerializeModelModel.class.getDeclaredField("immediateFlush");
        immediateFlushField.setAccessible(true);
        assertEquals(false, immediateFlushField.get(smModel));

        Field prudentField = SerializeModelModel.class.getDeclaredField("prudent");
        prudentField.setAccessible(true);
        assertEquals(true, prudentField.get(smModel));
    }
}
