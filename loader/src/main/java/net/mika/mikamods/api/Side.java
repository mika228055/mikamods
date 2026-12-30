package net.mika.mikamods.api;

/** Which game this is. A dedicated server is SERVER; singleplayer is CLIENT. */
public enum Side {
    CLIENT, SERVER;

    /** True if a mod with this "environment" value should load on this side. */
    public boolean accepts(String environment) {
        switch (environment) {
            case "*":
                return true;
            case "client":
                return this == CLIENT;
            case "server":
                return this == SERVER;
            default:
                throw new IllegalArgumentException("Bad environment \"" + environment + "\", use \"*\", \"client\" or \"server\"");
        }
    }
}
