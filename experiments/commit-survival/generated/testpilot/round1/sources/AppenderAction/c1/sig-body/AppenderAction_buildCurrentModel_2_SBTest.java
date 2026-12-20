package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AppenderAction_buildCurrentModel_2_SBTest {

    /**
     * Subclass that exposes the protected {@code buildCurrentModel} method for testing.
     */
    private static class TestableAppenderAction extends AppenderAction {
        Model invokeBuildCurrentModel(SaxEventInterpretationContext ic, String name, Attributes a) {
            return super.buildCurrentModel(ic, name, a);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange: mock the required collaborators
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        Mockito.when(mockAttributes.getValue("class")).thenReturn("com.example.MyAppender");
        Mockito.when(mockAttributes.getValue("name")).thenReturn("myAppender");

        TestableAppenderAction action = new TestableAppenderAction();

        // Act: invoke the method under test
        Model result = action.invokeBuildCurrentModel(mockContext, "ignoredName", mockAttributes);

        // Assert: verify the result is an AppenderModel with the expected properties
        assertNotNull("Resulting model should not be null", result);
        assertTrue("Result should be an instance of AppenderModel", result instanceof AppenderModel);

        AppenderModel appenderModel = (AppenderModel) result;
        assertEquals("com.example.MyAppender", appenderModel.getClassName());
        assertEquals("myAppender", appenderModel.getName());
    }
}
