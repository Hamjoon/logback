package ch.qos.logback.core.joran.action;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the protected {@code buildCurrentModel} method of {@link AppenderAction}.
 * The method is exercised via a small concrete subclass that exposes it as public.
 */
public class AppenderAction_buildCurrentModel_2_STest {

    /**
     * Simple concrete subclass that makes the protected method public for testing.
     */
    private static class TestableAppenderAction extends AppenderAction {
        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        TestableAppenderAction action = new TestableAppenderAction();

        SaxEventInterpretationContext mockCtx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttrs = Mockito.mock(Attributes.class);

        // Define the attribute values we expect the method to read.
        String expectedName = "myAppender";
        String expectedClass = "ch.qos.logback.core.ConsoleAppender";
        String expectedRef   = "someRef";

        // The AppenderAction looks for attributes named "class" and "ref".
        Mockito.when(mockAttrs.getValue("class")).thenReturn(expectedClass);
        Mockito.when(mockAttrs.getValue("ref")).thenReturn(expectedRef);

        // Act
        Model model = action.callBuildCurrentModel(mockCtx, expectedName, mockAttrs);

        // Assert
        assertNotNull("Returned model must not be null", model);
        assertTrue("Returned model should be an AppenderModel", model instanceof AppenderModel);

        AppenderModel appenderModel = (AppenderModel) model;

        // Verify that the name, className and ref fields have been populated correctly.
        assertThat(appenderModel.getName(), is(expectedName));
        assertThat(appenderModel.getClassName(), is(expectedClass));
        assertThat(appenderModel.getRef(), is(expectedRef));
    }
}
