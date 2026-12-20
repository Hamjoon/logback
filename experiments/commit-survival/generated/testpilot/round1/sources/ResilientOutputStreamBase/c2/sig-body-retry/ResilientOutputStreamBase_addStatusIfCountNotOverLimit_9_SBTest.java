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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_addStatusIfCountNotOverLimit_9_SBTest {

    @Test
    public void testAddStatusIfCountNotOverLimit() {
        // ----- arrange -------------------------------------------------------
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // concrete minimal implementation of the abstract class
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            public String getDescription() {
                return "test";
            }

            @Override
            public OutputStream getOutputStream() {
                return new ByteArrayOutputStream();
            }

            @Override
            public void setOutputStream(OutputStream os) {
                // no‑op for the test
            }

            @Override
            protected OutputStream openNewOutputStream() {
                // simple implementation for the test
                return new ByteArrayOutputStream();
            }
        };
        ros.setContext(mockContext);

        // ----- act: invoke below the limit ----------------------------------
        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
        for (int i = 0; i < limit - 1; i++) {
            ros.addStatusIfCountNotOverLimit(new ErrorStatus("error " + i, ros));
        }

        // ----- assert: only the supplied statuses have been added ------------
        verify(mockStatusManager, times(limit - 1)).add(any(Status.class));

        // ----- act: reach the limit -------------------------------------------
        ros.addStatusIfCountNotOverLimit(new ErrorStatus("error at limit", ros));

        // capture all statuses added up to and including the limit
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(limit + 1)).add(captor.capture());
        // (limit) normal statuses + 1 suppression InfoStatus

        // ----- assert: the last added status is the suppression InfoStatus ----
        Status lastAdded = captor.getAllValues()
                                 .get(captor.getAllValues().size() - 1);
        assertTrue(lastAdded instanceof InfoStatus);
        assertThat(lastAdded.getMessage(),
                containsString("Will supress future messages regarding test"));

        // ----- act: call once more after the limit ---------------------------
        ros.addStatusIfCountNotOverLimit(new ErrorStatus("error after limit", ros));

        // ----- assert: no additional statuses have been added -----------------
        // the total number of invocations must stay the same
        verify(mockStatusManager, times(limit + 1)).add(any(Status.class));
    }
}
