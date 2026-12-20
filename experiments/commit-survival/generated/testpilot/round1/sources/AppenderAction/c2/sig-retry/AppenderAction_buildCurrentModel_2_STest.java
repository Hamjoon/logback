package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class AppenderAction_buildCurrentModel_2_STest {

    /**
     * Concrete subclass that makes the protected {@code buildCurrentModel}
     * method accessible for testing.
     */
    private static class TestableAppenderAction extends AppenderAction {
        public Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                             String name,
                                             Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Verifies that {@link AppenderAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}
     * creates an {@link AppenderModel} with the supplied name and correctly copies the
     * {@code class} attribute (if present) into the model.
     */
    @Test
    public void testBuildCurrentModel() {
        // Arrange ------------------------------------------------------------
        // Mock the interpretation context – it is not used by the method under test.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // Mock the SAX Attributes to return a specific "class" attribute.
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        Mockito.when(mockAttributes.getValue("class"))
               .thenReturn("ch.qos.logback.core.ConsoleAppender");
        // The method may also query the length / local name – provide sensible defaults.
        Mockito.when(mockAttributes.getLength()).thenReturn(1);
        Mockito.when(mockAttributes.getLocalName(0)).thenReturn("class");
        Mockito.when(mockAttributes.getValue(0)).thenReturn("ch.qos.logback.core.ConsoleAppender");

        final String appenderName = "myAppender";

        // Use the concrete testable subclass.
        TestableAppenderAction testableAction = new TestableAppenderAction();

        // Act ----------------------------------------------------------------
        Model result = testableAction.invokeBuildCurrentModel(mockContext, appenderName, mockAttributes);

        // Assert -------------------------------------------------------------
        assertNotNull("Resulting model must not be null", result);
        assertTrue("Result should be an instance of AppenderModel", result instanceof AppenderModel);

        AppenderModel appenderModel = (AppenderModel) result;
        assertEquals("Appender name must be set correctly", appenderName, appenderModel.getName());
        assertEquals("Appender class attribute must be copied correctly",
                     "ch.qos.logback.core.ConsoleAppender",
                     appenderModel.getClassName());

        // Additional sanity check: when attributes are null, className should be null.
        Model nullAttrResult = testableAction.invokeBuildCurrentModel(mockContext, "noAttrs", null);
        assertTrue(nullAttrResult instanceof AppenderModel);
        assertNull(((AppenderModel) nullAttrResult).getClassName());
    }
}
