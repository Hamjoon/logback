package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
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
        // Set‑up a mock Context with a mock StatusManager that records added
        // statuses so we can later inspect error messages.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // capture statuses added to the manager
        List<Status> recordedStatuses = new ArrayList<>();
        Mockito.doAnswer(invocation -> {
            recordedStatuses.add(invocation.getArgument(0));
            return null;
        }).when(mockStatusManager).add(Mockito.any(Status.class));

        // -----------------------------------------------------------------
        // Prepare a converter map:
        //   "ok"   -> a real converter class defined below
        //   "bad"  -> a non‑existent class name to trigger an instantiation error
        // -----------------------------------------------------------------
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("ok", TestConverter.class.getName());
        converterMap.put("bad", "non.existent.ClassName");

        // -----------------------------------------------------------------
        // Create the Compiler under test. The first argument is the root node
        // of the parse tree; for this unit test a simple mock is sufficient.
        // -----------------------------------------------------------------
        Node mockRoot = Mockito.mock(Node.class);
        Compiler compiler = new Compiler(mockRoot, mockContext, converterMap);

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
        List<ErrorStatus> errorStatuses = recordedStatuses.stream()
                .filter(s -> s instanceof ErrorStatus)
                .map(s -> (ErrorStatus) s)
                .toList();

        MatcherAssert.assertThat(
                "At least one error status should be recorded for unknown keyword",
                errorStatuses,
                Matchers.hasItem(Matchers.hasProperty("message",
                        Matchers.containsString("There is no conversion class registered for conversion word [unknown]"))));

        // -----------------------------------------------------------------
        // 3) FAILURE: keyword is registered but class cannot be instantiated.
        // -----------------------------------------------------------------
        SimpleKeywordNode badNode = Mockito.mock(SimpleKeywordNode.class);
        Mockito.when(badNode.getValue()).thenReturn("bad");

        DynamicConverter<Object> badConverter = compiler.createConverter(badNode);
        assertNull("Converter should be null when class instantiation fails", badConverter);

        // Verify that an ErrorStatus with the expected message was added for the bad class.
        List<ErrorStatus> badErrorStatuses = recordedStatuses.stream()
                .filter(s -> s instanceof ErrorStatus)
                .map(s -> (ErrorStatus) s)
                .filter(es -> es.getMessage().contains("Failed to instantiate converter class"))
                .toList();

        assertFalse("An error status for the failed instantiation should be present", badErrorStatuses.isEmpty());
    }

    /**
     * Minimal {@link DynamicConverter} implementation used for the successful path test.
     */
    public static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "test";
        }
    }
}
