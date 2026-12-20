package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

public class ImportModelHandler_extractStem_4_SBTest {

    @Test
    public void testExtractStem() {
        // Arrange: create a handler with a mocked Context (the constructor of ImportModelHandler expects a Context)
        Context mockContext = Mockito.mock(Context.class);
        ImportModelHandler handler = new ImportModelHandler(mockContext);

        // Act & Assert: various edge‑cases and a normal case
        // 1. null input should return null
        assertThat(handler.extractStem(null), is(nullValue()));

        // 2. class name without a dot should return null
        assertThat(handler.extractStem("MyClass"), is(nullValue()));

        // 3. class name ending with a dot should return null
        assertThat(handler.extractStem("com.example."), is(nullValue()));

        // 4. normal fully‑qualified class name should return the simple name (stem)
        assertThat(handler.extractStem("com.example.MyClass"), is("MyClass"));

        // 5. another normal case with multiple dots
        assertThat(handler.extractStem("a.b.c.D"), is("D"));
    }
}
