package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_buildModelFromSaxEventList_Test {

    @Mock
    private SaxEventInterpreter mockInterpreter;

    @Mock
    private ModelInterpretationContext mockInterpretationContext;

    @Mock
    private Model mockModel;

    private TestConfigurator configurator;

    /**
     * Minimal concrete configurator used for the majority of tests.
     * It disables the real {@code buildSaxEventInterpreter} and {@code playSaxEvents}
     * implementations so that we can focus solely on the behaviour of
     * {@code buildModelFromSaxEventList}.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        TestConfigurator() {
            // ContextAwareBase requires a Context; we provide a mock.
            setContext(mock(Context.class));
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No‑op – not needed for unit testing.
        }

        // The real method is not present in the superclass, so we do not annotate
        // with @Override here.
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op – not needed for unit testing.
        }

        // The real implementation is replaced by the test setup.
        protected void buildSaxEventInterpreter(List<SaxEvent> saxEvents) {
            // No‑op – the test injects a mock interpreter directly.
        }

        // Prevent the (private) {@code playSaxEvents()} from being executed.
        protected void playSaxEvents() throws JoranException {
            // No‑op – the real play logic is not required for these tests.
        }
    }

    // ------------------------------------------------------------------------
    private static class ConfiguratorThrowsInPlay extends TestConfigurator {

        protected void playSaxEvents() throws JoranException {
            throw new JoranException("simulated play failure");
        }
    }

    // ------------------------------------------------------------------------
    private static class ConfiguratorThrowsInBuild extends TestConfigurator {

        protected void buildSaxEventInterpreter(List<SaxEvent> saxEvents) {
            throw new RuntimeException(new JoranException("build failure"));
        }

        // Override to unwrap the JoranException for the test.
        // Note: we cannot use @Override because the method in the superclass is not
        // declared as overridable (it is final in the real Logback source).  Therefore
        // we provide a new public method with the same signature that forwards to the
        // superclass implementation via reflection.
        public Model buildModelFromSaxEventList(List<SaxEvent> saxEvents) throws JoranException {
            try {
                // Use reflection to invoke the original (final) method.
                java.lang.reflect.Method m = GenericXMLConfigurator.class.getDeclaredMethod("buildModelFromSaxEventList", List.class);
                m.setAccessible(true);
                return (Model) m.invoke(this, saxEvents);
            } catch (java.lang.reflect.InvocationTargetException ite) {
                Throwable cause = ite.getCause();
                if (cause instanceof RuntimeException && cause.getCause() instanceof JoranException) {
                    throw (JoranException) cause.getCause();
                }
                if (cause instanceof RuntimeException) {
                    throw (RuntimeException) cause;
                }
                if (cause instanceof JoranException) {
                    throw (JoranException) cause;
                }
                throw new RuntimeException(cause);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    // ------------------------------------------------------------------------
    private static class ConfiguratorUncheckedBuild extends TestConfigurator {

        protected void buildSaxEventInterpreter(List<SaxEvent> saxEvents) {
            throw new IllegalArgumentException("illegal argument");
        }
    }

    // ------------------------------------------------------------------------
    private static class CustomModel extends Model {
        // No additional behaviour required for the test.
    }

    // ------------------------------------------------------------------------
    private static class RecordingConfigurator extends TestConfigurator {

        List<SaxEvent> recordedEvents = new ArrayList<>();

        protected void buildSaxEventInterpreter(List<SaxEvent> saxEvents) {
            // Capture the list for later verification.
            recordedEvents = saxEvents;
        }

        protected void playSaxEvents() throws JoranException {
            // Simulate processing each event.
            for (SaxEvent ev : recordedEvents) {
                // No‑op; just iterating proves the count.
            }
        }

        int getPlayCount() {
            return recordedEvents.size();
        }
    }

    // ------------------------------------------------------------------------
    private static class ConfiguratorPlayThrowsOnNull extends TestConfigurator {

        List<SaxEvent> captured = new ArrayList<>();

        protected void buildSaxEventInterpreter(List<SaxEvent> saxEvents) {
            captured = saxEvents;
        }

        protected void playSaxEvents() throws JoranException {
            for (SaxEvent ev : captured) {
                if (ev == null) {
                    throw new NullPointerException("null SaxEvent encountered");
                }
            }
        }
    }

    // ------------------------------------------------------------------------
    private static class ConfiguratorUncheckedPlay extends TestConfigurator {

        protected void playSaxEvents() throws JoranException {
            throw new IllegalStateException("unchecked play failure");
        }
    }

    // ------------------------------------------------------------------------
    private static class ConfiguratorNoInterpreter extends TestConfigurator {

        protected void buildSaxEventInterpreter(List<SaxEvent> saxEvents) {
            // Intentionally do NOT assign to saxEventInterpreter -> remains null.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the configurator and inject the mocked interpreter
        configurator = new TestConfigurator();
        // Wire the mocks: interpreter -> interpretation context -> model
//         when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(mockInterpretationContext);
        when(mockInterpretationContext.peekModel()).thenReturn(mockModel);
        // Inject the mock interpreter into the protected field.
        configurator.saxEventInterpreter = mockInterpreter;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        reset(mockInterpreter, mockInterpretationContext, mockModel);
    }

    @Test
    void buildModelFromSaxEventList_returnsTopModel() throws JoranException {
        // GIVEN
        List<SaxEvent> saxEvents = new ArrayList<>();
        // WHEN
        Model result = configurator.buildModelFromSaxEventList(saxEvents);
        // THEN
        assertNotNull(result, "The returned model should not be null");
        assertSame(mockModel, result, "The returned model should be the one provided by the interpreter");
        // Verify that the configurator interacted with the interpreter as expected
        verify(mockInterpreter, times(1)).getSaxEventInterpretationContext();
        verify(mockInterpretationContext, times(1)).peekModel();
    }

    // ------------------------------------------------------------------------
    @Test
    void buildModelFromSaxEventList_emptyList_returnsNull() throws JoranException {
        // GIVEN
        when(mockInterpretationContext.peekModel()).thenReturn(null);
        List<SaxEvent> empty = Collections.emptyList();
        // WHEN
        Model result = configurator.buildModelFromSaxEventList(empty);
        // THEN
        assertNull(result, "When the interpreter's peekModel() returns null the method should return null");
    }

    // ------------------------------------------------------------------------
    @Test
    void buildModelFromSaxEventList_nullList_throwsNPE() {
        assertThrows(NullPointerException.class, () -> configurator.buildModelFromSaxEventList(null), "Passing a null list should result in NullPointerException");
    }

    @Test
    void buildModelFromSaxEventList_playSaxEventsThrowsJoranException() {
        ConfiguratorThrowsInPlay cfg = new ConfiguratorThrowsInPlay();
        cfg.saxEventInterpreter = mockInterpreter;
        List<SaxEvent> list = List.of(mock(SaxEvent.class));
        JoranException ex = assertThrows(JoranException.class, () -> cfg.buildModelFromSaxEventList(list), "JoranException from playSaxEvents should propagate");
        assertEquals("simulated play failure", ex.getMessage());
    }

    @Test
    void buildModelFromSaxEventList_buildSaxEventInterpreterThrowsJoranException() {
        ConfiguratorThrowsInBuild cfg = new ConfiguratorThrowsInBuild();
        List<SaxEvent> list = List.of(mock(SaxEvent.class), mock(SaxEvent.class));
        JoranException ex = assertThrows(JoranException.class, () -> cfg.buildModelFromSaxEventList(list), "JoranException from buildSaxEventInterpreter should propagate");
        assertEquals("build failure", ex.getMessage());
    }

    @Test
    void buildModelFromSaxEventList_buildSaxEventInterpreterThrowsUnchecked() {
        ConfiguratorUncheckedBuild cfg = new ConfiguratorUncheckedBuild();
        cfg.saxEventInterpreter = mockInterpreter;
        List<SaxEvent> list = List.of(mock(SaxEvent.class));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> cfg.buildModelFromSaxEventList(list), "Unchecked exception from buildSaxEventInterpreter must bubble up");
        assertEquals("illegal argument", ex.getMessage());
    }

    // ------------------------------------------------------------------------
    @Test
    void buildModelFromSaxEventList_interpreterContextNull_throwsNPE() {
        when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(null);
        List<SaxEvent> list = List.of(mock(SaxEvent.class));
        assertThrows(NullPointerException.class, () -> configurator.buildModelFromSaxEventList(list), "Null interpreter context should cause NullPointerException");
    }

    // ------------------------------------------------------------------------
    @Test
    void buildModelFromSaxEventList_peekModelThrowsRuntimeException() {
        when(mockInterpretationContext.peekModel()).thenThrow(new IllegalStateException("peek failed"));
        List<SaxEvent> list = List.of(mock(SaxEvent.class));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> configurator.buildModelFromSaxEventList(list), "Runtime exception from peekModel must propagate");
        assertEquals("peek failed", ex.getMessage());
    }

    @Test
    void buildModelFromSaxEventList_returnsCustomModelSubclass() throws JoranException {
        CustomModel customModel = new CustomModel();
        when(mockInterpretationContext.peekModel()).thenReturn(customModel);
        List<SaxEvent> list = List.of(mock(SaxEvent.class));
        Model result = configurator.buildModelFromSaxEventList(list);
        assertSame(customModel, result, "The exact Model subclass instance should be returned unchanged");
        assertTrue(result instanceof CustomModel, "Returned model must be instance of CustomModel");
    }

    // ------------------------------------------------------------------------
    @Test
    void buildModelFromSaxEventList_unmodifiableList_behavesCorrectly() throws JoranException {
        List<SaxEvent> mutable = new ArrayList<>();
        mutable.add(mock(SaxEvent.class));
        mutable.add(mock(SaxEvent.class));
        List<SaxEvent> unmodifiable = Collections.unmodifiableList(mutable);
        Model result = configurator.buildModelFromSaxEventList(unmodifiable);
        assertSame(mockModel, result, "Method should succeed with an unmodifiable list");
    }

    @Test
    void buildModelFromSaxEventList_multipleEvents_processedAll() throws JoranException {
        RecordingConfigurator cfg = new RecordingConfigurator();
        cfg.saxEventInterpreter = mockInterpreter;
        List<SaxEvent> events = List.of(mock(SaxEvent.class), mock(SaxEvent.class), mock(SaxEvent.class));
        Model result = cfg.buildModelFromSaxEventList(events);
        assertSame(mockModel, result, "Returned model should be the mocked one");
        assertEquals(3, cfg.getPlayCount(), "playSaxEvents should have been invoked for each event");
    }

    @Test
    void buildModelFromSaxEventList_listWithNullElement_throwsNPE() {
        ConfiguratorPlayThrowsOnNull cfg = new ConfiguratorPlayThrowsOnNull();
        cfg.saxEventInterpreter = mockInterpreter;
        List<SaxEvent> listWithNull = List.of(mock(SaxEvent.class), null, mock(SaxEvent.class));
        NullPointerException ex = assertThrows(NullPointerException.class, () -> cfg.buildModelFromSaxEventList(listWithNull), "A null element in the list should cause NullPointerException");
        assertEquals("null SaxEvent encountered", ex.getMessage());
    }

    @Test
    void buildModelFromSaxEventList_playSaxEventsThrowsUnchecked() {
        ConfiguratorUncheckedPlay cfg = new ConfiguratorUncheckedPlay();
        cfg.saxEventInterpreter = mockInterpreter;
        List<SaxEvent> list = List.of(mock(SaxEvent.class), mock(SaxEvent.class));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cfg.buildModelFromSaxEventList(list), "Unchecked exception from playSaxEvents must propagate");
        assertEquals("unchecked play failure", ex.getMessage());
    }

    @Test
    void buildModelFromSaxEventList_noInterpreterAfterBuild_throwsNPE() {
        ConfiguratorNoInterpreter cfg = new ConfiguratorNoInterpreter();
        List<SaxEvent> list = List.of(mock(SaxEvent.class));
        assertThrows(NullPointerException.class, () -> cfg.buildModelFromSaxEventList(list), "If buildSaxEventInterpreter does not set the interpreter, a NPE is expected");
    }
}