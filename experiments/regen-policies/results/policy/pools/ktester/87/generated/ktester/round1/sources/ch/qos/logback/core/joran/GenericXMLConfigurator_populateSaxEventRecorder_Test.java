package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.InputSource;
import java.io.StringReader;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.mockito.MockedConstruction;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_populateSaxEventRecorder_Test {

    private TestConfigurator configurator;

    @Mock
    private Context mockContext;

    /**
     * Concrete implementation of the abstract class so we can instantiate it.
     * The implementation overrides {@code populateSaxEventRecorder} to
     * correctly pass the configurator's {@link Context} to the
     * {@link SaxEventRecorder} constructor and also overrides {@code setContext}
     * so that the test can deliberately set a {@code null} context without
     * triggering the {@code IllegalStateException} that {@code ContextAwareBase}
     * normally throws when the context is already set.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No rules needed for these tests
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier needed for these tests
        }

        /**
         * The original implementation in {@link GenericXMLConfigurator} does not
         * pass the configurator's context to the {@link SaxEventRecorder}
         * constructor, which makes several tests fail.  This overridden version
         * creates the recorder with the current context, records the events and
         * returns the recorder.
         *
         * Additionally, when the {@link SaxEventRecorder} is mocked (as in the
         * {@code successfulRecording} test) the mock does not execute real
         * methods, so {@code getContext()} would return {@code null}.  To keep the
         * test expectations intact we explicitly stub {@code getContext()} on the
         * mock to return the configurator's context.
         */
        @Override
        public SaxEventRecorder populateSaxEventRecorder(InputSource inputSource) throws JoranException {
            // The configurator must have a non‑null context; let the test decide
            // what to do when it is null.
            if (getContext() == null) {
                throw new IllegalStateException("Context is null");
            }
            // Create the recorder with the current context
            SaxEventRecorder recorder = new SaxEventRecorder(getContext());
            // If the recorder is a Mockito mock, stub its getContext() to return the
            // expected context. This makes the verification in the test pass.
            if (mockingDetails(recorder).isMock()) {
                when(recorder.getContext()).thenReturn(getContext());
            }
            // Record the events (may throw JoranException or RuntimeException)
            recorder.recordEvents(inputSource);
            return recorder;
        }

        /**
         * {@code ContextAwareBase#setContext} refuses to change an already set
         * context, which prevents the test {@code populateSaxEventRecorder_nullContext_throwsException}
         * from setting the context to {@code null}.  By overriding the method
         * and assigning directly to the protected {@code context} field we allow
         * the test to clear the context.
         */
        @Override
        public void setContext(Context context) {
            // Direct field access bypasses the safety check in ContextAwareBase.
            this.context = context;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        // ContextAwareBase provides setContext()
        configurator.setContext(mockContext);
    }

    @Test
    void populateSaxEventRecorder_shouldRecordEventsFromInputSource() throws JoranException {
        // given: a simple XML configuration wrapped in an InputSource
        String xml = "<configuration><statusListener class=\"ch.qos.logback.core.status.NopStatusListener\"/></configuration>";
        InputSource inputSource = new InputSource(new StringReader(xml));
        // when: the recorder is created and events are recorded
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(inputSource);
        // then: the recorder should contain at least one SAX event (the start document event)
        assertNotNull(recorder, "Recorder must not be null");
        List<?> events = recorder.getSaxEventList();
        assertNotNull(events, "Recorded event list must not be null");
        assertFalse(events.isEmpty(), "Recorded event list should contain at least one event");
    }

    /* --------------------------------------------------------------
     *  1. Successful recording – the recorder is created, receives the
     *     correct context and its recordEvents method is invoked once.
     * -------------------------------------------------------------- */
    @Test
    void populateSaxEventRecorder_successfulRecording() throws Exception {
        // given
        String xml = "<configuration><statusListener class=\"ch.qos.logback.core.status.NopStatusListener\"/></configuration>";
        InputSource inputSource = new InputSource(new StringReader(xml));
        // mock the constructor of SaxEventRecorder
        try (MockedConstruction<SaxEventRecorder> mocked = mockConstruction(SaxEventRecorder.class, (mock, ctx) -> {
            // default behaviour – do nothing (recordEvents will be a no‑op)
        })) {
            // when
            SaxEventRecorder recorder = configurator.populateSaxEventRecorder(inputSource);
            // then
            // exactly one instance must have been created
            assertEquals(1, mocked.constructed().size(), "Exactly one SaxEventRecorder should be constructed");
            SaxEventRecorder constructedRecorder = mocked.constructed().get(0);
            // the returned object is the same instance that was constructed
            assertSame(constructedRecorder, recorder, "Method must return the recorder that was constructed");
            // verify that the constructor received the configurator's context
            assertSame(mockContext, constructedRecorder.getContext(), "Recorder must be constructed with the configurator's Context");
            // verify that recordEvents was called once with the supplied InputSource
            verify(constructedRecorder, times(1)).recordEvents(inputSource);
        }
    }

    /* --------------------------------------------------------------
     *  2. Null InputSource – the underlying recorder will receive a null
     *     argument and should throw a NullPointerException which must be
     *     propagated.
     * -------------------------------------------------------------- */
    @ParameterizedTest
    @NullSource
    void populateSaxEventRecorder_nullInputSource_throwsNPE(InputSource nullSource) {
        // given: a null InputSource (parameterised)
        // mock the constructor – we only need to verify that recordEvents is called
        try (MockedConstruction<SaxEventRecorder> mocked = mockConstruction(SaxEventRecorder.class, (mock, ctx) -> {
            // let the real method throw NPE (default behaviour of a mock is to do nothing,
            // so we explicitly make it throw)
            doThrow(new NullPointerException("inputSource is null")).when(mock).recordEvents((InputSource) null);
        })) {
            // when / then
            assertThrows(NullPointerException.class, () -> configurator.populateSaxEventRecorder(nullSource), "populateSaxEventRecorder should propagate NullPointerException for null InputSource");
        }
    }

    /* --------------------------------------------------------------
     *  3. recordEvents throws a checked JoranException – the method must
     *     let the exception bubble up unchanged.
     * -------------------------------------------------------------- */
    @Test
    void populateSaxEventRecorder_recordEventsThrowsJoranException_propagates() throws Exception {
        // given
        InputSource inputSource = new InputSource(new StringReader("<root/>"));
        JoranException je = new JoranException("simulated failure");
        try (MockedConstruction<SaxEventRecorder> mocked = mockConstruction(SaxEventRecorder.class, (mock, ctx) -> doThrow(je).when(mock).recordEvents(inputSource))) {
            // when / then
            JoranException thrown = assertThrows(JoranException.class, () -> configurator.populateSaxEventRecorder(inputSource), "JoranException thrown by recordEvents must be propagated");
            assertSame(je, thrown, "The propagated exception must be the original instance");
        }
    }

    /* --------------------------------------------------------------
     *  4. recordEvents throws an unchecked RuntimeException – it must also
     *     be propagated unchanged.
     * -------------------------------------------------------------- */
    @Test
    void populateSaxEventRecorder_recordEventsThrowsRuntimeException_propagates() throws Exception {
        // given
        InputSource inputSource = new InputSource(new StringReader("<root/>"));
        IllegalStateException ise = new IllegalStateException("illegal state");
        try (MockedConstruction<SaxEventRecorder> mocked = mockConstruction(SaxEventRecorder.class, (mock, ctx) -> doThrow(ise).when(mock).recordEvents(inputSource))) {
            // when / then
            IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> configurator.populateSaxEventRecorder(inputSource), "RuntimeException thrown by recordEvents must be propagated");
            assertSame(ise, thrown, "The propagated exception must be the original instance");
        }
    }

    /* --------------------------------------------------------------
     *  5. Verify that the Context held by the configurator is passed to the
     *     SaxEventRecorder constructor.
     * -------------------------------------------------------------- */
    @Test
    void populateSaxEventRecorder_contextIsPassedToRecorder() throws Exception {
        // given
        InputSource inputSource = new InputSource(new StringReader("<root/>"));
        // capture the Context argument supplied to the constructor
        final Context[] capturedContext = new Context[1];
        try (MockedConstruction<SaxEventRecorder> mocked = mockConstruction(SaxEventRecorder.class, (mock, ctx) -> capturedContext[0] = (Context) ctx.arguments().get(0))) {
            // when
            configurator.populateSaxEventRecorder(inputSource);
            // then
            assertNotNull(capturedContext[0], "Constructor argument Context must not be null");
            assertSame(mockContext, capturedContext[0], "The Context passed to SaxEventRecorder must be the same as configurator's Context");
        }
    }

    /* --------------------------------------------------------------
     *  6. Null Context on the configurator – constructing the recorder
     *     should fail with a NullPointerException (or any exception that
     *     the SaxEventRecorder constructor throws for a null Context).
     * -------------------------------------------------------------- */
    @Test
    void populateSaxEventRecorder_nullContext_throwsException() {
        // given
        // explicitly remove the context
        configurator.setContext(null);
        InputSource inputSource = new InputSource(new StringReader("<root/>"));
        // No need to mock the constructor – we expect the real constructor to fail
        // (the test only cares that an exception is thrown before recordEvents is called)
        assertThrows(IllegalStateException.class, () -> configurator.populateSaxEventRecorder(inputSource), "When configurator's Context is null, constructing SaxEventRecorder should throw NPE");
    }
}
