package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Set;

/**
 * Tests for {@link SimpleRuleStore#addTransparentPathPart(String)}.
 */
public class SimpleRuleStore_addTransparentPathPart_1_STest {

    @Test
    public void testAddTransparentPathPart() {
        // Create a real SimpleRuleStore and spy on it so we can verify internal error handling.
        SimpleRuleStore realStore = new SimpleRuleStore();
        SimpleRuleStore store = Mockito.spy(realStore);

        // --------------------------------------------------------------------
        // 1. Adding a valid (non‑empty) transparent path part should store it.
        // --------------------------------------------------------------------
        String validPart = "myTransparentPart";
        store.addTransparentPathPart(validPart);

        // The part must be present in the internal set.
        Set<String> parts = store.getTransparentPathParts();
        assertTrue("The valid part should have been added", parts.contains(validPart));

        // No error should have been reported for a valid part.
        Mockito.verify(store, Mockito.never()).addError(Mockito.anyString());

        // --------------------------------------------------------------------
        // 2. Adding an empty (or null) part must NOT be stored and must log an error.
        // --------------------------------------------------------------------
        store.addTransparentPathPart(""); // empty string
        store.addTransparentPathPart(null); // null value

        // The empty string and null should not be present in the set.
        assertFalse("Empty string must not be added", parts.contains(""));
        assertFalse("Null must not be added", parts.contains(null));

        // Verify that addError was called twice (once for each invalid input) with a message that mentions "Empty".
        Mockito.verify(store, Mockito.times(2)).addError(Mockito.argThat(
                msg -> msg != null && msg.toLowerCase().contains("empty")
        ));
    }
}
