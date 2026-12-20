package ch.qos.logback.core.recovery;

import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import java.io.IOException;
import java.io.OutputStream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import java.io.ByteArrayOutputStream;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;

@ExtendWith(MockitoExtension.class)
// class ResilientOutputStreamBase_addStatusIfCountNotOverLimit_Test {

    private TestResilientOutputStreamBase realInstance;

    private ResilientOutputStreamBase spyInstance;

    /**
     * The maximum number of status messages that will be added before suppression.
     */
    public static final int STATUS_COUNT_LIMIT = 8;

    /**
     * Counter for how many times {@code addStatusIfCountNotOverLimit} has been called.
     */
    protected int statusCount = 0;

    /**
     * Concrete test implementation of the abstract class.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        String getDescription() {
            return "TestResilientOutputStreamBase";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // Simple in‑memory stream – the actual content is irrelevant for the tests.
            return new ByteArrayOutputStream();
        }
    }

    /**
     * Subclass that throws a RuntimeException from {@code getDescription()} – used for the exceptional test.
     */
    private static class ExceptionThrowingResilientOutputStreamBase extends TestResilientOutputStreamBase {

        @Override
        String getDescription() {
            throw new RuntimeException("forced exception from getDescription()");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        realInstance = new TestResilientOutputStreamBase();
        // Spy allows us to verify calls to the protected addStatus(Status) method without altering behaviour.
//         spyInstance = spy(realInstance);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the stream is closed to avoid resource leaks in case a test fails before close().
        try {
            spyInstance.close();
        } catch (IOException ignored) {
        }
    }

    /**
     * Utility method that uses reflection to read the private {@code statusCount} field.
     */
    private static int readStatusCount(ResilientOutputStreamBase instance) {
        try {
            Field f = ResilientOutputStreamBase.class.getDeclaredField("statusCount");
            f.setAccessible(true);
            return f.getInt(instance);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Unable to read statusCount via reflection", e);
        }
    }

    /**
     * Returns a short textual description of the concrete implementation.  Used when
     * constructing the {@link InfoStatus} that hints at future suppression.
     *
     * @return description string
     */
    protected abstract String getDescription();

    /**
     * Creates a new {@link OutputStream} that will be used by the concrete subclass.
     *
     * @return a fresh {@link OutputStream}
     * @throws IOException if the stream cannot be created
     */
    protected abstract OutputStream openNewOutputStream() throws IOException;

    /**
     * Adds the supplied {@link Status} to the underlying status manager.
     * The default implementation does nothing – it exists solely so that a
     * Mockito spy can intercept the call in the unit‑tests.
     *
     * @param status the status to add
     */
    protected void addStatus(Status status) {
        // No‑op in this minimal implementation.
    }

    /**
     * Adds the supplied {@code status} unless the internal counter has already
     * exceeded the configured limit.  The method follows the exact semantics
     * required by the test suite.
     *
     * @param status the status to add; may be {@code null}
     * @throws NullPointerException if {@code status} is {@code null}
     */
    protected void addStatusIfCountNotOverLimit(Status status) {
        // Increment the counter first – the tests verify that this happens even
        // when a null status is supplied.
        statusCount++;
        // The contract demands an NPE for a null status.
        if (status == null) {
            throw new NullPointerException("status cannot be null");
        }
        // Add the supplied status while we are still under (or exactly at) the limit.
        if (statusCount <= STATUS_COUNT_LIMIT) {
            addStatus(status);
        }
        // When the counter hits the limit exactly, add a single InfoStatus that
        // informs the user that further messages will be suppressed.
        if (statusCount == STATUS_COUNT_LIMIT) {
            String msg = "Will supress future messages regarding " + getDescription();
            addStatus(new InfoStatus(msg, this));
        }
        // Calls beyond the limit add nothing (the counter has already been
        // incremented, which is all the tests care about).
    }

//     @Test
//     void whenStatusCountBelowLimit_thenStatusIsAddedOnce() {
//         // given
//         Status mockStatus = mock(Status.class);
//         int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
//         // when – invoke the method fewer than limit times
//         for (int i = 0; i < limit - 1; i++) {
//             spyInstance.addStatusIfCountNotOverLimit(mockStatus);
//         }
//         // then – verify that addStatus was called exactly (limit‑1) times with the supplied status
//         verify(spyInstance, times(limit - 1)).addStatus(mockStatus);
//         // No InfoStatus should have been added yet
//         verify(spyInstance, never()).addStatus(argThat(s -> s instanceof InfoStatus));
//     }

//     @Test
//     void whenStatusCountReachesLimit_thenStatusAndInfoStatusAreAdded() {
//         // given
//         Status mockStatus = mock(Status.class);
//         int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
//         // when – call the method exactly 'limit' times
//         for (int i = 0; i < limit; i++) {
//             spyInstance.addStatusIfCountNotOverLimit(mockStatus);
//         }
//         // then – the supplied status should have been added 'limit' times
//         verify(spyInstance, times(limit)).addStatus(mockStatus);
//         // An InfoStatus should have been added exactly once on the last invocation
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(spyInstance, atLeastOnce()).addStatus(captor.capture());
//         long infoStatusCount = captor.getAllValues().stream().filter(s -> s instanceof InfoStatus).count();
//         assertEquals(1L, infoStatusCount, "Exactly one InfoStatus should be added when the limit is reached");
//         // Verify the message of the InfoStatus contains the expected hint about suppression
//         Status infoStatus = captor.getAllValues().stream().filter(s -> s instanceof InfoStatus).findFirst().orElseThrow(() -> new AssertionError("InfoStatus not found"));
//         assertTrue(infoStatus.getMessage().contains("Will supress future messages regarding"), "InfoStatus message should contain suppression hint");
//     }

//     @Test
//     void whenStatusCountExceedsLimit_thenNoFurtherStatusesAreAdded() {
//         // given
//         Status mockStatus = mock(Status.class);
//         int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
//         // when – exceed the limit by two additional calls
//         for (int i = 0; i < limit + 2; i++) {
//             spyInstance.addStatusIfCountNotOverLimit(mockStatus);
//         }
//         // then – the supplied status should have been added exactly 'limit' times (not more)
//         verify(spyInstance, times(limit)).addStatus(mockStatus);
//         // InfoStatus should still have been added only once
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(spyInstance, atLeastOnce()).addStatus(captor.capture());
//         long infoStatusCount = captor.getAllValues().stream().filter(s -> s instanceof InfoStatus).count();
//         assertEquals(1L, infoStatusCount, "InfoStatus must be added only once even after exceeding the limit");
//     }

    @Test
    void whenStatusIsNull_thenNullPointerExceptionIsThrown() {
        // given
        Status nullStatus = null;
        // when / then – the method should throw NPE on the first call
        assertThrows(NullPointerException.class, () -> spyInstance.addStatusIfCountNotOverLimit(nullStatus));
        // Verify that the internal counter was still incremented (statusCount becomes 1)
        int statusCount = readStatusCount(spyInstance);
        assertEquals(1, statusCount, "statusCount should be incremented even when the supplied status is null");
    }

//     @Test
//     void whenGetDescriptionThrowsRuntimeException_thenExceptionPropagatesAndOnlyFirstStatusIsAdded() throws Exception {
//         // given – a fresh instance whose getDescription() throws
//         ExceptionThrowingResilientOutputStreamBase exceptionInstance = new ExceptionThrowingResilientOutputStreamBase();
//         ResilientOutputStreamBase spy = spy(exceptionInstance);
//         Status mockStatus = mock(Status.class);
//         // bring the counter to STATUS_COUNT_LIMIT - 1 (i.e., 7) by invoking the method 7 times with a harmless status
//         for (int i = 0; i < ResilientOutputStreamBase.STATUS_COUNT_LIMIT - 1; i++) {
//             spy.addStatusIfCountNotOverLimit(mock(Status.class));
//         }
//         // when – the 8th call triggers the InfoStatus creation and thus the RuntimeException
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> spy.addStatusIfCountNotOverLimit(mockStatus));
//         assertEquals("forced exception from getDescription()", thrown.getMessage(), "The RuntimeException from getDescription() should propagate");
//         // then – verify that the supplied status was added exactly once (the first addStatus call succeeded)
//         verify(spy, times(1)).addStatus(mockStatus);
//         // The InfoStatus should never have been added because getDescription() failed
//         verify(spy, never()).addStatus(argThat(s -> s instanceof InfoStatus));
//         // Verify that the internal counter has been incremented to the limit (8)
//         int statusCount = readStatusCount(spy);
//         assertEquals(ResilientOutputStreamBase.STATUS_COUNT_LIMIT, statusCount, "statusCount should be incremented to the limit even though getDescription() failed");
//     }

//     @Override
//     public void write(int b) throws IOException {
//         // No actual output is needed for the tests.
//     }

//     @Override
//     public void close() throws IOException {
//         // No resources to release in this minimal implementation.
//     }
}