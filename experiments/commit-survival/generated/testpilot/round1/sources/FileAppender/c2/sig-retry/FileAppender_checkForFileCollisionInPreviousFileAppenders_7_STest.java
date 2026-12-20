package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests the protected method {@code FileAppender#checkForFileCollisionInPreviousFileAppenders()}.
 * The test creates a mock {@link Context} that returns a list of previously registered
 * {@link FileAppender}s. By varying the file name of the previous appender we verify that
 * the method correctly detects a collision (returns {@code true}) and the absence of a
 * collision (returns {@code false}).
 */
public class FileAppender_checkForFileCollisionInPreviousFileAppenders_7_STest {

    /**
     * Simple concrete subclass that exposes the protected method for testing.
     */
    private static class TestFileAppender extends FileAppender<Object> {
        boolean exposeCheckForFileCollisionInPreviousFileAppenders() {
            return super.checkForFileCollisionInPreviousFileAppenders();
        }
    }

    @Test
    public void testCheckForFileCollisionInPreviousFileAppenders() {
        // --------------------------------------------------------------------
        // 1. Prepare a mock Context that will return a list of previously
        //    registered appenders when queried with the appropriate context key.
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        List<Appender<?>> previousAppenders = new ArrayList<>();

        // --------------------------------------------------------------------
        // 2. Create a previous FileAppender that will be placed in the context's
        //    list. Initially give it the same file name as the appender under test
        //    to provoke a collision.
        // --------------------------------------------------------------------
        TestFileAppender previous = new TestFileAppender();
        previous.setContext(mockContext);
        previous.setFile("collision.log");
        previous.start(); // make it a "real" appender
        previousAppenders.add(previous);

        // --------------------------------------------------------------------
        // 3. Configure the mock Context to return the list created above.
        //    The key used by Logback to store the list of appenders is the literal
        //    string "APPENDER_CONTEXT_KEY".
        // --------------------------------------------------------------------
        Mockito.when(mockContext.getObject("APPENDER_CONTEXT_KEY"))
               .thenReturn(previousAppenders);

        // --------------------------------------------------------------------
        // 4. Create the appender that we are actually testing.
        // --------------------------------------------------------------------
        TestFileAppender underTest = new TestFileAppender();
        underTest.setContext(mockContext);
        underTest.setFile("collision.log"); // same file → collision expected

        // --------------------------------------------------------------------
        // 5. Verify that a collision is detected.
        // --------------------------------------------------------------------
        assertTrue("Expected a file collision to be reported",
                underTest.exposeCheckForFileCollisionInPreviousFileAppenders());

        // --------------------------------------------------------------------
        // 6. Change the file of the previous appender so that there is no longer
        //    a collision and verify that the method now returns false.
        // --------------------------------------------------------------------
        previous.setFile("no-collision.log");
        assertFalse("Expected no file collision after changing the previous appender's file",
                underTest.exposeCheckForFileCollisionInPreviousFileAppenders());

        // --------------------------------------------------------------------
        // 7. Clean‑up: stop the appenders (good practice, though not required for the test).
        // --------------------------------------------------------------------
        underTest.stop();
        previous.stop();
    }
}
