package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class Compiler_createConverter_2_SBTest {

    /**
     * Tests {@link Compiler#createConverter(SimpleKeywordNode)} for the three
     * possible execution paths:
     * <ul>
     *   <li>successful instantiation of a registered converter class</li>
     *   <li>keyword not present in the converter map</li>
     *   <li>registered class name cannot be instantiated (class not found)</li>
     * </ul>
     */
    @Test
    public void testCreateConverter() {
        // -----------------------------------------------------------------
        // Set‑up a mock Context with a real StatusManager so we can inspect
        // error messages that Compiler adds via ContextAwareBase.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        BasicStatusManager statusManager = new BasicStatusManager();
        Mockito.when(mockContext.getStatusManager()).thenReturn(statusManager);

        // -----------------------------------------------------------------
        // Prepare a converter map:
        //   "ok"   -> a real converter class defined below
        //   "bad"  -> a non‑existent class name to trigger an instantiation error
        // -----------------------------------------------------------------
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("ok", TestConverter.class.getName());
        converterMap.put("bad", "non.existent.ClassName");

        // -----------------------------------------------------------------
        // Create the Compiler under test.
        // -----------------------------------------------------------------
        Compiler compiler = new Compiler(mockContext, converterMap);

        // -----------------------------------------------------------------
        // 1) SUCCESS: keyword is registered and class can be instantiated.
        // -----------------------------------------------------------------
        SimpleKeywordNode okNode = Mockito.mock(SimpleKeywordNode.class);
        Mockito.when(okNode.getValue()).thenReturn("ok");

        DynamicConverter<Object> okConverter = compiler.createConverter(okNode);
        assertNotNull("Converter should be created for a known keyword", okConverter);
        assertTrue("Returned converter must be an instance of TestConverter",
                okConverter instanceof TestConverter);

        // -----------------------------------------------------------------
        // 2) FAILURE: keyword not present in the map.
        // -----------------------------------------------------------------
        SimpleKeywordNode unknownNode = Mockito.mock(SimpleKeywordNode.class);
        Mockito.when(unknownNode.getValue()).thenReturn("unknown");

        DynamicConverter<Object> unknownConverter = compiler.createConverter(unknownNode);
        assertNull("Converter should be null when keyword is not registered", unknownConverter);

        // Verify that an ErrorStatus with the expected message was added.
        List<ErrorStatus> errorStatuses = statusManager.getCopyOfStatusList()
                .stream()
                .filter(s -> s instanceof ErrorStatus)
                .map(s -> (ErrorStatus) s)
                .toList();

        assertThat("At least one error status should be recorded for unknown keyword",
                errorStatuses, Matchers.hasItem(Matchers.hasProperty("message",
                        Matchers.containsString("There is no conversion class registered for conversion word [unknown]"))));

        // -----------------------------------------------------------------
        // 3) FAILURE: keyword is registered but class cannot be instantiated.
        // -----------------------------------------------------------------
        SimpleKeywordNode badNode = Mockito.mock(SimpleKeywordNode.class);
        Mockito.when(badNode.getValue()).thenReturn("bad");

        DynamicConverter<Object> badConverter = compiler.createConverter(badNode);
        assertNull("Converter should be null when class instantiation fails", badConverter);

        // Verify that an ErrorStatus with the expected message was added for the bad class.
        List<ErrorStatus> badErrorStatuses = statusManager.getCopyOfStatusList()
                .stream()
                .filter(s -> s instanceof ErrorStatus)
                .map(s -> (ErrorStatus) s)
                .filter(es -> es.getMessage().contains("Failed to instantiate converter class"))
                .toList();

        assertFalse("An error status for the failed instantiation should be present", badErrorStatuses.isEmpty());
    }

    /**
     * Minimal DynamicConverter implementation used for the successful path test.
     */
    public static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "test";
        }
    }
}
