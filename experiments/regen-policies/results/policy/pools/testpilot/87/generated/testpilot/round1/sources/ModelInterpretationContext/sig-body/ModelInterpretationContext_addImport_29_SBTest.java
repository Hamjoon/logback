package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasEntry;

public class ModelInterpretationContext_addImport_29_SBTest {

    @Test
    public void testAddImport() throws Exception {
        // Arrange: create a ModelInterpretationContext with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        String stem = "myStem";
        String fqcn = "com.example.MyClass";

        // Act: add an import
        mic.addImport(stem, fqcn);

        // Assert: the internal importMap contains the expected entry
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> importMap = (Map<String, String>) importMapField.get(mic);

        assertNotNull("importMap should not be null", importMap);
        assertThat(importMap, hasEntry(stem, fqcn));
    }
}
