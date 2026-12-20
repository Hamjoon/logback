package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_putProperty_4_SBTest {

    @Test
    public void testPutProperty() {
        // ----- regular property handling -----
        ContextBase ctx = new ContextBase();
        ctx.putProperty("simpleKey", "simpleVal");
        assertEquals("simpleVal", ctx.getProperty("simpleKey"));

        // ----- hostname property handling (case‑sensitive) -----
        ContextBase ctxHostname = new ContextBase();
        ctxHostname.putProperty("HOSTNAME", "myHost");
        // the property must be stored under the canonical HOSTNAME key
        assertEquals("myHost", ctxHostname.getProperty("HOSTNAME"));

        // ----- hostname property handling (case‑insensitive) -----
        ctxHostname.putProperty("hostname", "myHost2");
        // the stored value must reflect the latest call and be accessible via the canonical key
        assertEquals("myHost2", ctxHostname.getProperty("HOSTNAME"));
    }
}
