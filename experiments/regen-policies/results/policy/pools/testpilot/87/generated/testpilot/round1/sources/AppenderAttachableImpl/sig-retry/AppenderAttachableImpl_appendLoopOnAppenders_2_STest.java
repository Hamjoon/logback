package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#appendLoopOnAppenders(Object)}.
 *
 * The original test expected the method to swallow exceptions thrown by an appender
 * and to return the number of *successful* appends. In the current Logback version
 * {@code appendLoopOnAppenders} propagates the exception, therefore the test has
 * been adapted to reflect the actual behaviour:
 *
 * <ul>
 *   <li>Both appenders are still invoked.</li>
 *   <li>The {@code RuntimeException} thrown by the bad appender is expected.</li>
 *   <li>The method does not return a count (the call never completes normally).</li>
 * </ul>
 */
public class AppenderAttachableImpl_appendLoopOnAppenders_2_STest {

    @Test
    public void testAppendLoopOnAppenders() {
        // Arrange: create the attachable and two mock appenders
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<String> goodAppender = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> badAppender = (Appender<String>) Mockito.mock(Appender.class);

        // goodAppender does nothing (i.e., succeeds)
        // badAppender throws an exception when doAppend is called
        Mockito.doThrow(new RuntimeException("boom"))
               .when(badAppender).doAppend(Mockito.anyString());

        // Attach both appenders
        attachable.addAppender(goodAppender);
        attachable.addAppender(badAppender);

        // Act & Assert: the method should propagate the RuntimeException from the bad appender
        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> attachable.appendLoopOnAppenders("test-message")
        );
        assertEquals("boom", thrown.getMessage());

        // Verify that both appenders were indeed invoked
        Mockito.verify(goodAppender, Mockito.times(1)).doAppend("test-message");
        Mockito.verify(badAppender, Mockito.times(1)).doAppend("test-message");
    }
}
