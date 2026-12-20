package ch.qos.logback.core;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.LoggingEvent;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class FileAppender_writeOut_14_SBTest {

    // Simple layout that returns the raw message (no newline)
    private static class SimpleLayout extends LayoutBase<ILoggingEvent> {
        @Override
        public String doLayout(ILoggingEvent event) {
            return event.getMessage();
        }
    }

    @Test
    public void testWriteOut() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a FileAppender instance (spy) with a simple layout and a
        // controllable output stream.
        // --------------------------------------------------------------------
        FileAppender<ILoggingEvent> realAppender = new FileAppender<ILoggingEvent>() {
            // expose a public method that simply delegates to the protected writeOut
            public void publicWriteOut(ILoggingEvent e) throws Exception {
                // use reflection to call the protected writeOut defined in FileAppender
                Method m = FileAppender.class.getDeclaredMethod("writeOut", Object.class);
                m.setAccessible(true);
                m.invoke(this, e);
            }
        };
        // set a simple layout
        realAppender.setLayout(new SimpleLayout());

        // replace the internal output stream with a ByteArrayOutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        // the field is declared in OutputStreamAppender (superclass)
        Field outField = OutputStreamAppender.class.getDeclaredField("outputStream");
        outField.setAccessible(true);
        outField.set(realAppender, baos);

        // create a spy so we can verify calls to safeWriteOut
        @SuppressWarnings("unchecked")
        FileAppender<ILoggingEvent> appender = (FileAppender<ILoggingEvent>) Mockito.spy(realAppender);

        // stub safeWriteOut to do nothing (we only want to know that it was invoked)
        doNothing().when(appender).safeWriteOut(any());

        // --------------------------------------------------------------------
        // 1) Non‑prudent mode: writeOut should delegate to super.writeOut,
        //    i.e. the message must appear in the ByteArrayOutputStream.
        // --------------------------------------------------------------------
        // ensure prudent flag is false
        Field prudentField = FileAppender.class.getDeclaredField("prudent");
        prudentField.setAccessible(true);
        prudentField.setBoolean(appender, false);

        // create a logging event with a known message
        ILoggingEvent event = new LoggingEvent(
                "fqcn",               // logger name (ignored by SimpleLayout)
                null,                // Logger (null is fine for our layout)
                ch.qos.logback.classic.Level.INFO,
                "non‑prudent‑msg",
                null,
                null);

        // invoke the protected writeOut via the public helper
        ((FileAppender_writeOut_14_SBTest) null).getClass(); // dummy to avoid unused warning
        ((FileAppender<ILoggingEvent>) appender).publicWriteOut(event);

        // verify safeWriteOut was NOT called
        verify(appender, never()).safeWriteOut(any());

        // verify the message was written to the stream
        assertEquals("non‑prudent‑msg", baos.toString());

        // --------------------------------------------------------------------
        // 2) Prudent mode: writeOut should call safeWriteOut and NOT write
        //    directly to the output stream.
        // --------------------------------------------------------------------
        // reset the stream and the spy interactions
        baos.reset();
        clearInvocations(appender);
        // set prudent flag to true
        prudentField.setBoolean(appender, true);

        // invoke again
        ((FileAppender<ILoggingEvent>) appender).publicWriteOut(event);

        // safeWriteOut must have been called exactly once with the same event
        verify(appender, times(1)).safeWriteOut(event);

        // because safeWriteOut was stubbed to do nothing, the stream must stay empty
        assertEquals("", baos.toString());
    }
}
