package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.mockito.ArgumentMatchers.*;
import ch.qos.logback.core.model.Model;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class SiftModelHandler_handle_Test {

    /* --------------------------------------------------------------------- */
    @Mock
    Context // Context required by the handler ctor
    mockContext;

    @Mock
    ModelInterpretationContext // MIC used in every test
    mic;

    @Mock
    SiftingAppenderBase<?> // the object that may sit on the MIC stack
    siftingAppender;

    // the class under test
    SiftModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test method.
        handler = new SiftModelHandler(mockContext);
    }

    /*  Helper that creates a SiftModel whose internal list of
     *  AppenderModel objects has the requested size.
     * --------------------------------------------------------------------- */
//     private SiftModel mockSiftModelWithAppenderCount(int count) {
//         @SuppressWarnings("unchecked")
//         SiftModel siftModel = mock(SiftModel.class);
//         // markAsSkipped() is called – we just let it be a no‑op.
//         doNothing().when(siftModel).markAsSkipped();
//         List<AppenderModel> list;
//         if (count == 0) {
//             list = Collections.emptyList();
//         } else {
//             list = new ArrayList<>(count);
//             for (int i = 0; i < count; i++) {
//                 list.add(mock(AppenderModel.class));
//             }
//         }
//         // The real SiftModel exposes the list via getAppenderModelList()
//         when(siftModel.getAppenderModelList()).thenReturn(list);
//         return siftModel;
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_whenNoAppenderModels_addsErrorAndReturns() throws ModelHandlerException {
//         // GIVEN
//         SiftModel siftModel = mockSiftModelWithAppenderCount(0);
//         when(mic.peekObject()).thenReturn(siftingAppender);
//         // Spy on the handler to capture the addError call.
//         SiftModelHandler spy = spy(handler);
//         // WHEN
//         spy.handle(mic, siftModel);
//         // THEN
//         verify(spy, times(1)).addError("No nested appenders found within the <sift> element in SiftingAppender.");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_whenMultipleAppenderModels_addsErrorAndReturns() throws ModelHandlerException {
//         // GIVEN
//         SiftModel siftModel = mockSiftModelWithAppenderCount(3);
//         when(mic.peekObject()).thenReturn(siftingAppender);
//         SiftModelHandler spy = spy(handler);
//         // WHEN
//         spy.handle(mic, siftModel);
//         // THEN
//         verify(spy, times(1)).addError(startsWith("Only and only one appender can be nested the <sift> element in SiftingAppender."));
//         verifyNoMoreInteractions(siftingAppender);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_whenOneAppenderAndCorrectStackObject_setsAppenderFactory() throws ModelHandlerException {
//         // GIVEN
//         SiftModel siftModel = mockSiftModelWithAppenderCount(1);
//         when(mic.peekObject()).thenReturn(siftingAppender);
//         when(siftingAppender.getDiscriminatorKey()).thenReturn("myKey");
//         // WHEN
//         handler.handle(mic, siftModel);
//         // THEN
//         ArgumentCaptor<AppenderFactoryUsingSiftModel> captor = ArgumentCaptor.forClass(AppenderFactoryUsingSiftModel.class);
//         verify(siftingAppender, times(1)).setAppenderFactory(captor.capture());
//         AppenderFactoryUsingSiftModel factory = captor.getValue();
//         assertNotNull(factory, "Factory must not be null");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_whenOneAppenderAndUnexpectedStackObject_addsError() throws ModelHandlerException {
//         // GIVEN
//         SiftModel siftModel = mockSiftModelWithAppenderCount(1);
//         // not a SiftingAppenderBase
//         Object unexpected = new Object();
//         when(mic.peekObject()).thenReturn(unexpected);
//         SiftModelHandler spy = spy(handler);
//         // WHEN
//         spy.handle(mic, siftModel);
//         // THEN
//         verify(spy, times(1)).addError(startsWith("Unexpected object "));
//     }

    /*  5. Exactly one nested <appender> but peekObject() returns null →
     *     an error is added (null is also unexpected).
     * --------------------------------------------------------------------- */
//     @Test
//     void handle_whenOneAppenderAndNullStackObject_addsError() throws ModelHandlerException {
//         // GIVEN
//         SiftModel siftModel = mockSiftModelWithAppenderCount(1);
//         when(mic.peekObject()).thenReturn(null);
//         SiftModelHandler spy = spy(handler);
//         // WHEN
//         spy.handle(mic, siftModel);
//         // THEN
//         verify(spy, times(1)).addError(startsWith("Unexpected object null"));
//     }

    /*  6. Null model argument → NPE is thrown when the method tries to call
     *     markAsSkipped() on the casted object.
     * --------------------------------------------------------------------- */
    @Test
    void handle_whenModelIsNull_throwsNullPointerException() {
        // GIVEN
        Model nullModel = null;
        when(mic.peekObject()).thenReturn(siftingAppender);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> handler.handle(mic, nullModel), "Calling handle with a null model should throw NPE");
    }

    /*  7. Model of wrong type (not a SiftModel) → ClassCastException is thrown
     * --------------------------------------------------------------------- */
    @Test
    void handle_whenModelIsNotSiftModel_throwsClassCastException() {
        // GIVEN
        Model wrongModel = mock(Model.class);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> handler.handle(mic, wrongModel), "Calling handle with a non‑SiftModel should throw CCE");
    }

    /*  8. Null ModelInterpretationContext → NPE when peekObject() is called.
     * --------------------------------------------------------------------- */
//     @Test
//     void handle_whenMicIsNull_throwsNullPointerException() {
//         // GIVEN
//         SiftModel siftModel = mockSiftModelWithAppenderCount(1);
//         ModelInterpretationContext nullMic = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> handler.handle(nullMic, siftModel), "Calling handle with a null ModelInterpretationContext should throw NPE");
//     }

    /*  9. Parameterized test covering the two error‑only branches (0 and >1)
     * --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index} => appenderCount={0}, expectedPrefix={1}")
//     @CsvSource({ "0, No nested appenders found within the <sift> element in SiftingAppender.", "2, Only and only one appender can be nested the <sift> element in SiftingAppender." })
//     void handle_errorBranches_parameterized(int appenderCount, String expectedMessagePrefix) throws ModelHandlerException {
//         // GIVEN
//         SiftModel siftModel = mockSiftModelWithAppenderCount(appenderCount);
//         when(mic.peekObject()).thenReturn(siftingAppender);
//         SiftModelHandler spy = spy(handler);
//         // WHEN
//         spy.handle(mic, siftModel);
//         // THEN
//         verify(spy, times(1)).addError(startsWith(expectedMessagePrefix));
//     }
}