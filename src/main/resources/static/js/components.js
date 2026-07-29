/**
 * components.js
 * Navbar e Footer reutilizáveis via Web Components (custom elements nativos).
 *
 * Uso no HTML de cada página:
 *
 *   <site-navbar base="../"></site-navbar>
 *   ...conteúdo da página...
 *   <site-footer></site-footer>
 *
 *   <script src="../js/components.js"></script>
 *
 * Atributos do <site-navbar>:
 *   base       -> prefixo relativo até a raiz do site (ex: "../"). Default "../"
 *   user-name  -> se presente, mostra a zona de usuário logado (nome + botão sair)
 *   user-role  -> texto opcional ao lado do nome (ex: "Tutor", "Pet Sitter")
 *   theme      -> "tutor" (default, não precisa declarar) | "petsitter" | "admin"
 *                 aplica automaticamente a classe correspondente no <body>
 *                 (petsitter-theme / admin-theme), então a cor da navbar e do
 *                 fundo da página já saem certas sem precisar lembrar de nada
 *                 em cada página.
 *
 * Evento disparado pelo <site-navbar> quando o usuário clica em "Sair":
 *   document.querySelector('site-navbar').addEventListener('logout', () => { ... })
 */

const THEME_CLASS_MAP = {
    tutor: null, // tema padrão, sem classe extra (vive no :root)
    petsitter: 'petsitter-theme',
    admin: 'admin-theme',
};

class SiteNavbar extends HTMLElement {
    connectedCallback() {
        const base = this.getAttribute('base') || '../';
        const userName = this.getAttribute('user-name');
        const userRole = this.getAttribute('user-role');
        const theme = this.getAttribute('theme') || 'tutor';

        // Remove qualquer classe de tema anterior e aplica a certa no <body>
        Object.values(THEME_CLASS_MAP)
            .filter(Boolean)
            .forEach(cls => document.body.classList.remove(cls));

        const themeClass = THEME_CLASS_MAP[theme];
        if (themeClass) {
            document.body.classList.add(themeClass);
        }

        this.innerHTML = `
            <header class="navbar">
                <div class="nav-brand">
                    <img src="${base}assets/image 24.png" alt="Logo PetConnect">
                    <span>PetConnect</span>
                </div>
                ${userName ? `
                <div class="nav-user-zone">
                    <span>${userName}${userRole ? ` &middot; ${userRole}` : ''}</span>
                    <button class="logout" id="btnLogoutNavbar" type="button">Sair</button>
                </div>` : ''}
            </header>
        `;

        const btnLogout = this.querySelector('#btnLogoutNavbar');
        if (btnLogout) {
            btnLogout.addEventListener('click', () => {
                this.dispatchEvent(new CustomEvent('logout', { bubbles: true }));
            });
        }
    }
}

class SiteFooter extends HTMLElement {
    connectedCallback() {
        const base = this.getAttribute('base') || '../';

        this.innerHTML = `
            <footer>
                <div class="footer-content">
                    <div class="footer-brand">
                        <div class="center"><img src="${base}assets/image 25.png" height="35px" alt="Logo PetConnect" class="footer-logo"></div>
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

customElements.define('site-navbar', SiteNavbar);
customElements.define('site-footer', SiteFooter);