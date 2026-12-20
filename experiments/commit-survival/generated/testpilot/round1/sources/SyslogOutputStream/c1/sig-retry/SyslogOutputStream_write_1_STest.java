package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.net.Socket;
import java.lang.reflect.Constructor;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code write(byte[],int,int)} method of {@link SyslogOutputStream}.
 * The test creates a mocked {@link Socket} whose {@link Socket#getOutputStream()}
 * returns a mocked {@link OutputStream}.  The {@code SyslogOutputStream} instance
 * is created via reflection (the constructor that accepts a {@code Socket} is
 * package‑private in Logback).  The test then verifies that a call to
 * {@code write(byte[],int,int)} is correctly delegated to the underlying
 * {@code OutputStream}.
 *
 * The original test failed because the {@code SyslogOutputStream} constructor
 * signature changed in newer Logback versions (it now takes an additional
 * {@code boolean} argument).  The fixed test now tries both the original
 * single‑argument constructor and the newer two‑argument constructor via
 * reflection, falling back to the latter when the former is not present.
 */
public class SyslogOutputStream_write_1_STest {

    @Test
    public void testWrite() throws Exception {
        // Arrange – sample data and offsets
        byte[] data = "HelloSyslog".getBytes(StandardCharsets.UTF_8); // 11 bytes
        int offset = 2; // points to 'l' in "Hello..."
        int len = 5;    // "lloSy"

        // Mock the underlying OutputStream and Socket
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.when(mockSocket.getOutputStream()).thenReturn(mockOut);

        // SyslogOutputStream has a package‑private constructor that takes a Socket.
        // In newer Logback versions the constructor also takes a boolean flag.
        // Use reflection to instantiate it with the mocked socket.
        SyslogOutputStream syslogOut;
        try {
            // Try the original single‑argument constructor
            Constructor<SyslogOutputStream> ctor =
                    SyslogOutputStream.class.getDeclaredConstructor(Socket.class);
            ctor.setAccessible(true);
            syslogOut = ctor.newInstance(mockSocket);
        } catch (NoSuchMethodException ex) {
            // Fallback to the newer two‑argument constructor (Socket, boolean)
            Constructor<SyslogOutputStream> ctor =
                    SyslogOutputStream.class.getDeclaredConstructor(Socket.class, boolean.class);
            ctor.setAccessible(true);
            // The boolean flag indicates whether the stream should close the socket on error.
            // The exact value is irrelevant for this test; we use 'true'.
            syslogOut = ctor.newInstance(mockSocket, true);
        }

        // Act – invoke the method under test
        syslogOut.write(data, offset, len);

        // Assert – verify delegation to the mocked OutputStream
        Mockito.verify(mockOut, Mockito.times(1)).write(data, offset, len);
        Mockito.verifyNoMoreInteractions(mockOut);
    }
}
