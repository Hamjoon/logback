package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_addStatusIfCountNotOverLimit_9_SBTest {

    /**
     * Concrete subclass that allows us to instantiate ResilientOutputStreamBase.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {
        @Override
        public String getDescription() {
            return "TestResilientOutputStream";
        }

        @Override
        public void write(int b) {
            // no‑op – we never actually write anything in this test
        }

        @Override
        protected OutputStream openNewOutputStream() {
            // Return a dummy stream – it will never be used in this test.
            return new ByteArrayOutputStream();
        }
    }

    @Test
    public void testAddStatusIfCountNotOverLimit() throws Exception {
        // -----------------------------------------------------------------
        // Prepare mocks
        // -----------------------------------------------------------------
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // -----------------------------------------------------------------
        // Create the object under test and inject the mock context
        // -----------------------------------------------------------------
        TestResilientOutputStream ros = new TestResilientOutputStream();
        ros.setContext(mockContext);

        // -----------------------------------------------------------------
        // Determine the STATUS_COUNT_LIMIT value via reflection
        // -----------------------------------------------------------------
        Field limitField = ResilientOutputStreamBase.class.getDeclaredField("STATUS_COUNT_LIMIT");
        limitField.setAccessible(true);
        int STATUS_COUNT_LIMIT = (int) limitField.get(null);

        // -----------------------------------------------------------------
        // Prepare a reusable Status instance
        // -----------------------------------------------------------------
        Status errorStatus = new ErrorStatus("test error", ros);

        // -----------------------------------------------------------------
        // Call addStatusIfCountNotOverLimit exactly STATUS_COUNT_LIMIT times
        // -----------------------------------------------------------------
        for (int i = 0; i < STATUS_COUNT_LIMIT; i++) {
            ros.addStatusIfCountNotOverLimit(errorStatus);
        }

        // -----------------------------------------------------------------
        // Verify that the error status was added STATUS_COUNT_LIMIT times
        // -----------------------------------------------------------------
        verify(mockStatusManager, times(STATUS_COUNT_LIMIT)).add(errorStatus);

        // -----------------------------------------------------------------
        // Verify that the suppression InfoStatus was added exactly once
        // -----------------------------------------------------------------
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, atLeastOnce()).add(captor.capture());

        long infoStatusCount = captor.getAllValues().stream()
                .filter(s -> s instanceof InfoStatus)
                .filter(s -> ((InfoStatus) s).getMessage()
                        .contains("Will supress future messages regarding"))
                .count();

        assertEquals("Exactly one suppression InfoStatus should be added", 1L, infoStatusCount);

        // -----------------------------------------------------------------
        // Call once more – this call must NOT result in any additional status
        // -----------------------------------------------------------------
        ros.addStatusIfCountNotOverLimit(new ErrorStatus("extra error", ros));

        // Total expected adds = STATUS_COUNT_LIMIT error statuses + 1 InfoStatus
        int expectedTotalAdds = STATUS_COUNT_LIMIT + 1;
        verify(mockStatusManager, times(expectedTotalAdds)).add(Mockito.<Status>any());

        // Ensure no further interactions beyond the expected ones
        verifyNoMoreInteractions(mockStatusManager);
    }
}
