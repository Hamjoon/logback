package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelConstants;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit test for {@link PropertyModelHandler#handle(ModelInterpretationContext, Model)}.
 * The test verifies that a {@link PropertyModel} is correctly propagated to the
 * {@link ModelInterpretationContext} as a substitution property.
 */
public class PropertyModelHandler_handle_3_STest {

    @Test
    public void testHandle() {
        // Arrange ------------------------------------------------------------
        // Mock the ModelInterpretationContext – we only need to verify that the
        // expected method is invoked.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // Create a PropertyModel with a name/value pair.
        PropertyModel propertyModel = new PropertyModel();
        propertyModel.setName("test.property");
        propertyModel.setValue("testValue");

        // Mock a Context required by the PropertyModelHandler constructor.
        Context context = Mockito.mock(Context.class);
        // The handler under test.
        PropertyModelHandler handler = new PropertyModelHandler(context);

        // Act ----------------------------------------------------------------
        handler.handle(mic, propertyModel);

        // Assert -------------------------------------------------------------
        // Verify that the handler asked the interpretation context to add the
        // property as a substitution property.
        Mockito.verify(mic, Mockito.times(1))
               .addSubstitutionProperty("test.property", "testValue");
    }
}
