package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link DefineModelHandler#postHandle(ModelInterpretationContext, Model)}.
 */
public class DefineModelHandler_postHandle_4_STest {

    /**
     * A simple {@link PropertyDefiner} that always returns a constant value.
     */
    public static class DummyDefiner extends PropertyDefiner {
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
        defineModel.setClass(DummyDefiner.class.getName()); // <define class="...">
        // Use the default scope (null) – the handler should treat it as LOCAL.
        defineModel.setScope(null);
        defineModel.setValue(null); // value is supplied by the PropertyDefiner

        // 2. Mock the Context that will receive the property.
        Context mockContext = Mockito.mock(Context.class);

        // 3. Mock the ModelInterpretationContext to return the mocked Context.
        ModelInterpretationContext mockInterpretationContext = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mockInterpretationContext.getContext()).thenReturn(mockContext);

        // 4. Create the handler under test.
        DefineModelHandler handler = new DefineModelHandler();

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

        // Verify that the scope handling used the default (LOCAL) – this is reflected
        // by the fact that the handler called Context.putProperty (which is the
        // mechanism for LOCAL scope). No additional interactions should have
        // occurred on the mock.
        Mockito.verifyNoMoreInteractions(mockContext);
    }
}
