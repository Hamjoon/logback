package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ComponentModel#getClassName()}.
 */
public class ComponentModel_getClassName_3_STest {

    @Test
    public void testGetClassName() {
        // Create a fresh instance – the class name should be null initially.
        ComponentModel model = new ComponentModel();
        assertNull("Class name should be null before it is set", model.getClassName());

        // Set a regular fully‑qualified class name and verify the getter returns it.
        String fqcn = "ch.qos.logback.core.AppenderBase";
        model.setClassName(fqcn);
        assertEquals("Getter should return the value set via setClassName()", fqcn, model.getClassName());

        // Setting an empty string should be reflected unchanged.
        model.setClassName("");
        assertEquals("Getter should return empty string when set to empty", "", model.getClassName());

        // Whitespace strings are also valid values and should be returned verbatim.
        String whitespace = "   ";
        model.setClassName(whitespace);
        assertThat("Getter should return the exact whitespace string that was set",
                model.getClassName(), Matchers.is(whitespace));
    }
}
