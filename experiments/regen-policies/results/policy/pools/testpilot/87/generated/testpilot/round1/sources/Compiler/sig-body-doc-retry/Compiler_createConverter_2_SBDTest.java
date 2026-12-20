package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class Compiler_createConverter_2_SBDTest {

    /**
     * Verifies that {@link Compiler#createConverter(SimpleKeywordNode)} returns a
     * properly instantiated {@link DynamicConverter} when the keyword is present in the
     * converter map and returns {@code null} (while logging an {@link ErrorStatus})
     * when the keyword is unknown.
     */
    @Test
    public void testCreateConverter() {
        // --------------------------------------------------------------------
        // 1. Set‑up a real Context so that the Compiler can record Status objects.
        // --------------------------------------------------------------------
        Context context = new ContextBase();

        // --------------------------------------------------------------------
        // 2. Create a simple concrete DynamicConverter for testing purposes.
        // --------------------------------------------------------------------
        class TestConverter extends DynamicConverter<Object> {
            @Override
            public String convert(Object event) {
                return "test";
            }
        }

        // --------------------------------------------------------------------
        // 3. Build the converter map: keyword -> fully qualified converter class.
        // --------------------------------------------------------------------
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("known", TestConverter.class.getName());

        // --------------------------------------------------------------------
        // 4. Instantiate the Compiler.
        //    The public constructor of Compiler expects a Node as the first argument.
        //    We create a dummy SimpleKeywordNode, attach the Context to it and pass it.
        // --------------------------------------------------------------------
        SimpleKeywordNode dummyRoot = new SimpleKeywordNode("root");
        dummyRoot.setContext(context);
        Compiler compiler = new Compiler(dummyRoot, converterMap);

        // --------------------------------------------------------------------
        // 5. Mock a SimpleKeywordNode that returns the known keyword.
        // --------------------------------------------------------------------
        SimpleKeywordNode knownNode = Mockito.mock(SimpleKeywordNode.class);
        Mockito.when(knownNode.getValue()).thenReturn("known");

        // --------------------------------------------------------------------
        // 6. Invoke the method under test and verify a proper converter is returned.
        // --------------------------------------------------------------------
        DynamicConverter<Object> knownConverter = compiler.createConverter(knownNode);
        assertNotNull("Converter should be created for a known keyword", knownConverter);
        assertTrue("Returned converter must be an instance of TestConverter",
                knownConverter instanceof TestConverter);

        // --------------------------------------------------------------------
        // 7. Mock a SimpleKeywordNode that returns an unknown keyword.
        // --------------------------------------------------------------------
        SimpleKeywordNode unknownNode = Mockito.mock(SimpleKeywordNode.class);
        Mockito.when(unknownNode.getValue()).thenReturn("unknown");

        // --------------------------------------------------------------------
        // 8. Invoke the method again – we expect null and an ErrorStatus.
        // --------------------------------------------------------------------
        DynamicConverter<Object> unknownConverter = compiler.createConverter(unknownNode);
        assertNull("Converter should be null for an unknown keyword", unknownConverter);

        // --------------------------------------------------------------------
        // 9. Verify that an ErrorStatus was recorded with the expected message.
        // --------------------------------------------------------------------
        List<ErrorStatus> errorStatuses = compiler.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .filter(s -> s instanceof ErrorStatus)
                .map(s -> (ErrorStatus) s)
                .toList();

        assertFalse("An error status should have been added for the unknown keyword", errorStatuses.isEmpty());

        boolean messageMatches = errorStatuses.stream()
                .anyMatch(es -> es.getMessage().contains("There is no conversion class registered"));
        assertTrue("Error message should mention missing conversion class registration", messageMatches);
    }
}
