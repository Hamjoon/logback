package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextBase_putProperty_4_SBTest {

    @Test
    public void testPutProperty() {
        // ----- regular property handling -----
        ContextBase ctx = new ContextBase();
        ctx.putProperty("simpleKey", "simpleVal");
        assertEquals("simpleVal", ctx.getProperty("simpleKey"));

        // ----- hostname property handling (case‑sensitive) -----
        ContextBase spyCtx = spy(new ContextBase());

        // use the exact HOSTNAME key – should delegate to putHostnameProperty
        spyCtx.putProperty(ContextBase.HOSTNAME_KEY, "myHost");
        // verify that the protected helper was invoked once with the supplied value
        verify(spyCtx, times(1)).putHostnameProperty("myHost");
        // the property must be stored under the HOSTNAME key
        assertEquals("myHost", spyCtx.getProperty(ContextBase.HOSTNAME_KEY));

        // ----- hostname property handling (case‑insensitive) -----
        spyCtx.putProperty("hostname", "myHost2");
        // the helper should be invoked a second time (total two calls)
        verify(spyCtx, times(2)).putHostnameProperty(anyString());
        // the stored value must reflect the latest call
        assertEquals("myHost2", spyCtx.getProperty(ContextBase.HOSTNAME_KEY));
    }
}
