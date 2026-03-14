package com.irrationalways.springmigrate.util;

import com.intellij.psi.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Shared utility methods for detecting Spring patterns in PSI code.
 */
public final class SpringMigrationUtil {

    private SpringMigrationUtil() {}

    /**
     * Check if a class has a specific annotation (by FQN).
     */
    public static boolean hasAnnotation(@NotNull PsiClass psiClass, @NotNull String fqn) {
        PsiModifierList modifiers = psiClass.getModifierList();
        return modifiers != null && modifiers.findAnnotation(fqn) != null;
    }

    /**
     * Check if any annotation on the class matches one of the given FQNs.
     */
    public static boolean hasAnyAnnotation(@NotNull PsiClass psiClass, @NotNull String... fqns) {
        PsiModifierList modifiers = psiClass.getModifierList();
        if (modifiers == null) return false;
        for (String fqn : fqns) {
            if (modifiers.findAnnotation(fqn) != null) return true;
        }
        return false;
    }

    /**
     * Find a specific annotation on a modifier list.
     */
    @Nullable
    public static PsiAnnotation findAnnotation(@NotNull PsiModifierList modifiers, @NotNull String fqn) {
        return modifiers.findAnnotation(fqn);
    }

    /**
     * Check if a method call expression matches a given method name.
     */
    public static boolean isMethodCall(@NotNull PsiMethodCallExpression call, @NotNull String methodName) {
        PsiReferenceExpression ref = call.getMethodExpression();
        return methodName.equals(ref.getReferenceName());
    }

    /**
     * Resolve the FQN of the class that owns a method being called.
     */
    @Nullable
    public static String resolveMethodOwnerFqn(@NotNull PsiMethodCallExpression call) {
        PsiMethod method = call.resolveMethod();
        if (method == null) return null;
        PsiClass containingClass = method.getContainingClass();
        if (containingClass == null) return null;
        return containingClass.getQualifiedName();
    }

    /**
     * Check if a class extends or implements a specific type (by FQN).
     */
    public static boolean extendsOrImplements(@NotNull PsiClass psiClass, @NotNull String fqn) {
        for (PsiClassType superType : psiClass.getSuperTypes()) {
            PsiClass resolved = superType.resolve();
            if (resolved != null && fqn.equals(resolved.getQualifiedName())) {
                return true;
            }
        }
        return false;
    }
}
