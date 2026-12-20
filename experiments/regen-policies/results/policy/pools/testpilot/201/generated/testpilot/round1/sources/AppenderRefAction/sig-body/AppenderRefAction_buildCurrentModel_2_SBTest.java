package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import static org.mockito.Mockito.*;

public class AppenderRefAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange – mock the required collaborators
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        Attributes attrs = mock(Attributes.class);

        // First scenario: attribute REF is present
        when(attrs.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn("myAppender");

        AppenderRefAction action = new AppenderRefAction();

        // Act
        Model model = action.buildCurrentModel(ctx, "anyName", attrs);

        // Assert – model type and ref value
        assertThat(model, instanceOf(AppenderRefModel.class));
        AppenderRefModel arm = (AppenderRefModel) model;
        assertThat(arm.getRef(), is("myAppender"));

        // Second scenario: attribute REF is missing (null)
        when(attrs.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(null);

        Model nullModel = action.buildCurrentModel(ctx, "anyName", attrs);
        assertThat(nullModel, instanceOf(AppenderRefModel.class));
        AppenderRefModel nullArm = (AppenderRefModel) nullModel;
        assertThat(nullArm.getRef(), nullValue());
    }
}
