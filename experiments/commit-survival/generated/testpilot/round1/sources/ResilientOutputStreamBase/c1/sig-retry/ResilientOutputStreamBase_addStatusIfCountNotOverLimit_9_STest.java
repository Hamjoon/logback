package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@code addStatusIfCountNotOverLimit(Status)} method of
 * {@link ResilientOutputStreamBase}.
 *
 * The test verifies that:
 * <ul>
 *   <li>When the internal status count is below the limit, the supplied status is added to the {@link StatusManager}.</li>
 *   <li>When the limit is reached, further statuses are not added.</li>
 * </ul>
 */
public class ResilientOutputStreamBase_addStatusIfCountNotOverLimit_9_STest {

    /**
     * A minimal concrete subclass of {@link ResilientOutputStreamBase} required for
     * instantiation. The only abstract method {@code openNewOutputStream()} is
     * implemented to return a harmless {@link ByteArrayOutputStream}.
     */
    private static class DummyResilientOutputStream extends ResilientOutputStreamBase {
        @Override
        public void write(int b) {
            // No‑op – we only need the class for testing the protected method.
        }

        @Override
        protected OutputStream openNewOutputStream() {
            // Return a simple in‑memory stream; its content is irrelevant for this test.
            return new ByteArrayOutputStream();
        }
    }

    @Test
    public void testAddStatusIfCountNotOverLimit() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Create a dummy instance and inject a mocked Context/StatusManager.
        DummyResilientOutputStream ros = new DummyResilientOutputStream();

        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        ros.setContext(mockContext);

        // Force a small limit (2) so we can hit the boundary quickly.
        Field limitField = ResilientOutputStreamBase.class.getDeclaredField("statusCountLimit");
        limitField.setAccessible(true);
        limitField.setInt(ros, 2);

        // Ensure the internal counter starts at zero.
        Field countField = ResilientOutputStreamBase.class.getDeclaredField("statusCount");
        countField.setAccessible(true);
        countField.setInt(ros, 0);

        // Create three distinct Status objects.
        Status status1 = new ErrorStatus("first error", ros);
        Status status2 = new ErrorStatus("second error", ros);
        Status status3 = new ErrorStatus("third error", ros);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        ros.addStatusIfCountNotOverLimit(status1); // count = 1
        ros.addStatusIfCountNotOverLimit(status2); // count = 2 (reaches limit)
        ros.addStatusIfCountNotOverLimit(status3); // should be ignored

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // The first two statuses must have been added.
        verify(mockStatusManager, times(1)).add(status1);
        verify(mockStatusManager, times(1)).add(status2);

        // The third status must NOT have been added.
        verify(mockStatusManager, never()).add(status3);

        // The internal counter should now be at least the limit.
        int finalCount = (int) countField.get(ros);
        assertTrue("statusCount should be >= limit after calls", finalCount >= 2);
    }
}
