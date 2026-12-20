package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

public class SimpleRuleStore_addTransparentPathPart_1_SBTest {

    @Test
    public void testAddTransparentPathPart() throws Exception {
        // SimpleRuleStore now requires a Context instance
        SimpleRuleStore store = new SimpleRuleStore(new ContextBase());

        // ----- valid case ----------------------------------------------------
        store.addTransparentPathPart("validPart");
        // use reflection to obtain the private Set<String> transparentPathParts
        Field f = SimpleRuleStore.class.getDeclaredField("transparentPathParts");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> parts = (Set<String>) f.get(store);
        assertTrue("transparentPathParts should contain the added part", parts.contains("validPart"));

        // ----- null argument -------------------------------------------------
        try {
            store.addTransparentPathPart(null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            assertEquals("pathPart cannot be null", e.getMessage());
        }

        // ----- empty string --------------------------------------------------
        try {
            store.addTransparentPathPart("");
            fail("Expected IllegalArgumentException for empty string");
        } catch (IllegalArgumentException e) {
            assertEquals("pathPart cannot be empty or to consist of only spaces", e.getMessage());
        }

        // ----- whitespace only ------------------------------------------------
        try {
            store.addTransparentPathPart("   ");
            fail("Expected IllegalArgumentException for whitespace‑only string");
        } catch (IllegalArgumentException e) {
            assertEquals("pathPart cannot be empty or to consist of only spaces", e.getMessage());
        }

        // ----- string containing '/' -----------------------------------------
        try {
            store.addTransparentPathPart("bad/part");
            fail("Expected IllegalArgumentException for string containing '/'");
        } catch (IllegalArgumentException e) {
            assertEquals("pathPart cannot contain '/', i.e. the forward slash character", e.getMessage());
        }
    }
}
