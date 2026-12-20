package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link SimpleRuleStore#addTransparentPathPart(String)}.
 * The test covers the happy‑path as well as all validation branches that
 * result in an {@link IllegalArgumentException}.
 */
public class SimpleRuleStore_addTransparentPathPart_1_SBTest {

    @Test
    public void testAddTransparentPathPart() throws Exception {
        // SimpleRuleStore requires a Context instance
        Context context = new ContextBase();
        SimpleRuleStore store = new SimpleRuleStore(context);

        // ---- happy path ----------------------------------------------------
        String validPart = "myPart";
        store.addTransparentPathPart(validPart);

        // Use reflection to inspect the private Set<String> transparentPathParts
        Field f = SimpleRuleStore.class.getDeclaredField("transparentPathParts");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> parts = (Set<String>) f.get(store);
        assertNotNull("transparentPathParts should have been initialised", parts);
        assertTrue("The valid part must be stored", parts.contains(validPart));

        // ---- null argument -------------------------------------------------
        try {
            store.addTransparentPathPart(null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("cannot be null"));
        }

        // ---- empty string -------------------------------------------------
        try {
            store.addTransparentPathPart("");
            fail("Expected IllegalArgumentException for empty string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("cannot be empty"));
        }

        // ---- whitespace only -------------------------------------------------
        try {
            store.addTransparentPathPart("   ");
            fail("Expected IllegalArgumentException for whitespace‑only string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("cannot be empty"));
        }

        // ---- string containing a forward slash ------------------------------
        try {
            store.addTransparentPathPart("bad/part");
            fail("Expected IllegalArgumentException for string containing '/'");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("cannot contain '/'"));
        }
    }
}
