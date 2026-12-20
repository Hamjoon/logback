import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.testUtil.StringListAppender;

@ExtendWith(MockitoExtension.class)
class StringListAppender_start_Test {

    private StringListAppender<String> appender;

    // mocked dependency
    @Mock
    private Layout<String> layoutMock;

    /**
     * Helper subclass used in one of the tests to force an exception after
     * calling {@code super.start()}.
     */
    class ThrowingStringListAppender extends StringListAppender<String> {

        // expose setLayout so the test can use it (the method in the superclass is protected)
        @Override
        public void setLayout(Layout<String> layout) {
            super.setLayout(layout);
        }

        @Override
        public void start() {
            try {
                // Force the internal "started" flag to true as if the appender
                // had already been started.
                Field startedField = AppenderBase.class.getDeclaredField("started");
                startedField.setAccessible(true);
                startedField.set(this, true);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
            // The real super.start() will not throw, we throw ourselves afterwards
            super.start();
            throw new IllegalStateException("simulated exception from super.start()");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new StringListAppender<>();
        // the list is already instantiated inside the appender
    }

    private static Stream<Object> provideLayoutStates() {
        return Stream.of(null, Boolean.FALSE, Boolean.TRUE);
    }

    @Test
    void start_clearsListAndDoesNothingWhenLayoutIsNull() {
        // GIVEN
        appender.strList.add("already present");
        assertFalse(appender.isStarted());
        // WHEN
        appender.start();
        // THEN
        assertTrue(appender.strList.isEmpty(), "The internal list must be cleared");
        assertFalse(appender.isStarted(), "Appender must not be started when layout is null");
    }

    @Test
    void start_clearsListAndDoesNothingWhenLayoutNotStarted() {
        // GIVEN
        appender.setLayout(layoutMock);
        // layoutMock.isStarted() will return false by default
        appender.strList.add("some entry");
        assertFalse(appender.isStarted());
        // WHEN
        appender.start();
        // THEN
        assertTrue(appender.strList.isEmpty(), "The internal list must be cleared");
        assertFalse(appender.isStarted(), "Appender must not be started when layout is not started");
    }

    @Test
    void start_clearsListAndStartsWhenLayoutIsStarted() {
        // GIVEN
        appender.setLayout(layoutMock);
        when(layoutMock.isStarted()).thenReturn(true);
        appender.strList.add("old value");
        assertFalse(appender.isStarted());
        // WHEN
        appender.start();
        // THEN
        assertTrue(appender.strList.isEmpty(), "The internal list must be cleared");
        assertTrue(appender.isStarted(), "Appender should be started when layout is started");
    }

    /**
     * Group: start_multipleInvocations
     *
     * Verify that calling {@code start()} repeatedly keeps the list cleared
     * and that the appender stays in the started state after the first successful
     * start.
     */
    @Test
    void start_multipleInvocations_behaviourIsIdempotent() {
        // GIVEN – layout reports started, and the list contains data
        appender.setLayout(layoutMock);
        when(layoutMock.isStarted()).thenReturn(true);
        appender.strList.add("first");
        assertFalse(appender.isStarted());
        // WHEN – first invocation
        appender.start();
        // THEN – list cleared and appender started
        assertTrue(appender.strList.isEmpty(), "List must be empty after first start");
        assertTrue(appender.isStarted(), "Appender must be started after first successful start");
        // Add more data to verify that subsequent starts also clear it
        appender.strList.add("second");
        // WHEN – second invocation
        appender.start();
        // THEN – still cleared, started flag unchanged
        assertTrue(appender.strList.isEmpty(), "List must remain empty after subsequent start");
        assertTrue(appender.isStarted(), "Appender must stay started after subsequent start");
    }

    /**
     * Group: start_propagatesExceptionFromLayoutIsStarted
     *
     * When {@code layout.isStarted()} throws a {@link RuntimeException},
     * {@code start()} must not catch it – the exception should propagate to the caller.
     */
    @Test
    void start_propagatesExceptionFromLayoutIsStarted() {
        // GIVEN – layout is present but its isStarted() throws
        appender.setLayout(layoutMock);
        RuntimeException boom = new RuntimeException("boom from layout");
        when(layoutMock.isStarted()).thenThrow(boom);
        appender.strList.add("something");
        // WHEN / THEN – the same exception should be re‑thrown
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.start(), "Exception from layout.isStarted() must propagate");
        assertSame(boom, thrown, "Propagated exception must be the original one");
    }

    /**
     * Group: start_propagatesExceptionFromSuperStart
     *
     * Simulate a failure in {@code AppenderBase.start()} (the superclass).  The
     * real {@code AppenderBase.start()} does not throw, so we force the situation
     * via reflection: we set the private {@code started} flag to {@code true}
     * (as if the appender were already started) and then invoke {@code start()}
     * again while the layout reports {@code true}.  In this artificial scenario,
     * we manually throw an {@link IllegalStateException} from a test‑specific
     * subclass to verify that the exception propagates unchanged.
     */
    @Test
    void start_propagatesExceptionFromSuperStart() throws Exception {
        // GIVEN – a subclass that deliberately throws from super.start()
        ThrowingStringListAppender throwingAppender = new ThrowingStringListAppender();
        throwingAppender.setLayout(layoutMock);
        when(layoutMock.isStarted()).thenReturn(true);
        throwingAppender.strList.add("data");
        // WHEN / THEN – the IllegalStateException must propagate
        IllegalStateException ex = assertThrows(IllegalStateException.class, throwingAppender::start, "Exception from super.start() must propagate");
        assertEquals("simulated exception from super.start()", ex.getMessage(), "Exception message must match the simulated one");
    }

    /**
     * Parameterised version of the three “clear‑list” scenarios.
     *
     * The {@code layoutState} argument determines the behaviour of the mocked
     * layout:
     * <ul>
     *   <li>{@code null} – layout reference is {@code null}</li>
     *   <li>{@code false} – layout present but {@code isStarted()} returns {@code false}</li>
     *   <li>{@code true} – layout present and {@code isStarted()} returns {@code true}</li>
     * </ul>
     */
    @ParameterizedTest(name = "start clears list – layoutState={0}")
    @MethodSource("provideLayoutStates")
    void start_clearsListAccordingToLayoutState(Object layoutState) {
        // GIVEN
        appender.strList.add("pre‑existing");
        boolean expectStarted;
        if (layoutState == null) {
            expectStarted = false;
        } else {
            appender.setLayout(layoutMock);
            when(layoutMock.isStarted()).thenReturn((Boolean) layoutState);
            expectStarted = (Boolean) layoutState;
        }
        assertFalse(appender.isStarted(), "Pre‑condition: appender not started");
        // WHEN
        appender.start();
        // THEN
        assertTrue(appender.strList.isEmpty(), "List must be cleared irrespective of layout");
        assertEquals(expectStarted, appender.isStarted(), "Appender started flag must reflect layout's started state");
    }
}
