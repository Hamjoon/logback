package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.function.Executable;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimestampAction_buildCurrentModel_Test {

    private TimestampAction action;

    @Mock
    private Attributes attributes;

    @Mock
    private SaxEventInterpretationContext interpretationContext;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks and the class under test
        mocks = MockitoAnnotations.openMocks(this);
        action = new TimestampAction();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Reset mocks to avoid cross‑test interference
        reset(attributes, interpretationContext);
        mocks.close();
    }

    @Test
    void buildCurrentModelCreatesTimestampModelWithAttributes() {
        // given – stub attribute values
        when(attributes.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");
        when(attributes.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn("context");
        when(attributes.getValue(TimestampAction.SCOPE_ATTRIBUTE)).thenReturn("someScope");
        // when – invoke the method under test
        Model model = action.buildCurrentModel(interpretationContext, "timestamp", attributes);
        // then – verify the returned model is correctly populated
        assertTrue(model instanceof TimestampModel, "Returned model should be a TimestampModel");
        TimestampModel timestampModel = (TimestampModel) model;
        assertEquals("myKey", timestampModel.getKey(), "Key should be set from attribute");
        assertEquals("yyyy-MM-dd", timestampModel.getDatePattern(), "Date pattern should be set from attribute");
        assertEquals("context", timestampModel.getTimeReference(), "Time reference should be set from attribute");
        assertEquals("someScope", timestampModel.getScopeStr(), "Scope should be set from attribute");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildCurrentModel_allAttributesProvided() {
        when(attributes.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd HH:mm:ss");
        when(attributes.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn("context");
        when(attributes.getValue(TimestampAction.SCOPE_ATTRIBUTE)).thenReturn("local");
        Model model = action.buildCurrentModel(interpretationContext, "timestamp", attributes);
        assertTrue(model instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) model;
        assertEquals("myKey", tm.getKey());
        assertEquals("yyyy-MM-dd HH:mm:ss", tm.getDatePattern());
        assertEquals("context", tm.getTimeReference());
        assertEquals("local", tm.getScopeStr());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildCurrentModel_missingOptionalAttributes() {
        when(attributes.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("onlyKey");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn(null);
        when(attributes.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn(null);
        when(attributes.getValue(TimestampAction.SCOPE_ATTRIBUTE)).thenReturn("global");
        Model model = action.buildCurrentModel(interpretationContext, "timestamp", attributes);
        assertTrue(model instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) model;
        assertEquals("onlyKey", tm.getKey());
        assertNull(tm.getDatePattern());
        assertNull(tm.getTimeReference());
        assertEquals("global", tm.getScopeStr());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildCurrentModel_emptyStringValues() {
        when(attributes.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("");
        when(attributes.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn("");
        when(attributes.getValue(TimestampAction.SCOPE_ATTRIBUTE)).thenReturn("");
        Model model = action.buildCurrentModel(interpretationContext, "timestamp", attributes);
        assertTrue(model instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) model;
        assertEquals("", tm.getKey());
        assertEquals("", tm.getDatePattern());
        assertEquals("", tm.getTimeReference());
        assertEquals("", tm.getScopeStr());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildCurrentModel_specialCharactersInAttributes() {
        when(attributes.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("key&<>'\"");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
        when(attributes.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn("system");
        when(attributes.getValue(TimestampAction.SCOPE_ATTRIBUTE)).thenReturn("parent");
        Model model = action.buildCurrentModel(interpretationContext, "timestamp", attributes);
        assertTrue(model instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) model;
        assertEquals("key&<>'\"", tm.getKey());
        assertEquals("yyyy-MM-dd'T'HH:mm:ss.SSSZ", tm.getDatePattern());
        assertEquals("system", tm.getTimeReference());
        assertEquals("parent", tm.getScopeStr());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildCurrentModel_nullAttributes_throwsNPE() {
        Executable call = () -> action.buildCurrentModel(interpretationContext, "timestamp", null);
        assertThrows(NullPointerException.class, call);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildCurrentModel_nullInterpretationContext() {
        when(attributes.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("k");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("dd/MM/yyyy");
        when(attributes.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn("context");
        when(attributes.getValue(TimestampAction.SCOPE_ATTRIBUTE)).thenReturn("local");
        Model model = action.buildCurrentModel(null, "timestamp", attributes);
        assertTrue(model instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) model;
        assertEquals("k", tm.getKey());
        assertEquals("dd/MM/yyyy", tm.getDatePattern());
        assertEquals("context", tm.getTimeReference());
        assertEquals("local", tm.getScopeStr());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildCurrentModel_missingKeyAttribute() {
        when(attributes.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn(null);
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy/MM/dd");
        when(attributes.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn("system");
        when(attributes.getValue(TimestampAction.SCOPE_ATTRIBUTE)).thenReturn("local");
        Model model = action.buildCurrentModel(interpretationContext, "timestamp", attributes);
        assertTrue(model instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) model;
        assertNull(tm.getKey());
        assertEquals("yyyy/MM/dd", tm.getDatePattern());
        assertEquals("system", tm.getTimeReference());
        assertEquals("local", tm.getScopeStr());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildCurrentModel_missingScopeAttribute() {
        when(attributes.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("dd-MM-yyyy");
        when(attributes.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn("context");
        when(attributes.getValue(TimestampAction.SCOPE_ATTRIBUTE)).thenReturn(null);
        Model model = action.buildCurrentModel(interpretationContext, "timestamp", attributes);
        assertTrue(model instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) model;
        assertEquals("myKey", tm.getKey());
        assertEquals("dd-MM-yyyy", tm.getDatePattern());
        assertEquals("context", tm.getTimeReference());
        assertNull(tm.getScopeStr());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildCurrentModel_keyNullOtherPresent() {
        when(attributes.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn(null);
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("MM/dd/yyyy");
        when(attributes.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn("system");
        when(attributes.getValue(TimestampAction.SCOPE_ATTRIBUTE)).thenReturn("global");
        Model model = action.buildCurrentModel(interpretationContext, "timestamp", attributes);
        assertTrue(model instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) model;
        assertNull(tm.getKey());
        assertEquals("MM/dd/yyyy", tm.getDatePattern());
        assertEquals("system", tm.getTimeReference());
        assertEquals("global", tm.getScopeStr());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildCurrentModel_whitespaceAttributeValues() {
        when(attributes.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("   ");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("\t");
        when(attributes.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn(" \n ");
        when(attributes.getValue(TimestampAction.SCOPE_ATTRIBUTE)).thenReturn("  ");
        Model model = action.buildCurrentModel(interpretationContext, "timestamp", attributes);
        assertTrue(model instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) model;
        assertEquals("   ", tm.getKey());
        assertEquals("\t", tm.getDatePattern());
        assertEquals(" \n ", tm.getTimeReference());
        assertEquals("  ", tm.getScopeStr());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildCurrentModel_longAttributeValues() {
        String longKey = "K".repeat(10_000);
        String longDate = "D".repeat(10_000);
        String longTime = "R".repeat(10_000);
        String longScope = "S".repeat(10_000);
        when(attributes.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn(longKey);
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn(longDate);
        when(attributes.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn(longTime);
        when(attributes.getValue(TimestampAction.SCOPE_ATTRIBUTE)).thenReturn(longScope);
        Model model = action.buildCurrentModel(interpretationContext, "timestamp", attributes);
        assertTrue(model instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) model;
        assertEquals(longKey, tm.getKey());
        assertEquals(longDate, tm.getDatePattern());
        assertEquals(longTime, tm.getTimeReference());
        assertEquals(longScope, tm.getScopeStr());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildCurrentModel_unicodeCharacters() {
        when(attributes.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("🔑キー");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy‑MM‑dd 🗓");
        when(attributes.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn("系统");
        when(attributes.getValue(TimestampAction.SCOPE_ATTRIBUTE)).thenReturn("父级👨‍👩‍👧‍👦");
        Model model = action.buildCurrentModel(interpretationContext, "timestamp", attributes);
        assertTrue(model instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) model;
        assertEquals("🔑キー", tm.getKey());
        assertEquals("yyyy‑MM‑dd 🗓", tm.getDatePattern());
        assertEquals("系统", tm.getTimeReference());
        assertEquals("父级👨‍👩‍👧‍👦", tm.getScopeStr());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildCurrentModel_nullNameParameter() {
        when(attributes.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("key123");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy/MM/dd");
        when(attributes.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn("context");
        when(attributes.getValue(TimestampAction.SCOPE_ATTRIBUTE)).thenReturn("local");
        Model model = action.buildCurrentModel(interpretationContext, null, attributes);
        assertTrue(model instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) model;
        assertEquals("key123", tm.getKey());
        assertEquals("yyyy/MM/dd", tm.getDatePattern());
        assertEquals("context", tm.getTimeReference());
        assertEquals("local", tm.getScopeStr());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildCurrentModel_attributesThrowsRuntimeException() {
        when(attributes.getValue(anyString())).thenThrow(new RuntimeException("boom"));
        Executable call = () -> action.buildCurrentModel(interpretationContext, "timestamp", attributes);
        RuntimeException ex = assertThrows(RuntimeException.class, call);
        assertEquals("boom", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildCurrentModel_mixedNullAndEmptyStrings() {
        when(attributes.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn(null);
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("");
        when(attributes.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn(null);
        when(attributes.getValue(TimestampAction.SCOPE_ATTRIBUTE)).thenReturn("");
        Model model = action.buildCurrentModel(interpretationContext, "timestamp", attributes);
        assertTrue(model instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) model;
        assertNull(tm.getKey());
        assertEquals("", tm.getDatePattern());
        assertNull(tm.getTimeReference());
        assertEquals("", tm.getScopeStr());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildCurrentModel_distinctInstancesPerCall() {
        when(attributes.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("same");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("same");
        when(attributes.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn("same");
        when(attributes.getValue(TimestampAction.SCOPE_ATTRIBUTE)).thenReturn("same");
        Model model1 = action.buildCurrentModel(interpretationContext, "timestamp", attributes);
        Model model2 = action.buildCurrentModel(interpretationContext, "timestamp", attributes);
        assertTrue(model1 instanceof TimestampModel);
        assertTrue(model2 instanceof TimestampModel);
        assertNotSame(model1, model2, "Two calls should produce distinct TimestampModel instances");
    }
}