(() => {
    const storageKey = "stagehub-theme";
    const savedTheme = window.localStorage.getItem(storageKey);
    const systemPrefersDark = window.matchMedia("(prefers-color-scheme: dark)").matches;
    const initialTheme = savedTheme === "dark" || savedTheme === "light"
        ? savedTheme
        : systemPrefersDark ? "dark" : "light";

    document.documentElement.dataset.theme = initialTheme;

    document.addEventListener("DOMContentLoaded", () => {
        const toggle = document.querySelector("[data-theme-toggle]");
        if (!toggle) {
            return;
        }

        const icon = toggle.querySelector("i");
        const label = toggle.querySelector("span");

        const applyTheme = (theme) => {
            document.documentElement.dataset.theme = theme;
            window.localStorage.setItem(storageKey, theme);

            const darkMode = theme === "dark";
            toggle.setAttribute("aria-pressed", String(darkMode));
            toggle.setAttribute("aria-label", darkMode ? "Activer le mode clair" : "Activer le mode sombre");
            icon.className = darkMode ? "bi bi-sun-fill" : "bi bi-moon-fill";
            label.textContent = darkMode ? "Mode clair" : "Mode sombre";
        };

        applyTheme(initialTheme);
        toggle.addEventListener("click", () => {
            applyTheme(document.documentElement.dataset.theme === "dark" ? "light" : "dark");
        });
    });
})();
