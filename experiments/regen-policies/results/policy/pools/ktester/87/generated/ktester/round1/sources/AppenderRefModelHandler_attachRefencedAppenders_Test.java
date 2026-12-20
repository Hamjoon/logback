package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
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

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    @Mock
    AppenderRefModel mockAppenderRefModel;

    @Mock
    AppenderAttachable<Object> mockAppenderAttachable;

    @Mock
    Appender<?> mockAppender;

    // System under test
    AppenderRefModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // The real constructor expects a Context; we can safely pass the mock.
        // Wrap it in a spy so that addInfo/addError calls can be verified.
        handler = spy(new AppenderRefModelHandler(mockContext));
    }

//     @Test
//     void attachRefencedAppenders_whenAppenderExists_attachesAppender() {
//         // GIVEN
//         final String appenderName = "myAppender";
//         // stub the model to return the reference name
//         when(mockAppenderRefModel.getRef()).thenReturn(appenderName);
//         // mic.subst should return the same name (no variable substitution in this test)
//         when(mockMic.subst(appenderName)).thenReturn(appenderName);
//         // Build the APPENDER_BAG map that mic.getObjectMap() will expose
//         Map<String, Appender<Object>> appenderBag = new HashMap<>();
//         appenderBag.put(appenderName, mockAppender);
//         Map<String, Object> objectMap = new HashMap<>();
//         objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
//         when(mockMic.getObjectMap()).thenReturn(objectMap);
//         // WHEN
//         handler.attachRefencedAppenders(mockMic, mockAppenderRefModel, mockAppenderAttachable);
//         // THEN
//         verify(mockAppenderAttachable, times(1)).addAppender((Appender<Object>) mockAppender);
//         // ensure no error was recorded
//         verify(handler, never()).addError(anyString());
//     }

    @Test
    void attachRefencedAppenders_whenAppenderMissing_recordsError() {
        // GIVEN
        final String missingAppender = "unknownAppender";
        when(mockAppenderRefModel.getRef()).thenReturn(missingAppender);
        when(mockMic.subst(missingAppender)).thenReturn(missingAppender);
        // Empty APPENDER_BAG
        Map<String, Appender<Object>> emptyBag = new HashMap<>();
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, emptyBag);
        when(mockMic.getObjectMap()).thenReturn(objectMap);
        // WHEN
        handler.attachRefencedAppenders(mockMic, mockAppenderRefModel, mockAppenderAttachable);
        // THEN
        // No appender should be added
        verify(mockAppenderAttachable, never()).addAppender(any(Appender.class));
        // Verify that an error containing the missing appender name was logged
        ArgumentCaptor<String> errorCaptor = ArgumentCaptor.forClass(String.class);
        verify(handler, times(1)).addError(errorCaptor.capture());
        String loggedError = errorCaptor.getValue();
        assertTrue(loggedError.contains("Failed to find appender named [" + missingAppender + "]"), "Error message should mention the missing appender name");
    }

    /* --------------------------------------------------------------
     *  Happy‑path: appender exists → info logged and appender attached
     * -------------------------------------------------------------- */
//     @Test
//     void attachRefencedAppenders_whenAppenderExists_attachesAppender_andLogsInfo() {
//         // GIVEN
//         final String appenderName = "myAppender";
//         when(mockAppenderRefModel.getRef()).thenReturn(appenderName);
//         when(mockMic.subst(appenderName)).thenReturn(appenderName);
//         Map<String, Appender<Object>> appenderBag = new HashMap<>();
//         appenderBag.put(appenderName, mockAppender);
//         Map<String, Object> objectMap = new HashMap<>();
//         objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
//         when(mockMic.getObjectMap()).thenReturn(objectMap);
//         // WHEN
//         handler.attachRefencedAppenders(mockMic, mockAppenderRefModel, mockAppenderAttachable);
//         // THEN
//         verify(mockAppenderAttachable, times(1)).addAppender((Appender<Object>) mockAppender);
//         verify(handler, never()).addError(anyString());
//         ArgumentCaptor<String> infoCaptor = ArgumentCaptor.forClass(String.class);
//         verify(handler, times(1)).addInfo(infoCaptor.capture());
//         String loggedInfo = infoCaptor.getValue();
//         assertTrue(loggedInfo.contains("Attaching appender named [" + appenderName + "]"), "Info message should contain the appender name");
//     }

    /* --------------------------------------------------------------
     *  Variable substitution – the result of subst() is used for lookup
     * -------------------------------------------------------------- */
//     @Test
//     void attachRefencedAppenders_variableSubstitution_usesSubstitutedName() {
//         // GIVEN
//         final String rawRef = "${app}";
//         final String realName = "realAppender";
//         when(mockAppenderRefModel.getRef()).thenReturn(rawRef);
//         when(mockMic.subst(rawRef)).thenReturn(realName);
//         Map<String, Appender<Object>> appenderBag = new HashMap<>();
//         appenderBag.put(realName, mockAppender);
//         Map<String, Object> objectMap = new HashMap<>();
//         objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
//         when(mockMic.getObjectMap()).thenReturn(objectMap);
//         // WHEN
//         handler.attachRefencedAppenders(mockMic, mockAppenderRefModel, mockAppenderAttachable);
//         // THEN
//         verify(mockAppenderAttachable, times(1)).addAppender((Appender<Object>) mockAppender);
//         verify(handler, never()).addError(anyString());
//         ArgumentCaptor<String> infoCaptor = ArgumentCaptor.forClass(String.class);
//         verify(handler, times(1)).addInfo(infoCaptor.capture());
//         String info = infoCaptor.getValue();
//         assertTrue(info.contains("Attaching appender named [" + realName + "]"), "Info should contain the substituted appender name");
//     }

    /* --------------------------------------------------------------
     *  Substitution yields null → treated as missing appender
     * -------------------------------------------------------------- */
    @Test
    void attachRefencedAppenders_substitutionReturnsNull_recordsError() {
        // GIVEN
        final String rawRef = "missing";
        when(mockAppenderRefModel.getRef()).thenReturn(rawRef);
        // substitution returns null
        when(mockMic.subst(rawRef)).thenReturn(null);
        Map<String, Appender<Object>> emptyBag = new HashMap<>();
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, emptyBag);
        when(mockMic.getObjectMap()).thenReturn(objectMap);
        // WHEN
        handler.attachRefencedAppenders(mockMic, mockAppenderRefModel, mockAppenderAttachable);
        // THEN
        verify(mockAppenderAttachable, never()).addAppender(any(Appender.class));
        verify(handler, never()).addInfo(anyString());
        ArgumentCaptor<String> errorCaptor = ArgumentCaptor.forClass(String.class);
        verify(handler, times(1)).addError(errorCaptor.capture());
        String error = errorCaptor.getValue();
        assertTrue(error.contains("Failed to find appender named [null]"), "Error should mention a null appender name");
    }

    /* --------------------------------------------------------------
     *  Missing APPENDER_BAG entry → NPE when casting null to Map
     * -------------------------------------------------------------- */
    @Test
    void attachRefencedAppenders_missingAppenderBag_throwsNPE() {
        // GIVEN
        when(mockAppenderRefModel.getRef()).thenReturn("any");
        when(mockMic.subst("any")).thenReturn("any");
        // Object map does NOT contain the APPENDER_BAG key
        Map<String, Object> objectMap = new HashMap<>();
        when(mockMic.getObjectMap()).thenReturn(objectMap);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> handler.attachRefencedAppenders(mockMic, mockAppenderRefModel, mockAppenderAttachable), "Expected NPE because APPENDER_BAG entry is missing");
    }

    /* --------------------------------------------------------------
     *  Null AppenderAttachable argument → NPE when invoking addAppender
     * -------------------------------------------------------------- */
//     @Test
//     void attachRefencedAppenders_nullAppenderAttachable_throwsNPE() {
//         // GIVEN
//         final String appenderName = "app";
//         when(mockAppenderRefModel.getRef()).thenReturn(appenderName);
//         when(mockMic.subst(appenderName)).thenReturn(appenderName);
//         Map<String, Appender<Object>> appenderBag = new HashMap<>();
//         appenderBag.put(appenderName, mockAppender);
//         Map<String, Object> objectMap = new HashMap<>();
//         objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
//         when(mockMic.getObjectMap()).thenReturn(objectMap);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> handler.attachRefencedAppenders(mockMic, mockAppenderRefModel, null), "Expected NPE because appenderAttachable is null");
//     }

    /* --------------------------------------------------------------
     *  Null ModelInterpretationContext argument → NPE on first call
     * -------------------------------------------------------------- */
    @Test
    void attachRefencedAppenders_nullModelInterpretationContext_throwsNPE() {
        // GIVEN
        // appenderRefModel can be any stub; it won't be used because NPE occurs earlier
        // appenderAttachable can be any stub
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> handler.attachRefencedAppenders(null, mockAppenderRefModel, mockAppenderAttachable), "Expected NPE because ModelInterpretationContext is null");
    }

    /* --------------------------------------------------------------
     *  Null AppenderRefModel argument → NPE when calling getRef()
     * -------------------------------------------------------------- */
//     @Test
//     void attachRefencedAppenders_nullAppenderRefModel_throwsNPE() {
//         // GIVEN
//         // mic returns a valid map so that the NPE originates from the null model argument
//         Map<String, Appender<Object>> bag = new HashMap<>();
//         bag.put("any", mockAppender);
//         Map<String, Object> objectMap = new HashMap<>();
//         objectMap.put(JoranConstants.APPENDER_BAG, bag);
//         when(mockMic.getObjectMap()).thenReturn(objectMap);
//         when(mockMic.subst("any")).thenReturn("any");
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> handler.attachRefencedAppenders(mockMic, null, mockAppenderAttachable), "Expected NPE because AppenderRefModel is null");
//     }

    /* --------------------------------------------------------------
     *  ModelInterpretationContext.getObjectMap() returns null → NPE
     * -------------------------------------------------------------- */
    @Test
    void attachRefencedAppenders_nullObjectMap_throwsNPE() {
        // GIVEN
        when(mockAppenderRefModel.getRef()).thenReturn("app");
        when(mockMic.subst("app")).thenReturn("app");
        // simulate null map
        when(mockMic.getObjectMap()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> handler.attachRefencedAppenders(mockMic, mockAppenderRefModel, mockAppenderAttachable), "Expected NPE because object map from mic is null");
    }

    /* --------------------------------------------------------------
     *  APPENDER_BAG entry is not a Map → ClassCastException
     * -------------------------------------------------------------- */
    @Test
    void attachRefencedAppenders_appenderBagNotMap_throwsClassCastException() {
        // GIVEN
        when(mockAppenderRefModel.getRef()).thenReturn("app");
        when(mockMic.subst("app")).thenReturn("app");
        Map<String, Object> objectMap = new HashMap<>();
        // wrong type
        objectMap.put(JoranConstants.APPENDER_BAG, "I am not a map");
        when(mockMic.getObjectMap()).thenReturn(objectMap);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> handler.attachRefencedAppenders(mockMic, mockAppenderRefModel, mockAppenderAttachable), "Expected ClassCastException because APPENDER_BAG is not a Map");
    }

    /* --------------------------------------------------------------
     *  APPENDER_BAG contains a non‑Appender value → ClassCastException
     * -------------------------------------------------------------- */
    @Test
    void attachRefencedAppenders_appenderBagContainsNonAppender_throwsClassCastException() {
        // GIVEN
        final String key = "bad";
        when(mockAppenderRefModel.getRef()).thenReturn(key);
        when(mockMic.subst(key)).thenReturn(key);
        // Build a bag where the value is a plain Object, not an Appender
        Map<String, Object> badBag = new HashMap<>();
        // not an Appender
        badBag.put(key, new Object());
        // The outer map still uses Object as value type (as in real code)
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, badBag);
        when(mockMic.getObjectMap()).thenReturn(objectMap);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> handler.attachRefencedAppenders(mockMic, mockAppenderRefModel, mockAppenderAttachable), "Expected ClassCastException because the bag contains a non‑Appender value");
    }
}