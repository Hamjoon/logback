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
import ch.qos.logback.core.model.ModelConstants;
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
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ImplicitModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class ImplicitModelHandler_handle_3_SBTest {

    /**
     * A simple bean with no properties. Any tag name looked up on this bean will result in
     * {@link AggregationType#NOT_FOUND} when {@link PropertySetter#computeAggregationType(String)} is invoked.
     */
    public static class EmptyBean {
        // intentionally empty
    }

    @Test
    public void testHandle() {
        // Arrange ------------------------------------------------------------
        // Mock the ModelInterpretationContext
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.isObjectStackEmpty()).thenReturn(false);
        EmptyBean emptyBean = new EmptyBean();
        when(mic.peekObject()).thenReturn(emptyBean);

        // Mock the ImplicitModel (which extends Model)
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        when(implicitModel.getTag()).thenReturn("unknownTag");

        // Create the handler under test
        ImplicitModelHandler handler = new ImplicitModelHandler();

        // Act ----------------------------------------------------------------
        handler.handle(mic, implicitModel);

        // Assert -------------------------------------------------------------
        // For a bean with no matching property the handler should mark the model as skipped.
        verify(implicitModel, times(1)).markAsSkipped();

        // Additionally, ensure that no further processing methods were invoked.
        // The handler would have called doBasicProperty or doComplex only for other aggregation types.
        // Since we cannot directly verify internal calls, the absence of exceptions and the
        // invocation of markAsSkipped is sufficient for this scenario.
    }
}
