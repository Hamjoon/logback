package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderRefAction_buildCurrentModel_2_SBTest {

    /**
     * Subclass that makes the protected {@code buildCurrentModel} method visible for testing.
     */
    private static class TestableAppenderRefAction extends AppenderRefAction {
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
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String expectedRef = "myAppender";
        Mockito.when(mockAttributes.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(expectedRef);

        TestableAppenderRefAction action = new TestableAppenderRefAction();

        // Act
        Model model = action.invokeBuildCurrentModel(mockContext, "anyName", mockAttributes);

        // Assert
        assertNotNull("Returned model should not be null", model);
        assertThat("Model should be an instance of AppenderRefModel", model, instanceOf(AppenderRefModel.class));

        AppenderRefModel arm = (AppenderRefModel) model;
        assertThat("AppenderRefModel.ref should be set from the attribute", arm.getRef(), is(expectedRef));
    }
}
