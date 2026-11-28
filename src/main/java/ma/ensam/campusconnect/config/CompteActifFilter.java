package ma.ensam.campusconnect.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensam.campusconnect.entities.Utilisateur;
import ma.ensam.campusconnect.repositories.UtilisateurRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Ferme la session d'un compte désactivé (ou supprimé) dès sa requête suivante :
 * refuser la connexion ne suffit pas si l'utilisateur est déjà connecté.
 * Instancié par SecurityConfig (pas un @Component, pour n'agir que dans la chaîne de sécurité).
 */
class CompteActifFilter extends OncePerRequestFilter {

    private final UtilisateurRepository utilisateurRepository;

    CompteActifFilter(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String chemin = request.getRequestURI().substring(request.getContextPath().length());
        return chemin.startsWith("/css/") || chemin.startsWith("/js/") || chemin.startsWith("/images/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && !(auth instanceof AnonymousAuthenticationToken) && !compteActif(auth.getName())) {
            new SecurityContextLogoutHandler().logout(request, response, auth);
            response.sendRedirect(request.getContextPath() + "/login?error");
            return;
        }
        chain.doFilter(request, response);
    }

    private boolean compteActif(String email) {
        return utilisateurRepository.findByEmail(email).map(Utilisateur::isActif).orElse(false);
    }
}
