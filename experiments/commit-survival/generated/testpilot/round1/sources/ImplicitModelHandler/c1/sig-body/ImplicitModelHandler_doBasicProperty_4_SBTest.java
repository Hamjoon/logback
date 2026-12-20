package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImcplicitActionDataForBasicProperty;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import org.mockito.InOrder;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ImplicitModelHandler#doBasicProperty(ModelInterpretationContext, Model, ImcplicitActionDataForBasicProperty)}.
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
        ImcplicitActionDataForBasicProperty basicPropData = new ImcplicitActionDataForBasicProperty();
        basicPropData.parentBean = parentBean;
        basicPropData.propertyName = "simpleProp";
        basicPropData.aggregationType = AggregationType.AS_BASIC_PROPERTY;

        // Prepare the action data for a collection property.
        ImcplicitActionDataForBasicProperty collectionPropData = new ImcplicitActionDataForBasicProperty();
        collectionPropData.parentBean = parentBean;
        collectionPropData.propertyName = "collectionProp";
        collectionPropData.aggregationType = AggregationType.AS_BASIC_PROPERTY_COLLECTION;

        // The class under test.
        ImplicitModelHandler handler = new ImplicitModelHandler();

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
