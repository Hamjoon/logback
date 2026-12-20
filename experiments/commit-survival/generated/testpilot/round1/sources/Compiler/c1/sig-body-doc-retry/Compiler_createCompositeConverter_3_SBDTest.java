package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class Compiler_createCompositeConverter_3_SBDTest {

    /**
     * A very small CompositeConverter implementation used only for the test.
     */
    public static class DummyCompositeConverter<E> extends CompositeConverter<E> {
        @Override
        protected String transform(E event, String in) {
            // Simple pass‑through implementation sufficient for the test.
            return in;
        }
    }

    @Test
    public void testCreateCompositeConverter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a Compiler instance and inject a map that contains a
        //    known keyword pointing to DummyCompositeConverter.
        // -----------------------------------------------------------------
        Compiler<Object> compiler = new Compiler<Object>();

        // The map used by Compiler for composite converters is called
        // "compositeConverterMap" in the source code.  It is private, so we
        // set it via reflection.
        Map<String, String> compositeMap = new HashMap<>();
        String keyword = "dummy";
        compositeMap.put(keyword, DummyCompositeConverter.class.getName());

        Field mapField = Compiler.class.getDeclaredField("compositeConverterMap");
        mapField.setAccessible(true);
        mapField.set(compiler, compositeMap);

        // The Compiler needs a Context for error handling; a mock is enough.
        Context mockContext = Mockito.mock(Context.class);
        Field ctxField = ContextAwareBase.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(compiler, mockContext);

        // -----------------------------------------------------------------
        // 2. Create a mocked CompositeNode that returns the keyword.
        // -----------------------------------------------------------------
        CompositeNode node = Mockito.mock(CompositeNode.class);
        Mockito.when(node.getValue()).thenReturn(keyword);

        // -----------------------------------------------------------------
        // 3. Invoke the method under test – it should return an instance of
        //    DummyCompositeConverter.
        // -----------------------------------------------------------------
        CompositeConverter<Object> result = compiler.createCompositeConverter(node);
        assertNotNull("Converter should be created", result);
        assertTrue("Returned converter must be a DummyCompositeConverter",
                result instanceof DummyCompositeConverter);

        // -----------------------------------------------------------------
        // 4. Now test the error path: use a keyword that is *not* in the map.
        // -----------------------------------------------------------------
        String unknownKeyword = "unknown";
        Mockito.when(node.getValue()).thenReturn(unknownKeyword);

        // Clear any previous statuses.
        StatusManager sm = compiler.getStatusManager();
        sm.clear();

        CompositeConverter<Object> nullResult = compiler.createCompositeConverter(node);
        assertNull("Converter should be null for unknown keyword", nullResult);

        // Verify that an ErrorStatus was added with the expected message.
        List<Status> statuses = sm.getCopyOfStatusList();
        assertEquals("Exactly one status should have been added", 1, statuses.size());
        Status status = statuses.get(0);
        assertTrue("Status must be an ErrorStatus", status instanceof ErrorStatus);
        assertTrue("Error message should mention the missing conversion word",
                status.getMessage().contains("There is no conversion class registered for composite conversion word"));
        assertTrue("Error message should contain the unknown keyword",
                status.getMessage().contains(unknownKeyword));
    }
}
