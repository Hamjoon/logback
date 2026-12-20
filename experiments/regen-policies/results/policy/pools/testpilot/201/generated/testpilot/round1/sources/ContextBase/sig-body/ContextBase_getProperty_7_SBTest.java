package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getProperty_7_SBTest {

    /**
     * Tests the {@link ContextBase#getProperty(String)} method for the three
     * distinct code paths:
     * <ul>
     *   <li>When the key equals {@code ContextBase.CONTEXT_NAME_KEY}</li>
     *   <li>When the key equals (ignoring case) {@code ContextBase.HOSTNAME_KEY}</li>
     *   <li>When the key is a regular user‑defined property stored in the internal map</li>
     * </ul>
     * Also verifies that an unknown key returns {@code null}.
     */
    @Test
    public void testGetProperty() {
        // Create a ContextBase subclass that overrides lazy hostname resolution
        class TestContext extends ContextBase {
            @Override
            protected String lazyGetHostname() {
                // Return a deterministic value to avoid network look‑ups
                return "myHost";
            }
        }

        TestContext ctx = new TestContext();

        // 1. Set the context name – this should be returned for CONTEXT_NAME_KEY
        ctx.setName("myContext");

        // 2. Add a regular property
        ctx.putProperty("myKey", "myValue");

        // ---- Assertions ----

        // a) CONTEXT_NAME_KEY returns the context name
        assertEquals("myContext", ctx.getProperty(ContextBase.CONTEXT_NAME_KEY));

        // b) HOSTNAME_KEY (exact case) returns the overridden hostname
        assertEquals("myHost", ctx.getProperty(ContextBase.HOSTNAME_KEY));

        // c) HOSTNAME_KEY (different case) is case‑insensitive
        assertEquals("myHost", ctx.getProperty("hostname"));

        // d) Regular property is retrieved from the internal map
        assertEquals("myValue", ctx.getProperty("myKey"));

        // e) Unknown key yields null
        assertNull(ctx.getProperty("nonExistingKey"));
    }
}
