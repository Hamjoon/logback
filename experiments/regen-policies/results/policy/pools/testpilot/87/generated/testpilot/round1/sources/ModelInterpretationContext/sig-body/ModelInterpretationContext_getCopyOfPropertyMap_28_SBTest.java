package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ModelInterpretationContext_getCopyOfPropertyMap_28_SBTest {

    @Test
    public void testGetCopyOfPropertyMap() {
        // Arrange – create the collaborators
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        VariableSubstitutionsHelper mockHelper = Mockito.mock(VariableSubstitutionsHelper.class);

        // Prepare a map that the helper will return
        Map<String, String> expectedMap = new HashMap<>();
        expectedMap.put("key1", "value1");
        expectedMap.put("key2", "value2");

        // Stub the helper
        Mockito.when(mockHelper.getCopyOfPropertyMap()).thenReturn(expectedMap);

        // Create the object under test
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel, mockHelper);

        // Act – invoke the method under test
        Map<String, String> actualMap = mic.getCopyOfPropertyMap();

        // Assert – the returned map should be the one supplied by the helper
        assertThat(actualMap, is(sameInstance(expectedMap)));
        assertThat(actualMap, hasEntry("key1", "value1"));
        assertThat(actualMap, hasEntry("key2", "value2"));
        // Verify that the helper's method was indeed called
        Mockito.verify(mockHelper).getCopyOfPropertyMap();
    }
}
