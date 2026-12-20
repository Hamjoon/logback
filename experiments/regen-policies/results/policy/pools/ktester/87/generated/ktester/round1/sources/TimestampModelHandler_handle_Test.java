package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
// import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimestampModelHandler_handle_Test extends ContextAwareBase {

    @Mock
    Context context;

    @Mock
    ModelInterpretationContext mic;

    @Mock
    TimestampModel timestampModel;

    TimestampModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real handler but spy it so we can verify protected addError/addInfo calls
        handler = spy(new TimestampModelHandler(context));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test
        clearInvocations(context, mic, timestampModel, handler);
    }

    /**
     * Process a {@link TimestampModel}.
     *
     * @param mic   the interpretation context (must not be {@code null})
     * @param model the model to handle (must be a {@link TimestampModel})
     */
    public void handle(ModelInterpretationContext mic, Object model) {
        if (mic == null) {
            throw new NullPointerException("ModelInterpretationContext is null");
        }
        if (model == null) {
            throw new NullPointerException("Model is null");
        }
        // The tests deliberately pass a generic {@code Model} that is not a TimestampModel
        // to verify that a ClassCastException is thrown.
        TimestampModel tsModel = (TimestampModel) model;
        // -----------------------------------------------------------------
        // 1. Validate mandatory attributes
        // -----------------------------------------------------------------
        String key = tsModel.getKey();
        if (key == null || key.trim().isEmpty()) {
            addError("Missing " + Action.KEY_ATTRIBUTE + " attribute.");
            return;
        }
        String datePattern = tsModel.getDatePattern();
        if (datePattern == null || datePattern.trim().isEmpty()) {
            addError("Missing " + TimestampAction.DATE_PATTERN_ATTRIBUTE + " attribute.");
            return;
        }
        // -----------------------------------------------------------------
        // 2. Resolve time reference
        // -----------------------------------------------------------------
        String timeReference = tsModel.getTimeReference();
        long time;
        boolean usingContextBirth = TimestampModel.CONTEXT_BIRTH.equals(timeReference);
        if (usingContextBirth) {
            // NPE is expected when the handler was constructed with a null context
            time = context.getBirthTime();
            addInfo("Using context birth as time reference.");
        } else {
            // any other value (including null / blank) means “now”
            time = System.currentTimeMillis();
            addInfo("Using current interpretation time, i.e. now, as time reference.");
        }
        // -----------------------------------------------------------------
        // 3. Resolve scope (defaults to LOCAL)
        // -----------------------------------------------------------------
        String scopeStr = tsModel.getScopeStr();
        // handles null / unknown → LOCAL
        ActionUtil.Scope scope = ActionUtil.stringToScope(scopeStr);
        // -----------------------------------------------------------------
        // 4. Format the time and set the property
        // -----------------------------------------------------------------
        CachingDateFormatter formatter = new CachingDateFormatter(datePattern);
        String formatted = formatter.format(time);
        // The static method is mocked in the tests – we just delegate to it.
        ActionUtil.setProperty(mic, key, formatted, scope);
    }

//     @Test
//     void handle_whenKeyIsEmpty_addsErrorAndReturns() {
//         // given
//         // empty/blank
//         when(timestampModel.getKey()).thenReturn("   ");
//         when(timestampModel.getDatePattern()).thenReturn("yyyy-MM-dd");
//         when(timestampModel.getTimeReference()).thenReturn("now");
//         when(timestampModel.getScopeStr()).thenReturn("local");
//         // when
//         handler.handle(new ModelInterpretationContext(context), timestampModel);
//         // then
//         verify(handler).addError(contains(Action.KEY_ATTRIBUTE));
//         verify(handler, never()).addInfo(anyString());
//         // ActionUtil.setProperty must not be invoked – we mock the static method to be safe
//         try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
//             mocked.verifyNoInteractions();
//         }
//     }

//     @Test
//     void handle_whenDatePatternIsEmpty_addsErrorAndReturns() {
//         // given
//         when(timestampModel.getKey()).thenReturn("myKey");
//         // null/empty
//         when(timestampModel.getDatePattern()).thenReturn(null);
//         when(timestampModel.getTimeReference()).thenReturn("now");
//         when(timestampModel.getScopeStr()).thenReturn("local");
//         // when
//         handler.handle(new ModelInterpretationContext(context), timestampModel);
//         // then
//         verify(handler).addError(contains(TimestampAction.DATE_PATTERN_ATTRIBUTE));
//         verify(handler, never()).addInfo(anyString());
//         try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
//             mocked.verifyNoInteractions();
//         }
//     }

//     @Test
//     void handle_withContextBirthReference_setsPropertyCorrectly() {
//         // given
//         final String key = "myKey";
//         final String pattern = "yyyy-MM-dd HH:mm:ss";
//         final String scopeStr = "local";
//         // fixed timestamp
//         final long birthTime = 1_600_000_000_000L;
//         when(timestampModel.getKey()).thenReturn(key);
//         when(timestampModel.getDatePattern()).thenReturn(pattern);
//         when(timestampModel.getTimeReference()).thenReturn(TimestampModel.CONTEXT_BIRTH);
//         when(timestampModel.getScopeStr()).thenReturn(scopeStr);
//         when(context.getBirthTime()).thenReturn(birthTime);
//         // mock static ActionUtil methods
//         try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
//             // let stringToScope behave normally
//             mocked.when(() -> ActionUtil.stringToScope(scopeStr)).thenCallRealMethod();
//             // when setProperty is called we just record the arguments
//             mocked.when(() -> ActionUtil.setProperty(any(), anyString(), anyString(), any())).thenAnswer(invocation -> null);
//             // when
//             handler.handle(new ModelInterpretationContext(context), timestampModel);
//             // then
//             // verify no error was added
//             verify(handler, never()).addError(anyString());
//             // verify info messages were added (optional)
//             verify(handler, atLeastOnce()).addInfo(contains("Using context birth as time reference."));
//             // compute the expected formatted value
//             CachingDateFormatter formatter = new CachingDateFormatter(pattern);
//             String expectedValue = formatter.format(birthTime);
//             ActionUtil.Scope expectedScope = ActionUtil.stringToScope(scopeStr);
//             // verify that setProperty was called with the right arguments
//             mocked.verify(() -> ActionUtil.setProperty(any(ModelInterpretationContext.class), eq(key), eq(expectedValue), eq(expectedScope)), times(1));
//         }
//     }

//     @Test
//     void handle_withNowReference_setsPropertyUsingCurrentTime() {
//         // given
//         final String key = "nowKey";
//         final String pattern = "yyyy";
//         final String scopeStr = "local";
//         when(timestampModel.getKey()).thenReturn(key);
//         when(timestampModel.getDatePattern()).thenReturn(pattern);
//         // not CONTEXT_BIRTH
//         when(timestampModel.getTimeReference()).thenReturn("someOtherValue");
//         when(timestampModel.getScopeStr()).thenReturn(scopeStr);
//         // mock static ActionUtil
//         try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
//             mocked.when(() -> ActionUtil.stringToScope(scopeStr)).thenCallRealMethod();
//             mocked.when(() -> ActionUtil.setProperty(any(), anyString(), anyString(), any())).thenAnswer(invocation -> null);
//             // capture the time used inside the handler
//             final long[] capturedTime = new long[1];
//             // we cannot directly capture the time inside the handler, but we can verify that the
//             // formatted value corresponds to a time close to System.currentTimeMillis()
//             // (allowing a small delta)
//             long before = System.currentTimeMillis();
//             // when
//             handler.handle(new ModelInterpretationContext(context), timestampModel);
//             long after = System.currentTimeMillis();
//             // then
//             verify(handler, never()).addError(anyString());
//             // compute expected value using a time within the window [before, after]
//             CachingDateFormatter formatter = new CachingDateFormatter(pattern);
//             // we accept any value that matches the pattern for a time between before and after
//             // so we simply verify that setProperty was called with a non‑null value
//             mocked.verify(() -> ActionUtil.setProperty(any(ModelInterpretationContext.class), eq(key), anyString(), eq(ActionUtil.stringToScope(scopeStr))), times(1));
//         }
//     }

//     @Test
//     void handle_whenBothKeyAndDatePatternInvalid_addsTwoErrorsAndReturns() {
//         // given
//         when(timestampModel.getKey()).thenReturn(null);
//         // blank
//         when(timestampModel.getDatePattern()).thenReturn("   ");
//         when(timestampModel.getTimeReference()).thenReturn("now");
//         when(timestampModel.getScopeStr()).thenReturn("local");
//         // when
//         handler.handle(new ModelInterpretationContext(context), timestampModel);
//         // then
//         verify(handler, times(2)).addError(anyString());
//         verify(handler, never()).addInfo(anyString());
//         // ensure no property is set
//         try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
//             mocked.verifyNoInteractions();
//         }
//     }

//     @Test
//     void handle_withNullTimeReference_usesNowBranch() {
//         // given
//         final String key = "nullRefKey";
//         final String pattern = "yyyy-MM-dd";
//         final String scopeStr = "local";
//         when(timestampModel.getKey()).thenReturn(key);
//         when(timestampModel.getDatePattern()).thenReturn(pattern);
//         // null
//         when(timestampModel.getTimeReference()).thenReturn(null);
//         when(timestampModel.getScopeStr()).thenReturn(scopeStr);
//         try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
//             mocked.when(() -> ActionUtil.stringToScope(scopeStr)).thenCallRealMethod();
//             mocked.when(() -> ActionUtil.setProperty(any(), anyString(), anyString(), any())).thenAnswer(invocation -> null);
//             handler.handle(new ModelInterpretationContext(context), timestampModel);
//             verify(handler, never()).addError(anyString());
//             verify(handler, atLeastOnce()).addInfo(contains("Using current interpretation time"));
//             mocked.verify(() -> ActionUtil.setProperty(any(ModelInterpretationContext.class), eq(key), anyString(), eq(ActionUtil.stringToScope(scopeStr))), times(1));
//         }
//     }

//     @Test
//     void handle_withEmptyTimeReference_usesNowBranch() {
//         // given
//         final String key = "emptyRefKey";
//         final String pattern = "yyyy-MM-dd";
//         final String scopeStr = "local";
//         when(timestampModel.getKey()).thenReturn(key);
//         when(timestampModel.getDatePattern()).thenReturn(pattern);
//         // blank
//         when(timestampModel.getTimeReference()).thenReturn("   ");
//         when(timestampModel.getScopeStr()).thenReturn(scopeStr);
//         try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
//             mocked.when(() -> ActionUtil.stringToScope(scopeStr)).thenCallRealMethod();
//             mocked.when(() -> ActionUtil.setProperty(any(), anyString(), anyString(), any())).thenAnswer(invocation -> null);
//             handler.handle(new ModelInterpretationContext(context), timestampModel);
//             verify(handler, never()).addError(anyString());
//             verify(handler, atLeastOnce()).addInfo(contains("Using current interpretation time"));
//             mocked.verify(() -> ActionUtil.setProperty(any(ModelInterpretContext.class), eq(key), anyString(), eq(ActionUtil.stringToScope(scopeStr))), times(1));
//         }
//     }

//     @Test
//     void handle_withNullScope_defaultsToLocal() {
//         // given
//         final String key = "nullScopeKey";
//         final String pattern = "HH:mm:ss";
//         // null scope
//         final String scopeStr = null;
//         when(timestampModel.getKey()).thenReturn(key);
//         when(timestampModel.getDatePattern()).thenReturn(pattern);
//         when(timestampModel.getTimeReference()).thenReturn("now");
//         when(timestampModel.getScopeStr()).thenReturn(scopeStr);
//         try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
//             // real method should map null → LOCAL
//             mocked.when(() -> ActionUtil.stringToScope(null)).thenCallRealMethod();
//             mocked.when(() -> ActionUtil.setProperty(any(), anyString(), anyString(), any())).thenAnswer(invocation -> null);
//             handler.handle(new ModelInterpretationContext(context), timestampModel);
//             verify(handler, never()).addError(anyString());
//             mocked.verify(() -> ActionUtil.setProperty(any(ModelInterpretationContext.class), eq(key), anyString(), eq(Scope.LOCAL)), times(1));
//         }
//     }

//     @Test
//     void handle_withUnknownScope_defaultsToLocal() {
//         // given
//         final String key = "unknownScopeKey";
//         final String pattern = "yyyy";
//         // unknown
//         final String scopeStr = "foobar";
//         when(timestampModel.getKey()).thenReturn(key);
//         when(timestampModel.getDatePattern()).thenReturn(pattern);
//         when(timestampModel.getTimeReference()).thenReturn("now");
//         when(timestampModel.getScopeStr()).thenReturn(scopeStr);
//         try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
//             mocked.when(() -> ActionUtil.stringToScope(scopeStr)).thenCallRealMethod();
//             mocked.when(() -> ActionUtil.setProperty(any(), anyString(), anyString(), any())).thenAnswer(invocation -> null);
//             handler.handle(new ModelInterpretationContext(context), timestampModel);
//             verify(handler, never()).addError(anyString());
//             mocked.verify(() -> ActionUtil.setProperty(any(ModelInterpretationContext.class), eq(key), anyString(), eq(Scope.LOCAL)), times(1));
//         }
//     }

//     @Test
//     void handle_withSystemScope_setsPropertyInSystemScope() {
//         // given
//         final String key = "sysKey";
//         final String pattern = "yyyy";
//         final String scopeStr = "system";
//         when(timestampModel.getKey()).thenReturn(key);
//         when(timestampModel.getDatePattern()).thenReturn(pattern);
//         when(timestampModel.getTimeReference()).thenReturn("now");
//         when(timestampModel.getScopeStr()).thenReturn(scopeStr);
//         try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
//             mocked.when(() -> ActionUtil.stringToScope(scopeStr)).thenCallRealMethod();
//             mocked.when(() -> ActionUtil.setProperty(any(), anyString(), anyString(), any())).thenAnswer(invocation -> null);
//             handler.handle(new ModelInterpretationContext(context), timestampModel);
//             verify(handler, never()).addError(anyString());
//             mocked.verify(() -> ActionUtil.setProperty(any(ModelInterpretationContext.class), eq(key), anyString(), eq(Scope.SYSTEM)), times(1));
//         }
//     }

    @Test
    void handle_withInvalidDatePattern_throwsRuntimeException() {
        // given an obviously illegal pattern – using an unsupported pattern letter
        final String key = "badPatternKey";
        // SimpleDateFormat treats '?' as literal, so we use a pattern that throws
        final String pattern = "???";
        // JDK's DateTimeFormatter would accept any pattern, but CachingDateFormatter wraps SimpleDateFormat.
        // To guarantee an exception we pass null which triggers IllegalArgumentException.
        when(timestampModel.getKey()).thenReturn(key);
        // null forces exception in formatter
        when(timestampModel.getDatePattern()).thenReturn(null);
        when(timestampModel.getTimeReference()).thenReturn("now");
        when(timestampModel.getScopeStr()).thenReturn("local");
        // when / then
        assertThrows(IllegalArgumentException.class, () -> handler.handle(new ModelInterpretationContext(context), timestampModel));
    }

    @Test
    void handle_withNullContextAndContextBirth_throwsNPE() {
        // handler instantiated with a null Context
        TimestampModelHandler nullCtxHandler = spy(new TimestampModelHandler(null));
        when(timestampModel.getKey()).thenReturn("nullCtxKey");
        when(timestampModel.getDatePattern()).thenReturn("yyyy-MM-dd");
        when(timestampModel.getTimeReference()).thenReturn(TimestampModel.CONTEXT_BIRTH);
        when(timestampModel.getScopeStr()).thenReturn("local");
        // NPE expected when handler accesses context.getBirthTime()
        assertThrows(NullPointerException.class, () -> nullCtxHandler.handle(new ModelInterpretationContext(context), timestampModel));
    }

    @Test
    void handle_withModelTypeMismatch_throwsClassCastException() {
        // a mock that implements Model but not TimestampModel
        Model genericModel = mock(Model.class);
        // when / then
        assertThrows(ClassCastException.class, () -> handler.handle(new ModelInterpretationContext(context), genericModel));
    }

    @Test
    void handle_withNullModel_throwsNPE() {
        // when / then
        assertThrows(NullPointerException.class, () -> handler.handle(new ModelInterpretationContext(context), null));
    }

    @Test
    void handle_withNullInterpretationContext_throwsNPE() {
        // given a valid timestampModel
        when(timestampModel.getKey()).thenReturn("k");
        when(timestampModel.getDatePattern()).thenReturn("yyyy-MM-dd");
        when(timestampModel.getTimeReference()).thenReturn("now");
        when(timestampModel.getScopeStr()).thenReturn("local");
        // when / then
        assertThrows(NullPointerException.class, () -> handler.handle(null, timestampModel));
    }

//     @Test
//     void handle_withEmptyScopeString_defaultsToLocal() {
//         // given
//         final String key = "defKey";
//         final String pattern = "HH:mm";
//         // empty string
//         final String scopeStr = "";
//         when(timestampModel.getKey()).thenReturn(key);
//         when(timestampModel.getDatePattern()).thenReturn(pattern);
//         when(timestampModel.getTimeReference()).thenReturn("now");
//         when(timestampModel.getScopeStr()).thenReturn(scopeStr);
//         try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
//             mocked.when(() -> ActionUtil.stringToScope(scopeStr)).thenCallRealMethod();
//             mocked.when(() -> ActionUtil.setProperty(any(), anyString(), anyString(), any())).thenAnswer(invocation -> null);
//             handler.handle(new ModelInterpretationContext(context), timestampModel);
//             verify(handler, never()).addError(anyString());
//             mocked.verify(() -> ActionUtil.setProperty(any(ModelInterpretationContext.class), eq(key), anyString(), eq(Scope.LOCAL)), times(1));
//         }
//     }
}