package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderAction_buildCurrentModel_2_STest {

    /**
     * Subclass that makes the protected {@code buildCurrentModel} method visible for testing.
     */
    private static class TestableAppenderAction extends AppenderAction {
        Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String name,
                                      Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttrs = Mockito.mock(Attributes.class);
        String expectedName = "myAppender";
        String expectedClass = "com.example.MyAppender";

        // The AppenderAction implementation reads the "class" attribute for the class name
        Mockito.when(mockAttrs.getValue("class")).thenReturn(expectedClass);
        // It also reads the "name" attribute for the appender name (the method parameter is ignored)
        Mockito.when(mockAttrs.getValue("name")).thenReturn(expectedName);

        // Act
        // Pass null for the name argument because the implementation uses the attribute value
        Model model = action.invokeBuildCurrentModel(mockContext, null, mockAttrs);

        // Assert
        assertNotNull("Returned model should not be null", model);
        assertThat("Model should be an instance of AppenderModel", model, instanceOf(AppenderModel.class));

        AppenderModel appenderModel = (AppenderModel) model;
        assertEquals("Appender name should be set correctly", expectedName, appenderModel.getName());
        assertEquals("Appender class name should be set correctly", expectedClass, appenderModel.getClassName());
    }
}
