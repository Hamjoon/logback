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
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_addStatusIfCountNotOverLimit_9_STest {

    /**
     * Verifies that {@link ResilientOutputStreamBase#addStatusIfCountNotOverLimit(Status)}
     * adds a status while the internal counter is below the limit, adds a single
     * {@link InfoStatus} when the limit is reached, and then suppresses any further
     * status additions.
     */
    @Test
    public void testAddStatusIfCountNotOverLimit() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a ResilientOutputStreamBase instance with a mocked context
        // -----------------------------------------------------------------
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // anonymous concrete subclass (write and openNewOutputStream are abstract)
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            public void write(int b) {
                // no‑op
            }

            @Override
            protected OutputStream openNewOutputStream() {
                // simple in‑memory stream – never actually used in this test
                return new ByteArrayOutputStream();
            }
        };
        ros.setContext(mockContext);

        // -----------------------------------------------------------------
        // 2. Force a small limit (2) and reset the internal counter to 0
        // -----------------------------------------------------------------
        setProtectedInt(ros, "statusCountLimit", 2);
        setProtectedInt(ros, "statusCount", 0);

        // -----------------------------------------------------------------
        // 3. First call – counter = 0, should add the supplied status
        // -----------------------------------------------------------------
        Status firstStatus = new ErrorStatus("first", ros);
        ros.addStatusIfCountNotOverLimit(firstStatus);
        verify(mockStatusManager, times(1)).add(firstStatus);
        assertThat(getProtectedInt(ros, "statusCount"), is(1));

        // -----------------------------------------------------------------
        // 4. Second call – counter = 1, still below limit, should add the status
        // -----------------------------------------------------------------
        Status secondStatus = new ErrorStatus("second", ros);
        ros.addStatusIfCountNotOverLimit(secondStatus);
        verify(mockStatusManager, times(1)).add(secondStatus);
        assertThat(getProtectedInt(ros, "statusCount"), is(2));

        // -----------------------------------------------------------------
        // 5. Third call – counter == limit, implementation should add a single
        //    InfoStatus indicating that further errors will be suppressed.
        // -----------------------------------------------------------------
        Status thirdStatus = new ErrorStatus("third", ros);
        ros.addStatusIfCountNotOverLimit(thirdStatus);

        // capture the status that was added on the third invocation
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(3)).add(captor.capture()); // total adds so far = 3
        // the third captured status must be an InfoStatus (the “limit reached” notice)
        Status limitNotice = captor.getAllValues().get(2);
        assertThat(limitNotice, instanceOf(InfoStatus.class));
        assertThat(limitNotice.getMessage(), containsString("Will not log further errors"));
        // the original thirdStatus must NOT have been added
        assertThat(captor.getAllValues(), not(hasItem(thirdStatus)));
        assertThat(getProtectedInt(ros, "statusCount"), is(3));

        // -----------------------------------------------------------------
        // 6. Fourth call – counter > limit, no status (neither the supplied nor
        //    another limit notice) should be added.
        // -----------------------------------------------------------------
        Status fourthStatus = new ErrorStatus("fourth", ros);
        ros.addStatusIfCountNotOverLimit(fourthStatus);
        // still only three adds total
        verify(mockStatusManager, times(3)).add(Mockito.<Status>any());
        assertThat(getProtectedInt(ros, "statusCount"), is(4));
    }

    // -----------------------------------------------------------------
    // Helper methods to read/write protected int fields via reflection
    // -----------------------------------------------------------------
    private static int getProtectedInt(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getInt(target);
    }

    private static void setProtectedInt(Object target, String fieldName, int value) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setInt(target, value);
    }
}
