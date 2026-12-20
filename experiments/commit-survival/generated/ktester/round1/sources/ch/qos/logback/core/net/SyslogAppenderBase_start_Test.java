package ch.qos.logback.core.net;

import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.util.function.Supplier;
import java.util.stream.Stream;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.AppenderBase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link SyslogAppenderBase#start()} behaviour.
 */
@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_start_Test {

    // --------------------------------------------------------------------- //
    @Mock
    Layout<String> mockLayout;

    @Mock
    SyslogOutputStream mockOutputStream;

    TestableSyslogAppenderBase<String> appender;

    /**
     * Upper bound for {@code maxMessageSize}.
     */
    protected static final int MAX_MESSAGE_SIZE_LIMIT = 65_000;

    /**
     * A concrete subclass of {@link SyslogAppenderBase} that allows the test to
     * inject a {@link Layout} and a {@link SyslogOutputStream} via {@code Supplier}s.
     */
    private static class TestableSyslogAppenderBase<E> extends SyslogAppenderBase<E> {

        private Supplier<SyslogOutputStream> outputStreamSupplier;
        private Supplier<Layout<E>> layoutSupplier;

        void setOutputStreamSupplier(Supplier<SyslogOutputStream> supplier) {
            this.outputStreamSupplier = supplier;
        }

        void setLayoutSupplier(Supplier<Layout<E>> supplier) {
            this.layoutSupplier = supplier;
        }

        @Override
        public Layout<E> buildLayout() {
            return layoutSupplier != null ? layoutSupplier.get() : null;
        }

        /**
         * Calls the supplied {@code Supplier}.  Because {@code Supplier#get()}
         * cannot throw checked exceptions, the test code wraps any
         * {@link UnknownHostException} or {@link SocketException} in a
         * {@link RuntimeException}.  This method unwraps those exceptions and
         * re‑throws them so that the original {@code start()} logic sees the
         * expected checked exception types.
         */
        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            try {
                return outputStreamSupplier.get();
            } catch (RuntimeException e) {
                Throwable cause = e.getCause();
                if (cause instanceof UnknownHostException) {
                    throw (UnknownHostException) cause;
                }
                if (cause instanceof SocketException) {
                    throw (SocketException) cause;
                }
                throw e;
            }
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // not needed for the start() tests
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestableSyslogAppenderBase<>();
        // By default the appender will use the supplied mocks
        appender.setLayoutSupplier(() -> mockLayout);
        appender.setOutputStreamSupplier(() -> mockOutputStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped between tests to avoid side‑effects
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Convenience to convert a charset name (or {@code null}) to a {@link Charset}.
     */
    private static Charset toCharset(String name) {
        return name == null ? null : Charset.forName(name);
    }

    // --------------------------------------------------------------------- //
    static Stream<Arguments> facilityValidationProvider() {
        return Stream.of(
                // missing facility -> error, not started
                Arguments.of(null, "UTF-8", 0, true, false),
                // valid facility -> no error, started
                Arguments.of("LOCAL0", "UTF-8", 0, false, true));
    }

    static Stream<Arguments> charsetDefaultingProvider() {
        return Stream.of(
                // No charset supplied -> defaulted
                Arguments.of("LOCAL0", null, 0, 8192, true, true),
                // Explicit charset supplied -> kept
                Arguments.of("LOCAL0", "UTF-16", 0, 8192, false, true));
    }

    static Stream<Arguments> maxMessageSizeDefaultingProvider() {
        return Stream.of(
                // system buffer smaller than limit
                Arguments.of("LOCAL0", "UTF-8", 0, 5_000, 5_000, "Defaulting maxMessageSize to [5000]"),
                // system buffer larger than limit -> capped at 65000
                Arguments.of("LOCAL0", "UTF-8", 0, 70_000, 65_000, "Defaulting maxMessageSize to [65000]"));
    }

    static Stream<Arguments> layoutAutoCreationProvider() {
        Layout<String> customLayout = mock(Layout.class);
        return Stream.of(
                // No layout set -> buildLayout() should be invoked
                Arguments.of("LOCAL0", "UTF-8", 0, customLayout, true, true),
                // Layout already set -> buildLayout() must NOT be called
                Arguments.of("LOCAL0", "UTF-8", 0, customLayout, false, false));
    }

    // --------------------------------------------------------------------- //
    @Test
    void startFailsWhenFacilityIsMissing() throws UnknownHostException, SocketException {
        // Facility is mandatory – we deliberately do NOT set it.
        when(mockOutputStream.getSendBufferSize()).thenReturn(1024);
        appender.start();
        // The appender must not be started because of the missing facility.
        assertFalse(appender.isStarted(), "Appender should not start when facility is null");
    }

    @Test
    void startAssignsDefaultCharsetWhenNoneProvided() throws UnknownHostException, SocketException {
        // valid facility
        appender.setFacility("USER");
        // charset left as null on purpose
        when(mockOutputStream.getSendBufferSize()).thenReturn(1024);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should start when all required fields are present");
        assertEquals(Charset.defaultCharset(), appender.getCharset(),
                "Charset should be defaulted to Charset.defaultCharset() when not set");
    }

    @Test
    void startDefaultsMaxMessageSizeWhenZero() throws UnknownHostException, SocketException {
        appender.setFacility("USER");
        // trigger defaulting logic
        appender.setMaxMessageSize(0);
        // less than limit
        when(mockOutputStream.getSendBufferSize()).thenReturn(45_000);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should start after defaulting maxMessageSize");
        assertEquals(45_000, appender.getMaxMessageSize(),
                "maxMessageSize should be set to the system datagram size when it was 0");
    }

    @Test
    void startKeepsUserMaxMessageSizeWhenLargerThanSystemBuffer() throws UnknownHostException, SocketException {
        appender.setFacility("USER");
        // larger than what the system will report
        appender.setMaxMessageSize(60_000);
        when(mockOutputStream.getSendBufferSize()).thenReturn(50_000);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should start even if maxMessageSize > system buffer");
        assertEquals(60_000, appender.getMaxMessageSize(),
                "maxMessageSize must remain the user‑provided value");
    }

    @Test
    void startBuildsLayoutWhenNoneIsConfigured() throws UnknownHostException, SocketException {
        appender.setFacility("USER");
        // Force the layout field to be null
        appender.setLayout(null);
        // Supply a layout via the supplier so we can verify it is used
        Layout<String> suppliedLayout = mock(Layout.class);
        appender.setLayoutSupplier(() -> suppliedLayout);
        when(mockOutputStream.getSendBufferSize()).thenReturn(1024);
        // Spy on the appender to verify that buildLayout() is invoked
        TestableSyslogAppenderBase<String> spyAppender = spy(appender);
        spyAppender.start();
        verify(spyAppender, times(1)).buildLayout();
        assertSame(suppliedLayout, spyAppender.getLayout(),
                "Layout should be set to the one returned by buildLayout()");
        assertTrue(spyAppender.isStarted(), "Appender should start after building the layout");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] facility={0}, charset={1}, maxMessageSize={2}")
    @MethodSource("facilityValidationProvider")
    void facilityValidation(String facility, String charsetName, int maxMessageSize,
                            boolean expectError, boolean expectStarted) throws Exception {
        TestableSyslogAppenderBase<String> spy = spy(appender);
        when(mockOutputStream.getSendBufferSize()).thenReturn(1024);
        if (facility != null) {
            spy.setFacility(facility);
        }
        Charset charset = toCharset(charsetName);
        if (charset != null) {
            spy.setCharset(charset);
        }
        spy.setMaxMessageSize(maxMessageSize);
        spy.start();
        if (expectError) {
            verify(spy, times(1)).addError("The Facility option is mandatory");
        } else {
            verify(spy, never()).addError("The Facility option is mandatory");
        }
        assertEquals(expectStarted, spy.isStarted(),
                "Appender started flag does not match expectation");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] charset={1}")
    @MethodSource("charsetDefaultingProvider")
    void charsetDefaulting(String facility, String charsetName, int maxMessageSize,
                           int mockSendBufferSize, boolean expectDefaulted,
                           boolean expectStarted) throws Exception {
        TestableSyslogAppenderBase<String> spy = spy(appender);
        when(mockOutputStream.getSendBufferSize()).thenReturn(mockSendBufferSize);
        spy.setFacility(facility);
        Charset charset = toCharset(charsetName);
        if (charset != null) {
            spy.setCharset(charset);
        }
        spy.setMaxMessageSize(maxMessageSize);
        spy.start();
        if (expectDefaulted) {
            assertEquals(Charset.defaultCharset(), spy.getCharset(),
                    "Charset should be defaulted when none is supplied");
        } else {
            assertEquals(charset, spy.getCharset(),
                    "Provided charset must be retained");
        }
        assertTrue(spy.isStarted(), "Appender should start when charset handling is correct");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] sysBuf={3}")
    @MethodSource("maxMessageSizeDefaultingProvider")
    void maxMessageSizeDefaulting(String facility, String charsetName, int maxMessageSize,
                                 int mockSendBufferSize, int expectedMaxMessageSize,
                                 String expectedInfoFragment) throws Exception {
        TestableSyslogAppenderBase<String> spy = spy(appender);
        when(mockOutputStream.getSendBufferSize()).thenReturn(mockSendBufferSize);
        spy.setFacility(facility);
        Charset charset = toCharset(charsetName);
        if (charset != null) {
            spy.setCharset(charset);
        }
        // zero triggers defaulting
        spy.setMaxMessageSize(maxMessageSize);
        spy.start();
        assertEquals(expectedMaxMessageSize, spy.getMaxMessageSize(),
                "maxMessageSize should be defaulted correctly");
        verify(spy, times(1)).addInfo(argThat(msg -> msg.contains(expectedInfoFragment)));
        assertTrue(spy.isStarted(), "Appender should start after defaulting maxMessageSize");
    }

    // --------------------------------------------------------------------- //
    @Test
    void maxMessageSizeLargerThanSystemBuffer() throws Exception {
        TestableSyslogAppenderBase<String> spy = spy(appender);
        when(mockOutputStream.getSendBufferSize()).thenReturn(8_192);
        spy.setFacility("LOCAL0");
        spy.setCharset(Charset.forName("UTF-8"));
        // larger than buffer
        spy.setMaxMessageSize(20_000);
        spy.start();
        verify(spy, times(1)).addWarn(argThat(msg ->
                msg.contains("maxMessageSize of [20000] is larger than the system defined datagram size of [8192]")));
        assertTrue(spy.isStarted(), "Appender should start even when maxMessageSize > system buffer");
        assertEquals(20_000, spy.getMaxMessageSize(),
                "User‑provided maxMessageSize must be retained");
    }

    // --------------------------------------------------------------------- //
    @Test
    void unknownHostExceptionStopsStart() throws Exception {
        TestableSyslogAppenderBase<String> spy = spy(appender);
        // Supplier throws UnknownHostException wrapped in RuntimeException
        spy.setOutputStreamSupplier(() -> {
            throw new RuntimeException(new UnknownHostException("host"));
        });
        spy.setFacility("LOCAL0");
        spy.setCharset(Charset.forName("UTF-8"));
        spy.setMaxMessageSize(0);
        spy.start();
        verify(spy, times(1)).addError(eq("Could not create SyslogWriter"), any(UnknownHostException.class));
        assertFalse(spy.isStarted(), "Appender must not start when UnknownHostException occurs");
    }

    // --------------------------------------------------------------------- //
    @Test
    void socketExceptionDuringCreateOutputStreamDoesNotPreventStart() throws Exception {
        TestableSyslogAppenderBase<String> spy = spy(appender);
        // Supplier throws SocketException wrapped in RuntimeException
        spy.setOutputStreamSupplier(() -> {
            throw new RuntimeException(new SocketException("bind failure"));
        });
        spy.setFacility("LOCAL0");
        spy.setCharset(Charset.forName("UTF-8"));
        spy.setMaxMessageSize(0);
        spy.start();
        verify(spy, times(1)).addWarn(eq(
                "Failed to bind to a random datagram socket. Will try to reconnect later."), any(SocketException.class));
        // Despite the warning, start() should continue (errorCount stays 0)
        assertTrue(spy.isStarted(), "Appender should start after SocketException in createOutputStream");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] layoutProvided={3}")
    @MethodSource("layoutAutoCreationProvider")
    void layoutAutoCreation(String facility, String charsetName, int maxMessageSize,
                            Layout<String> suppliedLayout, boolean layoutInitiallyNull,
                            boolean expectBuildLayoutCalled) throws Exception {
        TestableSyslogAppenderBase<String> spy = spy(appender);
        when(mockOutputStream.getSendBufferSize()).thenReturn(8_192);
        spy.setFacility(facility);
        Charset charset = toCharset(charsetName);
        if (charset != null) {
            spy.setCharset(charset);
        }
        spy.setMaxMessageSize(maxMessageSize);
        // Force layout field state
        spy.setLayout(layoutInitiallyNull ? null : suppliedLayout);
        // Supplier returns the supplied layout (may be null)
        spy.setLayoutSupplier(() -> suppliedLayout);
        spy.start();
        if (expectBuildLayoutCalled) {
            verify(spy, times(1)).buildLayout();
            assertSame(suppliedLayout, spy.getLayout(),
                    "Layout should be the one returned by buildLayout()");
        } else {
            verify(spy, never()).buildLayout();
            assertSame(suppliedLayout, spy.getLayout(),
                    "Existing layout must be retained");
        }
        assertTrue(spy.isStarted(), "Appender should start after layout handling");
    }

    // --------------------------------------------------------------------- //
    @Test
    void successfulStartAllValidInputs() throws Exception {
        TestableSyslogAppenderBase<String> spy = spy(appender);
        when(mockOutputStream.getSendBufferSize()).thenReturn(8_192);
        Layout<String> customLayout = mock(Layout.class);
        spy.setFacility("LOCAL0");
        spy.setCharset(Charset.forName("UTF-8"));
        spy.setMaxMessageSize(4_096);
        // layout already supplied
        spy.setLayout(customLayout);
        spy.start();
        // No errors or warnings should be emitted
        verify(spy, never()).addError(anyString());
        verify(spy, never()).addWarn(anyString());
        verify(spy, never()).addInfo(anyString());
        assertTrue(spy.isStarted(), "Appender should be started");
        assertEquals(4_096, spy.getMaxMessageSize(),
                "maxMessageSize must stay as configured");
        assertNotNull(spy.sos, "SyslogOutputStream (sos) must be non‑null after successful start");
        assertSame(customLayout, spy.getLayout(),
                "Provided layout must be retained");
    }

    // --------------------------------------------------------------------- //
    @Test
    void nullSyslogOutputStreamCausesNPEAndPreventsStart() {
        TestableSyslogAppenderBase<String> spy = spy(appender);
        // Supplier returns null
        spy.setOutputStreamSupplier(() -> null);
        spy.setFacility("LOCAL0");
        spy.setCharset(Charset.forName("UTF-8"));
        spy.setMaxMessageSize(0);
        // Expect NPE when start() tries to call getSendBufferSize()
        assertThrows(NullPointerException.class, spy::start,
                "Null SyslogOutputStream should cause NullPointerException");
        assertFalse(spy.isStarted(), "Appender must not be started after NPE");
    }

    // --------------------------------------------------------------------- //
    @Test
    void getSendBufferSizeSocketExceptionPropagates() throws Exception {
        TestableSyslogAppenderBase<String> spy = spy(appender);
        // Mock throws SocketException when getSendBufferSize() is invoked
        when(mockOutputStream.getSendBufferSize()).thenThrow(new SocketException("buffer error"));
        spy.setFacility("LOCAL0");
        spy.setCharset(Charset.forName("UTF-8"));
        spy.setMaxMessageSize(0);
        // The exception is not caught inside start(), so it should propagate
        assertThrows(SocketException.class, spy::start,
                "SocketException from getSendBufferSize should propagate");
        assertFalse(spy.isStarted(), "Appender must not be started when exception propagates");
    }

    // --------------------------------------------------------------------- //
    @Test
    void buildLayoutRuntimeExceptionPropagates() throws Exception {
        TestableSyslogAppenderBase<String> spy = spy(appender);
        when(mockOutputStream.getSendBufferSize()).thenReturn(8_192);
        // Force layout to be null so buildLayout() will be called
        spy.setLayout(null);
        // Supplier throws RuntimeException
        spy.setLayoutSupplier(() -> {
            throw new RuntimeException("layout failure");
        });
        spy.setFacility("LOCAL0");
        spy.setCharset(Charset.forName("UTF-8"));
        spy.setMaxMessageSize(0);
        RuntimeException thrown = assertThrows(RuntimeException.class, spy::start,
                "RuntimeException from buildLayout should propagate");
        assertEquals("layout failure", thrown.getMessage());
        assertFalse(spy.isStarted(), "Appender must not be started after layout exception");
    }
}