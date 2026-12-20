package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SimpleRuleStore#addTransparentPathPart(String)}.
 */
public class SimpleRuleStore_addTransparentPathPart_1_STest {

    /**
     * Helper to obtain the internal {@code transparentPathParts} set via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Set<String> getTransparentPathParts(SimpleRuleStore store) throws Exception {
        Field f = SimpleRuleStore.class.getDeclaredField("transparentPathParts");
        f.setAccessible(true);
        return (Set<String>) f.get(store);
    }

    @Test
    public void testAddTransparentPathPart() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a SimpleRuleStore instance (it needs a Context) and spy on it.
        // --------------------------------------------------------------------
        Context ctx = new ContextBase();
        SimpleRuleStore realStore = new SimpleRuleStore(ctx);
        SimpleRuleStore store = Mockito.spy(realStore);

        // --------------------------------------------------------------------
        // 2. Adding a valid (non‑empty) transparent path part should store it.
        // --------------------------------------------------------------------
        String validPart = "myTransparentPart";
        store.addTransparentPathPart(validPart);

        // The part must be present in the internal set.
        Set<String> parts = getTransparentPathParts(store);
        assertTrue("The valid part should have been added", parts.contains(validPart));

        // No error should have been reported for a valid part.
        Mockito.verify(store, Mockito.never()).addError(Mockito.anyString());

        // --------------------------------------------------------------------
        // 3. Adding an empty (or null) part must NOT be stored and must log an error.
        // --------------------------------------------------------------------
        store.addTransparentPathPart("");   // empty string
        store.addTransparentPathPart(null); // null value

        // The empty string and null should not be present in the set.
        assertFalse("Empty string must not be added", parts.contains(""));
        assertFalse("Null must not be added", parts.contains(null));

        // Verify that addError was called twice (once for each invalid input) with a message that mentions "empty".
        Mockito.verify(store, Mockito.times(2)).addError(Mockito.argThat(
                msg -> msg != null && msg.toLowerCase().contains("empty")
        ));
    }
}
