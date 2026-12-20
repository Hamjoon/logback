package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class ActionUtil_setProperty_2_STest {

    @Test
    public void testSetProperty() {
        // Arrange
        ModelInterpretationContext ic = Mockito.mock(ModelInterpretationContext.class);
        Context ctx = Mockito.mock(Context.class);
        Mockito.when(ic.getContext()).thenReturn(ctx);

        // Act – LOCAL scope
        ActionUtil.setProperty(ic, "localKey", "localValue", Scope.LOCAL);

        // Assert – LOCAL: property should be added to the substitution map, not the context
        Mockito.verify(ic, Mockito.times(1)).addSubstitutionProperty("localKey", "localValue");
        Mockito.verify(ctx, Mockito.never()).putProperty(Mockito.anyString(), Mockito.anyString());

        // Reset interactions to isolate the CONTEXT part
        Mockito.reset(ic, ctx);
        Mockito.when(ic.getContext()).thenReturn(ctx);

        // Act – CONTEXT scope
        ActionUtil.setProperty(ic, "contextKey", "contextValue", Scope.CONTEXT);

        // Assert – CONTEXT: property should be stored in the Context, not the substitution map
        Mockito.verify(ctx, Mockito.times(1)).putProperty("contextKey", "contextValue");
        Mockito.verify(ic, Mockito.never()).addSubstitutionProperty(Mockito.anyString(), Mockito.anyString());
    }
}
