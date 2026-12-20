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

public class AppenderAction_buildCurrentModel_2_SBTest {

    /**
     * A thin subclass that makes the protected {@code buildCurrentModel} method
     * publicly accessible for testing.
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
        // Arrange – mock the required collaborators
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // Stub attribute values expected by AppenderAction
        Mockito.when(mockAttributes.getValue(AppenderAction.CLASS_ATTRIBUTE))
               .thenReturn("ch.qos.logback.core.ConsoleAppender");
        Mockito.when(mockAttributes.getValue(AppenderAction.NAME_ATTRIBUTE))
               .thenReturn("CONSOLE");

        TestableAppenderAction action = new TestableAppenderAction();

        // Act – invoke the method under test
        Model result = action.invokeBuildCurrentModel(mockContext, "ignored", mockAttributes);

        // Assert – the result must be an AppenderModel with the expected properties
        assertThat("Result should be an instance of AppenderModel", result, instanceOf(AppenderModel.class));

        AppenderModel appenderModel = (AppenderModel) result;
        assertThat(appenderModel.getClassName(), is("ch.qos.logback.core.ConsoleAppender"));
        assertThat(appenderModel.getName(), is("CONSOLE"));
    }
}
