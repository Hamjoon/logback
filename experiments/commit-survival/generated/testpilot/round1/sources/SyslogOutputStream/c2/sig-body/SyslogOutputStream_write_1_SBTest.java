package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class SyslogOutputStream_write_1_SBTest {

    @Test
    public void testWrite() throws Exception {
        // -----------------------------------------------------------------
        // 1. Set up a dummy server socket so that the SyslogOutputStream can
        //    successfully establish a TCP connection without contacting a real
        //    syslog daemon.
        // -----------------------------------------------------------------
        ServerSocket serverSocket = new ServerSocket(0);               // pick an available port
        int port = serverSocket.getLocalPort();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<Socket> serverSideFuture = executor.submit(() -> serverSocket.accept());

        // -----------------------------------------------------------------
        // 2. Create the SyslogOutputStream that will connect to the dummy server.
        // -----------------------------------------------------------------
        SyslogOutputStream syslogOut = new SyslogOutputStream("127.0.0.1", port);

        // Accept the client connection (or timeout) and then close the server side.
        Socket serverSide = serverSideFuture.get(5, TimeUnit.SECONDS);
        serverSide.close();
        serverSocket.close();
        executor.shutdownNow();

        // -----------------------------------------------------------------
        // 3. Replace the internal ByteArrayOutputStream (baos) with a fresh one
        //    that we can inspect after the write operation.
        // -----------------------------------------------------------------
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        baosField.set(syslogOut, baos);

        // -----------------------------------------------------------------
        // 4. Perform the write operation using a slice of a source array.
        // -----------------------------------------------------------------
        byte[] source = new byte[] {10, 20, 30, 40, 50, 60};
        syslogOut.write(source, 1, 3); // expected to write 20,30,40

        // -----------------------------------------------------------------
        // 5. Verify that only the selected slice was written to the internal buffer.
        // -----------------------------------------------------------------
        byte[] expected = new byte[] {20, 30, 40};
        assertArrayEquals("SyslogOutputStream should write the correct slice of the array",
                expected, baos.toByteArray());

        // -----------------------------------------------------------------
        // 6. Additional sanity check: a zero‑length write must leave the buffer unchanged.
        // -----------------------------------------------------------------
        syslogOut.write(source, 2, 0);
        assertArrayEquals("Zero‑length write must leave buffer unchanged",
                expected, baos.toByteArray());
    }
}
