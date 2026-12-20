package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImcplicitActionDataForBasicProperty;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests for {@link ImplicitModelHandler#doBasicProperty(ModelInterpretationContext, Model, ImcplicitActionDataForBasicProperty)}.
 */
public class ImplicitModelHandler_doBasicProperty_4_SBTest {

    @Test
    public void testDoBasicProperty() throws Exception {
        // ----- common test data -------------------------------------------------
        // Mocked ModelInterpretationContext – only the subst method is used.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.subst(Mockito.anyString())).thenReturn("substitutedValue");

        // Mocked Model – only getBodyText is used.
        Model model = Mockito.mock(Model.class);
        Mockito.when(model.getBodyText()).thenReturn("rawBody");

        // Mocked PropertySetter – we verify the two possible calls.
        PropertySetter parentBean = Mockito.mock(PropertySetter.class);

        // Mocked dependencies required by ImplicitModelHandler.
        Context context = Mockito.mock(Context.class);
        BeanDescriptionCache cache = Mockito.mock(BeanDescriptionCache.class);
        ImplicitModelHandler handler = new ImplicitModelHandler(context, cache);

        // ----- first scenario: AS_BASIC_PROPERTY -------------------------------
        ImcplicitActionDataForBasicProperty basicData =
                new ImcplicitActionDataForBasicProperty(parentBean,
                        AggregationType.AS_BASIC_PROPERTY,
                        "myProp");

        // Execute the method under test.
        handler.doBasicProperty(mic, model, basicData);

        // Verify that setProperty was called with the substituted value.
        Mockito.verify(parentBean, Mockito.times(1))
                .setProperty("myProp", "substitutedValue");
        Mockito.verify(parentBean, Mockito.never())
                .addBasicProperty(Mockito.anyString(), Mockito.anyString());

        // ----- second scenario: AS_BASIC_PROPERTY_COLLECTION ------------------
        // Reset the mock to clear previous interactions.
        Mockito.reset(parentBean);

        ImcplicitActionDataForBasicProperty collData =
                new ImcplicitActionDataForBasicProperty(parentBean,
                        AggregationType.AS_BASIC_PROPERTY_COLLECTION,
                        "myProp");

        // Execute the method again with the collection aggregation type.
        handler.doBasicProperty(mic, model, collData);

        // Verify that addBasicProperty was called with the substituted value.
        Mockito.verify(parentBean, Mockito.times(1))
                .addBasicProperty("myProp", "substitutedValue");
        Mockito.verify(parentBean, Mockito.never())
                .setProperty(Mockito.anyString(), Mockito.anyString());
    }
}
