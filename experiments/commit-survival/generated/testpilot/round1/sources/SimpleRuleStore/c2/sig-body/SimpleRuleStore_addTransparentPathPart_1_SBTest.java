package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SimpleRuleStore_addTransparentPathPart_1_SBTest {

    @Test
    public void testAddTransparentPathPart() {
        SimpleRuleStore store = new SimpleRuleStore();

        // valid addition
        store.addTransparentPathPart("foo");
        assertTrue("Transparent parts should contain 'foo'", store.getTransparentPathParts().contains("foo"));

        // trimmed addition
        store.addTransparentPathPart("  bar  ");
        assertTrue("Transparent parts should contain trimmed 'bar'", store.getTransparentPathParts().contains("bar"));
        assertFalse("Transparent parts should not contain the un‑trimmed value", store.getTransparentPathParts().contains("  bar  "));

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
