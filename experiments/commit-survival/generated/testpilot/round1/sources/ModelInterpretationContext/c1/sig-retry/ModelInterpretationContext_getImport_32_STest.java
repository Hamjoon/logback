package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ModelInterpretationContext_getImport_32_STest {

    @Test
    public void testGetImport() {
        // Arrange: create a fresh interpretation context and register a couple of imports
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());

        // The class under test stores imports as a mapping from a short stem to a fully‑qualified class name.
        // Register two distinct imports.
        mic.addImport("stemA", "com.example.Foo");
        mic.addImport("stemB", "org.sample.Bar");

        // Act & Assert: verify that a known stem returns the expected fully‑qualified name.
        assertThat(mic.getImport("stemA"), is("com.example.Foo"));
        assertThat(mic.getImport("stemB"), is("org.sample.Bar"));

        // Act & Assert: a stem that has never been registered returns the stem itself
        // (this is the current behaviour of ModelInterpretationContext#getImport).
        assertThat(mic.getImport("nonExistingStem"), is("nonExistingStem"));

        // Act & Assert: passing null should return null (the implementation guards against NPE).
        assertThat(mic.getImport(null), nullValue());
    }
}
