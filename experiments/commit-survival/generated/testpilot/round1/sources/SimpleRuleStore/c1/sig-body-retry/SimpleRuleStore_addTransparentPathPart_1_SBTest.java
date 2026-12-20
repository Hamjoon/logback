package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;

public class SimpleRuleStore_addTransparentPathPart_1_SBTest {

    @Test
    public void testAddTransparentPathPart() throws Exception {
        // SimpleRuleStore requires a Context; use the concrete ContextBase implementation.
        SimpleRuleStore store = new SimpleRuleStore(new ContextBase());

        // ---- valid case ----------------------------------------------------
        store.addTransparentPathPart("foo");
        // use reflection to inspect the private collection
        Field f = SimpleRuleStore.class.getDeclaredField("transparentPathParts");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> parts = (List<String>) f.get(store);
        assertNotNull("transparentPathParts should not be null", parts);
        assertEquals("Exactly one element should have been added", 1, parts.size());
        assertEquals("The stored part should be the trimmed value", "foo", parts.get(0));

        // ---- null argument -------------------------------------------------
        try {
            store.addTransparentPathPart(null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            assertEquals("pathPart cannot be null", e.getMessage());
        }

        // ---- empty / whitespace only ---------------------------------------
        try {
            store.addTransparentPathPart("   ");
            fail("Expected IllegalArgumentException for empty/blank argument");
        } catch (IllegalArgumentException e) {
            assertEquals("pathPart cannot be empty or to consist of only spaces", e.getMessage());
        }

        // ---- argument containing a forward slash ----------------------------
        try {
            store.addTransparentPathPart("a/b");
            fail("Expected IllegalArgumentException for argument containing '/'");
        } catch (IllegalArgumentException e) {
            assertEquals("pathPart cannot contain '/', i.e. the forward slash character", e.getMessage());
        }
    }
}
