package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_addStatusIfCountNotOverLimit_9_STest {

    /**
     * Minimal concrete subclass of {@link ResilientOutputStreamBase} so that we can
     * instantiate it and invoke the protected {@code addStatusIfCountNotOverLimit}
     * method.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        /** No‑op implementation of {@link #write(int)}. */
        @Override
        public void write(int b) {
            // no‑op for the test
        }

        /** No‑op implementation of {@link #write(byte[],int,int)} – must be public
         *  because the method in the superclass is public. */
        @Override
        public void write(byte[] b, int off, int len) {
            // no‑op for the test
        }

        /** The abstract method that creates a fresh underlying stream.
         *  For the purpose of this test we can return a simple {@link ByteArrayOutputStream}. */
        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            return new ByteArrayOutputStream();
        }
    }

    @Test
    public void testAddStatusIfCountNotOverLimit() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – mocks for Context and StatusManager
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // --------------------------------------------------------------------
        // Arrange – instance under test
        // --------------------------------------------------------------------
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase();
        ros.setContext(mockContext);

        // Force a tiny limit (2) so we can easily hit the “over limit” branch.
        java.lang.reflect.Field limitField = ResilientOutputStreamBase.class
                .getDeclaredField("statusCountLimit");
        limitField.setAccessible(true);
        limitField.setInt(ros, 2);

        // Reset the internal counter to a known state (0).
        java.lang.reflect.Field countField = ResilientOutputStreamBase.class
                .getDeclaredField("statusCount");
        countField.setAccessible(true);
        countField.setInt(ros, 0);

        // --------------------------------------------------------------------
        // Act – add three statuses; the third should be ignored.
        // --------------------------------------------------------------------
        Status s1 = new ErrorStatus("first error", ros);
        Status s2 = new InfoStatus("first info", ros);
        Status s3 = new ErrorStatus("second error – should be ignored", ros);

        ros.addStatusIfCountNotOverLimit(s1); // count = 1
        ros.addStatusIfCountNotOverLimit(s2); // count = 2 (reaches limit)
        ros.addStatusIfCountNotOverLimit(s3); // count = 3 (over limit)

        // --------------------------------------------------------------------
        // Assert – verify that only the first two statuses were added.
        // --------------------------------------------------------------------
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(s1);
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(s2);
        Mockito.verify(mockStatusManager, Mockito.never()).add(s3);

        // Additionally ensure that exactly two add(...) calls were made in total.
        Mockito.verify(mockStatusManager, Mockito.times(2)).add(Mockito.any(Status.class));
    }
}
