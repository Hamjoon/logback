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
        // Create a fresh instance – the class name should be unset (null) initially.
        ComponentModel model = new ComponentModel();
        assertNull("Class name should be null before it is set", model.getClassName());

        // Define a sample fully‑qualified class name and assign it.
        String expectedClassName = "ch.qos.logback.core.AppenderBase";
        model.setClassName(expectedClassName);

        // Verify that the getter returns exactly the value that was set.
        assertEquals("Getter should return the class name that was set", expectedClassName, model.getClassName());

        // Additionally, use a Hamcrest matcher for the same verification.
        assertThat("Getter should match the expected class name", model.getClassName(), Matchers.is(expectedClassName));
    }
}
