package ac27.core;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

/** Finds every class with {@link CheckInfo} in {@code ac27.checks} and {@code ac27.examples}. */
public final class CheckFinder {

    private static final List<String> FOLDERS = List.of("ac27/checks", "ac27/examples");

    private CheckFinder() {
    }

    /** @param classes the plugin jar, or a folder with compiled classes */
    public static List<CheckType> find(Path classes, ClassLoader loader) throws IOException {
        if (Files.isDirectory(classes)) {
            return findIn(classes, loader);
        }
        try (var jar = FileSystems.newFileSystem(classes)) {
            return findIn(jar.getPath("/"), loader);
        }
    }

    private static List<CheckType> findIn(Path root, ClassLoader loader) throws IOException {
        var found = new ArrayList<CheckType>();
        for (String folder : FOLDERS) {
            Path start = root.resolve(folder);
            if (!Files.isDirectory(start)) {
                continue;
            }
            try (var files = Files.walk(start)) {
                for (Path file : files.filter(path -> path.toString().endsWith(".class")).toList()) {
                    Class<?> type = load(root.relativize(file), loader);
                    if (type.isAnnotationPresent(CheckInfo.class)) {
                        found.add(CheckType.of(type));
                    }
                }
            }
        }
        found.sort(Comparator.comparing(CheckType::name));
        rejectDuplicates(found);
        return List.copyOf(found);
    }

    private static Class<?> load(Path file, ClassLoader loader) {
        String name = file.toString().replace('\\', '/').replace('/', '.').replaceFirst("\\.class$", "");
        try {
            return Class.forName(name, false, loader);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Could not load " + name, e);
        }
    }

    private static void rejectDuplicates(List<CheckType> checks) {
        var byName = new HashMap<String, CheckType>();
        for (CheckType check : checks) {
            var other = byName.put(check.name(), check);
            if (other != null) {
                throw new IllegalStateException("Two checks are named " + check.name() + ": "
                        + other.constructor().getName() + " and " + check.constructor().getName());
            }
        }
    }
}
