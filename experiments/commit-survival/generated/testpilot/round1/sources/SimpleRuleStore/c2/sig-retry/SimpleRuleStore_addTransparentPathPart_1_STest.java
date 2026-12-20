package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link SimpleRuleStore#addTransparentPathPart(String)}.
 */
public class SimpleRuleStore_addTransparentPathPart_1_STest {

    /**
     * Retrieves the internal {@code transparentPathParts} list from a {@link SimpleRuleStore}
     * instance via reflection. The field is package‑private / protected in the original
     * Logback source, so we need reflection to access it in the test.
     */
    @SuppressWarnings("unchecked")
    private static List<String> getTransparentPathParts(SimpleRuleStore store) {
        try {
            Field f = SimpleRuleStore.class.getDeclaredField("transparentPathParts");
            f.setAccessible(true);
            return (List<String>) f.get(store);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access transparentPathParts field", e);
        }
    }

    @Test
    public void testAddTransparentPathPart() {
        // -----------------------------------------------------------------
        // 1. Normal (non‑empty) path part should be stored.
        // -----------------------------------------------------------------
        SimpleRuleStore store = new SimpleRuleStore(new ContextBase());

        String validPart = "myTransparentPart";
        store.addTransparentPathPart(validPart);

        // The internal list must contain the added part.
        assertThat(getTransparentPathParts(store), Matchers.hasItem(validPart));

        // -----------------------------------------------------------------
        // 2. Empty (or null) path part must trigger an error and must not be stored.
        // -----------------------------------------------------------------
        SimpleRuleStore realStore = new SimpleRuleStore(new ContextBase());
        SimpleRuleStore spyStore = Mockito.spy(realStore);

        // Empty string – the method should log an error and ignore the value.
        spyStore.addTransparentPathPart("");

        // Verify that addError was invoked with a message that mentions the problem.
        Mockito.verify(spyStore).addError(Mockito.contains("Empty"));

        // The empty string must not appear in the transparent parts collection.
        assertFalse("Empty path part should not be stored",
                getTransparentPathParts(spyStore).contains(""));
    }
}
