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
     * Subclass that exposes the protected {@code buildCurrentModel} method as public
     * so the test can invoke it directly.
     */
    private static class TestableAppenderRefAction extends AppenderRefAction {
        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext mockCtx = Mockito.mock(SaxEventInterpretationContext.class);

        // 1) Normal case – attribute REF is present
        Attributes attrsWithRef = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithRef.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn("myAppender");

        // Act
        Model modelWithRef = action.callBuildCurrentModel(mockCtx, "someName", attrsWithRef);

        // Assert
        assertThat(modelWithRef, instanceOf(AppenderRefModel.class));
        AppenderRefModel armWithRef = (AppenderRefModel) modelWithRef;
        assertThat(armWithRef.getRef(), is("myAppender"));

        // 2) Edge case – attribute REF is missing (null)
        Attributes attrsWithoutRef = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutRef.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(null);

        Model modelWithoutRef = action.callBuildCurrentModel(mockCtx, "someName", attrsWithoutRef);

        assertThat(modelWithoutRef, instanceOf(AppenderRefModel.class));
        AppenderRefModel armWithoutRef = (AppenderRefModel) modelWithoutRef;
        assertThat(armWithoutRef.getRef(), nullValue());
    }
}
