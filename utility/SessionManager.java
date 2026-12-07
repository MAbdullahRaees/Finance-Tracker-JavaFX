package utility;

import model.User;

/**
 * Singleton session manager.
 * Holds the currently logged-in user for the application lifetime.
 */
public class SessionManager {

    private static SessionManager instance;
    private User currentUser;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public User getCurrentUser()          { return currentUser; }
    public void  setCurrentUser(User u)   { this.currentUser = u; }

    public int  getCurrentUserId() {
        return currentUser != null ? currentUser.getUserId() : -1;
    }

    public boolean isLoggedIn() { return currentUser != null; }

    public void logout() { currentUser = null; }
}
