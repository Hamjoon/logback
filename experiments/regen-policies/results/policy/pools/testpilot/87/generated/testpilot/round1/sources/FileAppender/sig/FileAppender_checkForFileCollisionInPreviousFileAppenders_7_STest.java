package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.LifeCycleBase;
import ch.qos.logback.core.spi.Appender;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class FileAppender_checkForFileCollisionInPreviousFileAppenders_7_STest {

    /**
     * A thin wrapper that makes the protected method {@code checkForFileCollisionInPreviousFileAppenders}
     * visible for testing.
     */
    private static class TestableFileAppender extends FileAppender<Object> {
        boolean invokeCheck() {
            return super.checkForFileCollisionInPreviousFileAppenders();
        }
    }

    @Test
    public void testCheckForFileCollisionInPreviousFileAppenders() {
        // -----------------------------------------------------------------
        // 1. Set‑up a mock Context that will return a list of appenders.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);

        // -----------------------------------------------------------------
        // 2. Create a previous FileAppender that uses a specific file.
        // -----------------------------------------------------------------
        TestableFileAppender previous = new TestableFileAppender();
        previous.setName("previous");
        previous.setFile("collision.log");
        previous.setContext(mockContext);
        // No need to start the appender – the method only reads the file name.

        // -----------------------------------------------------------------
        // 3. Create the appender under test that uses the SAME file.
        // -----------------------------------------------------------------
        TestableFileAppender underTest = new TestableFileAppender();
        underTest.setName("underTest");
        underTest.setFile("collision.log"); // same file → collision expected
        underTest.setContext(mockContext);

        // -----------------------------------------------------------------
        // 4. Assemble the appender list in the order they would appear in the
        //    context (previous first, then the one we are testing).
        // -----------------------------------------------------------------
        List<Appender<Object>> appenderList = new ArrayList<>();
        appenderList.add(previous);
        appenderList.add(underTest);

        // -----------------------------------------------------------------
        // 5. Program the mock Context to return the list when queried.
        // -----------------------------------------------------------------
        Mockito.when(mockContext.getObject(CoreConstants.APPENDER_LIST))
               .thenReturn(appenderList);

        // -----------------------------------------------------------------
        // 6. Invoke the method – a collision should be detected.
        // -----------------------------------------------------------------
        boolean collisionDetected = underTest.invokeCheck();
        assertTrue("A file collision should be reported when two FileAppenders share the same file.", collisionDetected);

        // Verify that an error status was added to the appender's status manager.
        StatusManager sm = underTest.getStatusManager();
        assertNotNull("StatusManager must not be null", sm);
        boolean hasError = sm.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("collision.log"));
        assertTrue("An error status containing the colliding file name should be recorded.", hasError);

        // -----------------------------------------------------------------
        // 7. Now change the file of the appender under test so that there is
        //    no collision and verify that the method returns false.
        // -----------------------------------------------------------------
        underTest.setFile("no‑collision.log");
        boolean noCollision = underTest.invokeCheck();
        assertFalse("No collision should be reported when the file names differ.", noCollision);
    }
}
