package ac27.core;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/** Runs on every real check, so a mistake in a new one fails the build. */
class CheckFinderTest {

    @Test
    void everyCheckIsFoundAndCanStart() throws Exception {
        var classes = Path.of(Check.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        var checks = CheckFinder.find(classes, Check.class.getClassLoader());

        assertTrue(checks.stream().anyMatch(check -> check.name().equals("fly")));
        for (CheckType check : checks) {
            assertTrue(check.name().matches("[a-z]+(-[a-z]+)*"), check.name() + " must look like-this");
            assertFalse(check.author().isBlank(), check.name() + " needs an author");
            assertNotNull(check.create());
            String folder = check.type().getPackageName().replace('.', '/');
            assertTrue(Files.exists(Path.of("src/main/java", folder, "README.md")), check.name() + " needs a README.md");
        }
    }
}
