package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getImport(String)}.
 */
public class ModelInterpretationContext_getImport_32_SDTest {

    @Test
    public void testGetImport() {
        // Arrange – create a context and a (mock) model; the model is not used by getImport
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);

        // ModelInterpretationContext has a no‑arg constructor; we set the Context afterwards.
        ModelInterpretationContext mic = new ModelInterpretationContext();
        mic.setContext(mockContext);
        // The model is not required for import handling, but we set it to be safe.
        mic.setModel(mockModel);

        // 1. Null input should yield null.
        assertNull("getImport(null) must return null", mic.getImport(null));

        // 2. When no import is registered, the stem is returned unchanged.
        String unknownStem = "com.example.Unknown";
        assertThat("Unknown stem should be returned unchanged",
                mic.getImport(unknownStem), Matchers.equalTo(unknownStem));

        // 3. Register an import and verify that the stem is resolved to the fully‑qualified name.
        String stem = "List";
        String fqcn = "java.util.List";
        mic.addImport(stem, fqcn);

        assertThat("Registered stem should resolve to its fully‑qualified class name",
                mic.getImport(stem), Matchers.equalTo(fqcn));

        // 4. A different, still‑unknown stem must continue to be returned unchanged.
        String anotherStem = "Map";
        assertThat("Another unknown stem should still be returned unchanged",
                mic.getImport(anotherStem), Matchers.equalTo(anotherStem));
    }
}
