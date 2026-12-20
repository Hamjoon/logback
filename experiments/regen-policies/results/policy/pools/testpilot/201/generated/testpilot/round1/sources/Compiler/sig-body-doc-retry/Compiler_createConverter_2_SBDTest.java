package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Compiler_createConverter_2_SBDTest {

    @Test
    public void testCreateConverter() throws Exception {
        // --------------------------------------------------------------------
        // 1. Set‑up a Compiler with a known conversion word in its map
        // --------------------------------------------------------------------
        // The Compiler constructor expects a Node (the root of the parse tree)
        // and a map of conversion word → supplier.  For the purpose of this test
        // the root node is irrelevant, so we pass null.
        Map<String, Supplier<DynamicConverter<?>>> testMap = new HashMap<>();

        @SuppressWarnings("unchecked")
        DynamicConverter<Object> dummyConverter = Mockito.mock(DynamicConverter.class);
        testMap.put("known", () -> dummyConverter);

        Compiler compiler = new Compiler(null, testMap);

        // --------------------------------------------------------------------
        // 2. Positive case – keyword is present
        // --------------------------------------------------------------------
        SimpleKeywordNode knownNode = Mockito.mock(SimpleKeywordNode.class);
        Mockito.when(knownNode.getValue()).thenReturn("known");

        DynamicConverter<?> result = compiler.createConverter(knownNode);
        assertNotNull("Converter should be returned for a known keyword", result);
        assertSame("Returned converter must be the one supplied by the map", dummyConverter, result);

        // --------------------------------------------------------------------
        // 3. Negative case – keyword is absent
        // --------------------------------------------------------------------
        // Use a fresh Compiler with an empty map so that no previous status
        // entries interfere with the assertions.
        Compiler emptyCompiler = new Compiler(null, new HashMap<>());

        SimpleKeywordNode unknownNode = Mockito.mock(SimpleKeywordNode.class);
        Mockito.when(unknownNode.getValue()).thenReturn("unknown");

        DynamicConverter<?> nullResult = emptyCompiler.createConverter(unknownNode);
        assertNull("Converter should be null when keyword is not registered", nullResult);

        // Verify that an ErrorStatus was added with the expected message
        StatusManager sm = emptyCompiler.getStatusManager();
        assertThat("Exactly one status should have been added", sm.getCopyOfStatusList(), hasSize(1));
        Status status = sm.getCopyOfStatusList().get(0);
        assertTrue("Status should be an ErrorStatus", status instanceof ErrorStatus);
        assertThat(status.getMessage(),
                containsString("There is no conversion supplier registered for conversion word [unknown]"));
    }
}
