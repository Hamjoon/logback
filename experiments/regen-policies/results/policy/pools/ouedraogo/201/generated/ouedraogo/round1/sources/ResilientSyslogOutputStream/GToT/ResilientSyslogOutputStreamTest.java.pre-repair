package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ResilientSyslogOutputStreamTest {

    private static final String VALID_HOST = "127.0.0.1";
    private static final int VALID_PORT = 514; // standard syslog port (UDP); the SyslogOutputStream uses UDP internally

    private ResilientSyslogOutputStream resilientStream;

    /*** Helper to create a fresh instance before each test ***/
    @Before
    public void setUp() throws Exception {
        // a fresh, valid instance for the majority of tests
        resilientStream = new ResilientSyslogOutputStream(VALID_HOST, VALID_PORT);
    }

    /*** Clean up after each test ***/
    @After
    public void tearDown() throws Exception {
        if (resilientStream != null) {
            resilientStream.close();
        }
    }

    /*** 1. public constructor – happy path ***/
    @Test
    public void constructor_validHostAndPort_createsInstance() throws Exception {
        ResilientSyslogOutputStream stream = new ResilientSyslogOutputStream(VALID_HOST, VALID_PORT);
        assertNotNull(stream);
        // the underlying os field is a SyslogOutputStream – we can verify via openNewOutputStream()
        assertThat(stream.openNewOutputStream(), instanceOf(SyslogOutputStream.class));
        stream.close();
    }

    /*** 2. public constructor – unknown host should throw UnknownHostException ***/
    @Test(expected = UnknownHostException.class)
    public void constructor_invalidHost_throwsUnknownHostException() throws Exception {
        new ResilientSyslogOutputStream("non.existent.host.name", VALID_PORT);
    }

    /*** 3. public constructor – illegal port (negative) should throw SocketException ***/
    @Test(expected = SocketException.class)
    public void constructor_illegalPort_throwsSocketException() throws Exception {
        // SyslogOutputStream validates the port number; using -1 forces a SocketException
        new ResilientSyslogOutputStream(VALID_HOST, -1);
    }

    /*** 4. getDescription (package‑private, but accessible from same package) ***/
    @Test
    public void getDescription_returnsCorrectString() {
        String expected = "syslog [" + VALID_HOST + ":" + VALID_PORT + "]";
        assertEquals(expected, resilientStream.getDescription());
    }

    /*** 5. openNewOutputStream – should return a fresh SyslogOutputStream with same host/port ***/
    @Test
    public void openNewOutputStream_returnsSyslogOutputStreamWithSameHostAndPort() throws IOException {
        OutputStream os = resilientStream.openNewOutputStream();
        assertThat(os, instanceOf(SyslogOutputStream.class));
        SyslogOutputStream syslogOs = (SyslogOutputStream) os;
        assertEquals(VALID_PORT, syslogOs.getPort());
        // host is not exposed directly; we rely on the fact that no exception is thrown
        syslogOs.close();
    }

    /*** 6. toString – must contain class name and identity hash code ***/
    @Test
    public void toString_containsClassNameAndIdentityHashCode() {
        String s = resilientStream.toString();
        assertTrue(s.startsWith("c.q.l.c.recovery.ResilientSyslogOutputStream@"));
        // the part after '@' must be the identity hash code in decimal
        String hashPart = s.substring(s.indexOf('@') + 1);
        int parsed = Integer.parseInt(hashPart);
        assertEquals(System.identityHashCode(resilientStream), parsed);
    }

    /*** 7. write(byte[]) – normal write should not throw ***/
    @Test
    public void write_byteArray_normalFlow() throws IOException {
        byte[] data = "Test message".getBytes("UTF-8");
        resilientStream.write(data, 0, data.length);
        // flushing forces the underlying stream to attempt sending the data
        resilientStream.flush();
        // No exception means the write path is functional
    }

    /*** 8. write(byte[]) – zero‑length write should be a no‑op and not fail ***/
    @Test
    public void write_zeroLengthArray_noException() throws IOException {
        byte[] empty = new byte[0];
        resilientStream.write(empty, 0, 0);
        resilientStream.flush(); // should be safe
    }

    /*** 9. write(int) – single‑byte write ***/
    @Test
    public void write_singleByte_normalFlow() throws IOException {
        resilientStream.write('A');
        resilientStream.flush();
    }

    /*** 10. close – after close further writes should raise IOException ***/
    @Test
    public void close_thenWrite_throwsIOException() throws IOException {
        resilientStream.close();
        try {
            resilientStream.write('B');
            fail("Expected IOException after writing to a closed stream");
        } catch (IOException e) {
            // Expected path
            assertThat(e.getMessage(), containsString("closed"));
        }
    }

    /*** 11. flush after close – should be harmless (no exception) ***/
    @Test
    public void flush_afterClose_noException() throws IOException {
        resilientStream.close();
        // According to OutputStream contract, flush on a closed stream may be ignored
        resilientStream.flush();
    }

    /*** 12. addRecoveryListener / removeRecoveryListener – basic API usage ***/
    @Test
    public void recoveryListener_addAndRemove_noException() {
        RecoveryListener listener = new RecoveryListener() {
            @Override public void addError(String msg) {}
            @Override public void addInfo(String msg) {}
            @Override public void addWarn(String msg) {}
        };
        // The base class provides these methods; they should accept the listener without error
        resilientStream.addRecoveryListener(listener);
        resilientStream.removeRecoveryListener(listener);
    }

    /*** 13. postIOFailure – simulate an I/O error and ensure it does not crash ***/
    @Test
    public void postIOFailure_withIOException_noCrash() {
        IOException simulated = new IOException("simulated failure");
        // The method is defined in the base class; we just verify it can be called
        resilientStream.postIOFailure(simulated);
        // No assertion – the absence of an exception is the success condition
    }
}
