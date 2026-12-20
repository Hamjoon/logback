package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests the protected {@code makeNewInstance()} method of {@link ComponentModel}.
 * The test lives in the same package, therefore it can invoke the protected method
 * directly.
 */
public class ComponentModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a ComponentModel and tell it which class to instantiate.
        ComponentModel model = new ComponentModel();
        // The fully‑qualified class name of a simple, no‑arg constructible class.
        // The correct setter name in ComponentModel is {@code setClazz}.
        model.setClazz("java.lang.String");

        // Act: invoke the protected method (accessible because we are in the same package).
        Object newInstance = model.makeNewInstance();

        // Assert: a non‑null instance of the requested type is returned.
        assertNotNull("makeNewInstance should not return null", newInstance);
        assertThat("Returned object should be a java.lang.String", newInstance, instanceOf(String.class));
    }
}
