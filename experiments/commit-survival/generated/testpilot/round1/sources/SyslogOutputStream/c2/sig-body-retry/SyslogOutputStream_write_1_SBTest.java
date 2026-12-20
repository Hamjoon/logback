package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.*;

public class SyslogOutputStream_write_1_SBTest {

    @Test
    public void testWrite() throws Exception {
        // -----------------------------------------------------------------
        // 1. Set up a dummy server socket that explicitly binds to the IPv4
        //    loop‑back address.  This avoids problems on platforms where the
        //    default bind may be IPv6 only (which would make a connection to
        //    "127.0.0.1" fail and cause the accept() to time‑out).
        // -----------------------------------------------------------------
        ServerSocket serverSocket = new ServerSocket();
        serverSocket.bind(new InetSocketAddress("127.0.0.1", 0)); // pick an available port
        int port = serverSocket.getLocalPort();

        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<Socket> serverSideFuture = executor.submit(() -> serverSocket.accept());

        // -----------------------------------------------------------------
        // 2. Create the SyslogOutputStream that will connect to the dummy server.
        // -----------------------------------------------------------------
        SyslogOutputStream syslogOut = new SyslogOutputStream("127.0.0.1", port);

        // -----------------------------------------------------------------
        // 3. Wait for the client side to connect (or fail quickly).  The
        //    accept() should now succeed because the server is bound to the
        //    same IPv4 address the client uses.
        // -----------------------------------------------------------------
        Socket serverSide = serverSideFuture.get(5, TimeUnit.SECONDS);
        // we do not need the socket for the test – just close it.
        serverSide.close();
        serverSocket.close();
        executor.shutdownNow();

        // -----------------------------------------------------------------
        // 4. Replace the internal ByteArrayOutputStream (baos) with a fresh one
        //    that we can inspect after the write operation.
        // -----------------------------------------------------------------
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        baosField.set(syslogOut, baos);

        // -----------------------------------------------------------------
        // 5. Perform the write operation using a slice of a source array.
        // -----------------------------------------------------------------
        byte[] source = new byte[] {10, 20, 30, 40, 50, 60};
        syslogOut.write(source, 1, 3); // expected to write 20,30,40

        // -----------------------------------------------------------------
        // 6. Verify that only the selected slice was written to the internal buffer.
        // -----------------------------------------------------------------
        byte[] expected = new byte[] {20, 30, 40};
        assertArrayEquals(
                "SyslogOutputStream should write the correct slice of the array",
                expected,
                baos.toByteArray()
        );

        // -----------------------------------------------------------------
        // 7. Additional sanity check: a zero‑length write must leave the buffer unchanged.
        // -----------------------------------------------------------------
        syslogOut.write(source, 2, 0);
        assertArrayEquals(
                "Zero‑length write must leave buffer unchanged",
                expected,
                baos.toByteArray()
        );
    }
}
