package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RollingFileAppender_setFile_3_SBTest {

    private ContextBase context;

    @Before
    public void setUp() {
        // a fresh context for every test case
        context = new ContextBase();
    }

    @After
    public void tearDown() {
        // nothing to clean up for now
    }

    @Test
    public void testSetFile() {
        // ------------------------------------------------------------
        // 1) When a rolling policy is already set and a non‑null file
        //    is supplied, RollingFileAppender#setFile must log two errors
        //    and still set the file name.
        // ------------------------------------------------------------
        RollingFileAppender<Object> appenderWithPolicy = new RollingFileAppender<>();
        appenderWithPolicy.setContext(context);
        RollingPolicy mockPolicy = mock(RollingPolicy.class);
        appenderWithPolicy.setRollingPolicy(mockPolicy);
        // start the appender so that internal state is initialised
        appenderWithPolicy.start();

        // Spy so we can verify protected addError calls
        @SuppressWarnings("unchecked")
        RollingFileAppender<Object> spyWithPolicy = spy(appenderWithPolicy);
        // the spy must retain the already‑started state
        spyWithPolicy.setFile("test.log");

        // Two error messages are expected (the generic message + the MORE_INFO URL)
        verify(spyWithPolicy, times(2)).addError(anyString());
        // The file name must have been stored by the super implementation
        assertEquals("test.log", spyWithPolicy.getFile());

        // ------------------------------------------------------------
        // 2) When no policy is set, calling setFile with a non‑null value
        //    must NOT produce any error messages.
        // ------------------------------------------------------------
        RollingFileAppender<Object> appenderNoPolicy = new RollingFileAppender<>();
        appenderNoPolicy.setContext(context);
        appenderNoPolicy.start();

        @SuppressWarnings("unchecked")
        RollingFileAppender<Object> spyNoPolicy = spy(appenderNoPolicy);
        spyNoPolicy.setFile("another.log");

        verify(spyNoPolicy, never()).addError(anyString());
        assertEquals("another.log", spyNoPolicy.getFile());

        // ------------------------------------------------------------
        // 3) When the file argument is null, even if a policy is present,
        //    no error should be logged and the internal file reference stays null.
        // ------------------------------------------------------------
        RollingFileAppender<Object> appenderNullFile = new RollingFileAppender<>();
        appenderNullFile.setContext(context);
        appenderNullFile.setRollingPolicy(mock(RollingPolicy.class));
        appenderNullFile.start();

        @SuppressWarnings("unchecked")
        RollingFileAppender<Object> spyNullFile = spy(appenderNullFile);
        spyNullFile.setFile(null);

        verify(spyNullFile, never()).addError(anyString());
        assertNull(spyNullFile.getFile());
    }
}
