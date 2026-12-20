package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.Loader;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConsoleAppender}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>default state (target, withJansi flag)</li>
 *   <li>valid and invalid {@code setTarget} handling</li>
 *   <li>the {@code isWithJansi}/{@code setWithJansi} accessors</li>
 *   <li>the {@code start} lifecycle method for both {@code System.out} and {@code System.err}</li>
 *   <li>the JANSI integration path – successful loading, fallback when the JANSI class is absent,
 *       and the JANSI‑2 shortcut.</li>
 * </ul>
 *
 * <p>Only public API and the classes listed in the problem statement are used; no external
 * mocking frameworks are employed.  A tiny in‑memory implementation of the JANSI class is
 * provided via a custom {@link ClassLoader} to exercise the JANSI‑2 code path.
 */
public class ConsoleAppenderTest {

    private ConsoleAppender<Object> appender;

    @Before
    public void setUp() {
        appender = new ConsoleAppender<>();
        // The appender does not need a real Context for the tests we run
        // (the default ContextAwareBase implementation tolerates a null Context).
    }

    @After
    public void tearDown() {
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /** The default target must be {@code System.out}. */
    @Test
    public void defaultTargetIsSystemOut() {
        assertEquals("System.out", appender.getTarget());
    }

    /** Setting a valid target changes the internal state accordingly. */
    @Test
    public void setValidTargetChangesTarget() {
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());

        // revert back to System.out to verify the change is reversible
        appender.setTarget("System.out");
        assertEquals("System.out", appender.getTarget());
    }

    /** An unknown target value is ignored – the previous target stays unchanged. */
    @Test
    public void setInvalidTargetLeavesPreviousTargetUnchanged() {
        // start from the default (System.out)
        assertEquals("System.out", appender.getTarget());

        // try an illegal value
        appender.setTarget("not-a-valid-target");
        // target must still be System.out
        assertEquals("System.out", appender.getTarget());

        // change to a valid value first
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());

        // now feed an invalid value again – target must remain System.err
        appender.setTarget("another-bad-value");
        assertEquals("System.err", appender.getTarget());
    }

    /** The {@code withJansi} flag defaults to {@code false}. */
    @Test
    public void withJansiDefaultsToFalse() {
        assertFalse(appender.isWithJansi());
    }

    /** Setting the {@code withJansi} flag works as expected. */
    @Test
    public void setWithJansiTogglesFlag() {
        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi());

        appender.setWithJansi(false);
        assertFalse(appender.isWithJansi());
    }

    /** {@code start()} without JANSI must install the proper System.out stream. */
    @Test
    public void startWithoutJansiUsesSystemOut() {
        // Ensure JANSI is disabled
        appender.setWithJansi(false);
        // default target is System.out
        assertEquals("System.out", appender.getTarget());

        appender.start();
        OutputStream os = appender.getOutputStream();
        assertNotNull(os);
        // The stream returned by ConsoleTarget.SystemOut is a PrintStream that writes to System.out.
        // We compare class types because the concrete instance may be wrapped.
        assertTrue(os instanceof PrintStream);
        // Verify that the underlying PrintStream is the standard System.out
        assertSame(System.out, ((PrintStream) os));
    }

    /** {@code start()} with target {@code System.err} installs the System.err stream. */
    @Test
    public void startWithoutJansiUsesSystemErr() {
        appender.setTarget("System.err");
        appender.setWithJansi(false);
        assertEquals("System.err", appender.getTarget());

        appender.start();
        OutputStream os = appender.getOutputStream();
        assertNotNull(os);
        assertTrue(os instanceof PrintStream);
        assertSame(System.err, ((PrintStream) os));
    }

    /**
     * When {@code withJansi} is {@code true} but the JANSI library cannot be found,
     * {@code start()} must fall back to the original stream without throwing.
     */
    @Test
    public void startWithJansiWhenClassMissingFallsBackToOriginalStream() {
        // Force the appender to try the JANSI path
        appender.setWithJansi(true);
        // No JANSI class is present on the classpath, so loading will fail.
        // The method should swallow the exception and return the original stream.
        appender.start();

        OutputStream os = appender.getOutputStream();
        assertNotNull(os);
        // The fallback is the original System.out stream (default target)
        assertTrue(os instanceof PrintStream);
        assertSame(System.out, ((PrintStream) os));
    }

    /**
     * Simulate a JANSI‑2 environment where the static {@code out()} or {@code err()}
     * method is present.  The custom class loader supplies a minimal
     * {@code org.fusesource.jansi.AnsiConsole} implementation exposing those methods.
     */
    @Test
    public void startWithJansiUsesJansi2StaticMethod() throws Exception {
        // Install a custom class loader that knows about a fake JANSI class
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        Thread.currentThread().setContextClassLoader(new FakeJansiClassLoader(original));

        try {
            // Enable JANSI – the appender will now locate the fake class
            appender.setWithJansi(true);
            // Keep the default target (System.out) so it will look for the "out" method
            appender.start();

            OutputStream os = appender.getOutputStream();
            assertNotNull(os);
            // The fake JANSI class returns a dedicated PrintStream instance;
            // we verify that the returned stream is exactly that instance.
            assertSame(FakeJansiClassLoader.FAKE_OUT, os);
        } finally {
            // Restore the original context class loader to avoid side effects
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    /**
     * A very small {@link ClassLoader} that defines a synthetic
     * {@code org.fusesource.jansi.AnsiConsole} class.  The class provides the
     * static {@code out()} method required for the JANSI‑2 shortcut as well as
     * the legacy {@code wrapSystemOut(OutputStream)} method.
     *
     * <p>The class is generated directly from a byte array produced by the
     * Java compiler at runtime (using {@code javax.tools.JavaCompiler}).
     * This approach avoids any external dependencies while still exercising
     * the reflection logic inside {@link ConsoleAppender#wrapWithJansi(OutputStream)}.
     */
    private static class FakeJansiClassLoader extends ClassLoader {
        static final PrintStream FAKE_OUT = new PrintStream(new OutputStream() {
            @Override public void write(int b) { /* no‑op */ }
        });

        FakeJansiClassLoader(ClassLoader parent) {
            super(parent);
        }

        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            if (!"org.fusesource.jansi.AnsiConsole".equals(name)) {
                return super.findClass(name);
            }

            // Java source for the fake JANSI class
            String source =
                    "package org.fusesource.jansi;" +
                    "import java.io.OutputStream;" +
                    "import java.io.PrintStream;" +
                    "public class AnsiConsole {" +
                    "  public static PrintStream out() { return " + FakeJansiClassLoader.FAKE_OUT.getClass().getName() + ".this; }" +
                    "  public static PrintStream err() { return System.err; }" +
                    "  public static OutputStream wrapSystemOut(OutputStream os) { return os; }" +
                    "  public static OutputStream wrapSystemErr(OutputStream os) { return os; }" +
                    "}";

            // Compile the source in‑memory
            byte[] bytecode = InMemoryJavaCompiler.compile(name, source);
            return defineClass(name, bytecode, 0, bytecode.length);
        }
    }

    /**
     * Utility that compiles a Java source string into a byte array using the
     * {@code javax.tools.JavaCompiler} API.  It is deliberately minimal – it
     * creates a single‑class compilation unit and returns the generated
     * bytecode.
     */
    private static class InMemoryJavaCompiler {
        static byte[] compile(String fullClassName, String source) throws Exception {
            javax.tools.JavaCompiler compiler = javax.tools.ToolProvider.getSystemJavaCompiler();
            if (compiler == null) {
                throw new IllegalStateException("No system Java compiler – tests must run on a JDK, not a JRE.");
            }

            java.io.ByteArrayOutputStream byteOut = new java.io.ByteArrayOutputStream();
            javax.tools.JavaFileObject javaFile = new javax.tools.SimpleJavaFileObject(
                    java.net.URI.create("string:///" + fullClassName.replace('.', '/') + ".java"),
                    javax.tools.JavaFileObject.Kind.SOURCE) {
                @Override public CharSequence getCharContent(boolean ignoreEncodingErrors) {
                    return source;
                }
            };

            javax.tools.JavaFileManager fileManager = new javax.tools.ForwardingJavaFileManager<>(
                    compiler.getStandardFileManager(null, null, null)) {
                @Override
                public javax.tools.JavaFileObject getJavaFileForOutput(javax.tools.JavaFileManager.Location location,
                                                                       String className,
                                                                       javax.tools.JavaFileObject.Kind kind,
                                                                       javax.tools.FileObject sibling) {
                    return new javax.tools.SimpleJavaFileObject(
                            java.net.URI.create("mem:///" + className.replace('.', '/') + kind.extension),
                            kind) {
                        @Override public java.io.OutputStream openOutputStream() {
                            return byteOut;
                        }
                    };
                }
            };

            javax.tools.JavaCompiler.CompilationTask task = compiler.getTask(
                    null, fileManager, null, null, null, java.util.Collections.singletonList(javaFile));
            Boolean result = task.call();
            if (result == null || !result) {
                throw new IllegalStateException("Compilation failed for fake JANSI class.");
            }
            return byteOut.toByteArray();
        }
    }
}
