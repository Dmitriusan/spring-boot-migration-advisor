package com.irrationalways.springmigrate.inspections;

import com.intellij.codeInspection.LocalInspectionTool;
import com.intellij.codeInspection.ProblemsHolder;
import com.intellij.psi.PsiElementVisitor;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;

/**
 * Detects auto-configuration registration in META-INF/spring.factories,
 * which is removed in Spring Boot 4. Auto-configurations must be registered in
 * META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports.
 */
public class SpringFactoriesAutoConfigInspection extends LocalInspectionTool {

    private static final String AUTO_CONFIG_KEY =
            "org.springframework.boot.autoconfigure.EnableAutoConfiguration";

    @Override
    public @NotNull PsiElementVisitor buildVisitor(@NotNull ProblemsHolder holder, boolean isOnTheFly) {
        PsiFile file = holder.getFile();
        String fileName = file.getName();

        // Only inspect spring.factories files
        if (!"spring.factories".equals(fileName)) {
            return PsiElementVisitor.EMPTY_VISITOR;
        }

        return new PsiElementVisitor() {
            @Override
            public void visitFile(@NotNull PsiFile file) {
                String text = file.getText();
                if (text.contains(AUTO_CONFIG_KEY)) {
                    holder.registerProblem(
                            file,
                            "spring.factories auto-configuration registration is removed in Spring Boot 4. "
                                    + "Move entries to META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports."
                    );
                }
            }
        };
    }
}
