package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitModelData;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ImplicitModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class ImplicitModelHandler_handle_3_SBTest {

    /**
     * A simple bean with no properties. Any tag name looked up on this bean will result in
     * {@link AggregationType#NOT_FOUND} when {@link ch.qos.logback.core.joran.util.PropertySetter#computeAggregationType(String)} is invoked.
     */
    public static class EmptyBean {
        // intentionally empty
    }

    @Test
    public void testHandle() {
        // ------------------------------------------------------------
        // Arrange – mock the required collaborators
        // ------------------------------------------------------------
        // Context required by the handler
        Context context = mock(Context.class);

        // BeanDescriptionCache and a BeanDescription that reports no properties
        BeanDescriptionCache beanDescriptionCache = mock(BeanDescriptionCache.class);
        BeanDescription beanDescription = mock(BeanDescription.class);
        when(beanDescriptionCache.getBeanDescription(EmptyBean.class)).thenReturn(beanDescription);
        // Any property lookup returns null → aggregation type NOT_FOUND
        when(beanDescription.getPropertyDescriptor(anyString())).thenReturn(null);

        // ModelInterpretationContext used by the handler
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.isObjectStackEmpty()).thenReturn(false);
        EmptyBean emptyBean = new EmptyBean();
        when(mic.peekObject()).thenReturn(emptyBean);
        when(mic.getContext()).thenReturn(context);

        // ImplicitModel (the model being processed)
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        when(implicitModel.getTag()).thenReturn("unknownTag");

        // ------------------------------------------------------------
        // Create the handler under test
        // ------------------------------------------------------------
        ImplicitModelHandler handler = new ImplicitModelHandler(context, beanDescriptionCache);

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        handler.handle(mic, implicitModel);

        // ------------------------------------------------------------
        // Assert – the model should be marked as skipped
        // ------------------------------------------------------------
        verify(implicitModel, times(1)).markAsSkipped();
    }
}
