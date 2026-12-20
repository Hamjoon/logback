package ch.qos.logback.core.rolling.helper;
import ch.qos.logback.core.status.StatusManager;


import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.*;

import org.junit.*;
import org.hamcrest.MatcherAssert;

/**
 * Comprehensive JUnit‑4 test suite for {@link Compressor}.
 *
 * The tests cover:
 * <ul>
 *   <li>static helper {@code computeFileNameStrWithoutCompSuffix}</li>
 *   <li>ZipEntry computation helpers</li>
 *   <li>GZ compression (normal flow, missing source, existing target)</li>
 *   <li>ZIP compression (normal flow, missing source, null innerEntryName, existing target)</li>
 *   <li>Behaviour when the compressor is configured with {@code CompressionMode.NONE}</li>
 *   <li>Creation of missing parent directories</li>
 *   <li>Asynchronous compression via {@code asyncCompress}</li>
 * </ul>
 *
 * A very small {@code Context} implementation is provided via a dynamic proxy.
 * It supplies an {@link ExecutorService} for async tests and a no‑op
 * {@link StatusManager} so that the {@link Compressor} can be used without
 * pulling in the full Logback runtime.
 */
public class CompressorTest {

    private Path tempDir;

    /** a tiny {@code Context} implementation created with a dynamic proxy */
    private Context minimalContext;

    @Before
    public void setUp() throws Exception {
        tempDir = Files.createTempDirectory("compressorTest");
        // create a proxy that implements Context and returns required collaborators
        ExecutorService executor = Executors.newSingleThreadExecutor();

        // a no‑op StatusManager (all methods are empty)
        Object statusManagerProxy = java.lang.reflect.Proxy.newProxyInstance(
                StatusManager.class.getClassLoader(),
                new Class<?>[]{StatusManager.class},
                (proxy, method, args) -> {
                    // all mutating methods return void; getters return null or empty collections
                    if (method.getReturnType().equals(void.class)) {
                        return null;
                    }
                    if (method.getReturnType().equals(List.class)) {
                        return Collections.emptyList();
                    }
                    return null;
                });

        minimalContext = (Context) java.lang.reflect.Proxy.newProxyInstance(
                Context.class.getClassLoader(),
                new Class<?>[]{Context.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if (name.equals("getExecutorService")) {
                        return executor;
                    }
                    if (name.equals("getStatusManager")) {
                        return statusManagerProxy;
                    }
                    // all other methods are no‑ops / return null
                    if (method.getReturnType().equals(void.class)) {
                        return null;
                    }
                    return null;
                });
    }

    @After
    public void tearDown() throws Exception {
        // delete the temporary directory recursively
        Files.walk(tempDir)
                .sorted(Comparator.reverseOrder())
                .map(Path::toFile)
                .forEach(File::delete);
    }

    // -------------------------------------------------------------------------
    //  Static helper tests
    // -------------------------------------------------------------------------

    @Test
    public void testComputeFileNameStrWithoutCompSuffix_GZ() {
        assertEquals("foo", Compressor.computeFileNameStrWithoutCompSuffix("foo.gz", CompressionMode.GZ));
        assertEquals("foo", Compressor.computeFileNameStrWithoutCompSuffix("foo", CompressionMode.GZ));
        assertEquals("archive.tar", Compressor.computeFileNameStrWithoutCompSuffix("archive.tar.gz", CompressionMode.GZ));
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix_ZIP() {
        assertEquals("foo", Compressor.computeFileNameStrWithoutCompSuffix("foo.zip", CompressionMode.ZIP));
        assertEquals("foo", Compressor.computeFileNameStrWithoutCompSuffix("foo", CompressionMode.ZIP));
        assertEquals("archive.tar", Compressor.computeFileNameStrWithoutCompSuffix("archive.tar.zip", CompressionMode.ZIP));
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix_NONE() {
        assertEquals("foo.gz", Compressor.computeFileNameStrWithoutCompSuffix("foo.gz", CompressionMode.NONE));
        assertEquals("foo.zip", Compressor.computeFileNameStrWithoutCompSuffix("foo.zip", CompressionMode.NONE));
        assertEquals("plain", Compressor.computeFileNameStrWithoutCompSuffix("plain", CompressionMode.NONE));
    }

    // -------------------------------------------------------------------------
    //  ZipEntry computation tests
    // -------------------------------------------------------------------------

    @Test
    public void testComputeZipEntryFromString() {
        Compressor gzCompressor = new Compressor(CompressionMode.GZ);
        gzCompressor.setContext(minimalContext);
        ZipEntry entry = gzCompressor.computeZipEntry("myfile.gz");
        assertEquals("myfile", entry.getName());

        Compressor zipCompressor = new Compressor(CompressionMode.ZIP);
        zipCompressor.setContext(minimalContext);
        ZipEntry zipEntry = zipCompressor.computeZipEntry("inner.txt");
        assertEquals("inner.txt", zipEntry.getName());

        ZipEntry zipEntryNoSuffix = zipCompressor.computeZipEntry("inner");
        assertEquals("inner", zipEntryNoSuffix.getName());
    }

    @Test
    public void testComputeZipEntryFromFile() throws IOException {
        Compressor zipCompressor = new Compressor(CompressionMode.ZIP);
        zipCompressor.setContext(minimalContext);
        File tmp = Files.createTempFile(tempDir, "sample", ".zip").toFile();
        ZipEntry entry = zipCompressor.computeZipEntry(tmp);
        assertEquals(tmp.getName().replaceAll("\\.zip$", ""), entry.getName());
    }

    // -------------------------------------------------------------------------
    //  GZ compression tests
    // -------------------------------------------------------------------------

    @Test
    public void testGzCompressNormalFlow() throws Exception {
        // create source file
        Path src = tempDir.resolve("sample.txt");
        Files.write(src, "Hello GZ".getBytes());

        // target name without .gz suffix (compressor will add it)
        String targetName = tempDir.resolve("sampleCompressed").toString();

        Compressor compressor = new Compressor(CompressionMode.GZ);
        compressor.setContext(minimalContext);
        compressor.compress(src.toString(), targetName, null);

        // verify .gz file exists
        Path gzFile = Paths.get(targetName + ".gz");
        assertTrue(Files.exists(gzFile));

        // verify source file has been deleted
        assertFalse(Files.exists(src));

        // decompress and verify content
        try (InputStream fis = new FileInputStream(gzFile.toFile());
             BufferedInputStream bis = new BufferedInputStream(fis);
             GZIPInputStream gzis = new GZIPInputStream(bis)) {
            byte[] data = gzis.readAllBytes();
            assertEquals("Hello GZ", new String(data));
        }
    }

    @Test
    public void testGzCompressSourceDoesNotExist() throws Exception {
        Path src = tempDir.resolve("nonexistent.txt");
        String target = tempDir.resolve("shouldNotBeCreated").toString();

        Compressor compressor = new Compressor(CompressionMode.GZ);
        compressor.setContext(minimalContext);
        compressor.compress(src.toString(), target, null);

        // target must not be created
        assertFalse(Files.exists(Paths.get(target + ".gz")));
    }

    @Test
    public void testGzCompressTargetAlreadyExists() throws Exception {
        // source file
        Path src = tempDir.resolve("src.txt");
        Files.write(src, "data".getBytes());

        // create target file beforehand
        Path target = tempDir.resolve("already.gz");
        Files.createFile(target);

        Compressor compressor = new Compressor(CompressionMode.GZ);
        compressor.setContext(minimalContext);
        compressor.compress(src.toString(), target.toString(), null);

        // because target existed, source must stay untouched and no new file should be created
        assertTrue(Files.exists(src));
        assertTrue(Files.exists(target));
    }

    // -------------------------------------------------------------------------
    //  ZIP compression tests
    // -------------------------------------------------------------------------

    @Test
    public void testZipCompressNormalFlow() throws Exception {
        Path src = tempDir.resolve("data.txt");
        Files.write(src, "Zip content".getBytes());

        String target = tempDir.resolve("archive").toString(); // no .zip suffix on purpose
        String innerEntryName = "inner.txt";

        Compressor compressor = new Compressor(CompressionMode.ZIP);
        compressor.setContext(minimalContext);
        compressor.compress(src.toString(), target, innerEntryName);

        // target file should have .zip added
        Path zipPath = Paths.get(target + ".zip");
        assertTrue(Files.exists(zipPath));

        // source file must be deleted
        assertFalse(Files.exists(src));

        // verify zip content
        try (ZipFile zipFile = new ZipFile(zipPath.toFile())) {
            ZipEntry entry = zipFile.getEntry(innerEntryName);
            assertNotNull("Expected entry " + innerEntryName, entry);
            try (InputStream is = zipFile.getInputStream(entry)) {
                byte[] data = is.readAllBytes();
                assertEquals("Zip content", new String(data));
            }
        }
    }

    @Test
    public void testZipCompressSourceDoesNotExist() throws Exception {
        Path src = tempDir.resolve("missing.txt");
        String target = tempDir.resolve("out").toString();
        Compressor compressor = new Compressor(CompressionMode.ZIP);
        compressor.setContext(minimalContext);
        compressor.compress(src.toString(), target, "any.txt");

        // nothing should be created
        assertFalse(Files.exists(Paths.get(target + ".zip")));
    }

    @Test
    public void testZipCompressNullInnerEntryName() throws Exception {
        Path src = tempDir.resolve("file.txt");
        Files.write(src, "data".getBytes());

        String target = tempDir.resolve("nullInner").toString();

        Compressor compressor = new Compressor(CompressionMode.ZIP);
        compressor.setContext(minimalContext);
        compressor.compress(src.toString(), target, null);

        // Since innerEntryName is null, compression is aborted and source stays
        assertTrue(Files.exists(src));
        assertFalse(Files.exists(Paths.get(target + ".zip")));
    }

    @Test
    public void testZipCompressTargetAlreadyExists() throws Exception {
        Path src = tempDir.resolve("src.txt");
        Files.write(src, "abc".getBytes());

        String targetBase = tempDir.resolve("existing").toString();
        Path targetFile = Paths.get(targetBase + ".zip");
        Files.createFile(targetFile); // pre‑create target

        Compressor compressor = new Compressor(CompressionMode.ZIP);
        compressor.setContext(minimalContext);
        compressor.compress(src.toString(), targetBase, "inner.txt");

        // Compression should be skipped, source file stays, target unchanged
        assertTrue(Files.exists(src));
        assertTrue(Files.exists(targetFile));
    }

    // -------------------------------------------------------------------------
    //  NONE mode test
    // -------------------------------------------------------------------------

    @Test(expected = UnsupportedOperationException.class)
    public void testCompressWithNoneModeThrows() {
        Compressor compressor = new Compressor(CompressionMode.NONE);
        compressor.setContext(minimalContext);
        compressor.compress("a", "b", "c");
    }

    // -------------------------------------------------------------------------
    //  createMissingTargetDirsIfNecessary test
    // -------------------------------------------------------------------------

    @Test
    public void testCreateMissingTargetDirsIfNecessary() throws Exception {
        // target file in a deep non‑existent directory
        Path deepFile = tempDir.resolve("a/b/c/d/e.txt");
        Compressor compressor = new Compressor(CompressionMode.GZ);
        compressor.setContext(minimalContext);

        // the method is protected, so we invoke via reflection
        java.lang.reflect.Method m = Compressor.class.getDeclaredMethod("createMissingTargetDirsIfNecessary", File.class);
        m.setAccessible(true);
        m.invoke(compressor, deepFile.toFile());

        // parent directories must now exist
        assertTrue(Files.isDirectory(deepFile.getParent()));
    }

    // -------------------------------------------------------------------------
    //  asyncCompress test
    // -------------------------------------------------------------------------

    @Test
    public void testAsyncCompressGZ() throws Exception {
        // source file
        Path src = tempDir.resolve("async.txt");
        Files.write(src, "async data".getBytes());

        String targetBase = tempDir.resolve("asyncCompressed").toString();

        Compressor compressor = new Compressor(CompressionMode.GZ);
        compressor.setContext(minimalContext);

        Future<?> future = compressor.asyncCompress(src.toString(), targetBase, null);
        // wait for completion
        future.get(5, TimeUnit.SECONDS);

        // verify outcome (same expectations as synchronous GZ test)
        Path gzFile = Paths.get(targetBase + ".gz");
        assertTrue(Files.exists(gzFile));
        assertFalse(Files.exists(src));

        // decompress to confirm content
        try (InputStream fis = new FileInputStream(gzFile.toFile());
             BufferedInputStream bis = new BufferedInputStream(fis);
             GZIPInputStream gzis = new GZIPInputStream(bis)) {
            String content = new String(gzis.readAllBytes());
            assertEquals("async data", content);
        }
    }

    @Test
    public void testAsyncCompressZIP() throws Exception {
        // source file
        Path src = tempDir.resolve("async2.txt");
        Files.write(src, "zip async".getBytes());

        String targetBase = tempDir.resolve("asyncZip").toString();
        String inner = "innerEntry.txt";

        Compressor compressor = new Compressor(CompressionMode.ZIP);
        compressor.setContext(minimalContext);

        Future<?> future = compressor.asyncCompress(src.toString(), targetBase, inner);
        future.get(5, TimeUnit.SECONDS);

        Path zipPath = Paths.get(targetBase + ".zip");
        assertTrue(Files.exists(zipPath));
        assertFalse(Files.exists(src));

        try (ZipFile zipFile = new ZipFile(zipPath.toFile())) {
            ZipEntry entry = zipFile.getEntry(inner);
            assertNotNull(entry);
            try (InputStream is = zipFile.getInputStream(entry)) {
                String content = new String(is.readAllBytes());
                assertEquals("zip async", content);
            }
        }
    }
}
