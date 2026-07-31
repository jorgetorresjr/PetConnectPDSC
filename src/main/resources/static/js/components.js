/**
 * components.js
 * Navbar e Footer reutilizáveis via Web Components.
 *
 * Basta incluir:
 *
 * <site-navbar base="../"></site-navbar>
 * <site-footer base="../"></site-footer>
 *
 * O componente detecta automaticamente se existe um JWT em localStorage["token"].
 */

const THEME_CLASS_MAP = {
    tutor: null,
    petsitter: "petsitter-theme",
    admin: "admin-theme",
};

const ROLE_LABELS = {
    PO: "Tutor",
    PS: "Pet Sitter",
    ADM: "Admin",
};

const ROLE_THEMES = {
    PO: "tutor",
    PS: "petsitter",
    ADM: "admin",
};

function parseJwt(token) {
    try {
        const base64Url = token.split(".")[1];
        const base64 = base64Url.replace(/-/g, "+").replace(/_/g, "/");

        const jsonPayload = decodeURIComponent(
            atob(base64)
                .split("")
                .map(c => "%" + ("00" + c.charCodeAt(0).toString(16)).slice(-2))
                .join("")
        );

        return JSON.parse(jsonPayload);
    } catch {
        return null;
    }
}

class Auth {

    static get token() {
        return localStorage.getItem("token");
    }

    static get payload() {
        return this.token ? parseJwt(this.token) : null;
    }

    static get isAuthenticated() {
        return this.payload !== null;
    }

    static get user() {

        if (!this.payload) {
            return null;
        }

        return {
            email: this.payload.sub,
            role: this.payload.role,
            roleLabel: ROLE_LABELS[this.payload.role] ?? "",
            theme: ROLE_THEMES[this.payload.role] ?? "tutor",
        };
    }

    static logout() {
        localStorage.removeItem("token");
    }
}

class SiteNavbar extends HTMLElement {

    connectedCallback() {
        this.render();
    }

    render() {

        const base = this.getAttribute("base") || "../";
        const user = Auth.user;

        const theme = user?.theme ?? this.getAttribute("theme") ?? "tutor";

        Object.values(THEME_CLASS_MAP)
            .filter(Boolean)
            .forEach(cls => document.body.classList.remove(cls));

        const themeClass = THEME_CLASS_MAP[theme];

        if (themeClass) {
            document.body.classList.add(themeClass);
        }

        const userZone = user
            ? `
                <div class="nav-user-zone">
                    <span>${user.email}${user.roleLabel ? ` &middot; ${user.roleLabel}` : ""}</span>
                    <button class="logout" id="btnLogoutNavbar" type="button">
                        Sair
                    </button>
                </div>
            `
            : `
                <div class="nav-user-zone">
                    <a href="${base}/html/login.html" class="btn">
                        Entrar
                    </a>
                </div>
            `;

        this.innerHTML = `
            <header class="navbar">
                <div class="nav-brand">
                    <img src="${base}assets/image 24.png" alt="Logo PetConnect">
                    <span>PetConnect</span>
                </div>

                ${userZone}
            </header>
        `;

        const btnLogout = this.querySelector("#btnLogoutNavbar");

        if (btnLogout) {
            btnLogout.addEventListener("click", () => {

                Auth.logout();

                this.dispatchEvent(new CustomEvent("logout", {
                    bubbles: true
                }));

                window.location.href = `${base}/html/login.html`;
            });
        }
    }
}

class SiteFooter extends HTMLElement {

    connectedCallback() {

        const base = this.getAttribute("base") || "../";

        this.innerHTML = `
            <footer>
                <div class="footer-content">

                    <div class="footer-brand">
                        <img
                            src="${base}assets/image 25.png"
                            height="40"
                            alt="Logo PetConnect"
                            class="footer-logo">

                        <span>© ${new Date().getFullYear()} PetConnect</span>
                    </div>

                    <div class="footer-links">
                        <a href="terms.html">Termos</a>
                        <a href="privacy.html">Privacidade</a>
                        <a href="contact.html">Contato</a>
                    </div>

                </div>
            </footer>
        `;
    }
}

customElements.define("site-navbar", SiteNavbar);
customElements.define("site-footer", SiteFooter);