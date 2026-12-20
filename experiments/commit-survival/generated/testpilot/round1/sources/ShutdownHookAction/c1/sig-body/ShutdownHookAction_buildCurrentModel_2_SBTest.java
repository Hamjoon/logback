package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ShutdownHookAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() throws Exception {
        // Arrange – mock the required collaborators
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        String expectedClassName = "com.example.MyShutdownHook";
        // The attribute name used by ShutdownHookAction is defined by the constant CLASS_ATTRIBUTE,
        // which is "class". We stub the mock to return our test value for that key.
        Mockito.when(attrs.getValue("class")).thenReturn(expectedClassName);

        // Create a concrete subclass that exposes the protected method
        ShutdownHookAction action = new ShutdownHookAction() {
            @Override
            public Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                           String name,
                                           Attributes attributes) {
                // delegate to the original protected implementation
                return super.buildCurrentModel(interpretationContext, name, attributes);
            }
        };

        // Act – invoke the method under test
        Model model = action.buildCurrentModel(ctx, "shutdownHook", attrs);

        // Assert – the returned model must be a ShutdownHookModel with the correct class name
        assertNotNull("Model should not be null", model);
        assertThat(model, instanceOf(ShutdownHookModel.class));

        ShutdownHookModel shutdownHookModel = (ShutdownHookModel) model;
        assertEquals("Class name should be set from the attribute", expectedClassName,
                     shutdownHookModel.getClassName());
    }
}
