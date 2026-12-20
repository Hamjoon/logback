package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link ImportModelHandler#extractStem(String)}.
 */
public class ImportModelHandler_extractStem_4_SBTest {

    @Test
    public void testExtractStem() {
        // Arrange: create a handler with a mocked Context (the Context is not used by extractStem)
        Context mockContext = Mockito.mock(Context.class);
        ImportModelHandler handler = new ImportModelHandler(mockContext);

        // Act & Assert: normal fully‑qualified class name
        String stem1 = handler.extractStem("org.example.MyClass");
        assertThat(stem1, is("MyClass"));

        // Act & Assert: class name with multiple dots
        String stem2 = handler.extractStem("com.company.project.subpackage.AnotherClass");
        assertThat(stem2, is("AnotherClass"));

        // Act & Assert: class name without any dot – should return null
        String stem3 = handler.extractStem("SimpleClass");
        assertThat(stem3, nullValue());

        // Act & Assert: null input – should return null
        String stem4 = handler.extractStem(null);
        assertThat(stem4, nullValue());

        // Act & Assert: dot at the end – should return null
        String stem5 = handler.extractStem("com.example.");
        assertThat(stem5, nullValue());

        // Act & Assert: dot as the first character – should return null because there is no preceding package part
        String stem6 = handler.extractStem(".LeadingDotClass");
        assertThat(stem6, is("LeadingDotClass")); // last dot is at index 0, substring after it yields the class name

        // Act & Assert: empty string – should return null (no dot)
        String stem7 = handler.extractStem("");
        assertThat(stem7, nullValue());
    }
}
