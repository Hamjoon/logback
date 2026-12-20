package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_addStatusEvent_Test {

    /**
     * Mocked {@link PrintStream} used by the test listener.
     */
    @Mock
    PrintStream printStreamMock;

    /**
     * The concrete listener used in the tests.
     */
    TestListener listener;

    /**
     * Simple concrete subclass that returns the mocked {@link PrintStream}.
     */
    static class TestListener extends OnPrintStreamStatusListenerBase {

        private final PrintStream ps;

        TestListener(PrintStream ps) {
            this.ps = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return ps;
        }
    }

    /**
     * Subclass that deliberately returns {@code null} as its {@link PrintStream}.
     */
    static class NullPrintStreamListener extends OnPrintStreamStatusListenerBase {

        @Override
        protected PrintStream getPrintStream() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh listener for each test, injecting the mocked PrintStream.
        listener = new TestListener(printStreamMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions so that each test starts with a clean slate.
        reset(printStreamMock);
    }

    @Test
    void whenListenerNotStarted_addStatusEventDoesNotPrint() {
        // GIVEN: a listener that has NOT been started.
        Status statusMock = mock(Status.class);
        when(statusMock.toString()).thenReturn("any status");
        // WHEN: addStatusEvent is invoked.
        listener.addStatusEvent(statusMock);
        // THEN: the PrintStream must not receive any output.
        verifyNoInteractions(printStreamMock);
    }

    @Test
    void whenListenerStarted_addStatusEventPrintsStatus() {
        // GIVEN: a started listener and a status whose toString() returns a known value.
        listener.start();
        Status statusMock = mock(Status.class);
        when(statusMock.toString()).thenReturn("TEST_STATUS_MESSAGE");
        // WHEN: addStatusEvent is invoked.
        listener.addStatusEvent(statusMock);
        // THEN: the listener should have written something to the PrintStream.
        verify(printStreamMock, atLeastOnce()).print(anyString());
        // Additionally, ensure the printed text contains the status message.
        verify(printStreamMock, atLeastOnce()).print(argThat((String s) -> s.contains("TEST_STATUS_MESSAGE")));
    }

    @Test
    void branchCoverage_notStarted_noPrint() {
        // GIVEN: listener not started, a concrete Status instance.
        // added second argument
        Status status = new InfoStatus("test message", null);
        // WHEN
        listener.addStatusEvent(status);
        // THEN
        verifyNoInteractions(printStreamMock);
    }

    @Test
    void branchCoverage_started_printsStatusWithPrefixIfSet() {
        // GIVEN
        listener.setPrefix("[MyPrefix] ");
        listener.start();
        // added second argument
        Status status = new WarnStatus("warning message", null);
        // WHEN
        listener.addStatusEvent(status);
        // THEN: verify that the printed line contains the prefix and the formatted status.
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(printStreamMock, atLeastOnce()).print(captor.capture());
        List<String> allPrinted = captor.getAllValues();
        assertTrue(allPrinted.stream().anyMatch(s -> s.contains("[MyPrefix]")), "Printed output should contain the configured prefix");
        assertTrue(allPrinted.stream().anyMatch(s -> s.contains("WARN")), "Printed output should contain the status level");
        assertTrue(allPrinted.stream().anyMatch(s -> s.contains("warning message")), "Printed output should contain the status message");
    }

    @Test
    void nullStatusHandledGracefully() {
        // GIVEN
        listener.start();
        // WHEN / THEN: no exception and no interaction with the PrintStream.
        assertDoesNotThrow(() -> listener.addStatusEvent(null));
        verifyNoInteractions(printStreamMock);
    }

    @Test
    void afterStop_noPrintOccurs() {
        // GIVEN
        listener.start();
        // sets isStarted back to false
        listener.stop();
        // added second argument
        Status status = new ErrorStatus("error after stop", null);
        // WHEN
        listener.addStatusEvent(status);
        // THEN
        verifyNoInteractions(printStreamMock);
    }

    @Test
    void multipleStarts_behaveLikeSingleStart() {
        // GIVEN
        // first start
        listener.start();
        // second start – should be a no‑op
        listener.start();
        // added second argument
        Status status = new WarnStatus("duplicate start", null);
        // WHEN
        listener.addStatusEvent(status);
        // THEN: exactly one call to print (the implementation may call print multiple times,
        // but we assert that the status message appears only once).
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(printStreamMock, atLeastOnce()).print(captor.capture());
        long occurrences = captor.getAllValues().stream().filter(s -> s != null && s.contains("duplicate start")).count();
        assertEquals(1, occurrences, "Status message should be printed exactly once");
    }

    @Test
    void nullPrintStream_causesNPE() {
        // GIVEN a listener that returns null as its PrintStream
        NullPrintStreamListener nullPsListener = new NullPrintStreamListener();
        nullPsListener.start();
        // added second argument
        Status status = new InfoStatus("message with null stream", null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> nullPsListener.addStatusEvent(status));
    }

    @Test
    void statusWithNullMessage_throwsNPE() {
        // GIVEN
        listener.start();
        // The Status constructor allows a null message; the print method is expected to NPE.
        // added second argument
        Status status = new WarnStatus((String) null, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> listener.addStatusEvent(status));
    }

    @Test
    void statusWithNullLevel_throwsNPE() {
        // GIVEN
        listener.start();
        // Create a Status with a null level – using reflection because the public constructor
        // does not accept null. This mirrors a malformed status that could appear in real code.
        // added second argument
        Status status = new InfoStatus("dummy", null);
        try {
            java.lang.reflect.Field levelField = Status.class.getDeclaredField("level");
            levelField.setAccessible(true);
            levelField.set(status, null);
        } catch (Exception e) {
            fail("Failed to inject null level via reflection", e);
        }
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> listener.addStatusEvent(status));
    }
}
