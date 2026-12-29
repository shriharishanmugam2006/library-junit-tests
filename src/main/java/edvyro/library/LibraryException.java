package edvyro.library;

/** A rule was broken. The message is for the user. */
public class LibraryException extends RuntimeException {
    public LibraryException(String message) {
        super(message);
    }
}
