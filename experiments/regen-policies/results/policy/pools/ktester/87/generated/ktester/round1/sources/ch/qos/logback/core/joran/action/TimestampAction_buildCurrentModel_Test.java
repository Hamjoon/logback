package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
// <‑‑ allow unused stubbings in the helper
@MockitoSettings(strictness = Strictness.LENIENT)
class TimestampAction_buildCurrentModel_Test {

    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    @Mock
    Attributes mockAttributes;

    private TimestampAction timestampAction;

    private SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test and its interpretation context
        timestampAction = new TimestampAction();
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /* --------------------------------------------------------------
     * Helper to configure a mock Attributes instance from a map.
     * -------------------------------------------------------------- */
    private Attributes mockAttributesFrom(java.util.Map<String, String> values) {
        Attributes attrs = mock(Attributes.class);
        // Stub each key explicitly (may be unused, but lenient mode suppresses warnings)
        values.forEach((key, value) -> when(attrs.getValue(key)).thenReturn(value));
        // Fallback for any other attribute name
        when(attrs.getValue(anyString())).thenAnswer(invocation -> {
            String name = invocation.getArgument(0);
            return values.getOrDefault(name, null);
        });
        return attrs;
    }

    @Test
    void buildCurrentModelCreatesTimestampModelWithAttributes() {
        // given
        String expectedKey = "myKey";
        String expectedDatePattern = "yyyy-MM-dd HH:mm:ss";
        String expectedTimeReference = "unix";
        String expectedScope = "context";
        when(mockAttributes.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn(expectedKey);
        when(mockAttributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn(expectedDatePattern);
        when(mockAttributes.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn(expectedTimeReference);
        when(mockAttributes.getValue(TimestampAction.SCOPE_ATTRIBUTE)).thenReturn(expectedScope);
        // when
        Model model = timestampAction.buildCurrentModel(interpretationContext, "timestamp", mockAttributes);
        // then
        assertTrue(model instanceof TimestampModel, "Returned model should be a TimestampModel");
        TimestampModel timestampModel = (TimestampModel) model;
        assertEquals(expectedKey, timestampModel.getKey(), "Key should be set from attribute");
        assertEquals(expectedDatePattern, timestampModel.getDatePattern(), "Date pattern should be set from attribute");
        assertEquals(expectedTimeReference, timestampModel.getTimeReference(), "Time reference should be set from attribute");
        assertEquals(expectedScope, timestampModel.getScopeStr(), "Scope should be set from attribute");
    }

    @Test
    void buildCurrentModel_allAttributesPresent() {
        // given – all expected attributes supplied
        Attributes attrs = mockAttributesFrom(java.util.Map.of(TimestampAction.KEY_ATTRIBUTE, "myKey", TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd HH:mm:ss", TimestampAction.TIME_REFERENCE_ATTRIBUTE, "CURRENT_TIME", TimestampAction.SCOPE_ATTRIBUTE, "context"));
        // when
        Model model = timestampAction.buildCurrentModel(interpretationContext, "timestamp", attrs);
        // then
        assertTrue(model instanceof TimestampModel, "Returned model should be a TimestampModel");
        TimestampModel tm = (TimestampModel) model;
        assertEquals("myKey", tm.getKey());
        assertEquals("yyyy-MM-dd HH:mm:ss", tm.getDatePattern());
        assertEquals("CURRENT_TIME", tm.getTimeReference());
        assertEquals("context", tm.getScopeStr());
    }

    @Test
    void buildCurrentModel_missingOptionalAttributes() {
        // given – only the mandatory 'key' attribute present
        Attributes attrs = mockAttributesFrom(java.util.Map.of(TimestampAction.KEY_ATTRIBUTE, "onlyKey"));
        // when
        Model model = timestampAction.buildCurrentModel(interpretationContext, "timestamp", attrs);
        // then
        assertTrue(model instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) model;
        assertEquals("onlyKey", tm.getKey());
        assertNull(tm.getDatePattern(), "Missing datePattern should be null");
        assertNull(tm.getTimeReference(), "Missing timeReference should be null");
        assertNull(tm.getScopeStr(), "Missing scope should be null");
    }

    @Test
    void buildCurrentModel_emptyStringValues() {
        // given – all attributes present but empty strings
        Attributes attrs = mockAttributesFrom(java.util.Map.of(TimestampAction.KEY_ATTRIBUTE, "", TimestampAction.DATE_PATTERN_ATTRIBUTE, "", TimestampAction.TIME_REFERENCE_ATTRIBUTE, "", TimestampAction.SCOPE_ATTRIBUTE, ""));
        // when
        Model model = timestampAction.buildCurrentModel(interpretationContext, "timestamp", attrs);
        // then
        assertTrue(model instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) model;
        assertEquals("", tm.getKey());
        assertEquals("", tm.getDatePattern());
        assertEquals("", tm.getTimeReference());
        assertEquals("", tm.getScopeStr());
    }

    @Test
    void buildCurrentModel_nullAttributes_throwsNPE() {
        // given – attributes argument is null
        Attributes attrs = null;
        // when / then
        assertThrows(NullPointerException.class, () -> timestampAction.buildCurrentModel(interpretationContext, "timestamp", attrs));
    }

    @Test
    void buildCurrentModel_missingKeyAttribute() {
        // given – key attribute absent, others present
        Attributes attrs = mockAttributesFrom(java.util.Map.of(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd", TimestampAction.TIME_REFERENCE_ATTRIBUTE, "CURRENT_TIME", TimestampAction.SCOPE_ATTRIBUTE, "context"));
        // when
        Model model = timestampAction.buildCurrentModel(interpretationContext, "timestamp", attrs);
        // then
        assertTrue(model instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) model;
        assertNull(tm.getKey(), "Missing key should be null");
        assertEquals("yyyy-MM-dd", tm.getDatePattern());
        assertEquals("CURRENT_TIME", tm.getTimeReference());
        assertEquals("context", tm.getScopeStr());
    }

    @Test
    void buildCurrentModel_nullInterpretationContext() {
        // given – interpretationContext is null but attributes are fully populated
        Attributes attrs = mockAttributesFrom(java.util.Map.of(TimestampAction.KEY_ATTRIBUTE, "myKey", TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd HH:mm:ss", TimestampAction.TIME_REFERENCE_ATTRIBUTE, "CURRENT_TIME", TimestampAction.SCOPE_ATTRIBUTE, "context"));
        // when
        Model model = timestampAction.buildCurrentModel(null, "timestamp", attrs);
        // then – method does not use the context, so model should be correct
        assertTrue(model instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) model;
        assertEquals("myKey", tm.getKey());
        assertEquals("yyyy-MM-dd HH:mm:ss", tm.getDatePattern());
        assertEquals("CURRENT_TIME", tm.getTimeReference());
        assertEquals("context", tm.getScopeStr());
    }

    @Test
    void buildCurrentModel_nullNameParameter() {
        // given – name argument is null, attributes are fully populated
        Attributes attrs = mockAttributesFrom(java.util.Map.of(TimestampAction.KEY_ATTRIBUTE, "myKey", TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd HH:mm:ss", TimestampAction.TIME_REFERENCE_ATTRIBUTE, "CURRENT_TIME", TimestampAction.SCOPE_ATTRIBUTE, "context"));
        // when
        Model model = timestampAction.buildCurrentModel(interpretationContext, null, attrs);
        // then – name is not used, model should be populated
        assertTrue(model instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) model;
        assertEquals("myKey", tm.getKey());
        assertEquals("yyyy-MM-dd HH:mm:ss", tm.getDatePattern());
        assertEquals("CURRENT_TIME", tm.getTimeReference());
        assertEquals("context", tm.getScopeStr());
    }

    @Test
    void buildCurrentModel_extraUnrecognizedAttributes() {
        // given – attributes contain extra entries that the action should ignore
        Attributes attrs = mockAttributesFrom(java.util.Map.of(TimestampAction.KEY_ATTRIBUTE, "extraKey", TimestampAction.DATE_PATTERN_ATTRIBUTE, "dd/MM/yyyy", TimestampAction.TIME_REFERENCE_ATTRIBUTE, "START_TIME", TimestampAction.SCOPE_ATTRIBUTE, "system", "foo", "bar", "another", "value"));
        // when
        Model model = timestampAction.buildCurrentModel(interpretationContext, "timestamp", attrs);
        // then – only the recognised fields are set
        assertTrue(model instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) model;
        assertEquals("extraKey", tm.getKey());
        assertEquals("dd/MM/yyyy", tm.getDatePattern());
        assertEquals("START_TIME", tm.getTimeReference());
        assertEquals("system", tm.getScopeStr());
    }

    @Test
    void buildCurrentModel_whitespaceAttributeValues() {
        // given – each attribute value consists solely of whitespace
        String ws = "   ";
        Attributes attrs = mockAttributesFrom(java.util.Map.of(TimestampAction.KEY_ATTRIBUTE, ws, TimestampAction.DATE_PATTERN_ATTRIBUTE, ws, TimestampAction.TIME_REFERENCE_ATTRIBUTE, ws, TimestampAction.SCOPE_ATTRIBUTE, ws));
        // when
        Model model = timestampAction.buildCurrentModel(interpretationContext, "timestamp", attrs);
        // then – whitespace strings are stored unchanged
        assertTrue(model instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) model;
        assertEquals(ws, tm.getKey());
        assertEquals(ws, tm.getDatePattern());
        assertEquals(ws, tm.getTimeReference());
        assertEquals(ws, tm.getScopeStr());
    }

    @Test
    void buildCurrentModel_veryLongAttributeValues() {
        // given – each attribute is a long string (10,000 characters)
        int length = 10_000;
        String key = "k".repeat(length);
        String datePattern = "d".repeat(length);
        String timeReference = "t".repeat(length);
        String scope = "s".repeat(length);
        Attributes attrs = mockAttributesFrom(java.util.Map.of(TimestampAction.KEY_ATTRIBUTE, key, TimestampAction.DATE_PATTERN_ATTRIBUTE, datePattern, TimestampAction.TIME_REFERENCE_ATTRIBUTE, timeReference, TimestampAction.SCOPE_ATTRIBUTE, scope));
        // when
        Model model = timestampAction.buildCurrentModel(interpretationContext, "timestamp", attrs);
        // then – the full strings are copied without truncation
        assertTrue(model instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) model;
        assertEquals(key, tm.getKey());
        assertEquals(datePattern, tm.getDatePattern());
        assertEquals(timeReference, tm.getTimeReference());
        assertEquals(scope, tm.getScopeStr());
    }
}
