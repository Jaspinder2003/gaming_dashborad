package ca.ucalgary.seng.p3.client.reflection;

import ca.ucalgary.seng.p3.server.authentication.reflection.AuthenticationService;
import java.lang.reflect.Method;

/**
 * The AuthReflector is a "magic method finder" that uses reflection to directly
 * call authentication methods without needing adapter code for each method.
 */
public class AuthReflector {
    private static AuthReflector instance;
    private final AuthenticationService authService;

    // Singleton pattern
    public static AuthReflector getInstance() {
        if (instance == null) {
            instance = new AuthReflector();
        }
        return instance;
    }

    private AuthReflector() {
        this.authService = new AuthenticationService();
    }

    /**
     * The "magic" method that lets you call any authentication method by name
     */
    public Object callMethod(String methodName, Object... args) {
        try {
            // Find methods with the given name
            Method[] methods = authService.getClass().getMethods();

            // First try to find an exact match
            for (Method method : methods) {
                if (method.getName().equals(methodName) && method.getParameterCount() == args.length) {
                    // Check if all the parameters types match
                    Class<?>[] paramTypes = method.getParameterTypes();
                    boolean exactMatch = true;

                    for (int i = 0; i < args.length; i++) {
                        // Skip null arguments (they can match any type)
                        if (args[i] == null) continue;

                        // Check if types match exactly
                        if (paramTypes[i] != args[i].getClass()) {
                            exactMatch = false;
                            break;
                        }
                    }

                    if (exactMatch) {
                        // We found an exact match
                        return method.invoke(authService, args);
                    }
                }
            }

            // No exact match found, try compatible match
            for (Method method : methods) {
                if (method.getName().equals(methodName) && method.getParameterCount() == args.length) {
                    // Check if all parameters are compatible
                    Class<?>[] paramTypes = method.getParameterTypes();
                    boolean compatibleMatch = true;

                    for (int i = 0; i < args.length; i++) {
                        // Skip null arguments
                        if (args[i] == null) continue;

                        // Check if parameter is compatible (i.e., can accept the argument)
                        if (!paramTypes[i].isAssignableFrom(args[i].getClass())) {
                            compatibleMatch = false;
                            break;
                        }
                    }

                    if (compatibleMatch) {
                        // Found a compatible match
                        return method.invoke(authService, args);
                    }
                }
            }

            // If we get here, no matching method was found
            throw new NoSuchMethodException("No matching method found for: " + methodName);

        } catch (Exception e) {
            System.err.println("Error calling method " + methodName + ": " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Convenience methods for common operations
     * These simply call the callMethod method but are more convenient for the UI layer to use
     */

    public AuthenticationService.LoginResult login(String username, String password) {
        return (AuthenticationService.LoginResult) callMethod("login", username, password);
    }

    public AuthenticationService.LoginResult guestLogin() {
        return (AuthenticationService.LoginResult) callMethod("guestLogin");
    }

    public AuthenticationService.RegistrationResult register(String username, String password, String confirmPassword, String email) {
        return (AuthenticationService.RegistrationResult) callMethod("register", username, password, confirmPassword, email);
    }

    public AuthenticationService.LogoutResult logout(String username) {
        return (AuthenticationService.LogoutResult) callMethod("logout", username);
    }

    public AuthenticationService.MfaCodeResult generateMfaCode(String username) {
        return (AuthenticationService.MfaCodeResult) callMethod("generateMfaCode", username);
    }

    public AuthenticationService.MfaVerifyResult verifyMfaCode(String username, String code, String expectedCode, long generationTime) {
        return (AuthenticationService.MfaVerifyResult) callMethod("verifyMfaCode", username, code, expectedCode, generationTime);
    }

    public AuthenticationService.ProfileResult getUserProfile(String username) {
        return (AuthenticationService.ProfileResult) callMethod("getUserProfile", username);
    }

    public AuthenticationService.AccountLockResult checkAccountLock(String username) {
        return (AuthenticationService.AccountLockResult) callMethod("checkAccountLock", username);
    }

    public AuthenticationService.AccountDeletionResult deleteAccount(String username, String password) {
        return (AuthenticationService.AccountDeletionResult) callMethod("deleteAccount", username, password);
    }
}