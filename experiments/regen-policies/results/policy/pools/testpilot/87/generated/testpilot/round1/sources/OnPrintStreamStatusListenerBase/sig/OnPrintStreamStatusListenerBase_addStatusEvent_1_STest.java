package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_addStatusEvent_1_STest {

    @Test
    public void testAddStatusEvent() {
        // Prepare a listener with a controllable PrintStream
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        listener.setPrintStream(ps);

        // 1. Adding a status before the listener is started must not produce any output
        listener.addStatusEvent(new InfoStatus("not started", new ContextAwareBase()));
        assertEquals("No output expected before start()", "", baos.toString());

        // 2. Start the listener and add a status – output should now be produced
        listener.start();
        listener.addStatusEvent(new InfoStatus("started ok", new ContextAwareBase()));
        String outputAfterStart = baos.toString();
        assertTrue("Output should contain the message after start()", 
                   outputAfterStart.contains("started ok"));

        // 3. Adding another status should append to the existing output
        listener.addStatusEvent(new InfoStatus("second message", new ContextAwareBase()));
        String finalOutput = baos.toString();
        assertTrue("Final output should contain the first message", 
                   finalOutput.contains("started ok"));
        assertTrue("Final output should contain the second message", 
                   finalOutput.contains("second message"));
    }
}
