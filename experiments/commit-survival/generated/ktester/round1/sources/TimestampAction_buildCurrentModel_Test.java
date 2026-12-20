package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class TimestampAction_buildCurrentModel_Test {

    private TimestampAction timestampAction;

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    /**
     * Helper holder for expected values of a {@link TimestampModel}.
     */
    private static class Expected {

        final String key;

        final String datePattern;

        final String timeReference;

        final String scopeStr;

        Expected(String key, String datePattern, String timeReference, String scopeStr) {
            this.key = key;
            this.datePattern = datePattern;
            this.timeReference = timeReference;
            this.scopeStr = scopeStr;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the action under test and reset mocks
        timestampAction = new TimestampAction();
        MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test
        reset(mockInterpretationContext, mockAttributes);
    }

    /**
     * Supplies all successful test scenarios extracted from the JSON description.
     */
    private static Stream<Arguments> provideSuccessfulCases() {
        return Stream.of(// -----------------------------------------------------------------
        // Group: TimestampAction.buildCurrentModel - attribute handling
        // -----------------------------------------------------------------
        Arguments.of("All attributes present (standard values)", mapOf("key", "myKey", TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd", TimestampAction.TIME_REFERENCE_ATTRIBUTE, "now", "scope", "context"), new Expected("myKey", "yyyy-MM-dd", "now", "context")), Arguments.of("Only KEY provided, others missing (null)", mapOf("key", "onlyKey"), new Expected("onlyKey", null, null, null)), Arguments.of("No attributes supplied (all null)", mapOf(), new Expected(null, null, null, null)), Arguments.of("All attributes empty strings", mapOf("key", "", TimestampAction.DATE_PATTERN_ATTRIBUTE, "", TimestampAction.TIME_REFERENCE_ATTRIBUTE, "", "scope", ""), new Expected("", "", "", "")), Arguments.of("Unicode / special characters", mapOf("key", "ключ", TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy‑MM‑dd'T'HH:mm:ss.SSSZ", TimestampAction.TIME_REFERENCE_ATTRIBUTE, "epoch", "scope", "全局"), new Expected("ключ", "yyyy‑MM‑dd'T'HH:mm:ss.SSSZ", "epoch", "全局")), // -----------------------------------------------------------------
        // Group: missing individual optional attributes
        // -----------------------------------------------------------------
        Arguments.of("Only KEY and DATE_PATTERN supplied", mapOf("key", "myKey", TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy/MM/dd"), new Expected("myKey", "yyyy/MM/dd", null, null)), Arguments.of("Only KEY and TIME_REFERENCE supplied", mapOf("key", "myKey", TimestampAction.TIME_REFERENCE_ATTRIBUTE, "start"), new Expected("myKey", null, "start", null)), Arguments.of("Only KEY and SCOPE supplied", mapOf("key", "myKey", "scope", "local"), new Expected("myKey", null, null, "local")), // -----------------------------------------------------------------
        // Group: missing KEY attribute
        // -----------------------------------------------------------------
        Arguments.of("KEY omitted, other attributes present", mapOf(TimestampAction.DATE_PATTERN_ATTRIBUTE, "dd-MM-yyyy", TimestampAction.TIME_REFERENCE_ATTRIBUTE, "now", "scope", "context"), new Expected(null, "dd-MM-yyyy", "now", "context")), // -----------------------------------------------------------------
        // Group: whitespace and trimming behavior
        // -----------------------------------------------------------------
        Arguments.of("Attributes contain leading/trailing whitespace (preserved)", mapOf("key", "  spacedKey  ", TimestampAction.DATE_PATTERN_ATTRIBUTE, "  yyyy-MM-dd  ", TimestampAction.TIME_REFERENCE_ATTRIBUTE, "  now  ", "scope", "  context  "), new Expected("  spacedKey  ", "  yyyy-MM-dd  ", "  now  ", "  context  ")), // -----------------------------------------------------------------
        // Group: attribute name case sensitivity
        // -----------------------------------------------------------------
        Arguments.of("Capitalised attribute names – should be ignored (all null)", mapOf("Key", "upperKey", "DatePattern", "yyyy", "TimeReference", "now", "Scope", "global"), new Expected(null, null, null, null)), // -----------------------------------------------------------------
        // Group: extra irrelevant attributes
        // -----------------------------------------------------------------
        Arguments.of("Additional unrelated attributes are ignored", mapOf("key", "myKey", TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd", TimestampAction.TIME_REFERENCE_ATTRIBUTE, "now", "scope", "context", "unused1", "foo", "unused2", "bar"), new Expected("myKey", "yyyy-MM-dd", "now", "context")));
    }

    /**
     * Small utility to create a mutable {@link Map} inline.
     */
    private static Map<String, String> mapOf(Object... keyValues) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            String key = (String) keyValues[i];
            String value = (String) keyValues[i + 1];
            map.put(key, value);
        }
        return map;
    }

    @Test
    void buildCurrentModel_populatesAllFieldsCorrectly() {
        // GIVEN – attribute values that the action will read
        when(mockAttributes.getValue("key")).thenReturn("myKey");
        when(mockAttributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");
        when(mockAttributes.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn("START_TIME");
        when(mockAttributes.getValue("scope")).thenReturn("local");
        // WHEN – the method under test is invoked
        Model model = timestampAction.buildCurrentModel(mockInterpretationContext, "timestamp", mockAttributes);
        // THEN – a TimestampModel is returned with the expected properties
        assertNotNull(model, "Returned model should not be null");
        assertTrue(model instanceof TimestampModel, "Returned model should be a TimestampModel");
        TimestampModel timestampModel = (TimestampModel) model;
        assertEquals("myKey", timestampModel.getKey(), "Key should be set from attributes");
        assertEquals("yyyy-MM-dd", timestampModel.getDatePattern(), "Date pattern should be set from attributes");
        assertEquals("START_TIME", timestampModel.getTimeReference(), "Time reference should be set from attributes");
        assertEquals("local", timestampModel.getScopeStr(), "Scope should be set from attributes");
    }

    @Test
    void buildCurrentModel_handlesMissingAttributesGracefully() {
        // GIVEN – attributes return null for all keys
        when(mockAttributes.getValue(anyString())).thenReturn(null);
        // WHEN
        Model model = timestampAction.buildCurrentModel(mockInterpretationContext, "timestamp", mockAttributes);
        // THEN
        assertNotNull(model, "Returned model should not be null even when attributes are missing");
        assertTrue(model instanceof TimestampModel, "Returned model should be a TimestampModel");
        TimestampModel timestampModel = (TimestampModel) model;
        assertNull(timestampModel.getKey(), "Key should be null when attribute is missing");
        assertNull(timestampModel.getDatePattern(), "Date pattern should be null when attribute is missing");
        assertNull(timestampModel.getTimeReference(), "Time reference should be null when attribute is missing");
        assertNull(timestampModel.getScopeStr(), "Scope should be null when attribute is missing");
    }

    /**
     * Parameterised test that verifies the model fields are populated exactly
     * as supplied by the {@link Attributes} mock.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideSuccessfulCases")
    void buildCurrentModel_successfulScenarios(String description, Map<String, String> attributeMap, Expected expected) {
        // -----------------------------------------------------------------
        // GIVEN – configure mockAttributes to return values from attributeMap
        // -----------------------------------------------------------------
        when(mockAttributes.getValue(anyString())).thenAnswer(invocation -> attributeMap.get(invocation.getArgument(0)));
        // -----------------------------------------------------------------
        // WHEN – invoke the method under test
        // -----------------------------------------------------------------
        Model model = timestampAction.buildCurrentModel(mockInterpretationContext, "timestamp", mockAttributes);
        // -----------------------------------------------------------------
        // THEN – verify the returned model and its fields
        // -----------------------------------------------------------------
        assertNotNull(model, "Returned model must not be null");
        assertTrue(model instanceof TimestampModel, "Returned model should be an instance of TimestampModel");
        TimestampModel tm = (TimestampModel) model;
        assertEquals(expected.key, tm.getKey(), "Key field mismatch");
        assertEquals(expected.datePattern, tm.getDatePattern(), "DatePattern field mismatch");
        assertEquals(expected.timeReference, tm.getTimeReference(), "TimeReference field mismatch");
        assertEquals(expected.scopeStr, tm.getScopeStr(), "ScopeStr field mismatch");
    }

    @Test
    void buildCurrentModel_nullAttributes_throwsNullPointerException() {
        // GIVEN – null Attributes argument
        // WHEN / THEN – NPE is expected
        assertThrows(NullPointerException.class, () -> timestampAction.buildCurrentModel(mockInterpretationContext, "timestamp", null));
    }

    @Test
    void buildCurrentModel_attributesGetValueThrowsRuntimeException_propagates() {
        // GIVEN – Attributes mock that throws RuntimeException on any getValue call
        when(mockAttributes.getValue(anyString())).thenThrow(new RuntimeException("boom"));
        // WHEN / THEN – the same RuntimeException should bubble up
        RuntimeException ex = assertThrows(RuntimeException.class, () -> timestampAction.buildCurrentModel(mockInterpretationContext, "timestamp", mockAttributes));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void buildCurrentModel_attributesGetValueThrowsIllegalArgumentException_propagates() {
        // GIVEN – Attributes mock that throws IllegalArgumentException only for the "key" attribute
        when(mockAttributes.getValue(anyString())).thenAnswer(invocation -> {
            String name = invocation.getArgument(0);
            if ("key".equals(name)) {
                throw new IllegalArgumentException("bad key");
            }
            return null;
        });
        // WHEN / THEN – IllegalArgumentException should propagate unchanged
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> timestampAction.buildCurrentModel(mockInterpretationContext, "timestamp", mockAttributes));
        assertEquals("bad key", ex.getMessage());
    }
}
