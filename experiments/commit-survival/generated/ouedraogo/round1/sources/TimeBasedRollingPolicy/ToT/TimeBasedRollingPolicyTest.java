package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TimeBasedRollingPolicyTest {

    /* --------------------------------------------------------------
     * Helper / stub implementations that are needed because many
     * collaborators are interfaces (or abstract classes) and the task
     * explicitly forbids the use of mocking frameworks.
     * -------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – all methods are no‑ops. */
    private static class DummyContext implements Context {
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void reset() {}
    }

    /** Stub {@link ArchiveRemover} that records the arguments it receives. */
    private static class StubArchiveRemover implements ArchiveRemover {
        int maxHistory = -1;
        long totalSizeCap = -1L;
        Instant cleanedAt = null;
        @Override public void clean(Instant instant) { cleanedAt = instant; }
        @Override public void setMaxHistory(int maxHistory) { this.maxHistory = maxHistory; }
        @Override public void setTotalSizeCap(long totalSizeCap) { this.totalSizeCap = totalSizeCap; }
        @Override public Future<?> cleanAsynchronously(Instant now) {
            cleanedAt = now;
            return CompletableFuture.completedFuture(null);
        }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addInfo(String s) {}
        @Override public void addInfo(String s, Throwable t) {}
        @Override public void addWarn(String s) {}
        @Override public void addWarn(String s, Throwable t) {}
        @Override public void addError(String s) {}
        @Override public void addError(String s, Throwable t) {}
    }

    /** Stub {@link TimeBasedFileNamingAndTriggeringPolicy}. */
    private static class StubTimeBasedPolicy implements TimeBasedFileNamingAndTriggeringPolicy<Object> {
        String elapsedFileName = "elapsed.log";
        String currentFileNameWithoutComp = "current.log";
        StubArchiveRemover remover = new StubArchiveRemover();
        long currentTime = System.currentTimeMillis();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addInfo(String s) {}
        @Override public void addInfo(String s, Throwable t) {}
        @Override public void addWarn(String s) {}
        @Override public void addWarn(String s, Throwable t) {}
        @Override public void addError(String s) {}
        @Override public void addError(String s, Throwable t) {}

        @Override public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<Object> tbrp) {}
        @Override public String getElapsedPeriodsFileName() { return elapsedFileName; }
        @Override public String getCurrentPeriodsFileNameWithoutCompressionSuffix() { return currentFileNameWithoutComp; }
        @Override public ArchiveRemover getArchiveRemover() { return remover; }
        @Override public long getCurrentTime() { return currentTime; }
        @Override public void setCurrentTime(long now) { this.currentTime = now; }

        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }

        @Override public boolean isTriggeringEvent(File activeFile, Object event) { return false; }
    }

    /** Stub {@link Compressor} that records the arguments of asyncCompress. */
    private static class StubCompressor extends Compressor {
        final List<String[]> asyncCalls = new ArrayList<>();

        public StubCompressor(CompressionMode mode) { super(mode); }

        @Override
        public Future<?> asyncCompress(String nameOfFile2Compress,
                                      String nameOfCompressedFile,
                                      String innerEntryName) throws RolloverFailure {
            asyncCalls.add(new String[]{nameOfFile2Compress, nameOfCompressedFile, innerEntryName});
            return CompletableFuture.completedFuture(null);
        }

        @Override public void compress(String nameOfFile2Compress,
                                       String nameOfCompressedFile,
                                       String innerEntryName) {}
    }

    /** Stub {@link RenameUtil} that records the source/target of rename. */
    private static class StubRenameUtil extends RenameUtil {
        String src;
        String target;

        @Override
        public void rename(String src, String target) throws RolloverFailure {
            this.src = src;
            this.target = target;
        }
    }

    /** A concrete subclass that allows us to inject a fake “parent raw file” value. */
    private static class TestableTimeBasedRollingPolicy extends TimeBasedRollingPolicy<Object> {
        private String fakeParentRaw = null;

        @Override
        protected String getParentsRawFileProperty() {
            return fakeParentRaw;
        }

        public void setFakeParentRaw(String s) {
            this.fakeParentRaw = s;
        }
    }

    /* --------------------------------------------------------------
     * 1.  transformFileNamePattern2ZipEntry
     * -------------------------------------------------------------- */
    @Test
    public void transformFileNamePattern2ZipEntry_usesSlashifyAndAfterLastSlash() throws Exception {
        TestableTimeBasedRollingPolicy policy = new TestableTimeBasedRollingPolicy();
        // Use reflection to make the method accessible
        java.lang.reflect.Method m = TimeBasedRollingPolicy.class
                .getDeclaredMethod("transformFileNamePattern2ZipEntry", String.class);
        m.setAccessible(true);
        String input = "logs/app-%d{yyyy-MM-dd}.log.gz";
        String result = (String) m.invoke(policy, input);
        // slashify replaces system‑dependent separators with '/', afterLastSlash keeps only the file name
        assertThat(result, is("app-%d{yyyy-MM-dd}.log.gz"));
    }

    /* --------------------------------------------------------------
     * 2.  getActiveFileName – when the parent does NOT specify a file
     * -------------------------------------------------------------- */
    @Test
    public void getActiveFileName_returnsCurrentPeriodWhenParentRawIsNull() {
        TestableTimeBasedRollingPolicy policy = new TestableTimeBasedRollingPolicy();
        policy.setFakeParentRaw(null);
        StubTimeBasedPolicy stubPolicy = new StubTimeBasedPolicy();
        stubPolicy.currentFileNameWithoutComp = "mylog-2023-01-01.log";
        policy.setTimeBasedFileNamingAndTriggeringPolicy(stubPolicy);

        String active = policy.getActiveFileName();
        assertEquals("mylog-2023-01-01.log", active);
    }

    /* --------------------------------------------------------------
     * 3.  getActiveFileName – when the parent DOES specify a file
     * -------------------------------------------------------------- */
    @Test
    public void getActiveFileName_returnsParentRawWhenSet() {
        TestableTimeBasedRollingPolicy policy = new TestableTimeBasedRollingPolicy();
        policy.setFakeParentRaw("/var/log/app.log");
        // the stub naming policy should not be consulted in this case
        StubTimeBasedPolicy stubPolicy = new StubTimeBasedPolicy();
        stubPolicy.currentFileNameWithoutComp = "should-not-be-used.log";
        policy.setTimeBasedFileNamingAndTriggeringPolicy(stubPolicy);

        String active = policy.getActiveFileName();
        assertEquals("/var/log/app.log", active);
    }

    /* --------------------------------------------------------------
     * 4.  renameRawAndAsyncCompress – verifies rename + async compress flow
     * -------------------------------------------------------------- */
    @Test
    public void renameRawAndAsyncCompress_renamesParentAndCallsAsyncCompress() throws Exception {
        TestableTimeBasedRollingPolicy policy = new TestableTimeBasedRollingPolicy();
        policy.setFakeParentRaw("src.log");

        // inject stub RenameUtil
        StubRenameUtil renameUtil = new StubRenameUtil();
        java.lang.reflect.Field renameField = TimeBasedRollingPolicy.class.getDeclaredField("renameUtil");
        renameField.setAccessible(true);
        renameField.set(policy, renameUtil);

        // inject stub Compressor
        StubCompressor compressor = new StubCompressor(CompressionMode.GZ);
        java.lang.reflect.Field compField = TimeBasedRollingPolicy.class.getDeclaredField("compressor");
        compField.setAccessible(true);
        compField.set(policy, compressor);

        // invoke the protected method via reflection
        java.lang.reflect.Method m = TimeBasedRollingPolicy.class
                .getDeclaredMethod("renameRawAndAsyncCompress", String.class, String.class);
        m.setAccessible(true);
        String compressedFile = "dest.log.gz";
        String innerEntry = "dest.log";

        Future<?> future = (Future<?>) m.invoke(policy, compressedFile, innerEntry);
        assertNotNull(future);
        // verify rename was performed
        assertEquals("src.log", renameUtil.src);
        assertThat(renameUtil.target, startsWith(compressedFile));
        assertThat(renameUtil.target, endsWith(".tmp"));

        // verify asyncCompress received the temporary file as source
        assertEquals(1, compressor.asyncCalls.size());
        String[] call = compressor.asyncCalls.get(0);
        assertEquals(renameUtil.target, call[0]);          // source = temporary file
        assertEquals(compressedFile, call[1]);            // target = final compressed name
        assertEquals(innerEntry, call[2]);                // inner entry name unchanged
    }

    /* --------------------------------------------------------------
     * 5.  getMaxHistory / setMaxHistory
     * -------------------------------------------------------------- */
    @Test
    public void maxHistoryGetterSetterWork() {
        TestableTimeBasedRollingPolicy policy = new TestableTimeBasedRollingPolicy();
        assertEquals(CoreConstants.UNBOUNDED_HISTORY, policy.getMaxHistory());

        policy.setMaxHistory(7);
        assertEquals(7, policy.getMaxHistory());
    }

    /* --------------------------------------------------------------
     * 6.  setTotalSizeCap stores the value and logs an info message
     * -------------------------------------------------------------- */
    @Test
    public void setTotalSizeCap_updatesField() {
        TestableTimeBasedRollingPolicy policy = new TestableTimeBasedRollingPolicy();
        FileSize size = new FileSize(1024L);
        policy.setTotalSizeCap(size);
        // use reflection to read the private field
        try {
            java.lang.reflect.Field f = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
            f.setAccessible(true);
            FileSize stored = (FileSize) f.get(policy);
            assertEquals(1024L, stored.getSize());
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }
    }

    /* --------------------------------------------------------------
     * 7.  toString contains class name and hash code
     * -------------------------------------------------------------- */
    @Test
    public void toString_containsClassNameAndHashCode() {
        TestableTimeBasedRollingPolicy policy = new TestableTimeBasedRollingPolicy();
        String s = policy.toString();
        assertThat(s, startsWith("c.q.l.core.rolling.TimeBasedRollingPolicy@"));
        // the part after '@' must be the hash code of the instance
        String hashPart = s.substring(s.indexOf('@') + 1);
        assertEquals(Integer.toHexString(System.identityHashCode(policy)), hashPart);
    }

    /* --------------------------------------------------------------
     * 8.  isTriggeringEvent delegates to the underlying policy
     * -------------------------------------------------------------- */
    @Test
    public void isTriggeringEvent_delegatesToNamingPolicy() {
        TestableTimeBasedRollingPolicy policy = new TestableTimeBasedRollingPolicy();
        StubTimeBasedPolicy stubPolicy = new StubTimeBasedPolicy() {
            @Override public boolean isTriggeringEvent(File activeFile, Object event) {
                return true; // force true for the test
            }
        };
        policy.setTimeBasedFileNamingAndTriggeringPolicy(stubPolicy);
        assertTrue(policy.isTriggeringEvent(new File("dummy"), new Object()));
    }

    /* --------------------------------------------------------------
     * 9.  waitForAsynchronousJobToStop handles a future that throws TimeoutException
     * -------------------------------------------------------------- */
    @Test
    public void waitForAsynchronousJobToStop_handlesTimeoutGracefully() throws Exception {
        TestableTimeBasedRollingPolicy policy = new TestableTimeBasedRollingPolicy();

        // a Future that always throws TimeoutException when get() is called
        Future<?> badFuture = new Future<Object>() {
            @Override public boolean cancel(boolean mayInterruptIfRunning) { return false; }
            @Override public boolean isCancelled() { return false; }
            @Override public boolean isDone() { return false; }
            @Override public Object get() throws InterruptedException, ExecutionException { return null; }
            @Override public Object get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
                throw new TimeoutException("simulated timeout");
            }
        };

        // invoke the private method via reflection
        java.lang.reflect.Method m = TimeBasedRollingPolicy.class
                .getDeclaredMethod("waitForAsynchronousJobToStop", Future.class, String.class);
        m.setAccessible(true);
        // should not throw any exception
        m.invoke(policy, badFuture, "test-job");
    }
}
