package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.InOrder;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PropertyModelHandler_loadAndSetProperties_4_STest {

    @Test
    public void testLoadAndSetProperties() throws Exception {
        // Prepare a simple properties content
        String props = "foo=bar\nbaz=qux";
        InputStream istream = new ByteArrayInputStream(props.getBytes("UTF-8"));

        // Mock the ModelInterpretationContext and its Context
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Context context = mock(Context.class);
        when(mic.getContext()).thenReturn(context);

        // -----------------------------------------------------------------
        // 1) Test LOCAL scope – properties should be added to the MIC
        // -----------------------------------------------------------------
        PropertyModelHandler handler = new PropertyModelHandler();
        handler.loadAndSetProperties(mic, istream, Scope.LOCAL);

        // Verify that the MIC received the properties in the order they appear
        InOrder inOrderMic = inOrder(mic);
        inOrderMic.verify(mic).addModelProperty("foo", "bar");
        inOrderMic.verify(mic).addModelProperty("baz", "qux");
        verifyNoMoreInteractions(mic);
        verifyZeroInteractions(context);

        // Reset mocks for the next part
        reset(mic, context);
        when(mic.getContext()).thenReturn(context);
        istream = new ByteArrayInputStream(props.getBytes("UTF-8"));

        // -----------------------------------------------------------------
        // 2) Test CONTEXT scope – properties should be set on the Context
        // -----------------------------------------------------------------
        handler.loadAndSetProperties(mic, istream, Scope.CONTEXT);

        // Verify that the Context received the properties
        InOrder inOrderCtx = inOrder(context);
        inOrderCtx.verify(context).putProperty("foo", "bar");
        inOrderCtx.verify(context).putProperty("baz", "qux");
        verifyNoMoreInteractions(context);
        verifyZeroInteractions(mic);
    }
}
