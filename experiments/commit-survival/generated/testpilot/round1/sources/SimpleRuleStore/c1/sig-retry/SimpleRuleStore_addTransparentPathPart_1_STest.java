package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class SimpleRuleStore_addTransparentPathPart_1_STest {

    @Test
    public void testAddTransparentPathPart() throws Exception {
        // Arrange
        Context context = new ContextBase();               // SimpleRuleStore needs a Context
        SimpleRuleStore store = new SimpleRuleStore(context);

        // Act – add a normal (non‑empty) transparent path part
        store.addTransparentPathPart("foo");

        // Use reflection to obtain the private Set that holds the transparent parts
        Field transparentPartsField = SimpleRuleStore.class.getDeclaredField("transparentPathParts");
        transparentPartsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> transparentParts = (Set<String>) transparentPartsField.get(store);

        // Assert – the set now contains the added part
        assertTrue("Transparent parts should contain the added value", transparentParts.contains("foo"));
        assertEquals("Exactly one transparent part should be present", 1, transparentParts.size());

        // Act – try to add an empty string (should be ignored)
        store.addTransparentPathPart("");
        // Act – try to add a null value (should be ignored)
        store.addTransparentPathPart(null);

        // Assert – the set size must remain unchanged
        assertEquals("Empty or null values must not be added", 1, transparentParts.size());
        assertTrue("Existing entry must still be present", transparentParts.contains("foo"));
    }
}
