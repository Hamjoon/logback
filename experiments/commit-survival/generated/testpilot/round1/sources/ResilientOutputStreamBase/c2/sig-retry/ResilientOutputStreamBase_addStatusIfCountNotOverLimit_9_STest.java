package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_addStatusIfCountNotOverLimit_9_STest {

    @Test
    public void testAddStatusIfCountNotOverLimit() throws Exception {
        // Mock Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of the abstract class
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            protected OutputStream openNewOutputStream() {
                // For the purpose of the test we can return a simple in‑memory stream.
                return new ByteArrayOutputStream();
            }

            @Override
            public void write(int b) {
                // no‑op for testing
            }
        };
        ros.setContext(mockContext);

        // Reduce the limit to a small number to make the test deterministic
        Field limitField = ResilientOutputStreamBase.class.getDeclaredField("statusCountLimit");
        limitField.setAccessible(true);
        limitField.setInt(ros, 2); // limit = 2

        // Ensure the counter starts at 0
        Field countField = ResilientOutputStreamBase.class.getDeclaredField("statusCount");
        countField.setAccessible(true);
        countField.setInt(ros, 0);

        // Prepare three distinct status objects
        Status status1 = new InfoStatus("first", ros);
        Status status2 = new ErrorStatus("second", ros);
        Status status3 = new InfoStatus("third", ros);

        // First two calls should be added (under the limit)
        ros.addStatusIfCountNotOverLimit(status1);
        ros.addStatusIfCountNotOverLimit(status2);
        // Third call exceeds the limit and must NOT be added
        ros.addStatusIfCountNotOverLimit(status3);

        // Verify that exactly two statuses were added to the manager
        verify(mockStatusManager, times(1)).add(status1);
        verify(mockStatusManager, times(1)).add(status2);
        verify(mockStatusManager, never()).add(status3);
        verifyNoMoreInteractions(mockStatusManager);
    }
}
