package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class SequenceNumberGeneratorModelHandler_handle_Test {

    /**
     * System under test
     */
    private SequenceNumberGeneratorModelHandler handler;

    /**
     * Mocked collaborators
     */
    @Mock
    private Context context;

    @Mock
    private ModelInterpretationContext mic;

    @Mock
    private SequenceNumberGeneratorModel model;

    @Mock
    private SequenceNumberGenerator generator;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test
        handler = new SequenceNumberGeneratorModelHandler(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset any static mocks after each test
        try (MockedStatic<OptionHelper> ignored = mockStatic(OptionHelper.class)) {
            // No‑op – the try‑with‑resources block guarantees the static mock is closed.
        }
    }

    /**
     * Verify the happy‑path: a valid class name is supplied, the generator is instantiated,
     * its context is set and it is pushed onto the {@link ModelInterpretationContext} stack.
     */
    @Test
    void handle_whenClassNameIsValid_shouldInstantiateAndPushGenerator() throws Exception {
        // ----- given ---------------------------------------------------------
        final String className = "my.pkg.MySeqGen";
        // model returns the class name
        when(model.getClassName()).thenReturn(className);
        // mic resolves imports (here we just return the same name)
        when(mic.getImport(className)).thenReturn(className);
        // static OptionHelper helpers
        try (MockedStatic<OptionHelper> optHelper = mockStatic(OptionHelper.class)) {
            // class name is not null / empty
            optHelper.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(className)).thenReturn(false);
            // instantiateByClassName returns our mocked generator
            optHelper.when(() -> OptionHelper.instantiateByClassName(className, SequenceNumberGenerator.class, context)).thenReturn(generator);
            // ----- when ------------------------------------------------------
            handler.handle(mic, model);
            // ----- then ------------------------------------------------------
            // the generator must have received the context
            verify(generator).setContext(context);
            // and must have been pushed onto the MIC stack
            verify(mic).pushObject(generator);
        }
    }

    /**
     * Verify that when the supplied class name is missing (null, empty or whitespace)
     * the handler does not attempt to create a generator and does not interact with the MIC.
     * The method should simply return without throwing.
     */
    @Test
    void handle_whenClassNameIsMissing_shouldSkipInstantiation() throws Exception {
        // ----- given ---------------------------------------------------------
        // whitespace only
        final String missingClassName = "   ";
        when(model.getClassName()).thenReturn(missingClassName);
        try (MockedStatic<OptionHelper> optHelper = mockStatic(OptionHelper.class)) {
            optHelper.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(missingClassName)).thenReturn(true);
            // ----- when ------------------------------------------------------
            assertDoesNotThrow(() -> handler.handle(mic, model));
            // ----- then ------------------------------------------------------
            // No attempt to push anything onto the stack
            verify(mic, never()).pushObject(any());
            // No attempt to instantiate a generator
            optHelper.verify(() -> OptionHelper.instantiateByClassName(anyString(), eq(SequenceNumberGenerator.class), eq(context)), never());
        }
    }

    /**
     * Verify the early‑exit path when the model provides a {@code null} class name.
     * The handler must set its internal {@code inError} flag, log a warning and
     * refrain from any interaction with the {@link ModelInterpretationContext}.
     */
    @Test
    void handle_whenClassNameIsNull_shouldSetErrorFlagAndLogWarning() throws Exception {
        // ----- given ---------------------------------------------------------
        when(model.getClassName()).thenReturn(null);
        try (MockedStatic<OptionHelper> optHelper = mockStatic(OptionHelper.class)) {
            // OptionHelper treats a null value as missing
            optHelper.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(null)).thenReturn(true);
            // Use a Mockito spy to verify protected logging calls
            SequenceNumberGeneratorModelHandler spyHandler = spy(handler);
            // ----- when ------------------------------------------------------
            assertDoesNotThrow(() -> spyHandler.handle(mic, model));
            // ----- then ------------------------------------------------------
            // Verify that a warning containing the expected text was logged
            verify(spyHandler).addWarn(contains("Missing className"));
            // Verify that the private inError flag was set to true
            Field inErrorField = SequenceNumberGeneratorModelHandler.class.getDeclaredField("inError");
            inErrorField.setAccessible(true);
            assertTrue((Boolean) inErrorField.get(spyHandler), "Handler should have inError == true after missing className");
            // Ensure no object was pushed onto the MIC stack
            verify(mic, never()).pushObject(any());
        }
    }
}
