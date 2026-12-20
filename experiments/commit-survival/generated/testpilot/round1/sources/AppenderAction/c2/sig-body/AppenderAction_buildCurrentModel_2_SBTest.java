package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class AppenderAction_buildCurrentModel_2_SBTest {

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
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        Attributes mockAttrs = mock(Attributes.class);
        String expectedClassName = "com.example.MyAppender";
        String expectedName = "MY_APPENDER";

        // The constants are defined in AppenderAction (protected static final String)
        // Use reflection to obtain them safely, falling back to the literal strings if needed.
        String classAttr = "class";
        String nameAttr = "name";
        try {
            classAttr = (String) AppenderAction.class.getDeclaredField("CLASS_ATTRIBUTE")
                    .get(null);
            nameAttr = (String) AppenderAction.class.getDeclaredField("NAME_ATTRIBUTE")
                    .get(null);
        } catch (Exception ignored) {
            // If reflection fails, the literal defaults above are used.
        }

        when(mockAttrs.getValue(classAttr)).thenReturn(expectedClassName);
        when(mockAttrs.getValue(nameAttr)).thenReturn(expectedName);

        TestableAppenderAction action = new TestableAppenderAction();

        // Act
        Model model = action.invokeBuildCurrentModel(mockContext, "ignoredElementName", mockAttrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of AppenderModel", model instanceof AppenderModel);
        AppenderModel appenderModel = (AppenderModel) model;
        assertThat(appenderModel.getClassName(), is(expectedClassName));
        assertThat(appenderModel.getName(), is(expectedName));
    }
}
