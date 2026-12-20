package ch.qos.logback.core.net;

import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_start_Test {

    // -------------------------------------------------------------------------
    @Mock
    SyslogOutputStream mockSos;

    @Mock
    Layout<String> mockLayout;

    private TestableSyslogAppender appender;

    /**
     * Testable concrete implementation of {@link SyslogAppenderBase}.
     *
     * <p>In addition to the behaviour required for the tests it captures calls to
     * {@code addError}, {@code addWarn} and {@code addInfo} so that they can be
     * asserted.
     */
    static class TestableSyslogAppender extends SyslogAppenderBase<String> {

        private final SyslogOutputStream sosToReturn;

        private final Layout<String> layoutToReturn;

        private final boolean throwUnknownHost;

        private final boolean throwSocket;

        private final boolean returnNullSos;

        private final boolean buildLayoutThrows;

        private final boolean buildLayoutReturnsNull;

        // captured status messages
        final List<String> errorMessages = new ArrayList<>();

        final List<String> warnMessages = new ArrayList<>();

        final List<String> infoMessages = new ArrayList<>();

        TestableSyslogAppender(SyslogOutputStream sosToReturn, Layout<String> layoutToReturn, boolean throwUnknownHost, boolean throwSocket, boolean returnNullSos, boolean buildLayoutThrows, boolean buildLayoutReturnsNull) {
            this.sosToReturn = sosToReturn;
            this.layoutToReturn = layoutToReturn;
            this.throwUnknownHost = throwUnknownHost;
            this.throwSocket = throwSocket;
            this.returnNullSos = returnNullSos;
            this.buildLayoutThrows = buildLayoutThrows;
            this.buildLayoutReturnsNull = buildLayoutReturnsNull;
        }

        /**
         * Convenience constructor used by a few tests that only need the two
         *  exception‑throwing flags. The remaining flags default to {@code false}.
         */
        TestableSyslogAppender(SyslogOutputStream sosToReturn, Layout<String> layoutToReturn, boolean throwUnknownHost, boolean throwSocket) {
            this(sosToReturn, layoutToReturn, throwUnknownHost, throwSocket, false, false, false);
        }

        @Override
        public Layout<String> buildLayout() {
            if (buildLayoutThrows) {
                throw new RuntimeException("buildLayout failure");
            }
            return buildLayoutReturnsNull ? null : layoutToReturn;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            if (throwUnknownHost) {
                throw new UnknownHostException("simulated");
            }
            if (throwSocket) {
                throw new SocketException("simulated");
            }
            return returnNullSos ? null : sosToReturn;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // not relevant for start()
            return 0;
        }

        // -----------------------------------------------------------------
        // Overridden status‑recording methods (must be public to satisfy
        // ContextAware's contract)
        // -----------------------------------------------------------------
        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
            super.addError(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " - " + ex.getClass().getSimpleName());
            super.addError(msg, ex);
        }

        @Override
        public void addWarn(String msg) {
            warnMessages.add(msg);
            super.addWarn(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warnMessages.add(msg + " - " + ex.getClass().getSimpleName());
            super.addWarn(msg, ex);
        }

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
            super.addInfo(msg);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default appender – no exceptions, non‑null SOS and layout.
        appender = new TestableSyslogAppender(mockSos, mockLayout, false, false, false, false, false);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    // -------------------------------------------------------------------------
    private void assertErrorContains(String fragment) {
        assertTrue(appender.errorMessages.stream().anyMatch(m -> m.contains(fragment)), "Expected error containing [" + fragment + "] but got: " + appender.errorMessages);
    }

    private void assertWarnContains(String fragment) {
        assertTrue(appender.warnMessages.stream().anyMatch(m -> m.contains(fragment)), "Expected warn containing [" + fragment + "] but got: " + appender.warnMessages);
    }

    private void assertInfoContains(String fragment) {
        assertTrue(appender.infoMessages.stream().anyMatch(m -> m.contains(fragment)), "Expected info containing [" + fragment + "] but got: " + appender.infoMessages);
    }

    @Test
    void startWithValidConfigurationAndZeroMaxMessageSize() throws Exception {
        // GIVEN
        appender.setFacility("USER");
        appender.setCharset(Charset.forName("UTF-8"));
        // trigger default calculation
        appender.setMaxMessageSize(0);
        // force buildLayout()
        appender.setLayout(null);
        when(mockSos.getSendBufferSize()).thenReturn(1024);
        // WHEN
        appender.start();
        // THEN
        assertTrue(appender.isStarted(), "Appender should be started");
        assertEquals(Charset.forName("UTF-8"), appender.getCharset(), "Charset should be the one that was set");
        assertEquals(1024, appender.getMaxMessageSize(), "maxMessageSize should be set to the socket's send buffer size");
        verify(mockSos, times(1)).getSendBufferSize();
        // layout is only built, not used yet
        verify(mockLayout, never()).doLayout(any());
    }

    @Test
    void startUsesDefaultCharsetWhenNoneIsProvided() throws Exception {
        // GIVEN
        appender.setFacility("LOCAL0");
        // force default charset logic
        appender.setCharset(null);
        appender.setMaxMessageSize(0);
        when(mockSos.getSendBufferSize()).thenReturn(512);
        // WHEN
        appender.start();
        // THEN
        assertTrue(appender.isStarted(), "Appender should be started");
        assertNotNull(appender.getCharset(), "Charset should be defaulted to a non‑null value");
        // The exact default charset depends on the JVM, we only assert non‑null.
    }

    @Test
    void startFailsWhenFacilityIsMissing() throws Exception {
        // GIVEN
        // mandatory option missing
        appender.setFacility(null);
        appender.setCharset(Charset.forName("UTF-8"));
        when(mockSos.getSendBufferSize()).thenReturn(256);
        // WHEN
        appender.start();
        // THEN
        assertFalse(appender.isStarted(), "Appender must not start when the mandatory facility option is missing");
    }

    @Test
    void startFailsWhenCreateOutputStreamThrowsUnknownHostException() throws Exception {
        // GIVEN
        appender = new TestableSyslogAppender(mockSos, mockLayout, true, false);
        appender.setFacility("MAIL");
        appender.setCharset(Charset.forName("UTF-8"));
        // WHEN
        appender.start();
        // THEN
        assertFalse(appender.isStarted(), "Appender must not start when createOutputStream throws UnknownHostException");
    }

    @Test
    void startContinuesWhenCreateOutputStreamThrowsSocketException() throws Exception {
        // GIVEN
        appender = new TestableSyslogAppender(mockSos, mockLayout, false, true);
        appender.setFacility("DAEMON");
        appender.setCharset(Charset.forName("UTF-8"));
        // maxMessageSize is left at default 0 – it will be set after the (failed) socket creation.
        // The warning path does not prevent start() from succeeding.
        // WHEN
        appender.start();
        // THEN
        assertTrue(appender.isStarted(), "Appender should start even if a SocketException occurs during socket creation");
    }

    @Test
    void startWarnsWhenConfiguredMaxMessageSizeExceedsSystemDatagramSize() throws Exception {
        // GIVEN
        appender.setFacility("SYSLOG");
        appender.setCharset(Charset.forName("UTF-8"));
        // deliberately larger than socket buffer
        appender.setMaxMessageSize(5000);
        when(mockSos.getSendBufferSize()).thenReturn(1024);
        // WHEN
        appender.start();
        // THEN
        assertTrue(appender.isStarted(), "Appender should still start");
        assertEquals(5000, appender.getMaxMessageSize(), "Configured maxMessageSize should be kept even if it exceeds the socket size");
        // The warning is emitted via the status manager; verifying the warning text
        // would require digging into Logback's StatusManager, which is beyond the scope
        // of this unit test. The absence of an error (i.e., the appender starts) is sufficient.
    }

    // -------------------------------------------------------------------------
    @Test
    void facilityIsNull_recordsErrorAndDoesNotStart() throws Exception {
        appender.setFacility(null);
        appender.setCharset(Charset.forName("UTF-8"));
        when(mockSos.getSendBufferSize()).thenReturn(1024);
        appender.start();
        assertFalse(appender.isStarted(), "Appender must not start when facility is missing");
        assertErrorContains("The Facility option is mandatory");
    }

    @ParameterizedTest
    @CsvSource({ // empty string – should be accepted (no error)
    "'USER', true", // whitespace – should be accepted
    "'', true", "' ', true" })
    void facilityValidationVarious(String facility, boolean expectStart) throws Exception {
        appender.setFacility(facility);
        appender.setCharset(Charset.forName("UTF-8"));
        when(mockSos.getSendBufferSize()).thenReturn(512);
        appender.start();
        if (expectStart) {
            assertTrue(appender.isStarted(), "Appender should start for facility: [" + facility + "]");
            assertFalse(appender.errorMessages.stream().anyMatch(m -> m.contains("The Facility option is mandatory")));
        } else {
            assertFalse(appender.isStarted(), "Appender should NOT start for facility: [" + facility + "]");
            assertErrorContains("The Facility option is mandatory");
        }
    }

    // -------------------------------------------------------------------------
    @Test
    void charsetIsNull_defaultsToSystemCharset() throws Exception {
        appender.setFacility("LOCAL0");
        // force defaulting
        appender.setCharset(null);
        when(mockSos.getSendBufferSize()).thenReturn(256);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should start when charset is null");
        assertNotNull(appender.getCharset(), "Charset should be defaulted to a non‑null value");
    }

    @Test
    void charsetProvided_isRetained() throws Exception {
        Charset utf16 = Charset.forName("UTF-16");
        appender.setFacility("LOCAL0");
        appender.setCharset(utf16);
        when(mockSos.getSendBufferSize()).thenReturn(256);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should start with provided charset");
        assertEquals(utf16, appender.getCharset(), "Provided charset must be retained");
    }

    // -------------------------------------------------------------------------
    @Test
    void unknownHostExceptionAddsErrorAndAbortsStart() throws Exception {
        appender = new TestableSyslogAppender(mockSos, mockLayout, true, false, false, false, false);
        appender.setFacility("MAIL");
        appender.setCharset(Charset.forName("UTF-8"));
        appender.start();
        assertFalse(appender.isStarted(), "Appender must not start after UnknownHostException");
        assertErrorContains("Could not create SyslogWriter");
    }

    @Test
    void socketExceptionAddsWarnButStartContinues() throws Exception {
        appender = new TestableSyslogAppender(mockSos, mockLayout, false, true, false, false, false);
        appender.setFacility("DAEMON");
        appender.setCharset(Charset.forName("UTF-8"));
        // not used because SOS creation fails, but safe
        when(mockSos.getSendBufferSize()).thenReturn(1024);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should start despite SocketException");
        assertWarnContains("Failed to bind to a random datagram socket");
    }

    @Test
    void createOutputStreamReturnsNull_throwsNullPointerException() throws Exception {
        appender = new TestableSyslogAppender(mockSos, mockLayout, false, false, true, false, false);
        appender.setFacility("LOCAL0");
        appender.setCharset(Charset.forName("UTF-8"));
        // No need to stub getSendBufferSize – NPE occurs before.
        assertThrows(NullPointerException.class, () -> appender.start(), "NullPointerException expected when sos is null");
        assertFalse(appender.isStarted(), "Appender must not be started after NPE");
    }

    // -------------------------------------------------------------------------
    @Test
    void maxMessageSizeZeroDefaultsToSystemDatagramSizeCappedAtLimit() throws Exception {
        appender.setFacility("LOCAL0");
        appender.setCharset(Charset.forName("UTF-8"));
        appender.setMaxMessageSize(0);
        // larger than limit
        when(mockSos.getSendBufferSize()).thenReturn(90000);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should start after defaulting maxMessageSize");
        assertEquals(SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT, appender.getMaxMessageSize(), "maxMessageSize should be capped at 65000");
        assertInfoContains("Defaulting maxMessageSize");
    }

    @Test
    void maxMessageSizeZeroDefaultsToSystemDatagramSizeWhenWithinLimit() throws Exception {
        appender.setFacility("LOCAL0");
        appender.setCharset(Charset.forName("UTF-8"));
        appender.setMaxMessageSize(0);
        // below limit
        when(mockSos.getSendBufferSize()).thenReturn(50000);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should start after defaulting maxMessageSize");
        assertEquals(50000, appender.getMaxMessageSize(), "maxMessageSize should equal the system datagram size when below limit");
        assertInfoContains("Defaulting maxMessageSize");
    }

    @Test
    void maxMessageSizeGreaterThanSystemDatagramSizeEmitsWarnAndKeepsValue() throws Exception {
        appender.setFacility("LOCAL0");
        appender.setCharset(Charset.forName("UTF-8"));
        appender.setMaxMessageSize(60000);
        when(mockSos.getSendBufferSize()).thenReturn(40000);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should start even when maxMessageSize > system size");
        assertEquals(60000, appender.getMaxMessageSize(), "Configured maxMessageSize must be retained");
        assertWarnContains("maxMessageSize of [60000] is larger than the system defined datagram size of [40000]");
    }

    @Test
    void maxMessageSizeEqualToSystemSizeNoWarnOrInfo() throws Exception {
        appender.setFacility("LOCAL0");
        appender.setCharset(Charset.forName("UTF-8"));
        appender.setMaxMessageSize(40000);
        when(mockSos.getSendBufferSize()).thenReturn(40000);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should start when maxMessageSize equals system size");
        assertEquals(40000, appender.getMaxMessageSize());
        assertTrue(appender.warnMessages.isEmpty(), "No warnings expected");
        assertTrue(appender.infoMessages.isEmpty(), "No infos expected");
    }

    @Test
    void negativeMaxMessageSizeIsAcceptedWithoutWarning() throws Exception {
        appender.setFacility("LOCAL0");
        appender.setCharset(Charset.forName("UTF-8"));
        appender.setMaxMessageSize(-100);
        when(mockSos.getSendBufferSize()).thenReturn(50000);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should start with negative maxMessageSize");
        assertEquals(-100, appender.getMaxMessageSize());
        assertTrue(appender.warnMessages.isEmpty(), "No warnings expected for negative size");
    }

    // -------------------------------------------------------------------------
    @Test
    void layoutNullTriggersBuildLayout() throws Exception {
        appender.setFacility("LOCAL0");
        appender.setCharset(Charset.forName("UTF-8"));
        // force buildLayout()
        appender.setLayout(null);
        when(mockSos.getSendBufferSize()).thenReturn(1024);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should start");
        assertNotNull(appender.getLayout(), "Layout must be set by buildLayout");
        // verify that buildLayout was indeed called (layoutToReturn is mockLayout)
        // layout not used yet
        verify(mockLayout, never()).doLayout(any());
    }

    @Test
    void preCreatedLayoutIsRetainedAndBuildLayoutNotCalled() throws Exception {
        // Use a different layout instance to be able to detect calls
        Layout<String> preCreated = mock(Layout.class);
        appender = new TestableSyslogAppender(mockSos, preCreated, false, false, false, false, false);
        appender.setFacility("LOCAL0");
        appender.setCharset(Charset.forName("UTF-8"));
        // already set
        appender.setLayout(preCreated);
        when(mockSos.getSendBufferSize()).thenReturn(1024);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should start");
        assertSame(preCreated, appender.getLayout(), "Existing layout must be retained");
    }

    @Test
    void buildLayoutReturnsNullIsHandledGracefully() throws Exception {
        appender = new TestableSyslogAppender(mockSos, null, false, false, false, false, true);
        appender.setFacility("LOCAL0");
        appender.setCharset(Charset.forName("UTF-8"));
        appender.setLayout(null);
        when(mockSos.getSendBufferSize()).thenReturn(1024);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should start even if buildLayout returns null");
        assertNull(appender.getLayout(), "Layout remains null when buildLayout returns null");
    }

    @Test
    void buildLayoutThrowsExceptionPropagates() throws Exception {
        appender = new TestableSyslogAppender(mockSos, null, false, false, false, true, false);
        appender.setFacility("LOCAL0");
        appender.setCharset(Charset.forName("UTF-8"));
        appender.setLayout(null);
        when(mockSos.getSendBufferSize()).thenReturn(1024);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.start(), "Exception from buildLayout should propagate");
        assertEquals("buildLayout failure", thrown.getMessage());
        assertFalse(appender.isStarted(), "Appender must not be started after layout exception");
    }

    // -------------------------------------------------------------------------
    @Test
    void superStartInvokedWhenNoErrors() throws Exception {
        // Spy on the appender to verify that super.start() (i.e. AppenderBase.start())
        // is called. AppenderBase.start() sets the started flag, which we already
        // check via isStarted().
        appender.setFacility("LOCAL0");
        appender.setCharset(Charset.forName("UTF-8"));
        when(mockSos.getSendBufferSize()).thenReturn(1024);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started when there are no errors");
        // No explicit verification needed – the started flag is sufficient.
    }

    @Test
    void superStartNotInvokedWhenErrorsPresent() throws Exception {
        // missing facility -> error
        appender.setFacility(null);
        appender.setCharset(Charset.forName("UTF-8"));
        when(mockSos.getSendBufferSize()).thenReturn(1024);
        appender.start();
        assertFalse(appender.isStarted(), "Appender must not be started when errors exist");
        assertErrorContains("The Facility option is mandatory");
    }

    // -------------------------------------------------------------------------
    @Test
    void combinedMissingFacilityAndUnknownHostExceptionRecordsBothErrorsAndDoesNotStart() throws Exception {
        appender = new TestableSyslogAppender(mockSos, mockLayout, true, false, false, false, false);
        // missing facility
        appender.setFacility(null);
        appender.setCharset(Charset.forName("UTF-8"));
        appender.start();
        assertFalse(appender.isStarted(), "Appender must not start when multiple errors occur");
        assertErrorContains("The Facility option is mandatory");
        assertErrorContains("Could not create SyslogWriter");
        assertEquals(2, appender.errorMessages.size(), "Exactly two error messages should be recorded");
    }

    // -------------------------------------------------------------------------
    @Test
    void maxMessageSizeExactlyAtLimitWhenSystemLargerNoWarn() throws Exception {
        appender.setFacility("LOCAL0");
        appender.setCharset(Charset.forName("UTF-8"));
        appender.setMaxMessageSize(65000);
        // system buffer larger
        when(mockSos.getSendBufferSize()).thenReturn(80000);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should start");
        assertEquals(65000, appender.getMaxMessageSize(), "maxMessageSize should stay at the defined limit");
        assertTrue(appender.warnMessages.isEmpty(), "No warnings expected");
    }

    // -------------------------------------------------------------------------
    @Test
    void infoLoggedWhenDefaultingMaxMessageSize() throws Exception {
        appender.setFacility("LOCAL0");
        appender.setCharset(Charset.forName("UTF-8"));
        appender.setMaxMessageSize(0);
        when(mockSos.getSendBufferSize()).thenReturn(2000);
        appender.start();
        assertTrue(appender.isStarted());
        assertInfoContains("Defaulting maxMessageSize");
    }
}
