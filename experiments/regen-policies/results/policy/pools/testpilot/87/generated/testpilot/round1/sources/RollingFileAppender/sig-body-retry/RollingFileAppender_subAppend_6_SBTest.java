package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class RollingFileAppender_subAppend_6_SBTest {

    @Test
    public void testSubAppend() throws Exception {
        // ----- arrange -------------------------------------------------------
        // temporary file for the appender output
        Path tempFile = Files.createTempFile("rolling", ".log");
        tempFile.toFile().deleteOnExit();

        // a simple layout that always returns the same string
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return "TEST_MESSAGE" + CoreConstants.LINE_SEPARATOR;
            }
        };

        // mock triggering policy – will signal that a rollover is required
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> mockPolicy = Mockito.mock(TriggeringPolicy.class);
        Object mockEvent = new Object(); // the event passed to subAppend
        Mockito.when(mockPolicy.isTriggeringEvent(Mockito.isNull(File.class), Mockito.eq(mockEvent)))
                .thenReturn(true);

        // create the real appender and configure it
        RollingFileAppender<Object> realAppender = new RollingFileAppender<>();
        realAppender.setContext(new ContextBase());               // use a concrete Context
        realAppender.setFile(tempFile.toAbsolutePath().toString());
        realAppender.setAppend(false);
        realAppender.setLayout(layout);
        realAppender.setTriggeringPolicy(mockPolicy);
        realAppender.start(); // initialise internal resources

        // spy the appender so we can verify that rollover() is invoked
        RollingFileAppender<Object> appender = Mockito.spy(realAppender);
        Mockito.doNothing().when(appender).rollover(); // avoid actual file rename

        // ----- act -----------------------------------------------------------
        // invoke the protected subAppend method via reflection
        Method subAppendMethod = RollingFileAppender.class.getDeclaredMethod("subAppend", Object.class);
        subAppendMethod.setAccessible(true);
        subAppendMethod.invoke(appender, mockEvent);

        // ----- assert ---------------------------------------------------------
        // 1. the triggering policy should have been consulted
        Mockito.verify(mockPolicy, Mockito.times(1))
                .isTriggeringEvent(Mockito.isNull(File.class), Mockito.eq(mockEvent));

        // 2. because the policy returned true, rollover() must have been called
        Mockito.verify(appender, Mockito.times(1)).rollover();

        // 3. the event must have been written to the file (i.e. super.subAppend executed)
        String fileContent = new String(Files.readAllBytes(tempFile));
        assertEquals("TEST_MESSAGE" + CoreConstants.LINE_SEPARATOR, fileContent);
    }
}
