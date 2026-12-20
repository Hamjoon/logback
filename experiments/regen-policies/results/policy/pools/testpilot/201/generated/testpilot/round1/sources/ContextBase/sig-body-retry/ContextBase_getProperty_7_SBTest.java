package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit test for {@link ContextBase#getProperty(String)} covering the three
 * distinct code paths:
 * <ul>
 *   <li>When the key equals {@code "contextName"} (the context name key)</li>
 *   <li>When the key equals (ignoring case) {@code "HOSTNAME"} (the hostname key)</li>
 *   <li>When the key is a regular user‑defined property stored in the internal map</li>
 * </ul>
 * Also verifies that an unknown key returns {@code null}.
 */
public class ContextBase_getProperty_7_SBTest {

    /**
     * A tiny {@link ContextBase} subclass that overrides the method used for
     * lazy hostname resolution.  The original {@code ContextBase} performs a
     * network lookup via {@code InetAddress.getLocalHost()}, which is undesirable
     * in a unit‑test environment.  Overriding {@code getLocalHost()} provides a
     * deterministic value.
     */
    private static class TestContext extends ContextBase {
        @Override
        protected String getLocalHost() {
            // Deterministic hostname for testing – no network access.
            return "myHost";
        }
    }

    @Test
    public void testGetProperty() {
        TestContext ctx = new TestContext();

        // 1. Set the context name – this should be returned for the "contextName" key.
        ctx.setName("myContext");

        // 2. Add a regular user‑defined property.
        ctx.putProperty("myKey", "myValue");

        // ---- Assertions ----

        // a) The special key for the context name returns the name we set.
        assertEquals("myContext", ctx.getProperty("contextName"));

        // b) The special hostname key (exact case) returns the overridden hostname.
        assertEquals("myHost", ctx.getProperty("HOSTNAME"));

        // c) The hostname key is case‑insensitive.
        assertEquals("myHost", ctx.getProperty("hostname"));

        // d) Regular user‑defined property is retrieved from the internal map.
        assertEquals("myValue", ctx.getProperty("myKey"));

        // e) An unknown key yields null.
        assertNull(ctx.getProperty("nonExistingKey"));
    }
}
