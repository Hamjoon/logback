package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ResilientOutputStreamBase_addStatusIfCountNotOverLimit_9_SBTest {

    /**
     * Minimal concrete subclass of {@link ResilientOutputStreamBase} so that we can
     * instantiate it and invoke the protected {@code addStatusIfCountNotOverLimit}
     * method.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {
        @Override
        public void write(int b) {
            // no‑op
        }

        @Override
        public void close() {
            // no‑op
        }

        /**
         * The abstract method required by {@link ResilientOutputStreamBase}.
         * For the purpose of this test we simply return a dummy {@link OutputStream}.
         */
        @Override
        protected OutputStream openNewOutputStream() {
            return new ByteArrayOutputStream();
        }
    }

    @Test
    public void testAddStatusIfCountNotOverLimit() throws Exception {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        // Mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the concrete test instance and inject the mocked context
        TestResilientOutputStream ros = new TestResilientOutputStream();
        ros.setContext(mockContext);

        // Create a dummy status that will be passed to the method under test
        Status errorStatus = new ErrorStatus("dummy error", ros);

        // Retrieve the limit value via reflection (the field is protected static final)
        Field limitField = ResilientOutputStreamBase.class.getDeclaredField("STATUS_COUNT_LIMIT");
        limitField.setAccessible(true);
        int limit = (int) limitField.get(null);

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        // Call the method limit + 2 times (two calls after the limit is reached)
        for (int i = 0; i < limit + 2; i++) {
            ros.addStatusIfCountNotOverLimit(errorStatus);
        }

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        // Capture all Status objects that were added to the StatusManager
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        // Expected number of calls: 'limit' times the original status + 1 InfoStatus at the limit
        Mockito.verify(mockStatusManager, Mockito.times(limit + 1)).add(captor.capture());

        // Verify the captured statuses
        assertThat(captor.getAllValues(), hasSize(limit + 1));

        // The first 'limit' entries must be the original error status
        for (int i = 0; i < limit; i++) {
            assertSame("Status at index " + i + " should be the original error status",
                    errorStatus, captor.getAllValues().get(i));
        }

        // The last entry must be an InfoStatus about suppression
        Status lastStatus = captor.getAllValues().get(limit);
        assertTrue("The last status should be an InfoStatus", lastStatus instanceof InfoStatus);
        assertThat(lastStatus.getMessage(),
                containsString("Will supress future messages regarding"));
        // The message should contain the description of the ResilientOutputStreamBase instance
        assertThat(lastStatus.getMessage(), containsString(ros.getDescription()));
    }
}
