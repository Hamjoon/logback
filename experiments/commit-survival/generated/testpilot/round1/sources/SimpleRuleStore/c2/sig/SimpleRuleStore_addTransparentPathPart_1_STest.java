package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SimpleRuleStore#addTransparentPathPart(String)}.
 */
public class SimpleRuleStore_addTransparentPathPart_1_STest {

    @Test
    public void testAddTransparentPathPart() {
        // -----------------------------------------------------------------
        // 1. Normal (non‑empty) path part should be stored.
        // -----------------------------------------------------------------
        SimpleRuleStore store = new SimpleRuleStore();
        store.setContext(new ContextBase());

        String validPart = "myTransparentPart";
        store.addTransparentPathPart(validPart);

        // The internal list must contain the added part.
        assertThat(store.getTransparentPathParts(),
                Matchers.hasItem(validPart));

        // -----------------------------------------------------------------
        // 2. Empty (or null) path part must trigger an error and must not be stored.
        // -----------------------------------------------------------------
        SimpleRuleStore spyStore = Mockito.spy(new SimpleRuleStore());
        spyStore.setContext(new ContextBase());

        // Empty string – the method should log an error and ignore the value.
        spyStore.addTransparentPathPart("");

        // Verify that addError was invoked with a message that mentions the problem.
        Mockito.verify(spyStore).addError(Mockito.contains("Empty"));

        // The empty string must not appear in the transparent parts collection.
        assertFalse("Empty path part should not be stored",
                spyStore.getTransparentPathParts().contains(""));
    }
}
