package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed version of the original test. The {@link SimpleRuleStore} constructor now
 * requires a {@link Context} instance and the internal collection of transparent
 * path parts is accessed via reflection because the original accessor method
 * is not part of the public API.
 */
public class SimpleRuleStore_addTransparentPathPart_1_SBTest {

    /**
     * Retrieves the internal {@code Set<String>} that holds the transparent path
     * parts from a {@link SimpleRuleStore} instance using reflection.
     *
     * @param store the rule store
     * @return the mutable set of transparent path parts
     * @throws RuntimeException if the reflective access fails
     */
    @SuppressWarnings("unchecked")
    private static Set<String> getTransparentPathParts(SimpleRuleStore store) {
        try {
            Field f = SimpleRuleStore.class.getDeclaredField("transparentPathParts");
            f.setAccessible(true);
            return (Set<String>) f.get(store);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access transparentPathParts field", e);
        }
    }

    @Test
    public void testAddTransparentPathPart() {
        // SimpleRuleStore now needs a Context; ContextBase is a concrete implementation.
        Context context = new ContextBase();
        SimpleRuleStore store = new SimpleRuleStore(context);

        // valid addition
        store.addTransparentPathPart("foo");
        assertTrue("Transparent parts should contain 'foo'",
                getTransparentPathParts(store).contains("foo"));

        // trimmed addition
        store.addTransparentPathPart("  bar  ");
        assertTrue("Transparent parts should contain trimmed 'bar'",
                getTransparentPathParts(store).contains("bar"));
        assertFalse("Transparent parts should not contain the un‑trimmed value",
                getTransparentPathParts(store).contains("  bar  "));

        // null argument
        try {
            store.addTransparentPathPart(null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("cannot be null"));
        }

        // empty string
        try {
            store.addTransparentPathPart("");
            fail("Expected IllegalArgumentException for empty string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("cannot be empty"));
        }

        // string consisting only of spaces
        try {
            store.addTransparentPathPart("   ");
            fail("Expected IllegalArgumentException for spaces‑only string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("cannot be empty"));
        }

        // string containing a forward slash
        try {
            store.addTransparentPathPart("a/b");
            fail("Expected IllegalArgumentException for string containing '/'");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("cannot contain '/'"));
        }
    }
}
