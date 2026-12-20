package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImcplicitActionDataForBasicProperty;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Unit test for {@link ImplicitModelHandler#doBasicProperty(ModelInterpretationContext, Model, ImcplicitActionDataForBasicProperty)}.
 * The test covers both aggregation types: {@link AggregationType#AS_BASIC_PROPERTY} and
 * {@link AggregationType#AS_BASIC_PROPERTY_COLLECTION}.
 */
public class ImplicitModelHandler_doBasicProperty_4_SBTest {

    /**
     * Simple stand‑in for the parent bean used by {@code ImcplicitActionDataForBasicProperty}.
     * It records calls to {@code setSimpleProp} and {@code addBasicProperty} so that the test can
     * verify the correct behaviour of {@code doBasicProperty}.
     */
    private static class DummyParentBean {
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, List<String>> collections = new HashMap<>();

        // called via reflection for AS_BASIC_PROPERTY (expects a setter named setSimpleProp)
        public void setSimpleProp(String value) {
            properties.put("simpleProp", value);
        }

        // called via reflection for AS_BASIC_PROPERTY_COLLECTION
        public void addBasicProperty(String name, String value) {
            collections.computeIfAbsent(name, k -> new ArrayList<>()).add(value);
        }

        public String getProperty(String name) {
            return properties.get(name);
        }

        public List<String> getCollection(String name) {
            return collections.get(name);
        }
    }

    @Test
    public void testDoBasicProperty() {
        // -----------------------------------------------------------------
        // Arrange – mocks for the interpretation context and the model
        // -----------------------------------------------------------------
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);

        // The model returns a raw body text; the context substitutes it.
        Mockito.when(model.getBodyText()).thenReturn("raw-body");
        Mockito.when(mic.subst("raw-body")).thenReturn("substituted-body");

        // -----------------------------------------------------------------
        // Arrange – a dummy parent bean that records property interactions
        // -----------------------------------------------------------------
        DummyParentBean dummyParent = new DummyParentBean();

        // Context required by PropertySetter and ImplicitModelHandler
        Context context = Mockito.mock(Context.class);

        // PropertySetter wraps the dummy bean
        PropertySetter propertySetter = new PropertySetter(dummyParent, context);

        // -----------------------------------------------------------------
        // Handler under test (requires Context and BeanDescriptionCache)
        // -----------------------------------------------------------------
        BeanDescriptionCache cache = new BeanDescriptionCache();
        ImplicitModelHandler handler = new ImplicitModelHandler(context, cache);

        // -----------------------------------------------------------------
        // Scenario 1 – AS_BASIC_PROPERTY
        // -----------------------------------------------------------------
        ImcplicitActionDataForBasicProperty basicPropData =
                new ImcplicitActionDataForBasicProperty(
                        propertySetter,
                        AggregationType.AS_BASIC_PROPERTY,
                        "simpleProp");

        // Act
        handler.doBasicProperty(mic, model, basicPropData);

        // Assert
        assertEquals("substituted-body", dummyParent.getProperty("simpleProp"));
        assertNull(dummyParent.getCollection("simpleProp"));

        // -----------------------------------------------------------------
        // Scenario 2 – AS_BASIC_PROPERTY_COLLECTION
        // -----------------------------------------------------------------
        ImcplicitActionDataForBasicProperty collectionPropData =
                new ImcplicitActionDataForBasicProperty(
                        propertySetter,
                        AggregationType.AS_BASIC_PROPERTY_COLLECTION,
                        "listProp");

        // Act
        handler.doBasicProperty(mic, model, collectionPropData);

        // Assert
        List<String> collected = dummyParent.getCollection("listProp");
        assertNotNull(collected);
        assertThat(collected, Matchers.contains("substituted-body"));
        // No simple property should have been created for the collection name
        assertNull(dummyParent.getProperty("listProp"));
    }
}
