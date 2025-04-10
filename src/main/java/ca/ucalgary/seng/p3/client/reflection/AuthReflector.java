package ca.ucalgary.seng.p3.client.reflection;

import ca.ucalgary.seng.p3.network.Request;
import ca.ucalgary.seng.p3.network.ClientSocketService;
import ca.ucalgary.seng.p3.server.authentication.reflection.AuthenticationService;
import ca.ucalgary.seng.p3.server.authentication.reflection.AuthenticationService.LoginResult;
import ca.ucalgary.seng.p3.server.authentication.reflection.AuthenticationService.MfaCodeResult;
import ca.ucalgary.seng.p3.server.authentication.reflection.AuthenticationService.MfaVerifyResult;
import ca.ucalgary.seng.p3.server.authentication.reflection.AuthenticationService.ProfileResult;
import ca.ucalgary.seng.p3.server.authentication.reflection.AuthenticationService.AccountLockResult;
import ca.ucalgary.seng.p3.server.authentication.reflection.AuthenticationService.LogoutResult;

import ca.ucalgary.seng.p3.network.Response;

public class AuthReflector {
    private static AuthReflector instance;
    private final ClientSocketService socketService;

    public static AuthReflector getInstance() {
        if (instance == null) {
            instance = new AuthReflector();
        }
        return instance;
    }

    private AuthReflector() {
        this.socketService = ClientSocketService.getInstance()
        ;
    }

    // Handle login action
    public LoginResult login(String username, String password) {
        Request req = new Request("login", username, password);
        Response res = socketService.sendRequest(req);

        return new LoginResult(res.isSuccess(), res.getMessage(), res.getUsername(), Boolean.parseBoolean(res.getExtra()));
    }

    // Handle guest login action
    public LoginResult guestLogin() {
        Request req = new Request("guestLogin", "", "");
        Response res = socketService.sendRequest(req);

        return new LoginResult(res.isSuccess(), res.getMessage(), res.getUsername(), false);
    }

    // Handle generate MFA code action
    public MfaCodeResult generateMfaCode(String username) {
        Request req = new Request("generateMfaCode", username, "");
        Response res = socketService.sendRequest(req);

        return new MfaCodeResult(res.isSuccess(), res.getMessage(), res.getUsername(), Long.parseLong(res.getExtra()));
    }

    // Handle verify MFA code action
    public MfaVerifyResult verifyMfaCode(String username, String code, String expectedCode, long generationTime) {
        Request req = new Request("verifyMfaCode", username, code);
        Response res = socketService.sendRequest(req);

        return new MfaVerifyResult(res.isSuccess(), res.getMessage());
    }

    // Handle get user profile action
    public ProfileResult getUserProfile(String username) {
        Request req = new Request("getUserProfile", username, "");
        Response res = socketService.sendRequest(req);

        return new ProfileResult(res.isSuccess(), res.getMessage(), res.getUsername(), null, false);
    }

    // Handle check account lock action
    public AccountLockResult checkAccountLock(String username) {
        Request req = new Request("checkAccountLock", username, "");
        Response res = socketService.sendRequest(req);

        return new AccountLockResult(res.isSuccess(), res.getMessage());
    }

    // Handle logout action
    public LogoutResult logout(String username) {
        Request req = new Request("logout", username, "");
        Response res = socketService.sendRequest(req);

        return new LogoutResult(res.isSuccess(), res.getMessage());
    }
}
