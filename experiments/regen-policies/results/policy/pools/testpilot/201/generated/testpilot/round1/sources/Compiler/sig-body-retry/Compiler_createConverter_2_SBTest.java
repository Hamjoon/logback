package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class Compiler_createConverter_2_SBTest {

    // a very small DynamicConverter implementation used only for the test
    public static class DummyConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "dummy";
        }
    }

    @Test
    public void testCreateConverter() {
        // -----------------------------------------------------------------
        // 1. set‑up a Compiler that knows a converter for the keyword "known"
        // -----------------------------------------------------------------
        // the real Compiler constructor expects a Node and a map of converters.
        // For the purpose of this test the Node can be null – it is not used
        // by the createConverter method.
        Map<String, Supplier<? extends DynamicConverter<Object>>> converterMap = new HashMap<>();
        Supplier<? extends DynamicConverter<Object>> supplier = DummyConverter::new;
        converterMap.put("known", supplier);

        Compiler<Object> compiler = new Compiler<>(null, converterMap);

        // -----------------------------------------------------------------
        // 2. happy path – keyword is present in the map
        // -----------------------------------------------------------------
        SimpleKeywordNode knownNode = Mockito.mock(SimpleKeywordNode.class);
        Mockito.when(knownNode.getValue()).thenReturn("known");

        DynamicConverter<?> resultKnown = compiler.createConverter(knownNode);
        assertNotNull("Converter should be created for a known keyword", resultKnown);
        assertTrue("Returned converter must be an instance of DummyConverter",
                resultKnown instanceof DummyConverter);

        // -----------------------------------------------------------------
        // 3. error path – keyword is NOT present in the map
        // -----------------------------------------------------------------
        SimpleKeywordNode unknownNode = Mockito.mock(SimpleKeywordNode.class);
        Mockito.when(unknownNode.getValue()).thenReturn("unknown");

        DynamicConverter<?> resultUnknown = compiler.createConverter(unknownNode);
        assertNull("Converter should be null for an unknown keyword", resultUnknown);

        // the compiler must have recorded an ErrorStatus describing the problem
        StatusManager sm = compiler.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();

        // find the first ErrorStatus (there should be exactly one)
        ErrorStatus errorStatus = null;
        for (Status s : statusList) {
            if (s instanceof ErrorStatus) {
                errorStatus = (ErrorStatus) s;
                break;
            }
        }
        assertNotNull("An ErrorStatus must have been added for the unknown keyword", errorStatus);
        assertTrue("Error message must contain the unknown keyword",
                errorStatus.getMessage().contains("unknown"));
    }
}
