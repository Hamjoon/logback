package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingFileAppender;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.locks.Lock;

import static org.junit.Assert.*;

public class RollingFileAppender_rollover_5_SBDTest {

    @Test
    public void testRollover() throws Exception {
        // Create a spy so we can verify internal calls without performing real I/O.
        RollingFileAppender<Object> appender = Mockito.spy(new RollingFileAppender<>());

        // Stub the three protected methods that rollover() delegates to.
        Mockito.doNothing().when(appender).closeOutputStream();
        Mockito.doNothing().when(appender).attemptRollover();
        Mockito.doNothing().when(appender).attemptOpenFile();

        // Invoke the method under test.
        appender.rollover();

        // Verify that the three steps were executed in the correct order.
        InOrder inOrder = Mockito.inOrder(appender);
        inOrder.verify(appender).closeOutputStream();
        inOrder.verify(appender).attemptRollover();
        inOrder.verify(appender).attemptOpenFile();

        // Additionally, ensure that the internal lock is released after the call.
        // The lock field is named "streamWriteLock" in OutputStreamAppender.
        Field lockField = RollingFileAppender.class.getDeclaredField("streamWriteLock");
        lockField.setAccessible(true);
        Lock lock = (Lock) lockField.get(appender);

        // The lock should be free; tryLock() must succeed and then we release it.
        assertTrue("Lock should be released after rollover()", lock.tryLock());
        lock.unlock();
    }
}
