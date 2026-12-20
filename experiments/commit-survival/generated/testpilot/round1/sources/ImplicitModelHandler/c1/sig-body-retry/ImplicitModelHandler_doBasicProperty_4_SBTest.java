package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitActionDataForBasicProperty;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

/**
 * Tests for {@link ImplicitModelHandler#doBasicProperty(ModelInterpretationContext, Model, ImplicitActionDataForBasicProperty)}.
 */
public class ImplicitModelHandler_doBasicProperty_4_SBTest {

    @Test
    public void testDoBasicProperty() {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Mock the ModelInterpretationContext – it should substitute the body text.
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.subst("raw-body")).thenReturn("substituted-body");

        // Mock the Model – it only needs to return the raw body text.
        Model model = mock(Model.class);
        when(model.getBodyText()).thenReturn("raw-body");

        // Mock the PropertySetter – we will verify the calls made on it.
        PropertySetter parentBean = mock(PropertySetter.class);

        // Prepare the action data for a simple property.
        ImplicitActionDataForBasicProperty basicPropData =
                new ImplicitActionDataForBasicProperty(parentBean,
                                                       AggregationType.AS_BASIC_PROPERTY,
                                                       "simpleProp");

        // Prepare the action data for a collection property.
        ImplicitActionDataForBasicProperty collectionPropData =
                new ImplicitActionDataForBasicProperty(parentBean,
                                                       AggregationType.AS_BASIC_PROPERTY_COLLECTION,
                                                       "collectionProp");

        // Mock the dependencies required by ImplicitModelHandler.
        Context context = mock(Context.class);
        BeanDescriptionCache cache = mock(BeanDescriptionCache.class);

        // The class under test.
        ImplicitModelHandler handler = new ImplicitModelHandler(context, cache);

        // -----------------------------------------------------------------
        // Act – basic property
        // -----------------------------------------------------------------
        handler.doBasicProperty(mic, model, basicPropData);

        // -----------------------------------------------------------------
        // Assert – basic property
        // -----------------------------------------------------------------
        // The PropertySetter should receive a call to setProperty with the
        // substituted body text.
        verify(parentBean, times(1)).setProperty("simpleProp", "substituted-body");
        // No collection method should have been called yet.
        verify(parentBean, never()).addBasicProperty(anyString(), anyString());

        // Reset interactions before the second scenario.
        reset(parentBean);

        // -----------------------------------------------------------------
        // Act – collection property
        // -----------------------------------------------------------------
        handler.doBasicProperty(mic, model, collectionPropData);

        // -----------------------------------------------------------------
        // Assert – collection property
        // -----------------------------------------------------------------
        // The PropertySetter should receive a call to addBasicProperty with the
        // substituted body text.
        verify(parentBean, times(1)).addBasicProperty("collectionProp", "substituted-body");
        // No simple‑property method should have been called.
        verify(parentBean, never()).setProperty(anyString(), anyString());
    }
}
