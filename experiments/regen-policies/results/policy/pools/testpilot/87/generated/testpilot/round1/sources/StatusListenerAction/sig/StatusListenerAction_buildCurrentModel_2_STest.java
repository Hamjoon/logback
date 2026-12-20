package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusListenerAction_buildCurrentModel_2_STest {

    /**
     * Verifies that {@code StatusListenerAction#buildCurrentModel} creates a {@link StatusListenerModel}
     * when the required {@code class} attribute is present and returns {@code null} when it is absent.
     */
    @Test
    public void testBuildCurrentModel() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – a mock Attributes that supplies a valid "class" attribute
        // --------------------------------------------------------------------
        Attributes attrsWithClass = Mockito.mock(Attributes.class);
        String expectedClassName = "ch.qos.logback.core.status.OnConsoleStatusListener";
        Mockito.when(attrsWithClass.getValue("class")).thenReturn(expectedClassName);

        // --------------------------------------------------------------------
        // Arrange – a mock Attributes that does NOT supply a "class" attribute
        // --------------------------------------------------------------------
        Attributes attrsWithoutClass = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutClass.getValue("class")).thenReturn(null);

        // --------------------------------------------------------------------
        // Create a concrete instance that exposes the protected method
        // --------------------------------------------------------------------
        StatusListenerAction action = new StatusListenerAction() {
            // expose the protected method for testing
            public Model publicBuildCurrentModel(SaxEventInterpretationContext ctx,
                                                 String name,
                                                 Attributes attrs) {
                return super.buildCurrentModel(ctx, name, attrs);
            }
        };

        // --------------------------------------------------------------------
        // Act – invoke with a valid "class" attribute
        // --------------------------------------------------------------------
        Model modelWithClass = ((StatusListenerAction) action)
                .publicBuildCurrentModel(Mockito.mock(SaxEventInterpretationContext.class),
                                         "statusListener",
                                         attrsWithClass);

        // --------------------------------------------------------------------
        // Assert – a StatusListenerModel is returned and contains the class name
        // --------------------------------------------------------------------
        assertNotNull("Model should not be null when class attribute is present", modelWithClass);
        assertThat(modelWithClass, instanceOf(StatusListenerModel.class));
        StatusListenerModel slModel = (StatusListenerModel) modelWithClass;
        assertEquals("Class name should be copied from the attribute", expectedClassName, slModel.getClassName());

        // --------------------------------------------------------------------
        // Act – invoke with a missing "class" attribute
        // --------------------------------------------------------------------
        Model modelWithoutClass = ((StatusListenerAction) action)
                .publicBuildCurrentModel(Mockito.mock(SaxEventInterpretationContext.class),
                                         "statusListener",
                                         attrsWithoutClass);

        // --------------------------------------------------------------------
        // Assert – null is returned when the required attribute is missing
        // --------------------------------------------------------------------
        assertNull("Model should be null when class attribute is missing", modelWithoutClass);
    }
}
