package com.irrationalways.springmigrate.scanner;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiManager;
import com.intellij.psi.search.FilenameIndex;
import com.intellij.psi.search.GlobalSearchScope;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Detects the Spring Boot version used in a project by scanning build files
 * (pom.xml and build.gradle/build.gradle.kts).
 */
public final class SpringBootVersionDetector {

    private SpringBootVersionDetector() {}

    // Matches: <parent>...<version>3.2.1</version>...</parent> with spring-boot-starter-parent
    private static final Pattern MAVEN_PARENT_VERSION = Pattern.compile(
            "<parent>[^<]*<groupId>org\\.springframework\\.boot</groupId>[^<]*<version>([^<]+)</version>",
            Pattern.DOTALL
    );

    // Matches: id("org.springframework.boot") version "3.2.1" (Kotlin DSL)
    private static final Pattern GRADLE_KOTLIN_PLUGIN = Pattern.compile(
            "id\\s*\\(\\s*\"org\\.springframework\\.boot\"\\s*\\)\\s*version\\s*\"([^\"]+)\""
    );

    // Matches: id 'org.springframework.boot' version '3.2.1' (Groovy DSL)
    private static final Pattern GRADLE_GROOVY_PLUGIN = Pattern.compile(
            "id\\s+['\"]org\\.springframework\\.boot['\"]\\s+version\\s+['\"]([^'\"]+)['\"]"
    );

    // Matches: springBootVersion = '3.2.1' or set("springBootVersion", "3.2.1")
    private static final Pattern GRADLE_VERSION_VAR = Pattern.compile(
            "springBootVersion\\s*=\\s*['\"]([^'\"]+)['\"]"
    );

    // Matches: spring-boot.version in Maven properties
    private static final Pattern MAVEN_PROPERTY_VERSION = Pattern.compile(
            "<spring-boot\\.version>([^<]+)</spring-boot\\.version>"
    );

    @Nullable
    public static String detectVersion(@NotNull Project project) {
        String version = detectFromGradle(project);
        if (version != null) return version;
        return detectFromMaven(project);
    }

    @Nullable
    public static Integer detectMajorVersion(@NotNull Project project) {
        String version = detectVersion(project);
        if (version == null) return null;
        try {
            return Integer.parseInt(version.split("\\.")[0]);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Nullable
    private static String detectFromGradle(@NotNull Project project) {
        GlobalSearchScope scope = GlobalSearchScope.projectScope(project);

        // Check build.gradle.kts
        for (String filename : new String[]{"build.gradle.kts", "build.gradle"}) {
            Collection<VirtualFile> files = FilenameIndex.getVirtualFilesByName(filename, scope);
            for (VirtualFile vf : files) {
                PsiFile psiFile = PsiManager.getInstance(project).findFile(vf);
                if (psiFile == null) continue;
                String text = psiFile.getText();

                Matcher m = GRADLE_KOTLIN_PLUGIN.matcher(text);
                if (m.find()) return m.group(1);

                m = GRADLE_GROOVY_PLUGIN.matcher(text);
                if (m.find()) return m.group(1);

                m = GRADLE_VERSION_VAR.matcher(text);
                if (m.find()) return m.group(1);
            }
        }
        return null;
    }

    @Nullable
    private static String detectFromMaven(@NotNull Project project) {
        GlobalSearchScope scope = GlobalSearchScope.projectScope(project);
        Collection<VirtualFile> files = FilenameIndex.getVirtualFilesByName("pom.xml", scope);
        for (VirtualFile vf : files) {
            PsiFile psiFile = PsiManager.getInstance(project).findFile(vf);
            if (psiFile == null) continue;
            String text = psiFile.getText();

            Matcher m = MAVEN_PARENT_VERSION.matcher(text);
            if (m.find()) return m.group(1);

            m = MAVEN_PROPERTY_VERSION.matcher(text);
            if (m.find()) return m.group(1);
        }
        return null;
    }
}
