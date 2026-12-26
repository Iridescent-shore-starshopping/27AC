package ac27.core.check;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Modifier;
import java.net.JarURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.jar.JarFile;
import java.util.stream.Stream;

/** Finds every check on the classpath, so contributors never have to register one. */
public final class CheckLoader {
    public static final String CHECKS_PACKAGE = "ac27.checks";
    public static final String EXAMPLES_PACKAGE = "ac27.examples";

    private CheckLoader() {}

    /** New instances of every check, sorted by id so that runs are repeatable. */
    public static List<Check> loadAll() {
        return load(CHECKS_PACKAGE, EXAMPLES_PACKAGE);
    }

    public static List<Check> load(String... packages) {
        List<Check> checks = new ArrayList<>();
        Map<String, Class<?>> owners = new HashMap<>();
        for (String name : classNames(packages)) {
            Class<?> type = loadClass(name);
            if (!Check.class.isAssignableFrom(type) || Modifier.isAbstract(type.getModifiers())) {
                continue;
            }
            Check check = create(type);
            Class<?> other = owners.put(check.id(), type);
            if (other != null) {
                throw new IllegalStateException("Two checks share the id \"" + check.id() + "\": "
                        + other.getName() + " and " + type.getName());
            }
            checks.add(check);
        }
        checks.sort(Comparator.comparing(Check::id));
        return checks;
    }

    private static Check create(Class<?> type) {
        try {
            return (Check) type.getConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(
                    type.getName() + " must be public and have a public constructor without arguments", e);
        }
    }

    private static Class<?> loadClass(String name) {
        try {
            return Class.forName(name, false, CheckLoader.class.getClassLoader());
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    private static TreeSet<String> classNames(String... packages) {
        TreeSet<String> names = new TreeSet<>();
        try {
            for (String packageName : packages) {
                String folder = packageName.replace('.', '/');
                for (URL url : Collections.list(CheckLoader.class.getClassLoader().getResources(folder))) {
                    if (url.getProtocol().equals("jar")) {
                        addFromJar(url, folder, names);
                    } else {
                        addFromFolder(url, folder, names);
                    }
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
        return names;
    }

    private static void addFromJar(URL url, String folder, TreeSet<String> names)
            throws IOException, URISyntaxException {
        URI jar = ((JarURLConnection) url.openConnection()).getJarFileURL().toURI();
        try (JarFile file = new JarFile(Path.of(jar).toFile())) {
            file.stream()
                    .map(entry -> entry.getName())
                    .filter(name -> name.startsWith(folder + "/") && name.endsWith(".class"))
                    .forEach(name -> names.add(className(name)));
        }
    }

    private static void addFromFolder(URL url, String folder, TreeSet<String> names)
            throws IOException, URISyntaxException {
        Path root = Path.of(url.toURI());
        try (Stream<Path> files = Files.walk(root)) {
            files.filter(file -> file.toString().endsWith(".class"))
                    .map(file -> folder + "/" + root.relativize(file).toString().replace('\\', '/'))
                    .forEach(name -> names.add(className(name)));
        }
    }

    private static String className(String file) {
        return file.substring(0, file.length() - ".class".length()).replace('/', '.');
    }
}
