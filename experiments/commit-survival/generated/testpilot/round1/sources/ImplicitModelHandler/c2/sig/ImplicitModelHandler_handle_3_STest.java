package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImcplicitActionDataForBasicProperty;
import ch.qos.logback.core.joran.action.ImplicitModelData;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

/**
 * Unit test for {@link ImplicitModelHandler#handle(ModelInterpretationContext, Model)}.
 *
 * The test verifies that when an {@link ImplicitModel} containing a {@link ComponentModel}
 * is supplied, the handler creates an {@link ImplicitModelData} instance and registers it
 * with the {@link ModelInterpretationContext}.  The interaction is verified via Mockito.
 */
public class ImplicitModelHandler_handle_3_STest {

    @Test
    public void testHandle() {
        // -----------------------------------------------------------------
        // Arrange – create a minimal ComponentModel that the handler can work
        // with.  We use a real instance (not a mock) because the handler
        // reads its properties via getters.
        // -----------------------------------------------------------------
        ComponentModel componentModel = new ComponentModel();
        componentModel.setTagName("testTag");               // name used in the XML
        componentModel.setClassName("java.lang.String");   // any concrete class

        // -----------------------------------------------------------------
        // Arrange – create an ImplicitModel that wraps the component model.
        // -----------------------------------------------------------------
        ImplicitModel implicitModel = new ImplicitModel();
        implicitModel.setComponentModel(componentModel);

        // -----------------------------------------------------------------
        // Arrange – mock the ModelInterpretationContext.  The only method we
        // care about for this test is {@code addImplicitModelData}.
        // -----------------------------------------------------------------
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        ImplicitModelHandler handler = new ImplicitModelHandler();
        handler.handle(mic, implicitModel);

        // -----------------------------------------------------------------
        // Assert – verify that the context received exactly one
        // ImplicitModelData instance that contains the same ComponentModel.
        // -----------------------------------------------------------------
        ArgumentCaptor<ImplicitModelData> captor = ArgumentCaptor.forClass(ImplicitModelData.class);
        Mockito.verify(mic, Mockito.times(1)).addImplicitModelData(captor.capture());

        ImplicitModelData capturedData = captor.getValue();
        assertNotNull("ImplicitModelData should not be null", capturedData);
        assertEquals("ComponentModel stored in ImplicitModelData must be the one we supplied",
                componentModel, capturedData.getComponentModel());
    }
}
