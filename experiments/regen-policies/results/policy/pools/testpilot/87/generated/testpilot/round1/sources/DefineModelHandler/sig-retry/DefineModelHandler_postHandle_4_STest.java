package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.DefineModel.Scope;
import ch.qos.logback.core.spi.PropertyDefiner;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.verifyNoMoreInteractions;

/**
 * Tests for {@link DefineModelHandler#postHandle(ModelInterpretationContext, Model)}.
 */
public class DefineModelHandler_postHandle_4_STest {

    /**
     * A simple {@link PropertyDefiner} that always returns a constant value.
     */
    public static class DummyDefiner implements PropertyDefiner {
        @Override
        public String getPropertyValue() {
            return "dummyValue";
        }
    }

    @Test
    public void testPostHandle() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // 1. Create a DefineModel that refers to DummyDefiner.
        DefineModel defineModel = new DefineModel();
        defineModel.setName("myProp");
        // the setter is called setClassName to avoid colliding with Object#getClass()
        defineModel.setClassName(DummyDefiner.class.getName());
        // Use the default (LOCAL) scope – the handler should treat a null/absent
        // scope as LOCAL.
        defineModel.setScope(Scope.LOCAL);
        // value is supplied by the PropertyDefiner, so we leave it null.
        defineModel.setValue(null);

        // 2. Mock the Context that will receive the property.
        Context mockContext = Mockito.mock(Context.class);

        // 3. Mock the ModelInterpretationContext to return the mocked Context.
        ModelInterpretationContext mockInterpretationContext = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mockInterpretationContext.getContext()).thenReturn(mockContext);

        // 4. Create the handler under test (it requires a Context in the ctor).
        DefineModelHandler handler = new DefineModelHandler(mockContext);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        handler.postHandle(mockInterpretationContext, defineModel);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // Verify that the property was added to the context with the expected name/value.
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> valueCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(mockContext).putProperty(keyCaptor.capture(), valueCaptor.capture());

        assertThat(keyCaptor.getValue(), is("myProp"));
        assertThat(valueCaptor.getValue(), is("dummyValue"));

        // No other interactions should have occurred on the mock.
        verifyNoMoreInteractions(mockContext);
    }
}
