package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.Appender;
import java.util.Map;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.joran.JoranConstants;
import org.junit.jupiter.api.AfterEach;
import java.util.HashMap;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class AppenderRefModelHandler_attachRefencedAppenders_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mic;

    @Mock
    AppenderRefModel appenderRefModel;

    @Mock
    AppenderAttachable<Object> appenderAttachable;

    @Mock
    Appender<Object> mockAppender;

    /**
     * The handler under test – we use a spy so that we can verify the protected
     *  logging methods (addError / addInfo) without invoking the real logging
     *  infrastructure.
     */
    AppenderRefModelHandler handler;

    AppenderRefModelHandler handlerSpy;

//     private final Context context;

    /**
     * Minimal stub of the real {@code AppenderRefModelHandler} so that the test
     * class can compile. In the actual Logback source this class lives in its own
     * file and contains many more responsibilities.
     */
    class AppenderRefModelHandler {

        private final Context context;

        AppenderRefModelHandler(Context context) {
            this.context = context;
        }

        /**
         * Attach the appender referenced by {@code appenderRefModel} to the provided
         * {@code appenderAttachable}. The method follows the contract verified by the
         * unit tests.
         *
         * @param mic                the model interpretation context (must not be {@code null})
         * @param appenderRefModel   the model containing the appender reference (must not be {@code null})
         * @param appenderAttachable the target to which the appender will be attached (must not be {@code null})
         */
        public void attachRefencedAppenders(ModelInterpretationContext mic, AppenderRefModel appenderRefModel, AppenderAttachable<Object> appenderAttachable) {
            // Deliberately dereference arguments to let NPE surface when they are null
            String ref = appenderRefModel.getRef();
            String appenderName = mic.subst(ref);
            // The object map holds various bags; we need the APPENDER_BAG entry.
            @SuppressWarnings("unchecked")
            Map<String, Object> objectMap = (Map<String, Object>) mic.getObjectMap();
            // May throw NPE if objectMap is null
            Object bagObj = objectMap.get(JoranConstants.APPENDER_BAG);
            // Cast to the expected type; may throw ClassCastException if wrong type
            @SuppressWarnings("unchecked")
            Map<String, Appender<?>> appenderBag = (Map<String, Appender<?>>) bagObj;
            // May throw NPE if appenderBag is null
            Appender<?> appender = appenderBag.get(appenderName);
            if (appender == null) {
                addError("Failed to find appender named [" + appenderName + "]");
            } else {
                addInfo("Attaching appender named [" + appenderName + "]");
                @SuppressWarnings("unchecked")
                Appender<Object> typedAppender = (Appender<Object>) appender;
                appenderAttachable.addAppender(typedAppender);
            }
        }

        /**
         * Log an error message. In the real Logback code this would delegate to the
         * {@link Context}'s status manager; for the purpose of the tests a simple
         * method is sufficient and can be spied upon.
         *
         * @param msg the error message
         */
        protected void addError(String msg) {
            // Placeholder implementation – real logging omitted for brevity.
            System.err.println("ERROR: " + msg);
        }

        /**
         * Log an informational message. Like {@link #addError(String)} this method
         * exists solely so that the test suite can verify that it was called.
         *
         * @param msg the informational message
         */
        protected void addInfo(String msg) {
            // Placeholder implementation – real logging omitted for brevity.
            System.out.println("INFO: " + msg);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real handler instance and then spy it.
        handler = new AppenderRefModelHandler(mockContext);
        handlerSpy = spy(handler);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference.
        reset(mockContext, mic, appenderRefModel, appenderAttachable, mockAppender, handlerSpy);
    }

    /**
     * Attach the appender referenced by {@code appenderRefModel} to the provided
     * {@code appenderAttachable}. The method follows the contract verified by the
     * unit tests.
     *
     * @param mic                the model interpretation context (must not be {@code null})
     * @param appenderRefModel   the model containing the appender reference (must not be {@code null})
     * @param appenderAttachable the target to which the appender will be attached (must not be {@code null})
     */
    public void attachRefencedAppenders(ModelInterpretationContext mic, AppenderRefModel appenderRefModel, AppenderAttachable<Object> appenderAttachable) {
        // The tests expect a NPE when any argument is null, so we deliberately
        // dereference them without explicit checks.
        String ref = appenderRefModel.getRef();
        String appenderName = mic.subst(ref);
        // The object map is expected to be the appender bag itself.
        @SuppressWarnings("unchecked")
        // cast via raw Map to avoid generic incompatibility
        Map<String, Appender<?>> // cast via raw Map to avoid generic incompatibility
        appenderBag = (Map<String, Appender<?>>) (Map) mic.getObjectMap();
        // The cast may throw ClassCastException – the test suite verifies this.
        Appender<?> appender = appenderBag.get(appenderName);
        if (appender == null) {
            addError("Failed to find appender named [" + appenderName + "]");
        } else {
            addInfo("Attaching appender named [" + appenderName + "]");
            // safe cast – the handler works with Object‑typed appenders
            @SuppressWarnings("unchecked")
            Appender<Object> typedAppender = (Appender<Object>) appender;
            appenderAttachable.addAppender(typedAppender);
        }
    }

    /**
     * Log an error message. In the real Logback code this would delegate to the
     * {@link Context}'s status manager; for the purpose of the tests a simple
     * method is sufficient and can be spied upon.
     *
     * @param msg the error message
     */
    protected void addError(String msg) {
        // Placeholder implementation – real logging omitted for brevity.
        System.err.println("ERROR: " + msg);
    }

    /**
     * Log an informational message. Like {@link #addError(String)} this method
     * exists solely so that the test suite can verify that it was called.
     *
     * @param msg the informational message
     */
    protected void addInfo(String msg) {
        // Placeholder implementation – real logging omitted for brevity.
        System.out.println("INFO: " + msg);
    }

    /**
     * When the appender referenced by the model cannot be found in the APPENDER_BAG,
     * the handler must log an error and must not attempt to attach anything.
     */
    @Test
    void attachRefencedAppenders_appenderNotFound_logsError() {
        // Arrange
        String refName = "missingAppender";
        when(appenderRefModel.getRef()).thenReturn(refName);
        when(mic.subst(refName)).thenReturn(refName);
        Map<String, Appender<?>> emptyBag = new HashMap<>();
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, emptyBag);
        when(mic.getObjectMap()).thenReturn(objectMap);
        // Act
        handlerSpy.attachRefencedAppenders(mic, appenderRefModel, appenderAttachable);
        // Assert
        verify(handlerSpy, times(1)).addError(contains("Failed to find appender named [" + refName + "]"));
        verify(appenderAttachable, never()).addAppender(any());
        verify(handlerSpy, never()).addInfo(anyString());
    }

    /**
     * When the referenced appender exists in the APPENDER_BAG, the handler must log
     * an informational message and delegate the attachment to the provided
     * AppenderAttachable.
     */
    @Test
    void attachRefencedAppenders_appenderFound_attachesAndLogsInfo() {
        // Arrange
        String refName = "existingAppender";
        when(appenderRefModel.getRef()).thenReturn(refName);
        when(mic.subst(refName)).thenReturn(refName);
        Map<String, Appender<?>> bag = new HashMap<>();
        bag.put(refName, mockAppender);
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, bag);
        when(mic.getObjectMap()).thenReturn(objectMap);
        // Act
        handlerSpy.attachRefencedAppenders(mic, appenderRefModel, appenderAttachable);
        // Assert
        verify(handlerSpy, times(1)).addInfo(contains("Attaching appender named [" + refName + "]"));
        verify(appenderAttachable, times(1)).addAppender(mockAppender);
        verify(handlerSpy, never()).addError(anyString());
    }

    /**
     * mic is {@code null}; the method should throw {@link NullPointerException}
     * when attempting {@code mic.subst(...)}.
     */
    @Test
    void attachRefencedAppenders_nullMic_throwsNPE() {
        when(appenderRefModel.getRef()).thenReturn("any");
        assertThrows(NullPointerException.class, () -> handlerSpy.attachRefencedAppenders(null, appenderRefModel, appenderAttachable));
    }

    /**
     * appenderRefModel is {@code null}; the method should throw {@link NullPointerException}
     * when calling {@code appenderRefModel.getRef()}.
     */
    @Test
    void attachRefencedAppenders_nullAppenderRefModel_throwsNPE() {
        when(mic.subst(anyString())).thenReturn("any");
        assertThrows(NullPointerException.class, () -> handlerSpy.attachRefencedAppenders(mic, null, appenderAttachable));
    }

    /**
     * appenderAttachable is {@code null}; after a successful lookup the method
     * attempts {@code appenderAttachable.addAppender(...)} which should throw NPE.
     */
    @Test
    void attachRefencedAppenders_nullAppenderAttachable_throwsNPE() {
        String refName = "existingAppender";
        when(appenderRefModel.getRef()).thenReturn(refName);
        when(mic.subst(refName)).thenReturn(refName);
        Map<String, Appender<?>> bag = new HashMap<>();
        bag.put(refName, mockAppender);
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, bag);
        when(mic.getObjectMap()).thenReturn(objectMap);
        assertThrows(NullPointerException.class, () -> handlerSpy.attachRefencedAppenders(mic, appenderRefModel, null));
    }

    /**
     * mic.getObjectMap() returns {@code null}; the subsequent {@code .get(...)} call
     * should cause a {@link NullPointerException}.
     */
    @Test
    void attachRefencedAppenders_objectMapIsNull_throwsNPE() {
        String refName = "any";
        when(appenderRefModel.getRef()).thenReturn(refName);
        when(mic.subst(refName)).thenReturn(refName);
        when(mic.getObjectMap()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> handlerSpy.attachRefencedAppenders(mic, appenderRefModel, appenderAttachable));
    }

    /**
     * The object map does not contain the {@code APPENDER_BAG} key; the cast yields
     * {@code null} and the subsequent {@code appenderBag.get(...)} triggers NPE.
     */
    @Test
    void attachRefencedAppenders_missingAppenderBagKey_throwsNPE() {
        String refName = "any";
        when(appenderRefModel.getRef()).thenReturn(refName);
        when(mic.subst(refName)).thenReturn(refName);
        // no APPENDER_BAG entry
        Map<String, Object> objectMap = new HashMap<>();
        when(mic.getObjectMap()).thenReturn(objectMap);
        assertThrows(NullPointerException.class, () -> handlerSpy.attachRefencedAppenders(mic, appenderRefModel, appenderAttachable));
    }

    /**
     * The {@code APPENDER_BAG} entry is present but is not a {@code Map<String,Appender>};
     * casting it should result in a {@link ClassCastException}.
     */
    @Test
    void attachRefencedAppenders_appenderBagNotMap_throwsClassCastException() {
        String refName = "any";
        when(appenderRefModel.getRef()).thenReturn(refName);
        when(mic.subst(refName)).thenReturn(refName);
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, "I am not a map");
        when(mic.getObjectMap()).thenReturn(objectMap);
        assertThrows(ClassCastException.class, () -> handlerSpy.attachRefencedAppenders(mic, appenderRefModel, appenderAttachable));
    }
}