package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class Compiler_createConverter_2_SBTest {

    /**
     * Tests {@link Compiler#createConverter(SimpleKeywordNode)} for both the
     * successful conversion (keyword is registered) and the error case
     * (keyword is not registered). The test verifies that the returned
     * {@link DynamicConverter} instance is of the expected type and that the
     * appropriate {@link ErrorStatus} is added to the status manager when the
     * keyword cannot be resolved.
     */
    @Test
    public void testCreateConverter() {
        // -----------------------------------------------------------------
        // Set‑up a mock Context with a real StatusManager so we can inspect
        // any error statuses that Compiler may add.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        BasicStatusManager statusManager = new BasicStatusManager();
        Mockito.when(mockContext.getStatusManager()).thenReturn(statusManager);

        // -----------------------------------------------------------------
        // Prepare a converter map that contains a single known keyword.
        // The value is the fully‑qualified class name of a test converter.
        // -----------------------------------------------------------------
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("known", TestConverter.class.getName());

        // -----------------------------------------------------------------
        // Create the Compiler instance under test.
        // -----------------------------------------------------------------
        Compiler compiler = new Compiler(mockContext, converterMap);

        // -----------------------------------------------------------------
        // 1️⃣  Successful conversion – keyword is present in the map.
        // -----------------------------------------------------------------
        SimpleKeywordNode knownNode = Mockito.mock(SimpleKeywordNode.class);
        Mockito.when(knownNode.getValue()).thenReturn("known");

        DynamicConverter<Object> knownConverter = compiler.createConverter(knownNode);
        assertNotNull("Converter should be created for a known keyword", knownConverter);
        assertThat(knownConverter, instanceOf(TestConverter.class));

        // No error status should have been recorded.
        assertThat(statusManager.getCopyOfStatusList(), not(hasItem(instanceOf(ErrorStatus.class))));

        // -----------------------------------------------------------------
        // 2️⃣  Failure conversion – keyword is NOT present in the map.
        // -----------------------------------------------------------------
        SimpleKeywordNode unknownNode = Mockito.mock(SimpleKeywordNode.class);
        Mockito.when(unknownNode.getValue()).thenReturn("unknown");

        DynamicConverter<Object> unknownConverter = compiler.createConverter(unknownNode);
        assertNull("Converter should be null for an unknown keyword", unknownConverter);

        // An ErrorStatus with the expected message must have been added.
        assertThat(
                "An ErrorStatus should be recorded for an unknown keyword",
                statusManager.getCopyOfStatusList(),
                hasItem(allOf(
                        instanceOf(ErrorStatus.class),
                        hasProperty("message", containsString("There is no conversion class registered"))
                ))
        );
    }

    /**
     * Minimal {@link DynamicConverter} implementation used only for the
     * successful‑conversion part of the test. It must have a public no‑arg
     * constructor so that {@link ch.qos.logback.core.util.OptionHelper}
     * can instantiate it via reflection.
     */
    public static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "test";
        }
    }
}
