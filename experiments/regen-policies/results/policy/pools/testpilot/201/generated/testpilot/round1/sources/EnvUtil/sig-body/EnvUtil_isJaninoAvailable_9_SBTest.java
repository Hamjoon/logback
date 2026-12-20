package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.*;
import javax.tools.*;
import java.io.*;
import java.net.URI;

/**
 * Tests {@link EnvUtil#isJaninoAvailable()} using custom class loaders that
 * either provide or hide the {@code org.codehaus.janino.ScriptEvaluator}
 * class.
 */
public class EnvUtil_isJaninoAvailable_9_SBTest {

    @Test
    public void testIsJaninoAvailable() throws Exception {
        // Loader that pretends Janino is present
        TestClassLoader presentLoader = new TestClassLoader(true);
        boolean present = invokeIsJaninoAvailable(presentLoader);
        assertTrue("Janino should be reported as available", present);

        // Loader that pretends Janino is absent
        TestClassLoader absentLoader = new TestClassLoader(false);
        boolean absent = invokeIsJaninoAvailable(absentLoader);
        assertFalse("Janino should be reported as unavailable", absent);
    }

    /**
     * Invokes {@code EnvUtil.isJaninoAvailable()} via reflection on the
     * supplied class loader.
     */
    private static boolean invokeIsJaninoAvailable(ClassLoader loader) throws Exception {
        Class<?> envUtilClass = loader.loadClass("ch.qos.logback.core.util.EnvUtil");
        Method m = envUtilClass.getMethod("isJaninoAvailable");
        return (Boolean) m.invoke(null);
    }

    /**
     * Custom class loader that can optionally supply a dummy
     * {@code org.codehaus.janino.ScriptEvaluator} class.
     */
    private static class TestClassLoader extends ClassLoader {
        private final boolean provideJanino;
        private final Map<String, byte[]> compiled = new HashMap<>();

        TestClassLoader(boolean provideJanino) throws IOException {
            super(TestClassLoader.class.getClassLoader());
            this.provideJanino = provideJanino;
            if (provideJanino) {
                compileDummyJaninoClass();
            }
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            // First, let parent load everything except the dummy Janino class
            if (!name.equals("org.codehaus.janino.ScriptEvaluator")) {
                return super.loadClass(name, resolve);
            }

            // If we are supposed to provide Janino, define it from the compiled bytes
            if (provideJanino) {
                byte[] bytes = compiled.get(name);
                if (bytes == null) {
                    throw new ClassNotFoundException(name);
                }
                Class<?> cls = defineClass(name, bytes, 0, bytes.length);
                if (resolve) {
                    resolveClass(cls);
                }
                return cls;
            }

            // Simulate missing Janino
            throw new ClassNotFoundException(name);
        }

        /**
         * Compiles a minimal {@code org.codehaus.janino.ScriptEvaluator} class
         * and stores its bytecode in {@link #compiled}.
         */
        private void compileDummyJaninoClass() throws IOException {
            String source = "package org.codehaus.janino;\n"
                    + "public class ScriptEvaluator { }\n";

            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            if (compiler == null) {
                throw new IllegalStateException("No Java compiler available. "
                        + "Run the test with a JDK, not a JRE.");
            }

            SimpleJavaFileObject fileObject = new InMemoryJavaFileObject(
                    "org.codehaus.janino.ScriptEvaluator", source);
            DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
            JavaFileManager fileManager = new InMemoryClassFileManager(
                    compiler.getStandardFileManager(diagnostics, null, null));

            JavaCompiler.CompilationTask task = compiler.getTask(
                    null, fileManager, diagnostics, null, null,
                    Collections.singletonList(fileObject));

            Boolean success = task.call();
            if (success == null || !success) {
                StringBuilder sb = new StringBuilder("Compilation failed:");
                for (Diagnostic<? extends JavaFileObject> d : diagnostics.getDiagnostics()) {
                    sb.append("\n").append(d);
                }
                throw new IllegalStateException(sb.toString());
            }

            // Retrieve the compiled bytecode
            byte[] bytes = ((InMemoryClassFileManager) fileManager)
                    .getClassBytes("org.codehaus.janino.ScriptEvaluator");
            compiled.put("org.codehaus.janino.ScriptEvaluator", bytes);
        }
    }

    /**
     * In‑memory representation of a Java source file.
     */
    private static class InMemoryJavaFileObject extends SimpleJavaFileObject {
        private final String sourceCode;

        InMemoryJavaFileObject(String className, String sourceCode) {
            super(URI.create("string:///" + className.replace('.', '/') + Kind.SOURCE.extension),
                    Kind.SOURCE);
            this.sourceCode = sourceCode;
        }

        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return sourceCode;
        }
    }

    /**
     * File manager that stores compiled class bytes in memory.
     */
    private static class InMemoryClassFileManager extends ForwardingJavaFileManager<JavaFileManager> {
        private final Map<String, byte[]> classBytes = new HashMap<>();

        InMemoryClassFileManager(JavaFileManager fileManager) {
            super(fileManager);
        }

        @Override
        public JavaFileObject getJavaFileForOutput(Location location,
                                                   String className,
                                                   JavaFileObject.Kind kind,
                                                   FileObject sibling) {
            return new SimpleJavaFileObject(
                    URI.create("mem:///" + className.replace('.', '/') + kind.extension), kind) {
                @Override
                public OutputStream openOutputStream() {
                    return new ByteArrayOutputStream() {
                        @Override
                        public void close() throws IOException {
                            super.close();
                            classBytes.put(className, toByteArray());
                        }
                    };
                }
            };
        }

        byte[] getClassBytes(String className) {
            return classBytes.get(className);
        }
    }
}
