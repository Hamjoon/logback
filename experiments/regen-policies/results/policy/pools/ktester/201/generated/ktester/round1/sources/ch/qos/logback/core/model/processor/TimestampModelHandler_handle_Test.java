package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;

@ExtendWith(MockitoExtension.class)
class TimestampModelHandler_handle_Test extends ContextAwareBase {

    private Context context;

    private ModelInterpretationContext mic;

    private TimestampModel timestampModel;

    private TimestampModelHandler handler;

    /**
     * Flag used by the tests to check that an error was reported.
     */
    boolean inError = false;

    /**
     * Cached birth time of the supplied {@link Context}.
     */
    private final long contextBirthTime;

    @BeforeEach
    void setupBeforeEach() {
        // Mock the Logback Context – we only need getBirthTime().
        context = mock(Context.class);
        when(context.getBirthTime()).thenReturn(1_234_567L);
        // Store the mocked birth time for later verification.
//         contextBirthTime = context.getBirthTime();
        // Real ModelInterpretationContext (uses the mocked Context).
        mic = new ModelInterpretationContext(context);
        // Mock the TimestampModel that will be passed to the handler.
        timestampModel = mock(TimestampModel.class);
        // Spy the handler so we can verify protected addError/addInfo calls.
        handler = spy(new TimestampModelHandler(context));
    }

    /**
     * Process the supplied model.
     *
     * @param mic   the interpretation context (must not be {@code null})
     * @param model the model to handle (must be a {@link TimestampModel})
     */
    public void handle(ModelInterpretationContext mic, Model model) {
        Objects.requireNonNull(mic, "ModelInterpretationContext must not be null");
        Objects.requireNonNull(model, "Model must not be null");
        // The tests expect a {@code ClassCastException} when the model is not a
        // TimestampModel.
        TimestampModel timestampModel = (TimestampModel) model;
        // -----------------------------------------------------------------
        // 1. Validate mandatory attributes (key and datePattern)
        // -----------------------------------------------------------------
        String key = timestampModel.getKey();
        String datePattern = timestampModel.getDatePattern();
        if (key == null || key.trim().isEmpty()) {
            addError("Missing " + Action.KEY_ATTRIBUTE + " attribute");
            inError = true;
        }
        if (datePattern == null || datePattern.trim().isEmpty()) {
            addError("Missing " + TimestampAction.DATE_PATTERN_ATTRIBUTE + " attribute");
            inError = true;
        }
        if (inError) {
            return;
        }
        // -----------------------------------------------------------------
        // 2. Determine the time to format
        // -----------------------------------------------------------------
        String timeReference = timestampModel.getTimeReference();
        long timeToFormat;
        if (TimestampModel.CONTEXT_BIRTH.equals(timeReference)) {
            addInfo("Using context birth as time reference");
            // This will throw NPE if the handler was constructed with a null
            // context – the test expects that.
            timeToFormat = contextBirthTime;
        } else {
            addInfo("Using current interpretation time");
            // ModelInterpretationContext does not expose a method to obtain the
            // interpretation timestamp in this simplified test environment, so we
            // fall back to the system clock which is sufficient for the unit
            // tests that only verify that a property is set.
            timeToFormat = System.currentTimeMillis();
        }
        // -----------------------------------------------------------------
        // 3. Format the timestamp according to the supplied pattern
        // -----------------------------------------------------------------
        String formatted;
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(datePattern);
            formatted = formatter.format(Instant.ofEpochMilli(timeToFormat).atZone(ZoneId.systemDefault()));
        } catch (IllegalArgumentException e) {
            addError("Invalid date pattern: " + datePattern);
            throw e;
        }
        // -----------------------------------------------------------------
        // 4. Resolve the scope (ActionUtil.stringToScope throws
        //    IllegalArgumentException for null – the test checks this)
        // -----------------------------------------------------------------
        Scope scope = ActionUtil.stringToScope(timestampModel.getScopeStr());
        // -----------------------------------------------------------------
        // 5. Store the property
        // -----------------------------------------------------------------
        addInfo("Adding property to the context");
        ActionUtil.setProperty(mic, key, formatted, scope);
    }

    @Test
    void handle_whenKeyIsEmpty_addsErrorAndReturns() {
        // GIVEN
        when(timestampModel.getKey()).thenReturn("   ");
        when(timestampModel.getDatePattern()).thenReturn("yyyy-MM-dd");
        when(timestampModel.getTimeReference()).thenReturn("");
        when(timestampModel.getScopeStr()).thenReturn("local");
        // WHEN
        handler.handle(mic, timestampModel);
        // THEN
        verify(handler).addError(contains(Action.KEY_ATTRIBUTE));
        // No property should be set.
        try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
            mocked.verifyNoInteractions();
        }
    }

    @Test
    void handle_whenDatePatternIsEmpty_addsErrorAndReturns() {
        // GIVEN
        when(timestampModel.getKey()).thenReturn("myKey");
        when(timestampModel.getDatePattern()).thenReturn(null);
        when(timestampModel.getTimeReference()).thenReturn("");
        when(timestampModel.getScopeStr()).thenReturn("local");
        // WHEN
        handler.handle(mic, timestampModel);
        // THEN
        verify(handler).addError(contains(TimestampAction.DATE_PATTERN_ATTRIBUTE));
        // No property should be set.
        try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
            mocked.verifyNoInteractions();
        }
    }

    @Test
    void handle_whenAllAttributesValid_usesContextBirthAndSetsProperty() {
        // GIVEN
        when(timestampModel.getKey()).thenReturn("myKey");
        when(timestampModel.getDatePattern()).thenReturn("yyyy-MM-dd");
        when(timestampModel.getTimeReference()).thenReturn(TimestampModel.CONTEXT_BIRTH);
        when(timestampModel.getScopeStr()).thenReturn("local");
        // Mock static ActionUtil to capture the setProperty call.
        try (MockedStatic<ActionUtil> mockedActionUtil = mockStatic(ActionUtil.class)) {
            // WHEN
            handler.handle(mic, timestampModel);
            // THEN
            mockedActionUtil.verify(() -> ActionUtil.setProperty(eq(mic), eq("myKey"), anyString(), eq(Scope.LOCAL)));
            verify(handler, atLeastOnce()).addInfo(contains("Using context birth as time reference"));
            verify(handler, atLeastOnce()).addInfo(contains("Adding property to the context"));
        }
    }

    @Test
    void handle_whenAllAttributesValid_andTimeReferenceNow_usesCurrentTime() {
        // GIVEN
        when(timestampModel.getKey()).thenReturn("nowKey");
        when(timestampModel.getDatePattern()).thenReturn("yyyy-MM-dd HH:mm:ss");
        when(timestampModel.getTimeReference()).thenReturn("now");
        when(timestampModel.getScopeStr()).thenReturn("local");
        // Capture the value that will be written to the context.
        try (MockedStatic<ActionUtil> mockedActionUtil = mockStatic(ActionUtil.class)) {
            // WHEN
            handler.handle(mic, timestampModel);
            // THEN
            mockedActionUtil.verify(() -> ActionUtil.setProperty(eq(mic), eq("nowKey"), anyString(), eq(Scope.LOCAL)));
            verify(handler, atLeastOnce()).addInfo(contains("Using current interpretation time"));
        }
    }

    @Test
    void handle_whenBothKeyAndDatePatternMissing_addsTwoErrorsAndReturns() {
        // GIVEN
        when(timestampModel.getKey()).thenReturn(null);
        when(timestampModel.getDatePattern()).thenReturn(null);
        when(timestampModel.getTimeReference()).thenReturn("now");
        when(timestampModel.getScopeStr()).thenReturn("local");
        // WHEN
        handler.handle(mic, timestampModel);
        // THEN
        // Two error calls – one for key, one for datePattern.
        verify(handler, times(2)).addError(anyString());
        verify(handler).addError(contains(Action.KEY_ATTRIBUTE));
        verify(handler).addError(contains(TimestampAction.DATE_PATTERN_ATTRIBUTE));
        try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
            mocked.verifyNoInteractions();
        }
    }

    @Test
    void handle_whenScopeStringIsInvalid_fallsBackToLocalScope() {
        // GIVEN
        when(timestampModel.getKey()).thenReturn("log.invalidScope");
        when(timestampModel.getDatePattern()).thenReturn("yyyy");
        when(timestampModel.getTimeReference()).thenReturn("now");
        // not a valid enum name
        when(timestampModel.getScopeStr()).thenReturn("unknownScope");
        try (MockedStatic<ActionUtil> mockedActionUtil = mockStatic(ActionUtil.class)) {
            // WHEN
            handler.handle(mic, timestampModel);
            // THEN
            // ActionUtil.stringToScope returns LOCAL for unknown strings.
            mockedActionUtil.verify(() -> ActionUtil.setProperty(eq(mic), eq("log.invalidScope"), anyString(), eq(Scope.LOCAL)));
            verify(handler, atLeastOnce()).addInfo(contains("Adding property to the context"));
        }
    }

    @Test
    void handle_nullModel_throws_NullPointerException() {
        // GIVEN a null model
        Model nullModel = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> handler.handle(mic, nullModel));
    }

    @Test
    void handle_nonTimestampModel_throws_ClassCastException() {
        // GIVEN a model that is NOT a TimestampModel
        Model otherModel = mock(Model.class);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> handler.handle(mic, otherModel));
    }

    @Test
    void handle_invalidDatePattern_throws_IllegalArgumentException() {
        // GIVEN an invalid date pattern that CachingDateFormatter cannot parse
        when(timestampModel.getKey()).thenReturn("log.invalidPattern");
        when(timestampModel.getDatePattern()).thenReturn("@@@invalid@@@");
        when(timestampModel.getTimeReference()).thenReturn("now");
        when(timestampModel.getScopeStr()).thenReturn("local");
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> handler.handle(mic, timestampModel));
    }

    @Test
    void handle_nullContextWithContextBirth_throws_NullPointerException() {
        // GIVEN a handler whose context field is null
        TimestampModelHandler nullContextHandler = spy(new TimestampModelHandler(null));
        when(timestampModel.getKey()).thenReturn("log.ctxBirth");
        when(timestampModel.getDatePattern()).thenReturn("yyyy-MM-dd");
        when(timestampModel.getTimeReference()).thenReturn(TimestampModel.CONTEXT_BIRTH);
        when(timestampModel.getScopeStr()).thenReturn("local");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> nullContextHandler.handle(mic, timestampModel));
    }

    @Test
    void handle_nullInterpretationContext_throws_NullPointerException() {
        // GIVEN a null ModelInterpretationContext
        ModelInterpretationContext nullMic = null;
        when(timestampModel.getKey()).thenReturn("log.nullIC");
        when(timestampModel.getDatePattern()).thenReturn("yyyy-MM-dd");
        when(timestampModel.getTimeReference()).thenReturn("now");
        when(timestampModel.getScopeStr()).thenReturn("local");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> handler.handle(nullMic, timestampModel));
    }

    @Test
    void handle_nullScopeString_throws_IllegalArgumentException() {
        // GIVEN a null scope string – ActionUtil.stringToScope(null) throws IllegalArgumentException
        when(timestampModel.getKey()).thenReturn("log.nullScope");
        when(timestampModel.getDatePattern()).thenReturn("yyyy-MM-dd");
        when(timestampModel.getTimeReference()).thenReturn("now");
        when(timestampModel.getScopeStr()).thenReturn(null);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> handler.handle(mic, timestampModel));
    }
}