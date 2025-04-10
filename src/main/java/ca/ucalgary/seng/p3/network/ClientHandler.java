package ca.ucalgary.seng.p3.network;

import ca.ucalgary.seng.p3.server.authentication.reflection.AuthenticationService;
import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final Gson gson = new Gson();

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    public void run() {
        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String requestJson = in.readLine();
            Request request = gson.fromJson(requestJson, Request.class);

            AuthenticationService authService = new AuthenticationService();
            Response response = null;

            // Handle login request
            if ("login".equals(request.getAction())) {
                response = handleLogin(authService, request);
            }
            // Handle guest login request
            else if ("guestLogin".equals(request.getAction())) {
                System.out.println("Received Guest Login JSON Request from Client:");
                System.out.println(new Gson().toJson(request));
                response = handleGuestLogin(authService);
                System.out.println(" Responding to Client Guest Log in Response with JSON package:");
                System.out.println(new Gson().toJson(response));
            }
            // Handle MFA code generation
            else if ("generateMfaCode".equals(request.getAction())) {
                response = handleGenerateMfaCode(authService, request);
            }
            // Handle MFA verification
            else if ("verifyMfaCode".equals(request.getAction())) {
                response = handleVerifyMfaCode(authService, request);
            }
            // Handle user profile fetch
            else if ("getUserProfile".equals(request.getAction())) {
                response = handleGetUserProfile(authService, request);
            }
            // Handle account lock check
            else if ("checkAccountLock".equals(request.getAction())) {
                response = handleCheckAccountLock(authService, request);
            }
            // Handle logout request
            else if ("logout".equals(request.getAction())) {
                response = handleLogout(authService, request);
            }
            else if ("signUp".equals(request.getAction())) {
                System.out.println(" Server Received SignUp JSON from Client: For Sign up Request\n");
                System.out.println(new Gson().toJson(request));
                response = handleSignUp(authService, request);
                System.out.println("Server Responding to Client with JSON: Sign up Response\n");
                System.out.println(new Gson().toJson(response));
            }


            if (response != null) {
                out.println(gson.toJson(response)); // Send the response back to client
            } else {
                out.println(gson.toJson(new Response(false, "Action not supported", null, null)));
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Handle login action
    private Response handleLogin(AuthenticationService authService, Request request) {
        AuthenticationService.LoginResult loginResult = authService.login(request.getUsername(), request.getPassword());
        Gson gson = new Gson();
        System.out.println("Server Got Request from Client:" + gson.toJson(request));
        Response response = new Response(loginResult.isSuccess(), loginResult.getMessage(), loginResult.getUsername(), String.valueOf(loginResult.requiresMfa()));
        System.out.println("Server Responded with :" + gson.toJson(response));

        return new Response(loginResult.isSuccess(), loginResult.getMessage(), loginResult.getUsername(), String.valueOf(loginResult.requiresMfa()));
    }

    // Handle guest login action
    private Response handleGuestLogin(AuthenticationService authService) {
        AuthenticationService.LoginResult guestResult = authService.guestLogin();
        return new Response(guestResult.isSuccess(), guestResult.getMessage(), guestResult.getUsername(), null);
    }

    // Handle MFA code generation action
    private Response handleGenerateMfaCode(AuthenticationService authService, Request request) {
        AuthenticationService.MfaCodeResult mfaResult = authService.generateMfaCode(request.getUsername());
        return new Response(mfaResult.isSuccess(), mfaResult.getMessage(), mfaResult.getCode(), String.valueOf(mfaResult.getGenerationTime()));
    }

    private Response handleSignUp(AuthenticationService authService, Request request) {
        AuthenticationService.RegistrationResult result = authService.register(
                request.getUsername(),
                request.getPassword(),
                request.getConfirmPassword(),
                request.getEmail()
        );
        System.out.println("Server Got SignUp Request: " + gson.toJson(request));
        System.out.println("Server Responded: " + gson.toJson(result));
        return new Response(result.isSuccess(), result.getMessage(), request.getUsername(), null);
    }


    // Handle MFA verification action
    private Response handleVerifyMfaCode(AuthenticationService authService, Request request) {
        AuthenticationService.MfaVerifyResult mfaVerifyResult = authService.verifyMfaCode(request.getUsername(), request.getPassword(), request.getUsername(), Long.parseLong(request.getPassword()));
        return new Response(mfaVerifyResult.isSuccess(), mfaVerifyResult.getMessage(), null, null);
    }

    // Handle get user profile action
    private Response handleGetUserProfile(AuthenticationService authService, Request request) {
        AuthenticationService.ProfileResult profileResult = authService.getUserProfile(request.getUsername());
        return new Response(profileResult.isSuccess(), profileResult.getMessage(), profileResult.getEmail(), null);
    }

    // Handle check account lock action
    private Response handleCheckAccountLock(AuthenticationService authService, Request request) {
        AuthenticationService.AccountLockResult lockResult = authService.checkAccountLock(request.getUsername());
        return new Response(lockResult.isLocked(), lockResult.getMessage(), null, null);
    }

    // Handle logout action
    private Response handleLogout(AuthenticationService authService, Request request) {
        AuthenticationService.LogoutResult logoutResult = authService.logout(request.getUsername());
        return new Response(logoutResult.isSuccess(), logoutResult.getMessage(), null, null);
    }
}
