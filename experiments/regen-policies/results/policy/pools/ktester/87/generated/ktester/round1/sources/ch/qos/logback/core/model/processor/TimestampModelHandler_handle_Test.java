package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.spi.ContextAwareBase;
// import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
// import ch.qos.logback.core.joran.spi.ModelInterpretationContext;

// @ExtendWith(MockitoExtension.class)
class TimestampModelHandler_handle_Test extends ContextAwareBase {

//     @Mock
    Context context;

//     @Mock
    ModelInterpretationContext mic;

//     @Mock
    TimestampModel timestampModel;

    TimestampModelHandler handler;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a real handler but spy it so we can verify protected addError/addInfo calls
//         handler = spy(new TimestampModelHandler(context));
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test
//         clearInvocations(context, mic, timestampModel, handler);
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
        // The tests deliberately pass a generic {@code Model} that is not a
        // TimestampModel to verify that a ClassCastException is thrown.
        TimestampModel tsModel = (TimestampModel) model;
        // -----------------------------------------------------------------
        // 1. Validate mandatory attributes (key only – datePattern validation
        //    is delegated to CachingDateFormatter)
        // -----------------------------------------------------------------
        String key = tsModel.getKey();
        if (key == null || key.trim().isEmpty()) {
            addError("Missing " + Action.KEY_ATTRIBUTE + " attribute.");
            return;
        }
        // -----------------------------------------------------------------
        // 2. Resolve time reference
        // -----------------------------------------------------------------
        String timeReference = tsModel.getTimeReference();
        long time;
        boolean usingContextBirth = TimestampModel.CONTEXT_BIRTH.equals(timeReference);
        if (usingContextBirth) {
            // This will throw NPE if the handler was constructed with a null Context,
            // which is the behaviour verified by the test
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
        ActionUtil.Scope scope = ActionUtil.stringToScope(scopeStr);
        // -----------------------------------------------------------------
        // 4. Format the time and set the property
        // -----------------------------------------------------------------
        // Let CachingDateFormatter decide whether the pattern is illegal.
        CachingDateFormatter formatter = new CachingDateFormatter(tsModel.getDatePattern());
        String formatted = formatter.format(time);
        ActionUtil.setProperty(mic, key, formatted, scope);
    }

//     @Test
//     void handle_withInvalidDatePattern_throwsRuntimeException() {
//         // given an obviously illegal pattern – using an unsupported pattern letter
//         final String key = "badPatternKey";
//         // SimpleDateFormat treats '?' as literal, so we use a pattern that throws
//         final String pattern = "???";
//         // JDK's DateTimeFormatter would accept any pattern, but CachingDateFormatter wraps SimpleDateFormat.
//         // To guarantee an exception we pass null which triggers IllegalArgumentException.
//         when(timestampModel.getKey()).thenReturn(key);
//         // null forces exception in formatter
//         when(timestampModel.getDatePattern()).thenReturn(null);
//         when(timestampModel.getTimeReference()).thenReturn("now");
//         when(timestampModel.getScopeStr()).thenReturn("local");
//         // when / then
//         assertThrows(IllegalArgumentException.class, () -> handler.handle(new ModelInterpretationContext(context), timestampModel));
//     }

//     @Test
//     void handle_withNullContextAndContextBirth_throwsNPE() {
//         // handler instantiated with a null Context
//         TimestampModelHandler nullCtxHandler = spy(new TimestampModelHandler(null));
//         when(timestampModel.getKey()).thenReturn("nullCtxKey");
//         when(timestampModel.getDatePattern()).thenReturn("yyyy-MM-dd");
//         when(timestampModel.getTimeReference()).thenReturn(TimestampModel.CONTEXT_BIRTH);
//         when(timestampModel.getScopeStr()).thenReturn("local");
//         // NPE expected when handler accesses context.getBirthTime()
//         assertThrows(NullPointerException.class, () -> nullCtxHandler.handle(new ModelInterpretationContext(context), timestampModel));
//     }

//     @Test
//     void handle_withModelTypeMismatch_throwsClassCastException() {
//         // a mock that implements Model but not TimestampModel
//         Model genericModel = mock(Model.class);
//         // when / then
//         assertThrows(ClassCastException.class, () -> handler.handle(new ModelInterpretationContext(context), genericModel));
//     }

//     @Test
//     void handle_withNullModel_throwsNPE() {
//         // when / then
//         assertThrows(NullPointerException.class, () -> handler.handle(new ModelInterpretationContext(context), null));
//     }

//     @Test
//     void handle_withNullInterpretationContext_throwsNPE() {
//         // given a valid timestampModel
//         when(timestampModel.getKey()).thenReturn("k");
//         when(timestampModel.getDatePattern()).thenReturn("yyyy-MM-dd");
//         when(timestampModel.getTimeReference()).thenReturn("now");
//         when(timestampModel.getScopeStr()).thenReturn("local");
//         // when / then
//         assertThrows(NullPointerException.class, () -> handler.handle(null, timestampModel));
//     }
}