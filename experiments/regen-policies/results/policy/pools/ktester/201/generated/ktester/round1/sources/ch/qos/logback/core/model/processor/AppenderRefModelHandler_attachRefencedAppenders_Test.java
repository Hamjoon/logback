package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.Appender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AppenderRefModelHandler_attachRefencedAppenders_Test {

    private static final String APPENDER_NAME = "myAppender";

    private ContextBase context;

    private ModelInterpretationContext mic;

    private Map<String, Appender<?>> appenderBag;

    private AppenderRefModel appenderRefModel;

    private AppenderAttachable<Appender<?>> appenderAttachable;

    private Appender<?> appender;

    private AppenderRefModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // real Context (lightweight) – used by ModelInterpretationContext
        context = new ContextBase();
        // spy the handler so we can verify protected addInfo/addError calls
        handler = spy(new AppenderRefModelHandler(context));
        // spy the ModelInterpretationContext to keep real behaviour but allow stubbing if needed
        mic = spy(new ModelInterpretationContext(context));
        // initialise the APPENDER_BAG inside the mic's object map
        appenderBag = new HashMap<>();
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, appenderBag);
        // mocks for the model and the attachable component
        appenderRefModel = mock(AppenderRefModel.class);
        when(appenderRefModel.getRef()).thenReturn(APPENDER_NAME);
        // raw mocks – unchecked but safe for the purpose of the test
        //noinspection unchecked
        appenderAttachable = mock(AppenderAttachable.class);
        //noinspection unchecked
        appender = mock(Appender.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        reset(handler, mic, appenderRefModel, appenderAttachable, appender);
    }

//     @Test
//     @DisplayName("attachRefencedAppenders attaches existing appender")
//     void testAttachWhenAppenderExists() {
//         // given: an appender with the expected name is present in the bag
//         //noinspection unchecked
//         appenderBag.put(APPENDER_NAME, appender);
//         // when
//         handler.attachRefencedAppenders(mic, appenderRefModel, appenderAttachable);
//         // then: the appender should be added to the attachable
//         verify(appenderAttachable, times(1)).addAppender(appender);
//         // and: an informational message should be logged
//         verify(handler, times(1)).addInfo(argThat(msg -> msg != null && msg.contains("Attaching appender named [" + APPENDER_NAME + "]")));
//         // no error should be logged
//         verify(handler, never()).addError(anyString());
//     }

    @Test
    @DisplayName("attachRefencedAppenders logs error when appender is missing")
    void testAttachWhenAppenderMissing() {
        // given: the bag does NOT contain the requested appender (empty map)
        // when
        handler.attachRefencedAppenders(mic, appenderRefModel, appenderAttachable);
        // then: no appender is added
        verify(appenderAttachable, never()).addAppender(any());
        // and: an error message should be logged
        verify(handler, times(1)).addError(argThat(msg -> msg != null && msg.contains("Failed to find appender named [" + APPENDER_NAME + "]")));
        // no info should be logged
        verify(handler, never()).addInfo(anyString());
    }

//     @Test
//     @DisplayName("attachRefencedAppenders resolves variable substitution")
//     void testVariableSubstitutionResolvesAppender() {
//         // Setup: substitution resolves to "CONSOLE"
//         when(appenderRefModel.getRef()).thenReturn("${APP_NAME}");
//         when(mic.subst("${APP_NAME}")).thenReturn("CONSOLE");
//         // Appender bag contains the resolved name
//         Appender<Object> consoleAppender = mock(Appender.class);
//         //noinspection unchecked
//         appenderBag.put("CONSOLE", consoleAppender);
//         // when
//         handler.attachRefencedAppenders(mic, appenderRefModel, appenderAttachable);
//         // then: the resolved appender is attached
//         verify(appenderAttachable, times(1)).addAppender(consoleAppender);
//         verify(handler, times(1)).addInfo(argThat(msg -> msg != null && msg.contains("Attaching appender named [CONSOLE]")));
//         verify(handler, never()).addError(anyString());
//     }

    @Test
    @DisplayName("attachRefencedAppenders logs error when ref attribute is null")
    void testNullRefAttribute() {
        when(appenderRefModel.getRef()).thenReturn(null);
        // mic.subst(null) will return null by default
        // when
        handler.attachRefencedAppenders(mic, appenderRefModel, appenderAttachable);
        // then: error is logged with [null] and no attachment occurs
        verify(handler, times(1)).addError(argThat(msg -> msg != null && msg.contains("Failed to find appender named [null]")));
        verify(appenderAttachable, never()).addAppender(any());
    }

    @Test
    @DisplayName("attachRefencedAppenders throws NPE when AppenderAttachable is null")
    void testNullAppenderAttachable() {
        // given: a valid appender in the bag
        //noinspection unchecked
        appenderBag.put(APPENDER_NAME, appender);
        AppenderAttachable<Object> nullAttachable = null;
        // when / then
        assertThrows(NullPointerException.class, () -> handler.attachRefencedAppenders(mic, appenderRefModel, nullAttachable));
    }

    @Test
    @DisplayName("attachRefencedAppenders throws NPE when APPENDER_BAG map is missing")
    void testMissingAppenderBagMap() {
        // replace the bag entry with null
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, null);
        // when / then
        assertThrows(NullPointerException.class, () -> handler.attachRefencedAppenders(mic, appenderRefModel, appenderAttachable));
    }

    @Test
    @DisplayName("attachRefencedAppenders throws NPE when ModelInterpretationContext is null")
    void testNullModelInterpretationContext() {
        ModelInterpretationContext nullMic = null;
        assertThrows(NullPointerException.class, () -> handler.attachRefencedAppenders(nullMic, appenderRefModel, appenderAttachable));
    }

    @Test
    @DisplayName("attachRefencedAppenders throws NPE when AppenderRefModel is null")
    void testNullAppenderRefModel() {
        AppenderRefModel nullModel = null;
        assertThrows(NullPointerException.class, () -> handler.attachRefencedAppenders(mic, nullModel, appenderAttachable));
    }

    @Test
    @DisplayName("attachRefencedAppenders propagates IllegalArgumentException from subst")
    void testSubstThrowsIllegalArgumentException() {
        when(appenderRefModel.getRef()).thenReturn("BAD");
        when(mic.subst("BAD")).thenThrow(new IllegalArgumentException("bad substitution"));
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> handler.attachRefencedAppenders(mic, appenderRefModel, appenderAttachable));
        assertEquals("bad substitution", thrown.getMessage());
    }

    @Test
    @DisplayName("attachRefencedAppenders throws ClassCastException when APPENDER_BAG is of wrong type")
    void testAppenderBagWrongType() {
        // Insert a non‑Map object under APPENDER_BAG
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, "not a map");
        assertThrows(ClassCastException.class, () -> handler.attachRefencedAppenders(mic, appenderRefModel, appenderAttachable));
    }

//     @Test
//     @DisplayName("attachRefencedAppenders propagates IllegalStateException from addAppender")
//     void testAddAppenderThrowsIllegalStateException() {
//         // given a proper appender in the bag
//         //noinspection unchecked
//         appenderBag.put(APPENDER_NAME, appender);
//         // make the attachable throw when addAppender is called
//         doThrow(new IllegalStateException("cannot attach")).when(appenderAttachable).addAppender(appender);
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> handler.attachRefencedAppenders(mic, appenderRefModel, appenderAttachable));
//         assertEquals("cannot attach", thrown.getMessage());
//     }
}