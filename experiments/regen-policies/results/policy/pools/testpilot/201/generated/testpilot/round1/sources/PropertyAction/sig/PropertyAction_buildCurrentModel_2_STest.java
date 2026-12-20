package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertyAction_buildCurrentModel_2_STest {

    /**
     * Subclass that makes the protected {@code buildCurrentModel} method
     * publicly accessible for testing.
     */
    private static class TestablePropertyAction extends PropertyAction {
        Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String elementName,
                                      Attributes attrs) {
            return super.buildCurrentModel(ctx, elementName, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange – mock the required collaborators
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttrs = Mockito.mock(Attributes.class);
        Mockito.when(mockAttrs.getValue("name")).thenReturn("myProp");
        Mockito.when(mockAttrs.getValue("value")).thenReturn("myValue");

        TestablePropertyAction action = new TestablePropertyAction();

        // Act – invoke the protected method via the test subclass
        Model result = action.invokeBuildCurrentModel(mockContext, "property", mockAttrs);

        // Assert – the result must be a PropertyModel with the expected state
        assertNotNull("Model should not be null", result);
        assertThat(result, instanceOf(PropertyModel.class));

        PropertyModel propModel = (PropertyModel) result;
        assertEquals("myProp", propModel.getName());
        assertEquals("myValue", propModel.getValue());
    }
}
