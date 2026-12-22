package com.quoridor;

import com.quoridor.ui.QuoridorApp;

/**
 * IDE-friendly entry point that delegates to {@link QuoridorApp}.
 * Having a non-Application launcher avoids JavaFX module-path launch issues in some IDEs.
 * @author Andro
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        QuoridorApp.main(args);
    }
}
